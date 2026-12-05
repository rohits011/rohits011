package com.careerforge.shared.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;

/** Guards against sections binding to null when they are missing from application.yml (a startup crash in prod). */
class CareerForgePropertiesTest {

    @Test
    void missingSectionsGetDefaults() {
        var source = new MapConfigurationPropertySource(Map.of("careerforge.auth.firebase-project-id", "demo"));
        CareerForgeProperties p = new Binder(source).bind("careerforge", CareerForgeProperties.class).get();

        assertThat(p.auth().firebaseProjectId()).isEqualTo("demo");
        assertThat(p.auth().reauthMaxAge()).isEqualTo(Duration.ofMinutes(5));
        assertThat(p.auth().emulator()).isFalse();
        assertThat(p.limits()).isNotNull();
        assertThat(p.limits().maxConcurrentRenders()).isEqualTo(2);
        assertThat(p.limits().maxUploadBytes()).isEqualTo(5 * 1024 * 1024);
        assertThat(p.cors().allowedOrigins()).containsExactly("http://localhost:4200");
        assertThat(p.crypto()).isNotNull();
    }

    @Test
    void explicitValuesOverrideDefaults() {
        var source = new MapConfigurationPropertySource(Map.of(
                "careerforge.limits.max-concurrent-renders", "4",
                "careerforge.cors.allowed-origins", "https://a.example,https://b.example"));
        CareerForgeProperties p = new Binder(source).bind("careerforge", CareerForgeProperties.class).get();
        assertThat(p.limits().maxConcurrentRenders()).isEqualTo(4);
        assertThat(p.limits().maxResumePages()).isEqualTo(10);
        assertThat(p.cors().allowedOrigins()).containsExactly("https://a.example", "https://b.example");
    }
}
