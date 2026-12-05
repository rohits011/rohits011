package com.careerforge.ai;

import com.careerforge.ai.ChatModelAdapter.ChatRequest;
import com.careerforge.ai.ChatModelAdapter.ChatResult;
import com.careerforge.ai.ChatModelAdapter.Message;
import com.careerforge.ai.ChatModelAdapter.ProviderException;
import com.careerforge.identity.UserAccountService;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Runs an {@link AiTask}: consent → cache → provider resolution and quota → call → parse → JSON-schema validation →
 * Bean Validation → semantic post-checks → repair (bounded) → usage log → cache. Output that never validates is
 * rejected; nothing unvalidated leaves this class.
 */
@Service
public class AiTaskRunner {
    private static final Logger log = LoggerFactory.getLogger(AiTaskRunner.class);
    private static final SchemaRegistry SCHEMAS = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12);

    private final PromptRegistry prompts;
    private final ProviderResolver resolver;
    private final Map<String, ChatModelAdapter> adapters;
    private final AiUsage usage;
    private final AiResultCache cache;
    private final AiProperties props;
    private final UserAccountService accounts;
    private final JsonMapper mapper;
    private final Validator validator;
    private final Map<String, Schema> compiled = new ConcurrentHashMap<>();

    public AiTaskRunner(PromptRegistry prompts, ProviderResolver resolver, List<ChatModelAdapter> adapters, AiUsage usage,
                        AiResultCache cache, AiProperties props, UserAccountService accounts, JsonMapper mapper,
                        Validator validator) {
        this.prompts = prompts;
        this.resolver = resolver;
        this.adapters = adapters.stream().collect(Collectors.toMap(ChatModelAdapter::kind, Function.identity()));
        this.usage = usage;
        this.cache = cache;
        this.props = props;
        this.accounts = accounts;
        this.mapper = mapper;
        this.validator = validator;
    }

    /** True when the user has consented to the current data-flow notice and at least one provider is usable. */
    public Availability availability(java.util.UUID userId) {
        boolean consent = accounts.settings(userId).hasAiConsent(props.consentVersion());
        return new Availability(resolver.anyAvailable(userId), consent, props.consentVersion());
    }

    public record Availability(boolean providerConfigured, boolean consentGiven, String consentVersion) {
        public boolean usable() {
            return providerConfigured && consentGiven;
        }
    }

    public <T> AiOutcome<T> run(AiTask<T> task) {
        var settings = accounts.settings(task.userId());
        if (!settings.hasAiConsent(props.consentVersion())) throw AiException.consentRequired();

        PromptRegistry.Prompt prompt = prompts.get(task.promptId());
        String userMessage = prompt.renderUser(task.vars());
        int estimatedInput = (prompt.system().length() + userMessage.length()) / 4;
        if (estimatedInput > props.maxInputTokens()) {
            throw com.careerforge.shared.web.ApiException.unprocessable("input-too-large", "Input too large for AI processing",
                    "The document is too long to process with AI (about " + estimatedInput + " tokens; limit "
                            + props.maxInputTokens() + "). Shorten it or use the non-AI import.");
        }

        String cacheKey = task.cacheTtl() == null ? null : PromptRegistry.sha256(String.join("\u0000",
                task.promptId(), prompt.versionTag(), prompt.sha256(), task.userId().toString(), task.inputFingerprint()));
        if (cacheKey != null) {
            var hit = cache.get(cacheKey);
            if (hit.isPresent()) {
                T value = mapper.treeToValue(hit.get().result(), task.resultType());
                usage.record(new AiUsage.Entry(task.userId(), task.taskName(), task.promptId(), prompt.versionTag(), null,
                        null, 0, 0, 0, true, 0, "cache_hit"));
                var m = hit.get().meta();
                return new AiOutcome<>(value, new AiOutcome.Meta(task.promptId(), prompt.versionTag(),
                        m.path("provider").asString(null), m.path("model").asString(null), m.path("keySource").asString(null),
                        null, null, 0, true));
            }
        }

        List<ResolvedProvider> providers = withinQuota(task.userId(), resolver.resolve(task.userId()), settings.dailyAiTokenQuota());

        List<Message> base = List.of(new Message("system", prompt.system()), new Message("user", userMessage));
        String lastFailure = null;
        for (ResolvedProvider provider : providers) {
            ChatModelAdapter adapter = adapters.get(provider.kind());
            if (adapter == null) continue;
            String model = provider.model(prompt.tier());
            List<Message> messages = base;
            int totalIn = 0, totalOut = 0;
            Parsed<T> lastSemanticOnly = null;
            for (int attempt = 1; attempt <= 1 + props.maxRepairAttempts(); attempt++) {
                long t0 = System.nanoTime();
                ChatResult res;
                try {
                    res = adapter.complete(provider, new ChatRequest(model, messages, prompt.schema(), prompt.schemaName(),
                            prompt.maxOutputTokens()));
                } catch (ProviderException e) {
                    usage.record(new AiUsage.Entry(task.userId(), task.taskName(), task.promptId(), prompt.versionTag(),
                            provider, model, null, null, elapsed(t0), false, attempt, "provider_error_" + e.status));
                    log.warn("AI provider {} failed for {} (status {}, retryable {})", provider.name(), task.taskName(),
                            e.status, e.retryable);
                    lastFailure = "The AI provider \"" + provider.name() + "\" returned an error (" + describe(e) + ").";
                    break; // next provider
                }
                totalIn += nz(res.inputTokens());
                totalOut += nz(res.outputTokens());
                Parsed<T> parsed = parse(res.content(), prompt, task);
                usage.record(new AiUsage.Entry(task.userId(), task.taskName(), task.promptId(), prompt.versionTag(), provider,
                        model, res.inputTokens(), res.outputTokens(), elapsed(t0), false, attempt,
                        parsed.errors().isEmpty() ? "ok" : parsed.value() != null ? "post_check_failed" : "invalid_output"));
                if (parsed.errors().isEmpty()) {
                    var meta = new AiOutcome.Meta(task.promptId(), prompt.versionTag(), provider.name(), model,
                            provider.keySource().name().toLowerCase(), totalIn, totalOut, attempt, false);
                    if (cacheKey != null) {
                        cache.put(cacheKey, task.userId(), task.taskName(), parsed.tree(), mapper.valueToTree(meta), task.cacheTtl());
                    }
                    return new AiOutcome<>(parsed.value(), meta);
                }
                if (parsed.value() != null) lastSemanticOnly = parsed;
                lastFailure = "The AI response did not match the required format after " + attempt + " attempt(s).";
                messages = OpenAiCompatibleAdapter.repairMessages(base, truncate(res.content(), 6000),
                        String.join("\n", parsed.errors().subList(0, Math.min(20, parsed.errors().size()))));
            }
            if (task.acceptUnresolvedPostCheck() && lastSemanticOnly != null) {
                var meta = new AiOutcome.Meta(task.promptId(), prompt.versionTag(), provider.name(), model,
                        provider.keySource().name().toLowerCase(), totalIn, totalOut, 1 + props.maxRepairAttempts(), false);
                return new AiOutcome<>(lastSemanticOnly.value(), meta, lastSemanticOnly.errors());
            }
        }
        throw AiException.failed(lastFailure == null ? "No usable AI provider." : lastFailure);
    }

    private List<ResolvedProvider> withinQuota(java.util.UUID userId, List<ResolvedProvider> all, Integer userQuota) {
        if (all.isEmpty()) throw AiException.notConfigured();
        long platformLimit = userQuota != null ? userQuota : props.defaultDailyTokenQuota();
        Long platformUsed = null;
        List<ResolvedProvider> ok = new ArrayList<>();
        for (ResolvedProvider p : all) {
            if (p.keySource() == ResolvedProvider.KeySource.PLATFORM) {
                if (platformUsed == null) platformUsed = usage.tokensToday(userId, "platform", null);
                if (platformUsed < platformLimit) ok.add(p);
            } else if (p.dailyTokenCap() == null || usage.tokensToday(userId, "byok", p.id()) < p.dailyTokenCap()) {
                ok.add(p);
            }
        }
        if (ok.isEmpty()) throw AiException.quotaExceeded(usage.secondsUntilMidnightUtc());
        return ok;
    }

    record Parsed<T>(T value, JsonNode tree, List<String> errors) {}

    <T> Parsed<T> parse(String content, PromptRegistry.Prompt prompt, AiTask<T> task) {
        if (content == null || content.isBlank()) return new Parsed<>(null, null, List.of("Response was empty."));
        JsonNode tree;
        try {
            tree = mapper.readTree(stripFences(content));
        } catch (JacksonException e) {
            return new Parsed<>(null, null, List.of("Response is not valid JSON: " + e.getOriginalMessage()));
        }
        Schema schema = compiled.computeIfAbsent(prompt.id() + "@" + prompt.versionTag(), k -> SCHEMAS.getSchema(prompt.schema()));
        List<String> errors = schema.validate(tree).stream().map(er -> er.getInstanceLocation() + ": " + er.getMessage()).toList();
        if (!errors.isEmpty()) return new Parsed<>(null, tree, errors);
        T value;
        try {
            value = mapper.treeToValue(tree, task.resultType());
        } catch (JacksonException e) {
            return new Parsed<>(null, tree, List.of("Response does not match the expected structure: " + e.getOriginalMessage()));
        }
        List<String> semantic = new ArrayList<>();
        for (ConstraintViolation<T> v : validator.validate(value)) semantic.add(v.getPropertyPath() + ": " + v.getMessage());
        if (!semantic.isEmpty()) return new Parsed<>(null, tree, semantic);
        // value is schema- and bean-valid here; post-check problems keep it so lenient tasks can use it
        return new Parsed<>(value, tree, task.postCheck().apply(value));
    }

    static String stripFences(String s) {
        String t = s.strip();
        if (t.startsWith("```")) {
            int nl = t.indexOf('\n');
            int end = t.lastIndexOf("```");
            if (nl > 0 && end > nl) t = t.substring(nl + 1, end).strip();
        }
        return t;
    }

    private static String describe(ProviderException e) {
        if (e.status == 401 || e.status == 403) return "authentication failed — check the API key";
        if (e.status == 429) return "rate limited";
        if (e.status == 0) return "network error or timeout";
        return "HTTP " + e.status;
    }

    private static String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max);
    }

    private static int nz(Integer i) {
        return i == null ? 0 : i;
    }

    private static long elapsed(long t0) {
        return (System.nanoTime() - t0) / 1_000_000;
    }
}
