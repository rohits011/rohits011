package com.careerforge.shared.config;

import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Application settings. Every nested section carries an empty {@link DefaultValue} so it is created with its defaults
 * when the section is absent from the configuration (otherwise Spring binds it as {@code null}).
 */
@ConfigurationProperties("careerforge")
public record CareerForgeProperties(@DefaultValue Auth auth, @DefaultValue Cors cors, @DefaultValue Limits limits,
                                    @DefaultValue Crypto crypto) {

    /**
     * @param firebaseProjectId Firebase project id; tokens must carry it as audience.
     * @param jwkSetUri Google's JWKS for Firebase ID tokens.
     * @param staticJwks JWKS JSON used instead of jwkSetUri. Tests/local only; rejected in prod profile.
     * @param reauthMaxAge maximum age of auth_time for sensitive operations.
     * @param emulator accept unsigned tokens from the Firebase Auth Emulator. Local development only; refused in prod.
     */
    public record Auth(
            String firebaseProjectId,
            @DefaultValue("https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com") String jwkSetUri,
            String staticJwks,
            @DefaultValue("5m") Duration reauthMaxAge,
            @DefaultValue("false") boolean emulator) {}

    public record Cors(@DefaultValue("http://localhost:4200") List<String> allowedOrigins) {}

    public record Limits(
            @DefaultValue("5242880") int maxUploadBytes,
            @DefaultValue("10") int maxResumePages,
            @DefaultValue("50000") int maxTextChars,
            @DefaultValue("120") int requestsPerMinute,
            @DefaultValue("2") int maxConcurrentRenders) {}

    /** @param keyEncryptionKey base64 AES-256 key for encrypting BYOK API keys at rest. */
    public record Crypto(String keyEncryptionKey) {}
}
