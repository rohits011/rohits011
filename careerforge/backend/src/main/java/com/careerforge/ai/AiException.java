package com.careerforge.ai;

import com.careerforge.shared.web.ApiException;
import com.careerforge.shared.web.TooManyRequestsException;
import org.springframework.http.HttpStatus;

public final class AiException {
    private AiException() {}

    public static ApiException notConfigured() {
        return ApiException.conflict("ai-not-configured", "No AI provider configured",
                "No AI provider is enabled. Add your own API key in Settings → AI providers, or use the non-AI features.");
    }

    public static ApiException consentRequired() {
        return ApiException.conflict("ai-consent-required", "AI consent required",
                "Before documents are sent to an AI provider you must review and accept the data-flow notice in Settings.");
    }

    public static TooManyRequestsException quotaExceeded(long retryAfter) {
        return new TooManyRequestsException("ai-quota-exceeded", "AI quota exceeded",
                "Your daily AI token quota has been used. It resets at 00:00 UTC.", retryAfter);
    }

    public static ApiException failed(String detail) {
        return new ApiException(HttpStatus.BAD_GATEWAY, "ai-failed", "AI step failed", detail);
    }
}
