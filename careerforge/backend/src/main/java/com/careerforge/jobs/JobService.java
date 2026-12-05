package com.careerforge.jobs;

import com.careerforge.shared.Ids;
import com.careerforge.shared.json.Jsonb;
import com.careerforge.shared.web.ApiException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

/** Postgres-backed job queue. Jobs are user-owned; reads are always scoped by user id. */
@Service
public class JobService {
    private static final String COLS = "id, user_id, type, status, progress, result::text, error::text, attempts, created_at, finished_at";
    private final JdbcClient jdbc;
    private final Jsonb jsonb;
    private final Clock clock;

    public JobService(JdbcClient jdbc, Jsonb jsonb, Clock clock) {
        this.jdbc = jdbc;
        this.jsonb = jsonb;
        this.clock = clock;
    }

    /**
     * Enqueues a job. When a queued or running job with the same {@code dedupeKey} exists, its id is returned instead
     * of creating a duplicate.
     */
    public UUID enqueue(UUID userId, String type, String dedupeKey, Object payload) {
        UUID id = Ids.newId();
        Timestamp now = Timestamp.from(clock.instant());
        try {
            jdbc.sql("""
                    insert into background_jobs (id, user_id, type, dedupe_key, payload, status, run_after, created_at)
                    values (:id, :u, :type, :dk, :payload, 'queued', :now, :now)""")
                    .param("id", id).param("u", userId).param("type", type).param("dk", dedupeKey)
                    .param("payload", jsonb.of(payload)).param("now", now).update();
            return id;
        } catch (DuplicateKeyException e) {
            return jdbc.sql("select id from background_jobs where dedupe_key = :dk and status in ('queued','running')")
                    .param("dk", dedupeKey).query(UUID.class).optional().orElseThrow(() -> e);
        }
    }

    public Job get(UUID userId, UUID id) {
        return find(userId, id).orElseThrow(() -> ApiException.notFound("Job"));
    }

    public Optional<Job> find(UUID userId, UUID id) {
        return jdbc.sql("select " + COLS + " from background_jobs where id = :id and user_id = :u")
                .param("id", id).param("u", userId).query(this::map).optional();
    }

    /** Cancels a queued job. Running jobs finish their current step; their result is discarded. */
    public Job cancel(UUID userId, UUID id) {
        get(userId, id);
        jdbc.sql("""
                update background_jobs set status = 'cancelled', finished_at = :now
                where id = :id and user_id = :u and status in ('queued', 'running')""")
                .param("now", Timestamp.from(clock.instant())).param("id", id).param("u", userId).update();
        return get(userId, id);
    }

    Job map(ResultSet rs, int n) throws SQLException {
        String result = rs.getString(6), error = rs.getString(7);
        Timestamp fin = rs.getTimestamp(10);
        return new Job(rs.getObject(1, UUID.class), rs.getObject(2, UUID.class), rs.getString(3), rs.getString(4),
                rs.getInt(5), result == null ? null : jsonb.read(result, JsonNode.class),
                error == null ? null : jsonb.read(error, JsonNode.class), rs.getInt(8),
                rs.getTimestamp(9).toInstant(), fin == null ? null : fin.toInstant());
    }
}
