package com.careerforge.ai;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GroundingVerifierTest {
    static final String SOURCE = """
            Senior Software Engineer | Finly Payments
            • Designed an event-driven settlement service on Kafka and Spring Boot handling 2M events/day.
            • Reduced p95 API latency from 800ms to 200ms by introducing Redis caching.
            """;
    final GroundingVerifier v = new GroundingVerifier(SOURCE);

    @Test
    void exactQuoteIsVerifiedIgnoringCaseWhitespaceAndQuotes() {
        assertThat(v.verify("reduced  p95 API latency from 800ms to 200ms")).isEqualTo(GroundingVerifier.Result.VERIFIED);
        assertThat(v.verify("Designed an event‑driven settlement service")).isEqualTo(GroundingVerifier.Result.VERIFIED);
    }

    @Test
    void lightlyReformattedQuoteIsFuzzyVerified() {
        assertThat(v.verify("Designed an event-driven settlement service on Kafka and Spring Boot, handling 2M events per day"))
                .isNotEqualTo(GroundingVerifier.Result.UNVERIFIED);
    }

    @Test
    void changedNumbersOrInventedClaimsAreUnverified() {
        assertThat(v.verify("Reduced p95 API latency from 900ms to 100ms by introducing Memcached")).isEqualTo(GroundingVerifier.Result.UNVERIFIED);
        assertThat(v.verify("Led a team of 12 engineers building a fraud detection platform")).isEqualTo(GroundingVerifier.Result.UNVERIFIED);
        assertThat(v.verify("ok")).isEqualTo(GroundingVerifier.Result.UNVERIFIED);
        assertThat(v.verify(null)).isEqualTo(GroundingVerifier.Result.UNVERIFIED);
    }

    @Test
    void containsExactWorksForShortValues() {
        assertThat(v.containsExact("Kafka")).isTrue();
        assertThat(v.containsExact("finly payments")).isTrue();
        assertThat(v.containsExact("Stripe")).isFalse();
        assertThat(v.containsExact("  ")).isFalse();
    }
}
