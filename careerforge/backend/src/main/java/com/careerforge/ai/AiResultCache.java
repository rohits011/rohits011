package com.careerforge.ai;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Durable cache of validated AI results. Personal results are user-scoped and cascade-deleted with the account. */
@Component
public class AiResultCache {
    private final JdbcClient jdbc;
    private final JsonMapper mapper;
    private final Clock clock;

    public AiResultCache(JdbcClient jdbc, JsonMapper mapper, Clock clock) {
        this.jdbc = jdbc;
        this.mapper = mapper;
        this.clock = clock;
    }

    public record Hit(JsonNode result, JsonNode meta) {}

    public Optional<Hit> get(String key) {
        Optional<Hit> hit = jdbc.sql("select result::text, meta::text from ai_result_cache where cache_key = :k and expires_at > :now")
                .param("k", key).param("now", Timestamp.from(clock.instant()))
                .query((rs, n) -> new Hit(mapper.readTree(rs.getString(1)), mapper.readTree(rs.getString(2)))).optional();
        hit.ifPresent(h -> jdbc.sql("update ai_result_cache set hit_count = hit_count + 1 where cache_key = :k").param("k", key).update());
        return hit;
    }

    public void put(String key, UUID userId, String task, JsonNode result, JsonNode meta, Duration ttl) {
        var now = clock.instant();
        org.postgresql.util.PGobject r = pg(result), m = pg(meta);
        jdbc.sql("""
                insert into ai_result_cache (cache_key, user_id, task, result, meta, created_at, expires_at)
                values (:k, :u, :t, :r, :m, :now, :exp)
                on conflict (cache_key) do update set result = excluded.result, meta = excluded.meta,
                    created_at = excluded.created_at, expires_at = excluded.expires_at""")
                .param("k", key).param("u", userId).param("t", task).param("r", r).param("m", m)
                .param("now", Timestamp.from(now)).param("exp", Timestamp.from(now.plus(ttl))).update();
    }

    @Scheduled(fixedDelayString = "PT1H", initialDelayString = "PT5M")
    public void evictExpired() {
        jdbc.sql("delete from ai_result_cache where expires_at < :now").param("now", Timestamp.from(clock.instant())).update();
    }

    private org.postgresql.util.PGobject pg(JsonNode n) {
        try {
            var o = new org.postgresql.util.PGobject();
            o.setType("jsonb");
            o.setValue(mapper.writeValueAsString(n));
            return o;
        } catch (java.sql.SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
