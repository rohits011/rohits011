package com.careerforge.shared.security;

import java.util.UUID;

/** Maps a Firebase identity to the internal user id, creating the user on first sight. Implemented by identity. */
public interface UserDirectory {
    UUID provision(String firebaseUid, String email, String displayName);
}
