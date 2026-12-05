package com.careerforge.shared.security;

import java.time.Instant;
import java.util.UUID;

/** The authenticated caller. Injected into controller methods by {@link CurrentUserArgumentResolver}. */
public record CurrentUser(UUID id, String firebaseUid, String email, boolean emailVerified, Instant authTime) {

    public boolean signedInWithin(java.time.Duration maxAge, java.time.Clock clock) {
        return authTime != null && !authTime.isBefore(clock.instant().minus(maxAge));
    }
}
