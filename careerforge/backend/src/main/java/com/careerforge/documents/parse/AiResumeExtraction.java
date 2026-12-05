package com.careerforge.documents.parse;

import java.util.List;

/** Wire shape of {@code prompts/schemas/resume-extraction.v1.json}. Validated by schema before it is mapped. */
public record AiResumeExtraction(Contact contact, String headline, String summary, List<Link> links,
                                 List<Job> employments, List<Edu> educations, List<String> skills,
                                 List<Cert> certifications, List<Proj> projects) {

    public AiResumeExtraction {
        links = nz(links); employments = nz(employments); educations = nz(educations); skills = nz(skills);
        certifications = nz(certifications); projects = nz(projects);
    }

    public record Contact(String fullName, String email, String phone, String location) {}

    public record Link(String kind, String url) {}

    public record Job(String company, String title, String location, String employmentType, String start, String end,
                      Boolean current, String evidence, List<Bullet> achievements) {
        public Job {
            achievements = nz(achievements);
        }
    }

    public record Bullet(String text, String kind) {}

    public record Edu(String institution, String degree, String field, String start, String end, String grade,
                      String evidence) {}

    public record Cert(String name, String issuer, String issuedOn, String expiresOn, String evidence) {}

    public record Proj(String name, String role, String description, String url, List<String> highlights, String evidence) {
        public Proj {
            highlights = nz(highlights);
        }
    }

    static <T> List<T> nz(List<T> l) {
        return l == null ? List.of() : l;
    }
}
