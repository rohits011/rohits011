package com.careerforge.ai;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Verifies that evidence quoted by an LLM actually occurs in the source document. Exact containment after
 * normalisation counts as verified; otherwise a token-containment score over a sliding window must reach the
 * threshold. Anything else is treated as unverified and must not be used as evidence.
 */
public final class GroundingVerifier {
    public enum Result { VERIFIED, VERIFIED_FUZZY, UNVERIFIED }

    private final String normalizedSource;
    private final List<String> sourceTokens;
    private final double threshold;

    public GroundingVerifier(String source) {
        this(source, 0.9);
    }

    public GroundingVerifier(String source, double threshold) {
        this.normalizedSource = normalize(source);
        this.sourceTokens = Arrays.asList(tokens(normalizedSource));
        this.threshold = threshold;
    }

    public Result verify(String quote) {
        if (quote == null) return Result.UNVERIFIED;
        String q = normalize(quote);
        if (q.length() < 3) return Result.UNVERIFIED;
        if (normalizedSource.contains(q)) return Result.VERIFIED;
        String[] qt = tokens(q);
        if (qt.length < 3) return Result.UNVERIFIED;
        int window = Math.max(qt.length + 4, (int) (qt.length * 1.5));
        Set<String> needed = new HashSet<>(Arrays.asList(qt));
        for (int i = 0; i + 1 <= sourceTokens.size(); i++) {
            if (!needed.contains(sourceTokens.get(i))) continue;
            Set<String> win = new HashSet<>(sourceTokens.subList(i, Math.min(sourceTokens.size(), i + window)));
            int hit = 0;
            for (String t : qt) if (win.contains(t)) hit++;
            if ((double) hit / qt.length >= threshold) return Result.VERIFIED_FUZZY;
        }
        return Result.UNVERIFIED;
    }

    /** Exact containment after normalisation; suitable for short values such as names, skills and e-mail addresses. */
    public boolean containsExact(String value) {
        if (value == null) return false;
        String v = normalize(value);
        return !v.isEmpty() && normalizedSource.contains(v);
    }

    public boolean isGrounded(String quote) {
        return verify(quote) != Result.UNVERIFIED;
    }

    static String normalize(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFKC)
                .replaceAll("[\\u2018\\u2019\\u201B`´]", "'").replaceAll("[\\u201C\\u201D\\u201F]", "\"")
                .replaceAll("[\\u2010-\\u2015\\u2212]", "-").replaceAll("[•●▪◦■►‣∙·]", " ")
                .toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").strip();
    }

    static String[] tokens(String normalized) {
        return Arrays.stream(normalized.split("[^\\p{L}\\p{N}%$+#.]+")).filter(t -> !t.isBlank())
                .map(t -> t.replaceAll("\\.$", "")).filter(t -> !t.isBlank()).toArray(String[]::new);
    }
}
