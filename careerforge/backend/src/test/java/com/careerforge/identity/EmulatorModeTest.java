package com.careerforge.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.careerforge.shared.config.CareerForgeProperties;
import com.careerforge.shared.security.SecurityConfig;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.PlainJWT;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

class EmulatorModeTest {
    static CareerForgeProperties props(boolean emulator) {
        return new CareerForgeProperties(new CareerForgeProperties.Auth("demo-careerforge", "https://unused", null,
                Duration.ofMinutes(5), emulator), null, null, null);
    }

    static String token(String aud, Instant exp) {
        return new PlainJWT(new JWTClaimsSet.Builder().issuer("https://securetoken.google.com/demo-careerforge")
                .audience(List.of(aud)).subject("emu-user").expirationTime(Date.from(exp))
                .issueTime(Date.from(Instant.now())).claim("email", "a@example.test").claim("email_verified", false)
                .claim("auth_time", Instant.now().getEpochSecond()).build()).serialize();
    }

    @Test
    void acceptsValidEmulatorTokensAndStillValidatesClaims() throws Exception {
        JwtDecoder d = new SecurityConfig().jwtDecoder(props(true), new MockEnvironment());
        assertThat(d.decode(token("demo-careerforge", Instant.now().plusSeconds(600))).getSubject()).isEqualTo("emu-user");
        assertThatThrownBy(() -> d.decode(token("other-project", Instant.now().plusSeconds(600)))).isInstanceOf(JwtException.class);
        assertThatThrownBy(() -> d.decode(token("demo-careerforge", Instant.now().minusSeconds(600)))).isInstanceOf(JwtException.class);
    }

    @Test
    void refusedInProdProfile() {
        var env = new MockEnvironment();
        env.setActiveProfiles("prod");
        assertThatThrownBy(() -> new SecurityConfig().jwtDecoder(props(true), env))
                .hasMessageContaining("must not be enabled in prod");
    }

    @Test
    void unsignedTokensAreRejectedWhenEmulatorModeIsOff() throws Exception {
        JwtDecoder d = new SecurityConfig().jwtDecoder(props(false), new MockEnvironment());
        assertThatThrownBy(() -> d.decode(token("demo-careerforge", Instant.now().plusSeconds(600)))).isInstanceOf(JwtException.class);
    }
}
