package com.careerforge.resume;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

/**
 * A rendered-ready résumé: ordered sections of items and bullets. Bullets and items carry the profile fact ids they
 * were built from, so every line can be traced back to the master profile (and checked by the fact guard).
 */
public record ResumeDocument(@Valid @NotNull Header header, @Size(max = 12) List<@Valid Section> sections) {

    public ResumeDocument {
        sections = sections == null ? List.of() : List.copyOf(sections);
    }

    public record Header(@Size(max = 120) String fullName, @Size(max = 200) String headline,
                         @Size(max = 200) String email, @Size(max = 40) String phone, @Size(max = 120) String location,
                         @Size(max = 10) List<@Size(max = 300) String> links) {
        public Header {
            links = links == null ? List.of() : List.copyOf(links);
        }
    }

    public record Section(
            @NotBlank @Pattern(regexp = "summary|experience|education|skills|projects|certifications|custom") String kind,
            @NotBlank @Size(max = 60) String title,
            @Size(max = 60) List<@Valid Item> items) {
        public Section {
            items = items == null ? List.of() : List.copyOf(items);
        }
    }

    /**
     * @param title        role, degree, project or certification name (or a skills group label)
     * @param organization employer, institution or issuer
     * @param dates        display string, e.g. "Jan 2021 – Present"
     * @param text         a single paragraph or line (summary text, a skills list, a project description)
     */
    public record Item(UUID id, @Size(max = 200) String title, @Size(max = 200) String organization,
                       @Size(max = 120) String location, @Size(max = 60) String dates, @Size(max = 4000) String text,
                       @Size(max = 40) List<@Valid Bullet> bullets, List<UUID> factIds) {
        public Item {
            bullets = bullets == null ? List.of() : List.copyOf(bullets);
            factIds = factIds == null ? List.of() : List.copyOf(factIds);
        }
    }

    /** {@code userAuthored} marks text the user wrote or changed themselves (not checked by the fact guard). */
    public record Bullet(@NotBlank @Size(max = 600) String text, List<UUID> factIds, boolean userAuthored) {
        public Bullet {
            factIds = factIds == null ? List.of() : List.copyOf(factIds);
        }
    }
}
