package com.careerforge.support;

import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.time.Instant;
import java.util.Date;

/** Mints Firebase-shaped ID tokens signed with a throwaway RSA key whose public JWKS is given to the app. */
public final class TestTokens {
    public static final String PROJECT = "careerforge-test";
    private static final RSAKey KEY;

    static {
        try {
            KEY = new RSAKeyGenerator(2048).keyID("test-key").generate();
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private TestTokens() {}

    public static String publicJwks() {
        return new JWKSet(KEY.toPublicJWK()).toString();
    }

    public static String token(String uid) {
        return token(uid, PROJECT, "https://securetoken.google.com/" + PROJECT, Instant.now().plusSeconds(3600), Instant.now());
    }

    public static String token(String uid, String audience, String issuer, Instant expiry, Instant authTime) {
        try {
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .subject(uid).audience(audience).issuer(issuer)
                    .issueTime(Date.from(Instant.now().minusSeconds(5))).expirationTime(Date.from(expiry))
                    .claim("auth_time", authTime.getEpochSecond())
                    .claim("email", uid + "@example.test").claim("email_verified", true)
                    .build();
            SignedJWT jwt = new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(KEY.getKeyID())
                    .type(JOSEObjectType.JWT).build(), claims);
            jwt.sign(new RSASSASigner(KEY));
            return jwt.serialize();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
