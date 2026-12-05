package com.careerforge.ai;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Platform-level AI configuration. Platform provider keys come from environment/secrets only; per-user BYOK
 * providers live in the database, encrypted.
 */
@ConfigurationProperties("careerforge.ai")
public record AiProperties(
        @DefaultValue List<PlatformProvider> platformProviders,
        @DefaultValue("200000") int defaultDailyTokenQuota,
        @DefaultValue("30") int maxJobsPerHour,
        @DefaultValue("2026-12-01") String consentVersion,
        @DefaultValue("2") int maxRepairAttempts,
        @DefaultValue("90s") Duration requestTimeout,
        @DefaultValue("24000") int maxInputTokens) {

    public record PlatformProvider(
            String name,
            @DefaultValue("true") boolean enabled,
            @DefaultValue("100") int priority,
            String baseUrl,
            String apiKey,
            String modelSmall,
            String modelLarge,
            @DefaultValue("true") boolean supportsJsonSchema,
            BigDecimal priceInPerMtok,
            BigDecimal priceOutPerMtok,
            String dataPolicyUrl) {}
}
