package com.careerforge.resume;

import com.careerforge.shared.web.ApiException;
import java.util.List;

/** The Phase 1 templates. All are single-column, text-only and use real headings and lists (ATS-safe). */
public final class TemplateCatalog {
    private TemplateCatalog() {}

    public record Template(String id, String name, String description, List<String> defaultSectionOrder) {}

    public static final List<Template> ALL = List.of(
            new Template("classic", "Classic ATS",
                    "Traditional single-column layout with clear section rules. Safest choice for applicant tracking systems.",
                    List.of("summary", "experience", "skills", "projects", "education", "certifications")),
            new Template("modern", "Modern minimal",
                    "Clean layout with an accent colour and generous whitespace. Still single-column and ATS-readable.",
                    List.of("summary", "skills", "experience", "projects", "education", "certifications")),
            new Template("senior", "Senior engineering",
                    "Dense layout that puts impact first: summary, experience, then a compact skills block.",
                    List.of("summary", "experience", "projects", "skills", "certifications", "education")));

    public static Template get(String id) {
        return ALL.stream().filter(t -> t.id().equals(id)).findFirst()
                .orElseThrow(() -> ApiException.badRequest("unknown-template", "Unknown template: " + id));
    }
}
