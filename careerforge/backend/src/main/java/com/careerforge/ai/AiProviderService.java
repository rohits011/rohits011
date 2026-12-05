package com.careerforge.ai;

import com.careerforge.ai.AiProviderConfigRepository.Row;
import com.careerforge.ai.ChatModelAdapter.ChatRequest;
import com.careerforge.ai.ChatModelAdapter.Message;
import com.careerforge.ai.ChatModelAdapter.ProviderException;
import com.careerforge.shared.Ids;
import com.careerforge.shared.crypto.SecretCipher;
import com.careerforge.shared.web.ApiException;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** User-managed (BYOK) providers. API keys are write-only: stored encrypted, never returned or logged. */
@Service
public class AiProviderService {
    static final int MAX_PROVIDERS = 5;
    private final AiProviderConfigRepository repo;
    private final SecretCipher cipher;
    private final BaseUrlPolicy urlPolicy;
    private final OpenAiCompatibleAdapter adapter;
    private final AiUsage usage;

    public AiProviderService(AiProviderConfigRepository repo, SecretCipher cipher, BaseUrlPolicy urlPolicy,
                             OpenAiCompatibleAdapter adapter, AiUsage usage) {
        this.repo = repo;
        this.cipher = cipher;
        this.urlPolicy = urlPolicy;
        this.adapter = adapter;
        this.usage = usage;
    }

    public record ProviderRequest(
            @NotBlank @Size(max = 60) String displayName,
            @NotBlank @Size(max = 300) String baseUrl,
            Boolean enabled,
            @Min(0) @Max(1000) Integer priority,
            @NotBlank @Size(max = 120) @Pattern(regexp = "[\\w./:@+-]+") String modelSmall,
            @NotBlank @Size(max = 120) @Pattern(regexp = "[\\w./:@+-]+") String modelLarge,
            Boolean supportsJsonSchema,
            @DecimalMin("0") BigDecimal priceInPerMtok,
            @DecimalMin("0") BigDecimal priceOutPerMtok,
            @Min(1000) Integer dailyTokenCap,
            @Size(min = 8, max = 400) String apiKey,
            @Size(max = 300) @Pattern(regexp = "https://\\S+") String dataPolicyUrl) {}

    public record ProviderView(UUID id, String displayName, String kind, String baseUrl, boolean enabled, int priority,
                               String modelSmall, String modelLarge, boolean supportsJsonSchema, BigDecimal priceInPerMtok,
                               BigDecimal priceOutPerMtok, Integer dailyTokenCap, boolean hasKey, String keyLast4,
                               String dataPolicyUrl, Instant createdAt, Instant updatedAt) {
        static ProviderView of(Row r) {
            return new ProviderView(r.id(), r.displayName(), r.kind(), r.baseUrl(), r.enabled(), r.priority(),
                    r.modelSmall(), r.modelLarge(), r.supportsJsonSchema(), r.priceIn(), r.priceOut(), r.dailyTokenCap(),
                    r.keyCiphertext() != null, r.keyLast4(), r.dataPolicyUrl(), r.createdAt(), r.updatedAt());
        }
    }

    public List<ProviderView> list(UUID userId) {
        return repo.list(userId).stream().map(ProviderView::of).toList();
    }

    public ProviderView create(UUID userId, ProviderRequest req) {
        if (repo.list(userId).size() >= MAX_PROVIDERS) {
            throw ApiException.conflict("too-many-providers", "Provider limit reached",
                    "You can configure up to " + MAX_PROVIDERS + " AI providers.");
        }
        return save(userId, Ids.newId(), req, null);
    }

    public ProviderView update(UUID userId, UUID id, ProviderRequest req) {
        Row existing = repo.find(userId, id).orElseThrow(() -> ApiException.notFound("AI provider"));
        return save(userId, id, req, existing);
    }

