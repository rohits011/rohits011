package com.careerforge.profile;

import com.careerforge.shared.Ids;
import com.careerforge.shared.json.Jsonb;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class JdbcProfileRepository implements ProfileRepository {
    private static final String COLS = "id, user_id, name, is_master, content::text, revision, version, created_at, updated_at";
    private final JdbcClient jdbc;
    private final Jsonb json;
    private final Clock clock;

    JdbcProfileRepository(JdbcClient jdbc, Jsonb json, Clock clock) {
        this.jdbc = jdbc;
        this.json = json;
        this.clock = clock;
    }

    @Override
    public StoredProfile insert(UUID userId, String name, boolean master, ProfileModel.Content content) {
        UUID id = Ids.newId();
        Timestamp now = Timestamp.from(clock.instant());
        jdbc.sql("""
                insert into career_profiles (id, user_id, name, is_master, content, created_at, updated_at)
                values (:id, :uid, :name, :master, :content, :now, :now)""")
                .param("id", id).param("uid", userId).param("name", name).param("master", master)
                .param("content", json.of(content)).param("now", now).update();
        return find(userId, id).orElseThrow();
    }

    @Override
    public Optional<StoredProfile> find(UUID userId, UUID profileId) {
        return jdbc.sql("select " + COLS + " from career_profiles where id = :id and user_id = :uid")
                .param("id", profileId).param("uid", userId).query(this::map).optional();
    }

    @Override
    public Optional<StoredProfile> findMaster(UUID userId) {
        return jdbc.sql("select " + COLS + " from career_profiles where user_id = :uid and is_master")
                .param("uid", userId).query(this::map).optional();
    }

    @Override
    public List<StoredProfile> list(UUID userId) {
        return jdbc.sql("select " + COLS + " from career_profiles where user_id = :uid order by is_master desc, updated_at desc")
                .param("uid", userId).query(this::map).list();
    }

    @Override
    public Optional<StoredProfile> update(UUID userId, UUID profileId, String name, ProfileModel.Content content, int expectedVersion) {
        int n = jdbc.sql("""
                update career_profiles set content = :content, name = coalesce(:name, name),
                       revision = revision + 1, version = version + 1, updated_at = :now
                where id = :id and user_id = :uid and version = :v""")
                .param("content", json.of(content)).param("name", name).param("now", Timestamp.from(clock.instant()))
                .param("id", profileId).param("uid", userId).param("v", expectedVersion).update();
        return n == 1 ? find(userId, profileId) : Optional.empty();
    }

    @Override
    public boolean delete(UUID userId, UUID profileId) {
        return jdbc.sql("delete from career_profiles where id = :id and user_id = :uid")
                .param("id", profileId).param("uid", userId).update() == 1;
    }

    @Override
    public UUID snapshot(UUID userId, StoredProfile p, String sha256) {
        jdbc.sql("""
                insert into profile_snapshots (id, profile_id, user_id, profile_revision, content, content_sha256, created_at)
                values (:id, :pid, :uid, :rev, :content, :sha, :now) on conflict (profile_id, profile_revision) do nothing""")
                .param("id", Ids.newId()).param("pid", p.id()).param("uid", userId).param("rev", p.revision())
                .param("content", json.of(p.content())).param("sha", sha256).param("now", Timestamp.from(clock.instant()))
                .update();
        return jdbc.sql("select id from profile_snapshots where profile_id = :pid and profile_revision = :rev and user_id = :uid")
                .param("pid", p.id()).param("rev", p.revision()).param("uid", userId).query(UUID.class).single();
    }

    @Override
    public Optional<Snapshot> findSnapshot(UUID userId, UUID snapshotId) {
        return jdbc.sql("select id, profile_id, profile_revision, content::text, created_at from profile_snapshots where id = :id and user_id = :uid")
                .param("id", snapshotId).param("uid", userId)
                .query((rs, n) -> new Snapshot(rs.getObject(1, UUID.class), rs.getObject(2, UUID.class), rs.getInt(3),
                        json.read(rs.getString(4), ProfileModel.Content.class), rs.getTimestamp(5).toInstant()))
                .optional();
    }

    private StoredProfile map(ResultSet rs, int n) throws SQLException {
        return new StoredProfile(rs.getObject(1, UUID.class), rs.getObject(2, UUID.class), rs.getString(3),
                rs.getBoolean(4), json.read(rs.getString(5), ProfileModel.Content.class), rs.getInt(6), rs.getInt(7),
                rs.getTimestamp(8).toInstant(), rs.getTimestamp(9).toInstant());
    }
}
