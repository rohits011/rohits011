package com.careerforge.ai;

import com.careerforge.shared.Ids;
import java.math.BigDecimal;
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
public class AiProviderConfigRepository {
    private static final String COLS = """
            id, user_id, provider_kind, display_name, base_url, enabled, priority, model_small, model_large,
            supports_json_schema, price_in_per_mtok, price_out_per_mtok, daily_token_cap, api_key_ciphertext,
            api_key_last4, data_policy_url, created_at, updated_at""";
    private final JdbcClient jdbc;
    private final Clock clock;

    public AiProviderConfigRepository(JdbcClient jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    public record Row(UUID id, UUID userId, String kind, String displayName, String baseUrl, boolean enabled,
                      int priority, String modelSmall, String modelLarge, boolean supportsJsonSchema,
                      BigDecimal priceIn, BigDecimal priceOut, Integer dailyTokenCap, byte[] keyCiphertext,
                      String keyLast4, String dataPolicyUrl, java.time.Instant createdAt, java.time.Instant updatedAt) {}

    public List<Row> list(UUID userId) {
        return jdbc.sql("select " + COLS + " from ai_provider_configs where user_id = :u order by priority, created_at")
                .param("u", userId).query(this::map).list();
    }

    public Optional<Row> find(UUID userId, UUID id) {
        return jdbc.sql("select " + COLS + " from ai_provider_configs where user_id = :u and id = :id")
                .param("u", userId).param("id", id).query(this::map).optional();
    }

    public UUID upsert(UUID userId, UUID id, Row r) {
        UUID rowId = id == null ? Ids.newId() : id;
        Timestamp now = Timestamp.from(clock.instant());
        jdbc.sql("""
                insert into ai_provider_configs (id, user_id, provider_kind, display_name, base_url, enabled, priority,
                    model_small, model_large, supports_json_schema, price_in_per_mtok, price_out_per_mtok, daily_token_cap,
                    api_key_ciphertext, api_key_last4, data_policy_url, created_at, updated_at)
                values (:id, :u, :kind, :name, :url, :enabled, :prio, :ms, :ml, :js, :pin, :pout, :cap, :key, :last4, :policy, :now, :now)
                on conflict (id) do update set display_name = excluded.display_name, base_url = excluded.base_url,
                    enabled = excluded.enabled, priority = excluded.priority, model_small = excluded.model_small,
                    model_large = excluded.model_large, supports_json_schema = excluded.supports_json_schema,
                    price_in_per_mtok = excluded.price_in_per_mtok, price_out_per_mtok = excluded.price_out_per_mtok,
                    daily_token_cap = excluded.daily_token_cap,
                    api_key_ciphertext = coalesce(excluded.api_key_ciphertext, ai_provider_configs.api_key_ciphertext),
                    api_key_last4 = coalesce(excluded.api_key_last4, ai_provider_configs.api_key_last4),
                    data_policy_url = excluded.data_policy_url, updated_at = excluded.updated_at
                where ai_provider_configs.user_id = :u""")
                .param("id", rowId).param("u", userId).param("kind", r.kind()).param("name", r.displayName())
                .param("url", r.baseUrl()).param("enabled", r.enabled()).param("prio", r.priority())
                .param("ms", r.modelSmall()).param("ml", r.modelLarge()).param("js", r.supportsJsonSchema())
                .param("pin", r.priceIn()).param("pout", r.priceOut()).param("cap", r.dailyTokenCap())
                .param("key", r.keyCiphertext()).param("last4", r.keyLast4()).param("policy", r.dataPolicyUrl())
                .param("now", now).update();
        return rowId;
    }

    public void clearKey(UUID userId, UUID id) {
        jdbc.sql("update ai_provider_configs set api_key_ciphertext = null, api_key_last4 = null, updated_at = :now "
                        + "where user_id = :u and id = :id")
                .param("now", Timestamp.from(clock.instant())).param("u", userId).param("id", id).update();
    }

    public boolean delete(UUID userId, UUID id) {
        return jdbc.sql("delete from ai_provider_configs where user_id = :u and id = :id")
                .param("u", userId).param("id", id).update() == 1;
    }

    private Row map(ResultSet rs, int n) throws SQLException {
        return new Row(rs.getObject("id", UUID.class), rs.getObject("user_id", UUID.class), rs.getString("provider_kind"),
                rs.getString("display_name"), rs.getString("base_url"), rs.getBoolean("enabled"), rs.getInt("priority"),
                rs.getString("model_small"), rs.getString("model_large"), rs.getBoolean("supports_json_schema"),
                rs.getBigDecimal("price_in_per_mtok"), rs.getBigDecimal("price_out_per_mtok"),
                (Integer) rs.getObject("daily_token_cap"), rs.getBytes("api_key_ciphertext"), rs.getString("api_key_last4"),
                rs.getString("data_policy_url"), rs.getTimestamp("created_at").toInstant(), rs.getTimestamp("updated_at").toInstant());
    }
}
