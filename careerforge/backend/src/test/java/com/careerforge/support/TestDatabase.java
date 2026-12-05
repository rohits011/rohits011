package com.careerforge.support;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.Map;

/**
 * Uses CF_TEST_DB_URL (e.g. scripts/local-test-db.sh) when set; otherwise starts a PostgreSQL Testcontainer once
 * per JVM. Also injects the test JWKS so tokens from {@link TestTokens} validate.
 */
public class TestDatabase implements ApplicationContextInitializer<ConfigurableApplicationContext> {
    private static volatile String url;
    private static volatile String user = "";
    private static volatile String password = "";

    @Override
    public void initialize(ConfigurableApplicationContext ctx) {
        ensureDatabase();
        ctx.getEnvironment().getPropertySources().addFirst(new MapPropertySource("cf-test", Map.of(
                "spring.datasource.url", url,
                "spring.datasource.username", user,
                "spring.datasource.password", password,
                "careerforge.auth.static-jwks", TestTokens.publicJwks())));
    }

    private static synchronized void ensureDatabase() {
        if (url != null) return;
        String env = System.getenv("CF_TEST_DB_URL");
        if (env != null && !env.isBlank()) {
            url = env;
            return;
        }
        @SuppressWarnings("resource")
        PostgreSQLContainer pg = new PostgreSQLContainer("postgres:17-alpine");
        pg.start();
        url = pg.getJdbcUrl();
        user = pg.getUsername();
        password = pg.getPassword();
    }
}
