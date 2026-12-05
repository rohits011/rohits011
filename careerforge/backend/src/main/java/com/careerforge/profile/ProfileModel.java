package com.careerforge.profile;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

/**
 * The master career profile aggregate (single source of truth). Every fact carries a stable id so that resume
 * bullets can be traced back to the facts they derive from. See ADR-002.
 */
public final class ProfileModel {
    private ProfileModel() {}

    public enum Verification {
        @JsonProperty("user_confirmed") USER_CONFIRMED,
        @JsonProperty("imported_unconfirmed") IMPORTED_UNCONFIRMED
    }

    public enum AchievementKind {
        @JsonProperty("responsibility") RESPONSIBILITY,
        @JsonProperty("achievement") ACHIEVEMENT,
        @JsonProperty("leadership") LEADERSHIP,
        @JsonProperty("architecture") ARCHITECTURE
    }

    public enum Proficiency {
        @JsonProperty("familiar") FAMILIAR,
        @JsonProperty("working") WORKING,
        @JsonProperty("advanced") ADVANCED,
        @JsonProperty("expert") EXPERT
    }

    public record Content(
            @Valid Contact contact,
            @Size(max = 200) String headline,
            @Size(max = 4000) String summary,
            @Valid @Size(max = 20) List<Link> links,
            @Size(max = 20) List<@Size(max = 100) String> preferredIndustries,
            @Size(max = 20) List<@Size(max = 100) String> preferredLocations,
            @Size(max = 20) List<@Size(max = 120) String> targetTitles,
            @Valid @Size(max = 60) List<Employment> employments,
            @Valid @Size(max = 300) List<ProfileSkill> skills,
            @Valid @Size(max = 30) List<Education> educations,
            @Valid @Size(max = 60) List<Certification> certifications,
            @Valid @Size(max = 60) List<Project> projects,
            @Valid @Size(max = 10) List<CareerTrack> tracks) {

        public Content {
            links = nz(links); preferredIndustries = nz(preferredIndustries); preferredLocations = nz(preferredLocations);
            targetTitles = nz(targetTitles); employments = nz(employments); skills = nz(skills);
            educations = nz(educations); certifications = nz(certifications); projects = nz(projects); tracks = nz(tracks);
            if (contact == null) contact = new Contact(null, null, null, null);
        }

        public static Content empty() {
            return new Content(null, null, null, null, null, null, null, null, null, null, null, null, null);
        }
    }

    public record Contact(@Size(max = 120) String fullName, @Size(max = 200) String email,
                          @Size(max = 40) String phone, @Size(max = 120) String location) {}

    public record Link(@Pattern(regexp = "github|linkedin|portfolio|other") String kind,
                       @NotBlank @Size(max = 300) @Pattern(regexp = "https?://\\S+", message = "must be an http(s) URL") String url) {}

    public record Employment(
            UUID id,
            @NotBlank @Size(max = 160) String company,
            @NotBlank @Size(max = 160) String title,
            @Size(max = 120) String location,
            @Pattern(regexp = "full_time|part_time|contract|internship|freelance") String employmentType,
            PartialDate start,
            PartialDate end,
            boolean current,
            @Size(max = 4000) String description,
            @Valid @Size(max = 40) List<Achievement> achievements,
            List<String> skillIds,
            Verification verification,
            @Size(max = 4000) String sourceSnippet) {
        public Employment {
            achievements = nz(achievements);
            skillIds = nz(skillIds);
            if (verification == null) verification = Verification.USER_CONFIRMED;
        }
    }

    public record Achievement(UUID id, @NotBlank @Size(max = 600) String text, AchievementKind kind,
                              List<String> skillIds, Verification verification, @Size(max = 2000) String sourceSnippet) {
        public Achievement {
            skillIds = nz(skillIds);
            if (kind == null) kind = AchievementKind.RESPONSIBILITY;
            if (verification == null) verification = Verification.USER_CONFIRMED;
        }
    }

    public record ProfileSkill(@NotBlank @Size(max = 80) String name, String skillId, Proficiency proficiency,
                               Verification verification) {
        public ProfileSkill {
            if (verification == null) verification = Verification.USER_CONFIRMED;
        }
    }

    public record Education(UUID id, @NotBlank @Size(max = 200) String institution, @Size(max = 160) String degree,
                            @Size(max = 160) String field, PartialDate start, PartialDate end, @Size(max = 40) String grade,
                            Verification verification, @Size(max = 2000) String sourceSnippet) {
        public Education {
            if (verification == null) verification = Verification.USER_CONFIRMED;
        }
    }

    public record Certification(UUID id, @NotBlank @Size(max = 200) String name, @Size(max = 160) String issuer,
                                PartialDate issuedOn, PartialDate expiresOn,
                                @Size(max = 300) String credentialUrl, List<String> skillIds,
                                Verification verification, @Size(max = 2000) String sourceSnippet) {
        public Certification {
            skillIds = nz(skillIds);
            if (verification == null) verification = Verification.USER_CONFIRMED;
        }
    }

    public record Project(UUID id, @NotBlank @Size(max = 160) String name, @Size(max = 120) String role,
                          @Size(max = 2000) String description, @Size(max = 300) String url, @Size(max = 300) String repoUrl,
                          PartialDate start, PartialDate end, @Valid @Size(max = 20) List<Achievement> highlights,
                          List<String> skillIds, Verification verification, @Size(max = 4000) String sourceSnippet) {
        public Project {
            highlights = nz(highlights);
            skillIds = nz(skillIds);
            if (verification == null) verification = Verification.USER_CONFIRMED;
        }
    }

    /** A named selection of facts, e.g. "Backend" vs "Engineering Manager". */
    public record CareerTrack(UUID id, @NotBlank @Size(max = 80) String name, @Size(max = 200) String headline,
                              @Size(max = 4000) String summary, List<UUID> includedFactIds, List<String> sectionOrder) {
        public CareerTrack {
            includedFactIds = nz(includedFactIds);
            sectionOrder = nz(sectionOrder);
        }
    }

    static <T> List<T> nz(List<T> l) {
        return l == null ? List.of() : List.copyOf(l);
    }
}
