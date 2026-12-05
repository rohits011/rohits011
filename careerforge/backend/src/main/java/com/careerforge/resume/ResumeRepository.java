package com.careerforge.resume;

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
class ResumeRepository {
    private final JdbcClient jdbc;
    private final Jsonb jsonb;

    ResumeRepository(JdbcClient jdbc, Jsonb jsonb) {
        this.jdbc = jdbc;
        this.jsonb = jsonb;
    }

    record ResumeRow(UUID id, UUID userId, String name, String targetTitle, String targetCompany, UUID currentVersionId,
                     Instant createdAt, Instant updatedAt) {}

    record VersionRow(UUID id, UUID resumeId, int versionNo, UUID parentVersionId, String origin, ResumeDocument content,
                      String templateId, ResumeStyle style, UUID sourceSnapshotId, String targetTitle, String targetLevel,
                      String promptId, String promptVersion, String aiProvider, String aiModel, Instant generatedAt) {}

    void insertResume(ResumeRow r) {
        jdbc.sql("""
                insert into resumes (id, user_id, name, target_title, target_company, current_version_id, created_at, updated_at)
                values (:id, :u, :name, :tt, :tc, null, :c, :c)""")
                .param("id", r.id()).param("u", r.userId()).param("name", r.name()).param("tt", r.targetTitle())
                .param("tc", r.targetCompany()).param("c", Timestamp.from(r.createdAt())).update();
    }

    /** Appends a version with the next number and makes it current. Locks the résumé row to serialise numbering. */
    VersionRow insertVersion(UUID userId, VersionRow v, Instant now) {
        jdbc.sql("select id from resumes where id = :r and user_id = :u for update").param("r", v.resumeId())
                .param("u", userId).query(UUID.class).single();
        Integer max = jdbc.sql("select coalesce(max(version_no), 0) from resume_versions where resume_id = :r "
                        + "and user_id = :u")
                .param("r", v.resumeId()).param("u", userId).query(Integer.class).single();
        int no = max + 1;
        jdbc.sql("""
                insert into resume_versions (id, resume_id, user_id, version_no, parent_version_id, origin, content,
                    template_id, style, source_snapshot_id, target_title, target_level, prompt_id, prompt_version,
                    ai_provider, ai_model, generated_at)
                values (:id, :r, :u, :no, :parent, :origin, :content, :tpl, :style, :snap, :tt, :tl, :pid, :pv, :prov,
                    :model, :at)""")
                .param("id", v.id()).param("r", v.resumeId()).param("u", userId).param("no", no)
                .param("parent", v.parentVersionId()).param("origin", v.origin()).param("content", jsonb.of(v.content()))
                .param("tpl", v.templateId()).param("style", jsonb.of(v.style())).param("snap", v.sourceSnapshotId())
                .param("tt", v.targetTitle()).param("tl", v.targetLevel()).param("pid", v.promptId())
                .param("pv", v.promptVersion()).param("prov", v.aiProvider()).param("model", v.aiModel())
                .param("at", Timestamp.from(now)).update();
        jdbc.sql("update resumes set current_version_id = :v, updated_at = :now where id = :r and user_id = :u")
                .param("v", v.id()).param("now", Timestamp.from(now)).param("r", v.resumeId()).param("u", userId).update();
        return findVersion(userId, v.resumeId(), v.id()).orElseThrow();
    }

    Optional<ResumeRow> find(UUID userId, UUID id) {
        return jdbc.sql("select * from resumes where id = :id and user_id = :u").param("id", id).param("u", userId)
                .query(this::mapResume).optional();
    }

    List<ResumeRow> list(UUID userId) {
        return jdbc.sql("select * from resumes where user_id = :u order by updated_at desc").param("u", userId)
                .query(this::mapResume).list();
    }

    void rename(UUID userId, UUID id, String name, Instant now) {
        jdbc.sql("update resumes set name = :n, updated_at = :now where id = :id and user_id = :u")
                .param("n", name).param("now", Timestamp.from(now)).param("id", id).param("u", userId).update();
    }

    boolean delete(UUID userId, UUID id) {
        return jdbc.sql("delete from resumes where id = :id and user_id = :u").param("id", id).param("u", userId).update() == 1;
    }

    List<VersionRow> versions(UUID userId, UUID resumeId) {
        return jdbc.sql("select * from resume_versions where resume_id = :r and user_id = :u order by version_no desc")
                .param("r", resumeId).param("u", userId).query(this::mapVersion).list();
    }

    Optional<VersionRow> findVersion(UUID userId, UUID resumeId, UUID versionId) {
        return jdbc.sql("select * from resume_versions where id = :v and resume_id = :r and user_id = :u")
                .param("v", versionId).param("r", resumeId).param("u", userId).query(this::mapVersion).optional();
    }

    private ResumeRow mapResume(ResultSet rs, int n) throws SQLException {
        return new ResumeRow(rs.getObject("id", UUID.class), rs.getObject("user_id", UUID.class), rs.getString("name"),
                rs.getString("target_title"), rs.getString("target_company"), rs.getObject("current_version_id", UUID.class),
                rs.getTimestamp("created_at").toInstant(), rs.getTimestamp("updated_at").toInstant());
    }

    private VersionRow mapVersion(ResultSet rs, int n) throws SQLException {
        return new VersionRow(rs.getObject("id", UUID.class), rs.getObject("resume_id", UUID.class), rs.getInt("version_no"),
                rs.getObject("parent_version_id", UUID.class), rs.getString("origin"),
                jsonb.read(rs.getString("content"), ResumeDocument.class), rs.getString("template_id"),
                jsonb.read(rs.getString("style"), ResumeStyle.class), rs.getObject("source_snapshot_id", UUID.class),
                rs.getString("target_title"), rs.getString("target_level"), rs.getString("prompt_id"),
                rs.getString("prompt_version"), rs.getString("ai_provider"), rs.getString("ai_model"),
                rs.getTimestamp("generated_at").toInstant());
    }
}