    /** A request without {@code apiKey} keeps the stored key; keyless providers (e.g. local models) are allowed. */
    private ProviderView save(UUID userId, UUID id, ProviderRequest req, Row existing) {
        String baseUrl = urlPolicy.validate(req.baseUrl());
        byte[] ct = null;
        String last4 = null;
        if (req.apiKey() != null && !req.apiKey().isBlank()) {
            if (!cipher.isConfigured()) {
                throw new ApiException(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE, "encryption-unavailable",
                        "Key storage unavailable", "The server is not configured to store API keys.");
            }
            String key = req.apiKey().strip();
            ct = cipher.encrypt(key, ProviderResolver.aad(userId, id));
            last4 = key.substring(key.length() - 4);
        }
        repo.upsert(userId, id, new Row(id, userId, "openai_compatible", req.displayName().strip(), baseUrl,
                req.enabled() == null || req.enabled(), req.priority() == null ? 10 : req.priority(), req.modelSmall(),
                req.modelLarge(), req.supportsJsonSchema() == null || req.supportsJsonSchema(), req.priceInPerMtok(),
                req.priceOutPerMtok(), req.dailyTokenCap(), ct, last4, req.dataPolicyUrl(), null, null));
        return ProviderView.of(repo.find(userId, id).orElseThrow());
    }

    public void delete(UUID userId, UUID id) {
        if (!repo.delete(userId, id)) throw ApiException.notFound("AI provider");
    }

    public void removeKey(UUID userId, UUID id) {
        repo.find(userId, id).orElseThrow(() -> ApiException.notFound("AI provider"));
        repo.clearKey(userId, id);
    }

    public record TestResult(boolean ok, String model, long latencyMs, Integer inputTokens, Integer outputTokens,
                             String error) {}

    /** Sends a tiny, content-free request to check URL, key and model. Uses a few tokens of the user's own quota. */
    public TestResult test(UUID userId, UUID id) {
        Row r = repo.find(userId, id).orElseThrow(() -> ApiException.notFound("AI provider"));
        urlPolicy.validate(r.baseUrl());
        String key = r.keyCiphertext() == null ? null : cipher.decrypt(r.keyCiphertext(), ProviderResolver.aad(userId, id));
        var provider = new ResolvedProvider("byok:" + id, r.displayName(), r.kind(), r.baseUrl(), key, r.modelSmall(),
                r.modelLarge(), r.supportsJsonSchema(), ResolvedProvider.KeySource.BYOK, r.priceIn(), r.priceOut(),
                r.dailyTokenCap());
        long t0 = System.nanoTime();
        try {
            var res = adapter.complete(provider, new ChatRequest(r.modelSmall(), List.of(
                    new Message("system", "Reply with the JSON object {\"ok\": true} and nothing else."),
                    new Message("user", "ping")), null, null, 20));
            long ms = (System.nanoTime() - t0) / 1_000_000;
            usage.record(new AiUsage.Entry(userId, "provider-test", "provider-test", "v1", provider, r.modelSmall(),
                    res.inputTokens(), res.outputTokens(), ms, false, 1, "ok"));
            return new TestResult(true, r.modelSmall(), ms, res.inputTokens(), res.outputTokens(), null);
        } catch (ProviderException e) {
            long ms = (System.nanoTime() - t0) / 1_000_000;
            usage.record(new AiUsage.Entry(userId, "provider-test", "provider-test", "v1", provider, r.modelSmall(),
                    null, null, ms, false, 1, "provider_error_" + e.status));
            String msg = switch (e.status) {
                case 401, 403 -> "Authentication failed. Check the API key.";
                case 404 -> "Endpoint or model not found. Check the base URL and model name.";
                case 429 -> "Rate limited by the provider. Try again later.";
                case 0 -> "Could not reach the provider (network error or timeout).";
                default -> "The provider returned HTTP " + e.status + ".";
            };
            return new TestResult(false, r.modelSmall(), ms, null, null, msg);
        }
    }
}
