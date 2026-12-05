package com.careerforge.jobs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.careerforge.ai.AiResultCache;
import com.careerforge.documents.ImportService;
import com.careerforge.support.Api;
import com.careerforge.support.IntegrationTest;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Runs every {@code @Scheduled} maintenance task against the real schema. Tests disable the scheduler, so without this
 * a broken maintenance query would only surface in production logs (as the stale-job query once did).
 */
@IntegrationTest
class ScheduledMaintenanceIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired JdbcClient jdbc;
    @Autowired JobWorker worker;
    @Autowired AiResultCache cache;
    @Autowired ImportService imports;

    @Test
    void staleJobsAreRequeuedOrFailedWhenOutOfAttempts() throws Exception {
        UUID user = user();
        UUID retry = job(user, "running", 1, "now() - interval '1 hour'", null);
        UUID exhausted = job(user, "running", 2, "now() - interval '1 hour'", null);
        UUID fresh = job(user, "running", 1, "now()", null);

        assertThat(worker.recoverStale()).isGreaterThanOrEqualTo(2);

        assertThat(row(retry)).containsEntry("status", "queued").containsEntry("finished", false).containsEntry("locked", false);
        assertThat(row(exhausted)).containsEntry("status", "failed").containsEntry("finished", true);
        assertThat(jdbc.sql("select error->>'type' from background_jobs where id = :id").param("id", exhausted)
                .query(String.class).single()).isEqualTo("job-timeout");
        assertThat(row(fresh)).containsEntry("status", "running").containsEntry("locked", true);
    }

    @Test
    void finishedJobsArePurgedAfterAWeek() throws Exception {
        UUID user = user();
        UUID old = job(user, "succeeded", 1, "null", "now() - interval '8 days'");
        UUID recent = job(user, "failed", 2, "null", "now() - interval '1 day'");
        worker.purgeFinished();
        assertThat(exists(old)).isFalse();
        assertThat(exists(recent)).isTrue();
    }

    @Test
    void expiredCacheEntriesAreEvicted() {
        String expired = "test-" + UUID.randomUUID(), live = "test-" + UUID.randomUUID();
        for (var e : Map.of(expired, "now() - interval '1 minute'", live, "now() + interval '1 day'").entrySet()) {
            jdbc.sql("insert into ai_result_cache (cache_key, task, result, meta, created_at, expires_at) "
                    + "values (:k, 'test', '{}'::jsonb, '{}'::jsonb, now(), " + e.getValue() + ")").param("k", e.getKey()).update();
        }
        cache.evictExpired();
        assertThat(jdbc.sql("select cache_key from ai_result_cache where cache_key in (:a, :b)")
                .param("a", expired).param("b", live).query(String.class).list()).containsExactly(live);
    }

    @Test
    void uploadRetentionPurgeRuns() {
        imports.purge(); // must not fail on the real schema; retention rules are covered by the import tests
    }

    private UUID user() throws Exception {
        String uid = Api.uid();
        mvc.perform(Api.get(uid, "/api/v1/me")).andExpect(status().isOk());
        return jdbc.sql("select id from users where firebase_uid = :u").param("u", uid).query(UUID.class).single();
    }

    private UUID job(UUID user, String status, int attempts, String lockedAt, String finishedAt) {
        UUID id = UUID.randomUUID();
        jdbc.sql("insert into background_jobs (id, user_id, type, payload, status, attempts, max_attempts, run_after, "
                        + "locked_at, created_at, finished_at) values (:id, :u, 'test', '{}'::jsonb, :s, :a, 2, now(), "
                        + lockedAt + ", now(), " + (finishedAt == null ? "null" : finishedAt) + ")")
                .param("id", id).param("u", user).param("s", status).param("a", attempts).update();
        return id;
    }

    private Map<String, Object> row(UUID id) {
        return jdbc.sql("select status, finished_at is not null as finished, locked_at is not null as locked "
                + "from background_jobs where id = :id").param("id", id).query().singleRow();
    }

    private boolean exists(UUID id) {
        return jdbc.sql("select count(*) from background_jobs where id = :id").param("id", id).query(Long.class).single() > 0;
    }
}
