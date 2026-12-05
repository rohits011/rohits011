package com.careerforge.jobs;

import java.time.Instant;
import java.util.UUID;
import tools.jackson.databind.JsonNode;

public record Job(UUID id, UUID userId, String type, String status, int progress, JsonNode result, JsonNode error,
                  int attempts, Instant createdAt, Instant finishedAt) {

    public boolean finished() {
        return status.equals("succeeded") || status.equals("failed") || status.equals("cancelled");
    }
}
