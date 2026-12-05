package com.careerforge.documents;

import com.careerforge.profile.ProfileModel.Content;
import com.careerforge.shared.json.Jsonb;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class UploadRepository {
    private final JdbcClient jdbc;
    private final Jsonb jsonb;

    UploadRepository(JdbcClient jdbc, Jsonb jsonb) {
        this.jdbc = jdbc;
        this.jsonb = jsonb;
    }

    record Upload(UUID id, UUID userId, String purpose, String filename, String mimeType, int sizeBytes, String sha256,
                  Integer pageCount, String extractedText, List<String> warnings, Content draft, String draftSource,
                  boolean rawStored, Instant appliedAt, Instant createdAt) {}

    record NewUpload(UUID id, UUID userId, String purpose, String filename, String mimeType, int sizeBytes, String sha256,
                     int pageCount, String extractedText, List<String> warnings, Content draft, byte[] rawBytes,
                     Instant deleteRawAfter, Instant createdAt) {}

    private static final String COLS = """
            id, user_id, purpose, filename, mime_type, size_bytes, sha256, page_count, extracted_text,
            extraction_warnings::text, draft::text, draft_source, raw_bytes is not null as raw_stored, applied_at, created_at""";

    void insert(NewUpload u) {
        jdbc.sql("""
                insert into document_uploads (id, user_id, purpose, filename, mime_type, size_bytes, sha256, page_count,
                    extracted_text, extraction_warnings, draft, draft_source, raw_bytes, delete_raw_after, created_at)
                values (:id, :u, :purpose, :fn, :mime, :size, :sha, :pages, :text, :warn, :draft, 'deterministic', :raw,
                    :delAfter, :now)""")
                .param("id", u.id()).param("u", u.userId()).param("purpose", u.purpose()).param("fn", u.filename())
                .param("mime", u.mimeType()).param("size", u.sizeBytes()).param("sha", u.sha256())
                .param("pages", u.pageCount()).param("text", u.extractedText()).param("warn", jsonb.of(u.warnings()))
                .param("draft", jsonb.of(u.draft())).param("raw", u.rawBytes())
                .param("delAfter", u.deleteRawAfter() == null ? null : Timestamp.from(u.deleteRawAfter()))
                .param("now", Timestamp.from(u.createdAt())).update();
    }

    Optional<Upload> find(UUID userId, UUID id) {
        return jdbc.sql("select " + COLS + " from document_uploads where id = :id and user_id = :u")
                .param("id", id).param("u", userId).query(this::map).optional();
    }

    List<Upload> list(UUID userId, int limit) {
        return jdbc.sql("select " + COLS + " from document_uploads where user_id = :u order by created_at desc limit :lim")
                .param("u", userId).param("lim", limit).query(this::map).list();
    }

    void updateDraft(UUID userId, UUID id, Content draft, String source, List<String> warnings) {
        jdbc.sql("""
                update document_uploads set draft = :d, draft_source = :s, extraction_warnings = :w
                where id = :id and user_id = :u""")
                .param("d", jsonb.of(draft)).param("s", source).param("w", jsonb.of(warnings))
                .param("id", id).param("u", userId).update();
    }

    void markApplied(UUID userId, UUID id, Instant at) {
        jdbc.sql("update document_uploads set applied_at = :at where id = :id and user_id = :u")
                .param("at", Timestamp.from(at)).param("id", id).param("u", userId).update();
    }

    boolean delete(UUID userId, UUID id) {
        return jdbc.sql("delete from document_uploads where id = :id and user_id = :u")
                .param("id", id).param("u", userId).update() == 1;
    }

    int purgeRawBytes(Instant now) {
        return jdbc.sql("update document_uploads set raw_bytes = null, delete_raw_after = null "
                        + "where raw_bytes is not null and delete_raw_after < :now")
                .param("now", Timestamp.from(now)).update();
    }

    int purgeOlderThan(Instant cutoff) {
        return jdbc.sql("delete from document_uploads where created_at < :c").param("c", Timestamp.from(cutoff)).update();
    }

    @SuppressWarnings("unchecked")
    private Upload map(ResultSet rs, int n) throws SQLException {
        Timestamp applied = rs.getTimestamp("applied_at");
        return new Upload(rs.getObject("id", UUID.class), rs.getObject("user_id", UUID.class), rs.getString("purpose"),
                rs.getString("filename"), rs.getString("mime_type"), rs.getInt("size_bytes"), rs.getString("sha256"),
                (Integer) rs.getObject("page_count"), rs.getString("extracted_text"),
                jsonb.read(rs.getString("extraction_warnings"), List.class),
                jsonb.read(rs.getString("draft"), Content.class), rs.getString("draft_source"),
                rs.getBoolean("raw_stored"), applied == null ? null : applied.toInstant(),
                rs.getTimestamp("created_at").toInstant());
    }
}
