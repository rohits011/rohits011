package com.careerforge.identity;

import com.careerforge.shared.Ids;
import com.careerforge.shared.security.UserDirectory;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAccountService implements UserDirectory {
    private final JdbcClient jdbc;
    private final Clock clock;
    private final Cache<String, UUID> idCache = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(10)).maximumSize(10_000).build();

    public UserAccountService(JdbcClient jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    @Override
    public UUID provision(String firebaseUid, String email, String displayName) {
        UUID cached = idCache.getIfPresent(firebaseUid);
        if (cached != null) return cached;
        UUID id = upsert(firebaseUid, email, displayName);
        idCache.put(firebaseUid, id);
        return id;
    }

    @Transactional
    UUID upsert(String firebaseUid, String email, String displayName) {
        Timestamp now = Timestamp.from(clock.instant());
        UUID id = jdbc.sql("""
                insert into users (id, firebase_uid, email, display_name, created_at, last_seen_at)
                values (:id, :uid, :email, :name, :now, :now)
                on conflict (firebase_uid) do update
                   set last_seen_at = excluded.last_seen_at,
                       email = coalesce(excluded.email, users.email),
                       display_name = coalesce(excluded.display_name, users.display_name)
                returning id
                """)
                .param("id", Ids.newId()).param("uid", firebaseUid).param("email", email)
                .param("name", displayName).param("now", now)
                .query(UUID.class).single();
        jdbc.sql("insert into user_settings (user_id, updated_at) values (:id, :now) on conflict do nothing")
                .param("id", id).param("now", now).update();
        return id;
    }

    public UserSettings settings(UUID userId) {
        return jdbc.sql("""
                select theme, ai_consent_at, ai_consent_version, raw_upload_retention_days, daily_ai_token_quota
                from user_settings where user_id = :id""")
                .param("id", userId)
                .query((rs, n) -> new UserSettings(rs.getString(1),
                        Optional.ofNullable(rs.getTimestamp(2)).map(Timestamp::toInstant).orElse(null),
                        rs.getString(3), rs.getInt(4), (Integer) rs.getObject(5)))
                .single();
    }

    @Transactional
    public UserSettings updateSettings(UUID userId, SettingsPatch patch, String consentVersion) {
        Instant now = clock.instant();
        UserSettings cur = settings(userId);
        Instant consentAt = cur.aiConsentAt();
        String consentVer = cur.aiConsentVersion();
        if (patch.aiConsent() != null) {
            consentAt = patch.aiConsent() ? now : null;
            consentVer = patch.aiConsent() ? consentVersion : null;
        }
        jdbc.sql("""
                update user_settings set theme = :theme, ai_consent_at = :consentAt, ai_consent_version = :consentVer,
                       raw_upload_retention_days = :retention, updated_at = :now where user_id = :id""")
                .param("theme", patch.theme() != null ? patch.theme() : cur.theme())
                .param("consentAt", consentAt == null ? null : Timestamp.from(consentAt))
                .param("consentVer", consentVer)
                .param("retention", patch.rawUploadRetentionDays() != null ? patch.rawUploadRetentionDays() : cur.rawUploadRetentionDays())
                .param("now", Timestamp.from(now)).param("id", userId)
                .update();
        return settings(userId);
    }

    /** Deletes the user row; every user-owned table cascades. */
    @Transactional
    public void deleteAccount(UUID userId, String firebaseUid) {
        jdbc.sql("delete from users where id = :id").param("id", userId).update();
        idCache.invalidate(firebaseUid);
    }

    public record UserSettings(String theme, Instant aiConsentAt, String aiConsentVersion,
                               int rawUploadRetentionDays, Integer dailyAiTokenQuota) {
        public boolean hasAiConsent(String currentVersion) {
            return aiConsentAt != null && currentVersion.equals(aiConsentVersion);
        }
    }

    public record SettingsPatch(
            @jakarta.validation.constraints.Pattern(regexp = "system|light|dark") String theme,
            Boolean aiConsent,
            @jakarta.validation.constraints.Min(0) @jakarta.validation.constraints.Max(90) Integer rawUploadRetentionDays) {}
}
