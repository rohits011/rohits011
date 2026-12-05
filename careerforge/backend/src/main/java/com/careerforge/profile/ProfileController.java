package com.careerforge.profile;

import com.careerforge.profile.ProfileRepository.StoredProfile;
import com.careerforge.shared.security.CurrentUser;
import com.careerforge.shared.web.Versions;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/profiles")
class ProfileController {
    private final ProfileService profiles;

    ProfileController(ProfileService profiles) {
        this.profiles = profiles;
    }

    record ProfileSummary(UUID id, String name, boolean master, int revision, int version, Instant updatedAt,
                          ProfileCompleteness.Result completeness) {}

    record ProfileResponse(UUID id, String name, boolean master, int revision, int version, Instant createdAt,
                           Instant updatedAt, ProfileModel.Content content, ProfileCompleteness.Result completeness) {
        static ProfileResponse of(StoredProfile p) {
            return new ProfileResponse(p.id(), p.name(), p.master(), p.revision(), p.version(), p.createdAt(),
                    p.updatedAt(), p.content(), ProfileCompleteness.of(p.content()));
        }
    }

    record CreateRequest(@Size(max = 80) String name, Boolean master, @Valid ProfileModel.Content content) {}

    record ReplaceRequest(@Size(max = 80) String name, @Valid ProfileModel.Content content) {}

    @GetMapping
    List<ProfileSummary> list(CurrentUser user) {
        return profiles.list(user.id()).stream().map(p -> new ProfileSummary(p.id(), p.name(), p.master(),
                p.revision(), p.version(), p.updatedAt(), ProfileCompleteness.of(p.content()))).toList();
    }

    @PostMapping
    ResponseEntity<ProfileResponse> create(CurrentUser user, @Valid @RequestBody CreateRequest req) {
        StoredProfile p = profiles.create(user.id(), req.name(), req.master(), req.content());
        return ResponseEntity.created(URI.create("/api/v1/profiles/" + p.id()))
                .eTag(Versions.etag(p.version())).body(ProfileResponse.of(p));
    }

    @GetMapping("/{id}")
    ResponseEntity<ProfileResponse> get(CurrentUser user, @PathVariable UUID id) {
        StoredProfile p = profiles.get(user.id(), id);
        return ResponseEntity.ok().eTag(Versions.etag(p.version())).body(ProfileResponse.of(p));
    }

    @PutMapping("/{id}")
    ResponseEntity<ProfileResponse> replace(CurrentUser user, @PathVariable UUID id,
            @RequestHeader(value = HttpHeaders.IF_MATCH, required = false) String ifMatch,
            @Valid @RequestBody ReplaceRequest req) {
        StoredProfile p = profiles.replace(user.id(), id, req.name(),
                req.content() == null ? ProfileModel.Content.empty() : req.content(), Versions.parseIfMatch(ifMatch));
        return ResponseEntity.ok().eTag(Versions.etag(p.version())).body(ProfileResponse.of(p));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(CurrentUser user, @PathVariable UUID id) {
        profiles.delete(user.id(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/experience")
    ExperienceCalculator.Summary experience(CurrentUser user, @PathVariable UUID id) {
        return profiles.experience(user.id(), id);
    }
}
