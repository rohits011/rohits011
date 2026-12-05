package com.careerforge.jobs;

import java.util.UUID;
import tools.jackson.databind.JsonNode;

/**
 * Executes one job type. Handlers must be idempotent: a job can run again after a crash or a transient failure.
 * Throwing {@link com.careerforge.shared.web.ApiException} fails the job permanently with that problem; any other
 * exception is retried until {@code max_attempts} is reached.
 */
public interface JobHandler {
    String type();

    JsonNode handle(UUID jobId, UUID userId, JsonNode payload, Progress progress);

    @FunctionalInterface
    interface Progress {
        void report(int percent);
    }
}
