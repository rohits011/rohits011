package com.careerforge.ai;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Versioned prompts loaded from {@code classpath:prompts/<id>/v<n>.md}. Front matter declares tier, output schema
 * and token budget. The body is split into SYSTEM and USER parts by a line containing {@code ===USER===}.
 * The active version is the highest unless pinned via {@code careerforge.ai.prompt-versions.<id>}.
 */
@Component
public class PromptRegistry {
    private static final Pattern FRONT = Pattern.compile("(?s)^---\\n(.*?)\\n---\\n(.*)$");
    private static final Pattern VAR = Pattern.compile("\\{\\{(\\w+)}}");

    public record Prompt(String id, int version, ModelTier tier, int maxOutputTokens, JsonNode schema,
                         String schemaName, String system, String userTemplate, String sha256) {
        public String versionTag() {
            return "v" + version;
        }

        public String renderUser(Map<String, String> vars) {
            Matcher m = VAR.matcher(userTemplate);
            StringBuilder sb = new StringBuilder();
            while (m.find()) {
                String v = vars.get(m.group(1));
                if (v == null) throw new IllegalArgumentException("Missing prompt variable " + m.group(1) + " for " + id);
                m.appendReplacement(sb, Matcher.quoteReplacement(v));
            }
            m.appendTail(sb);
            return sb.toString();
        }
    }

    private final Map<String, Prompt> active = new HashMap<>();

    public PromptRegistry(JsonMapper mapper, org.springframework.core.env.Environment env) throws IOException {
        var resolver = new PathMatchingResourcePatternResolver();
        Map<String, java.util.List<Prompt>> all = new HashMap<>();
        for (Resource r : resolver.getResources("classpath*:prompts/*/v*.md")) {
            String path = r.getURL().getPath();
            String id = path.replaceAll(".*/prompts/([^/]+)/v\\d+\\.md$", "$1");
            int version = Integer.parseInt(path.replaceAll(".*/v(\\d+)\\.md$", "$1"));
            String raw = new String(r.getInputStream().readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n");
            Matcher fm = FRONT.matcher(raw);
            if (!fm.matches()) throw new IllegalStateException("Prompt " + path + " has no front matter");
            Map<String, String> meta = new HashMap<>();
            for (String line : fm.group(1).split("\n")) {
                int i = line.indexOf(':');
                if (i > 0) meta.put(line.substring(0, i).strip(), line.substring(i + 1).strip());
            }
            String[] parts = fm.group(2).split("\\n===USER===\\n", 2);
            if (parts.length != 2) throw new IllegalStateException("Prompt " + path + " lacks ===USER=== separator");
            String schemaFile = meta.get("schema");
            JsonNode schema = mapper.readTree(resolver.getResource("classpath:prompts/schemas/" + schemaFile).getInputStream());
            all.computeIfAbsent(id, k -> new java.util.ArrayList<>()).add(new Prompt(id, version,
                    ModelTier.valueOf(meta.getOrDefault("tier", "small").toUpperCase()),
                    Integer.parseInt(meta.getOrDefault("maxOutputTokens", "2000")), schema,
                    schemaFile.replaceAll("\\.json$", "").replaceAll("[^A-Za-z0-9_-]", "_"),
                    parts[0].strip(), parts[1].strip(), sha256(raw)));
        }
        all.forEach((id, versions) -> {
            String pinned = env.getProperty("careerforge.ai.prompt-versions." + id);
            Prompt chosen = pinned == null
                    ? versions.stream().max(Comparator.comparingInt(Prompt::version)).orElseThrow()
                    : versions.stream().filter(p -> p.version() == Integer.parseInt(pinned.replace("v", ""))).findFirst()
                            .orElseThrow(() -> new IllegalStateException("Pinned prompt " + id + "@" + pinned + " not found"));
            active.put(id, chosen);
        });
    }

    public Prompt get(String id) {
        Prompt p = active.get(id);
        if (p == null) throw new IllegalArgumentException("Unknown prompt " + id);
        return p;
    }

    static String sha256(String s) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
