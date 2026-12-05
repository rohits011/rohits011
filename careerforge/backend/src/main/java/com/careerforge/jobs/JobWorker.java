package com.careerforge.jobs;

import com.careerforge.shared.json.Jsonb;
import com.careerforge.shared.web.ApiException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

/**
 * Polls {@code background_jobs} with {@code FOR UPDATE SKIP LOCKED} so several API instances can share the queue.
 * Concurrency is bounded per instance. Jobs stuck in {@code running} (process died) are re-queued after a timeout.
 */
@Component
public class JobWorker {
    private static final Logger log = LoggerFactory.getLogger(JobWorker.class);
    private static final Duration STALE_AFTER = Duration.ofMinutes(10);

    private final JdbcClient jdbc;
    private final Jsonb jsonb;
    private final Clock clock;
    private final Map<String, JobHandler> handlers;
    private final Semaphore slots;
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    private final boolean enabled;

    public JobWorker(JdbcClient jdbc, Jsonb jsonb, Clock clock, List<JobHandler> handlers,
                     @Value("${careerforge.jobs.concurrency:2}") int concurrency,
                     @Value("${careerforge.jobs.enabled:true}") boolean enabled) {
        this.jdbc = jdbc;
        this.jsonb = jsonb;
        this.clock = clock;
        this.handlers = handlers.stream().collect(Collectors.toMap(JobHandler::type, Function.identity()));
        this.slots = new Semaphore(concurrency);
        this.enabled = enabled;
    }

    @Scheduled(fixedDelayString = "${careerforge.jobs.poll-interval:PT1S}")
    public void poll() {
        if (!enabled) return;
        while (slots.tryAcquire()) {
            Optional<Claimed> next = claim();
            if (next.isEmpty()) {
                slots.release();
                return;
            }
            executor.submit(() -> {
                try {
                    execute(next.get());
                } finally {
                    slots.release();
                }
            });
        }
    }

    /** Runs queued jobs synchronously until the queue is empty. For tests and maintenance tasks. */
    public int drain() {
        int n = 0;
        for (Optional<Claimed> c = claim(); c.isPresent(); c = claim()) {
            execute(c.get());
            n++;
        }
        return n;
    }

    record Claimed(UUID id, UUID userId, String type, JsonNode payload, int attempts, int maxAttempts) {}

    Optional<Claimed> claim() {
        Timestamp now = Timestamp.from(clock.instant());
        return jdbc.sql("""
                update background_jobs set status = 'running', locked_at = :now, attempts = attempts + 1
                where id = (select id from background_jobs where status = 'queued' and run_after <= :now
                            order by run_after, created_at for update skip locked limit 1)
                returning id, user_id, type, payload::text, attempts, max_attempts""")
                .param("now", now)
                .query((rs, i) -> new Claimed(rs.getObject(1, UUID.class), rs.getObject(2, UUID.class), rs.getString(3),
                        jsonb.read(rs.getString(4), JsonNode.class), rs.getInt(5), rs.getInt(6)))
                .optional();
    }

    void execute(Claimed job) {
        JobHandler handler = handlers.get(job.type());
        if (handler == null) {
            fail(job.id(), Map.of("type", "unknown-job-type", "title", "Unknown job type"));
            return;
        }
        try {
            JsonNode result = handler.handle(job.id(), job.userId(), job.payload(), pct -> progress(job.id(), pct));
            jdbc.sql("""
                    update background_jobs set status = 'succeeded', progress = 100, result = :r, finished_at = :now,
                        locked_at = null where id = :id and status = 'running'""")
                    .param("r", jsonb.of(result)).param("now", Timestamp.from(clock.instant())).param("id", job.id()).update();
        } catch (ApiException e) {
            fail(job.id(), Map.of("type", e.type(), "title", e.title(), "status", e.status().value(),
                    "detail", String.valueOf(e.getMessage())));
        } catch (RuntimeException e) {
            log.warn("Job {} ({}) attempt {} failed: {}", job.id(), job.type(), job.attempts(), e.toString());
            if (job.attempts() < job.maxAttempts()) {
                jdbc.sql("""
                        update background_jobs set status = 'queued', locked_at = null, run_after = :after
                        where id = :id and status = 'running'""")
                        .param("after", Timestamp.from(clock.instant().plus(Duration.ofSeconds(15L * job.attempts()))))
                        .param("id", job.id()).update();
            } else {
                fail(job.id(), Map.of("type", "job-failed", "title", "Processing failed",
                        "detail", "The task failed after " + job.attempts() + " attempts. Please try again later."));
            }
        }
    }

    private void progress(UUID id, int pct) {
        jdbc.sql("update background_jobs set progress = :p where id = :id and status = 'running'")
                .param("p", (short) Math.max(0, Math.min(99, pct))).param("id", id).update();
    }

    private void fail(UUID id, Map<String, Object> problem) {
        jdbc.sql("""
                update background_jobs set status = 'failed', error = :e, finished_at = :now, locked_at = null
                where id = :id and status = 'running'""")
                .param("e", jsonb.of(problem)).param("now", Timestamp.from(clock.instant())).param("id", id).update();
    }

    @Scheduled(fixedDelayString = "PT1M", initialDelayString = "PT1M")
    public void requeueStale() {
        if (enabled) recoverStale();
    }

    /** Re-queues jobs whose worker vanished (crash, redeploy); jobs out of attempts fail with "job-timeout". */
    public int recoverStale() {
        Timestamp cutoff = Timestamp.from(clock.instant().minus(STALE_AFTER));
        int n = jdbc.sql("""
                update background_jobs set status = case when attempts >= max_attempts then 'failed' else 'queued' end,
                    error = case when attempts >= max_attempts
                        then '{"type":"job-timeout","title":"Processing timed out"}'::jsonb else error end,
                    finished_at = case when attempts >= max_attempts then cast(:now as timestamptz) else null end,
                    locked_at = null
                where status = 'running' and locked_at < :cutoff""")
                .param("now", Timestamp.from(clock.instant())).param("cutoff", cutoff).update();
        if (n > 0) log.warn("Recovered {} stale job(s)", n);
        return n;
    }

    /** Finished jobs are kept for 7 days for status polling, then removed. */
    @Scheduled(fixedDelayString = "PT6H", initialDelayString = "PT10M")
    public void purgeFinished() {
        jdbc.sql("delete from background_jobs where status in ('succeeded','failed','cancelled') and finished_at < :cutoff")
                .param("cutoff", Timestamp.from(clock.instant().minus(Duration.ofDays(7)))).update();
    }
}
