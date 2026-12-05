package com.careerforge.shared.security;

import com.nimbusds.jwt.JWT;
import com.nimbusds.jwt.JWTParser;
import com.nimbusds.jwt.PlainJWT;
import java.text.ParseException;
import java.util.Map;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.security.oauth2.jwt.MappedJwtClaimSetConverter;

/**
 * Decodes the unsigned ({@code alg: none}) ID tokens issued by the Firebase Auth Emulator, then applies the same
 * issuer/audience/expiry/subject validation as production. Only wired when {@code careerforge.auth.emulator=true}
 * outside the prod profile.
 */
final class EmulatorJwtDecoder implements JwtDecoder {
    private final OAuth2TokenValidator<Jwt> validator;
    private final MappedJwtClaimSetConverter claims = MappedJwtClaimSetConverter.withDefaults(Map.of());

    EmulatorJwtDecoder(OAuth2TokenValidator<Jwt> validator) {
        this.validator = validator;
    }

    @Override
    public Jwt decode(String token) throws JwtException {
        JWT parsed;
        try {
            parsed = JWTParser.parse(token);
        } catch (ParseException e) {
            throw new BadJwtException("Malformed token", e);
        }
        if (!(parsed instanceof PlainJWT)) {
            throw new BadJwtException("Emulator mode accepts only unsigned emulator tokens");
        }
        Map<String, Object> raw;
        try {
            raw = parsed.getJWTClaimsSet().toJSONObject();
        } catch (ParseException e) {
            throw new BadJwtException("Malformed claims", e);
        }
        Jwt jwt;
        try {
            jwt = Jwt.withTokenValue(token).headers(h -> h.putAll(parsed.getHeader().toJSONObject()))
                    .claims(c -> c.putAll(claims.convert(raw))).build();
        } catch (IllegalArgumentException e) { // e.g. exp before iat
            throw new BadJwtException("Invalid token timestamps", e);
        }
        OAuth2TokenValidatorResult result = validator.validate(jwt);
        if (result.hasErrors()) throw new JwtValidationException("Invalid token", result.getErrors());
        return jwt;
    }
}
