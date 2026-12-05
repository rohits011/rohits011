package com.careerforge.ai;

/** A validated AI result plus provenance for display and audit (no secrets, no content). */
public record AiOutcome<T>(T result, Meta meta, java.util.List<String> unresolved) {
    public AiOutcome(T result, Meta meta) {
        this(result, meta, java.util.List.of());
    }

    public record Meta(String promptId, String promptVersion, String provider, String model, String keySource,
                       Integer inputTokens, Integer outputTokens, int attempts, boolean cacheHit) {}
}
