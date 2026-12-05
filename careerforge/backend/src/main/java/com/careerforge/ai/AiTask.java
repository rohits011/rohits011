package com.careerforge.ai;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

/**
 * One schema-constrained AI call.
 *
 * @param inputFingerprint stable hash of everything that determines the output besides the prompt (used for caching)
 * @param cacheTtl         {@code null} disables caching
 * @param postCheck        semantic checks beyond the JSON schema; returned messages are fed back in a repair attempt
 */
public record AiTask<T>(UUID userId, String taskName, String promptId, Map<String, String> vars, Class<T> resultType,
                        String inputFingerprint, Duration cacheTtl, Function<T, List<String>> postCheck,
                        boolean acceptUnresolvedPostCheck) {

    public static <T> AiTask<T> of(UUID userId, String promptId, Map<String, String> vars, Class<T> type,
                                   String inputFingerprint, Duration cacheTtl) {
        return new AiTask<>(userId, promptId, promptId, vars, type, inputFingerprint, cacheTtl, r -> List.of(), false);
    }

    public AiTask<T> withPostCheck(Function<T, List<String>> check) {
        return new AiTask<>(userId, taskName, promptId, vars, resultType, inputFingerprint, cacheTtl, check,
                acceptUnresolvedPostCheck);
    }

    /**
     * When post-check problems remain after the last repair attempt, return the (schema-valid) result with the
     * problems listed in {@link AiOutcome#unresolved()} instead of failing. The caller must then handle them,
     * e.g. by falling back to the original text for each rejected item. Such results are never cached.
     */
    public AiTask<T> acceptingUnresolved() {
        return new AiTask<>(userId, taskName, promptId, vars, resultType, inputFingerprint, cacheTtl, postCheck, true);
    }
}
