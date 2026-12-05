package com.careerforge.ai;

import java.util.List;
import tools.jackson.databind.JsonNode;

/** One implementation per wire protocol. Adapters are stateless; credentials arrive with each request. */
public interface ChatModelAdapter {
    String kind();

    ChatResult complete(ResolvedProvider provider, ChatRequest request);

    record Message(String role, String content) {}

    record ChatRequest(String model, List<Message> messages, JsonNode jsonSchema, String schemaName, int maxOutputTokens) {}

    record ChatResult(String content, Integer inputTokens, Integer outputTokens) {}

    /** Provider-side failure (network, 5xx, 429, auth). {@code retryable} distinguishes transient errors. */
    class ProviderException extends RuntimeException {
        public final boolean retryable;
        public final int status;

        public ProviderException(String message, int status, boolean retryable) {
            super(message);
            this.status = status;
            this.retryable = retryable;
        }
    }
}
