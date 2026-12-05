package com.careerforge.resume;

import static org.assertj.core.api.Assertions.assertThat;

import com.careerforge.resume.FactGuard.FactContext;
import com.careerforge.taxonomy.SkillTaxonomy;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FactGuardTest {
    static final SkillTaxonomy TAXONOMY = new SkillTaxonomy();
    final FactGuard guard = new FactGuard(TAXONOMY);
    final List<FactContext> latency = List.of(new FactContext(
            "Reduced p95 API latency from 800ms to 200ms by introducing Redis caching.",
            "Senior Software Engineer at Finly Payments Jan 2021 – Present", Set.of("java")));

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Cut p95 API latency from 800ms to 200ms with Redis caching",
            "Cut p95 API latency from 0.8s to 0.2s by introducing Redis caching",
            "Introduced Redis caching, reducing p95 API latency from 800 ms to 200 ms",
            "Reduced API latency (p95) by introducing Redis caching at Finly Payments"})
    void faithfulRewritesPass(String text) {
        assertThat(guard.check(text, latency, null).violations()).isEmpty();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Cut p95 API latency by 75% with Redis caching | number",
            "Reduced p95 API latency from 800ms to 150ms by introducing Redis caching | number",
            "Reduced p95 API latency from 800ms to 200ms for 2M users with Redis | number",
            "Reduced p95 API latency from 800ms to 200ms by introducing Memcached | technology",
            "Reduced p95 API latency from 800ms to 200ms using Redis and Kafka | technology",
            "Reduced p95 API latency from 800ms to 200ms at Stripe by introducing Redis caching | name",
            "Reduced p95 latency of the Payments API for Amazon from 800ms to 200ms using Redis | name"})
    void injectedFactsAreRejected(String text, String kind) {
        var v = guard.check(text, latency, null);
        assertThat(v.ok()).isFalse();
        assertThat(v.violations()).anySatisfy(m -> assertThat(m).startsWith(kind));
    }

    @Test
    void employmentSkillsAndContextAreAllowed() {
        var ctx = List.of(new FactContext("Built the settlement service", "Backend Engineer at Ledgerly 2018 – 2020",
                Set.of("java", "postgresql")));
        assertThat(guard.check("Built the Ledgerly settlement service in Java on PostgreSQL", ctx, null).ok()).isTrue();
        assertThat(guard.check("Built the settlement service in Go", ctx, null).ok()).isFalse();
    }

    @Test
    void wordNumbersAndScaledNumbersAreEquivalent() {
        var ctx = List.of(new FactContext("Mentored 4 engineers; platform handles 2,000,000 events per day", null, Set.of()));
        assertThat(guard.check("Mentored four engineers on a platform handling 2M events/day", ctx, null).ok()).isTrue();
        assertThat(guard.check("Mentored five engineers", ctx, null).ok()).isFalse();
    }

    @Test
    void lineWithoutCitedFactsIsRejected() {
        assertThat(guard.check("Reduced latency", List.of(), null).violations()).containsExactly("cites no profile facts");
    }
}
