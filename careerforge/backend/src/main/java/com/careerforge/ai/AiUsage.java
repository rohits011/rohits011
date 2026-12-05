package com.careerforge.ai;

import com.careerforge.shared.Ids;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Usage log (token counts and outcomes only — never prompt or document content) and quota checks. */
@Component
public class AiUsage {
    private final JdbcClient jdbc;
    private final Clock clock;

    public AiUsage(JdbcClient jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    public record Entry(UUID userId, String task, String promptId, String promptVersion, ResolvedProvider provider,
                        String model, Integer inputTokens, Integer outputTokens, long latencyMs, boolean cacheHit,
                        int attempt, String outcome) {}

    public void record(Entry e) {
        jdbc.sql("""
                insert into ai_usage_logs (id, user_id, task, prompt_id, prompt_version, provider, model, key_source,
                    input_tokens, output_tokens, latency_ms, cache_hit, attempt, outcome, estimated_cost, created_at)
                values (:id, :u, :task, :pid, :pv, :prov, :model, :ks, :in, :out, :lat, :hit, :att, :outcome, :cost, :now)""")
                .param("id", Ids.newId()).param("u", e.userId()).param("task", e.task()).param("pid", e.promptId())
                .param("pv", e.promptVersion()).param("prov", e.provider() == null ? "cache" : e.provider().id())
                .param("model", e.model() == null ? "n/a" : e.model())
                .param("ks", e.provider() != null && e.provider().keySource() == ResolvedProvider.KeySource.BYOK ? "byok" : "platform")
                .param("in", e.inputTokens()).param("out", e.outputTokens()).param("lat", (int) e.latencyMs())
                .param("hit", e.cacheHit()).param("att", e.attempt()).param("outcome", e.outcome())
                .param("cost", cost(e)).param("now", Timestamp.from(clock.instant())).update();
    }

    static BigDecimal cost(Entry e) {
        if (e.provider() == null || e.provider().priceInPerMtok() == null || e.provider().priceOutPerMtok() == null) return null;
        long in = e.inputTokens() == null ? 0 : e.inputTokens();
        long out = e.outputTokens() == null ? 0 : e.outputTokens();
        return e.provider().priceInPerMtok().multiply(BigDecimal.valueOf(in))
                .add(e.provider().priceOutPerMtok().multiply(BigDecimal.valueOf(out)))
                .divide(BigDecimal.valueOf(1_000_000), 6, RoundingMode.HALF_UP);
    }

    public long tokensToday(UUID userId, String keySource, String providerId) {
        Timestamp start = Timestamp.from(LocalDate.now(clock.withZone(ZoneOffset.UTC)).atStartOfDay().toInstant(ZoneOffset.UTC));
        return jdbc.sql("""
                select coalesce(sum(coalesce(input_tokens,0) + coalesce(output_tokens,0)), 0) from ai_usage_logs
                where user_id = :u and key_source = :ks and created_at >= :start and (cast(:prov as text) is null or provider = cast(:prov as text))""")
                .param("u", userId).param("ks", keySource).param("start", start).param("prov", providerId)
                .query(Long.class).single();
    }

    public long secondsUntilMidnightUtc() {
        var now = clock.instant();
        var midnight = LocalDate.now(clock.withZone(ZoneOffset.UTC)).plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        return Math.max(1, Duration.between(now, midnight).toSeconds());
    }

    public List<Map<String, Object>> summary(UUID userId, int days) {
        Timestamp from = Timestamp.from(clock.instant().minus(Duration.ofDays(days)));
        return jdbc.sql("""
                select date_trunc('day', created_at) as day, task, key_source,
                       sum(coalesce(input_tokens,0)) as input_tokens, sum(coalesce(output_tokens,0)) as output_tokens,
                       sum(estimated_cost) as estimated_cost, count(*) as calls,
                       sum(case when cache_hit then 1 else 0 end) as cache_hits
                from ai_usage_logs where user_id = :u and created_at >= :from
                group by 1, 2, 3 order by 1 desc, 2""")
                .param("u", userId).param("from", from).query().listOfRows();
    }
}
