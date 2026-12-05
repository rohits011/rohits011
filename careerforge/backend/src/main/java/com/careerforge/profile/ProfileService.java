package com.careerforge.profile;

import com.careerforge.profile.ProfileRepository.Snapshot;
import com.careerforge.profile.ProfileRepository.StoredProfile;
import com.careerforge.shared.AccountDataContributor;
import com.careerforge.shared.web.ApiException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.YearMonth;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/** Public API of the profile module. */
@Service
public class ProfileService implements AccountDataContributor {
    private final ProfileRepository repo;
    private final ProfileNormalizer normalizer;
    private final JsonMapper mapper;
    private final Clock clock;

    public ProfileService(ProfileRepository repo, ProfileNormalizer normalizer, JsonMapper mapper, Clock clock) {
        this.repo = repo;
        this.normalizer = normalizer;
        this.mapper = mapper;
        this.clock = clock;
    }

    public List<StoredProfile> list(UUID userId) {
        return repo.list(userId);
    }

    public StoredProfile get(UUID userId, UUID profileId) {
        return repo.find(userId, profileId).orElseThrow(() -> ApiException.notFound("Profile"));
    }

    @Transactional
    public StoredProfile create(UUID userId, String name, Boolean master, ProfileModel.Content content) {
        boolean wantsMaster = master == null ? repo.findMaster(userId).isEmpty() : master;
        if (wantsMaster && repo.findMaster(userId).isPresent()) {
            throw ApiException.conflict("master-exists", "Master profile exists",
                    "You already have a master profile. Create a non-master profile or edit the existing one.");
        }
        ProfileModel.Content c = normalizer.normalize(content == null ? ProfileModel.Content.empty() : content);
        return repo.insert(userId, name == null || name.isBlank() ? "Master profile" : name.strip(), wantsMaster, c);
    }

    @Transactional
    public StoredProfile replace(UUID userId, UUID profileId, String name, ProfileModel.Content content, Integer expectedVersion) {
        StoredProfile current = get(userId, profileId);
        int version = expectedVersion == null ? current.version() : expectedVersion;
        return repo.update(userId, profileId, name, normalizer.normalize(content), version)
                .orElseThrow(ApiException::versionConflict);
    }

    @Transactional
    public void delete(UUID userId, UUID profileId) {
        if (!repo.delete(userId, profileId)) throw ApiException.notFound("Profile");
    }

    public ExperienceCalculator.Summary experience(UUID userId, UUID profileId) {
        return ExperienceCalculator.compute(get(userId, profileId).content(), YearMonth.now(clock));
    }

    /** Freezes the current revision (idempotent per revision) for generation traceability. */
    @Transactional
    public Snapshot snapshot(UUID userId, UUID profileId) {
        StoredProfile p = get(userId, profileId);
        UUID id = repo.snapshot(userId, p, sha256(mapper.writeValueAsString(p.content())));
        return repo.findSnapshot(userId, id).orElseThrow();
    }

    public Snapshot getSnapshot(UUID userId, UUID snapshotId) {
        return repo.findSnapshot(userId, snapshotId).orElseThrow(() -> ApiException.notFound("Profile snapshot"));
    }

    @Override
    public String section() {
        return "profiles";
    }

    @Override
    public Object exportFor(UUID userId) {
        return repo.list(userId);
    }

    static String sha256(String s) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
