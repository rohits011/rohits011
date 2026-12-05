package com.careerforge.profile;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Persistence port for the profile aggregate. The JDBC adapter is the default; other stores can implement this. */
public interface ProfileRepository {
    StoredProfile insert(UUID userId, String name, boolean master, ProfileModel.Content content);

    Optional<StoredProfile> find(UUID userId, UUID profileId);

    Optional<StoredProfile> findMaster(UUID userId);

    List<StoredProfile> list(UUID userId);

    /** Replaces content when {@code expectedVersion} matches; bumps version and revision. Empty on version mismatch. */
    Optional<StoredProfile> update(UUID userId, UUID profileId, String name, ProfileModel.Content content, int expectedVersion);

    boolean delete(UUID userId, UUID profileId);

    UUID snapshot(UUID userId, StoredProfile profile, String sha256);

    Optional<Snapshot> findSnapshot(UUID userId, UUID snapshotId);

    record StoredProfile(UUID id, UUID userId, String name, boolean master, ProfileModel.Content content,
                         int revision, int version, java.time.Instant createdAt, java.time.Instant updatedAt) {}

    record Snapshot(UUID id, UUID profileId, int revision, ProfileModel.Content content, java.time.Instant createdAt) {}
}
