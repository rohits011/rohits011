package com.careerforge.shared.security;

import com.careerforge.shared.config.CareerForgeProperties;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Stateless resource server. Firebase ID tokens are validated as standard RS256 JWTs:
 * signature (Google JWKS), iss = https://securetoken.google.com/{project}, aud = {project}, exp, non-empty sub.
 * No firebase-admin SDK is needed, which keeps the heap small.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain api(HttpSecurity http) throws Exception {
        http.csrf(c -> c.disable()) // bearer tokens only, no cookies
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/v1/health", "/actuator/health/**", "/v3/api-docs/**",
                                "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().denyAll())
                .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults()))
                .headers(h -> h.contentSecurityPolicy(c -> c.policyDirectives("default-src 'none'; frame-ancestors 'none'")));
        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder(CareerForgeProperties props, Environment env) throws Exception {
        CareerForgeProperties.Auth auth = props.auth();
        if (auth == null || auth.firebaseProjectId() == null || auth.firebaseProjectId().isBlank()) {
            throw new IllegalStateException("careerforge.auth.firebase-project-id must be configured");
        }
        if (auth.emulator()) {
            if (env.acceptsProfiles(Profiles.of("prod"))) {
                throw new IllegalStateException("careerforge.auth.emulator must not be enabled in prod");
            }
            org.slf4j.LoggerFactory.getLogger(SecurityConfig.class).warn(
                    "Accepting UNSIGNED Firebase Auth Emulator tokens. Never enable this outside local development.");
            return new EmulatorJwtDecoder(firebaseValidator(auth.firebaseProjectId()));
        }
        NimbusJwtDecoder decoder;
        if (auth.staticJwks() != null && !auth.staticJwks().isBlank()) {
            if (env.acceptsProfiles(Profiles.of("prod"))) {
                throw new IllegalStateException("careerforge.auth.static-jwks must not be used in prod");
            }
            RSAKey key = JWKSet.parse(auth.staticJwks()).getKeys().getFirst().toRSAKey();
            decoder = NimbusJwtDecoder.withPublicKey(key.toRSAPublicKey()).build();
        } else {
            decoder = NimbusJwtDecoder.withJwkSetUri(auth.jwkSetUri()).build();
        }
        decoder.setJwtValidator(firebaseValidator(auth.firebaseProjectId()));
        return decoder;
    }

    static OAuth2TokenValidator<Jwt> firebaseValidator(String projectId) {
        return new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer("https://securetoken.google.com/" + projectId),
                new JwtClaimValidator<List<String>>("aud", aud -> aud != null && aud.contains(projectId)),
                new JwtClaimValidator<String>("sub", sub -> sub != null && !sub.isBlank() && sub.length() <= 128));
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(CareerForgeProperties props) {
        CorsConfiguration cfg = new CorsConfiguration();
        cfg.setAllowedOrigins(props.cors().allowedOrigins());
        cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cfg.setAllowedHeaders(List.of("Authorization", "Content-Type", "If-Match", "X-Request-Id"));
        cfg.setExposedHeaders(List.of("ETag", "X-Request-Id", "Retry-After", "Content-Disposition", "X-Page-Count"));
        cfg.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource src = new UrlBasedCorsConfigurationSource();
        src.registerCorsConfiguration("/api/**", cfg);
        return src;
    }
}
