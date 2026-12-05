package com.careerforge.documents.parse;

import com.careerforge.ai.GroundingVerifier;
import com.careerforge.profile.PartialDate;
import com.careerforge.profile.ProfileModel.Achievement;
import com.careerforge.profile.ProfileModel.AchievementKind;
import com.careerforge.profile.ProfileModel.Certification;
import com.careerforge.profile.ProfileModel.Contact;
import com.careerforge.profile.ProfileModel.Content;
import com.careerforge.profile.ProfileModel.Education;
import com.careerforge.profile.ProfileModel.Employment;
import com.careerforge.profile.ProfileModel.Link;
import com.careerforge.profile.ProfileModel.ProfileSkill;
import com.careerforge.profile.ProfileModel.Project;
import com.careerforge.profile.ProfileModel.Verification;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Turns an AI extraction into a draft profile, keeping only what can be found in the source text. Names, titles,
 * institutions, skills and contact details must occur verbatim (after normalisation); bullets and evidence quotes
 * may match fuzzily. Anything else is dropped and counted, never "fixed up". Every surviving item is marked
 * {@code imported_unconfirmed} with its evidence as the source snippet.
 */
public final class GroundedExtractionMapper {

    public record Result(Content content, List<String> warnings, int droppedItems, int droppedFields) {}

    private final String source;
    private final GroundingVerifier grounding;
    private final String sourceDigits;
    private int droppedItems;
    private int droppedFields;
    private final Set<String> dropReasons = new LinkedHashSet<>();

    public GroundedExtractionMapper(String sourceText) {
        this.source = sourceText;
        this.grounding = new GroundingVerifier(sourceText);
        this.sourceDigits = sourceText.replaceAll("\\D", "");
    }

    public Result map(AiResumeExtraction ex) {
        var c = ex.contact() == null ? new AiResumeExtraction.Contact(null, null, null, null) : ex.contact();
        Contact contact = new Contact(exactOrNull(c.fullName()), exactOrNull(c.email()), phoneOrNull(c.phone()),
                exactOrNull(c.location()));

        List<Link> links = new ArrayList<>();
        for (var l : ex.links()) {
            if (l.url() == null) continue;
            String bare = l.url().replaceFirst("(?i)^https?://", "").replaceFirst("^www\\.", "").replaceAll("/+$", "");
            if (bare.length() < 4 || !grounding.containsExact(bare)) {
                droppedFields++;
                dropReasons.add("links");
                continue;
            }
            String kind = l.kind() == null ? kindOf(bare) : l.kind();
            links.add(new Link(kind, "https://" + bare.replaceFirst("(?i)^https?://", "")));
        }

        List<Employment> jobs = new ArrayList<>();
        for (var j : ex.employments()) {
            if (!grounding.containsExact(j.company()) && !grounding.isGrounded(j.company())
                    || !grounding.containsExact(j.title()) && !grounding.isGrounded(j.title())
                    || !grounding.isGrounded(j.evidence())) {
                drop("work experience");
                continue;
            }
            List<Achievement> bullets = new ArrayList<>();
            for (var b : j.achievements()) {
                if (b.text() == null || !grounding.isGrounded(b.text())) {
                    drop("bullet points");
                    continue;
                }
                bullets.add(new Achievement(null, b.text().strip(), kind(b.kind()), null, Verification.IMPORTED_UNCONFIRMED,
                        b.text().strip()));
            }
            PartialDate start = date(j.start());
            boolean current = Boolean.TRUE.equals(j.current()) && mentionsPresent(j.evidence());
            PartialDate end = current ? null : date(j.end());
            jobs.add(new Employment(null, j.company().strip(), j.title().strip(), exactOrNull(j.location()),
                    j.employmentType(), start, end, current, null, bullets, null, Verification.IMPORTED_UNCONFIRMED,
                    j.evidence().strip()));
        }

        List<Education> edus = new ArrayList<>();
        for (var e : ex.educations()) {
            if (!grounding.containsExact(e.institution()) && !grounding.isGrounded(e.institution())
                    || !grounding.isGrounded(e.evidence())) {
                drop("education");
                continue;
            }
            edus.add(new Education(null, e.institution().strip(), fuzzyOrNull(e.degree()), fuzzyOrNull(e.field()),
                    date(e.start()), date(e.end()), exactOrNull(e.grade()), Verification.IMPORTED_UNCONFIRMED,
                    e.evidence().strip()));
        }

        List<ProfileSkill> skills = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (String s : ex.skills()) {
            if (s == null || s.isBlank()) continue;
            if (!grounding.containsExact(s)) {
                drop("skills");
                continue;
            }
            if (seen.add(s.strip().toLowerCase(Locale.ROOT))) {
                skills.add(new ProfileSkill(s.strip(), null, null, Verification.IMPORTED_UNCONFIRMED));
            }
        }

        List<Certification> certs = new ArrayList<>();
        for (var ce : ex.certifications()) {
            if (!grounding.isGrounded(ce.name()) && !grounding.containsExact(ce.name()) || !grounding.isGrounded(ce.evidence())) {
                drop("certifications");
                continue;
            }
            certs.add(new Certification(null, ce.name().strip(), exactOrNull(ce.issuer()), date(ce.issuedOn()),
                    date(ce.expiresOn()), null, null, Verification.IMPORTED_UNCONFIRMED, ce.evidence().strip()));
        }

        List<Project> projects = new ArrayList<>();
        for (var p : ex.projects()) {
            if (!grounding.containsExact(p.name()) && !grounding.isGrounded(p.name()) || !grounding.isGrounded(p.evidence())) {
                drop("projects");
                continue;
            }
            List<Achievement> hl = new ArrayList<>();
            for (String h : p.highlights()) {
                if (!grounding.isGrounded(h)) {
                    drop("project highlights");
                    continue;
                }
                hl.add(new Achievement(null, h.strip(), AchievementKind.RESPONSIBILITY, null, Verification.IMPORTED_UNCONFIRMED,
                        h.strip()));
            }
            String url = p.url() == null ? null : p.url().strip();
            if (url != null && !grounding.containsExact(url.replaceFirst("(?i)^https?://", ""))) {
                url = null;
                droppedFields++;
            }
            if (url != null && !url.matches("(?i)^https?://.*")) url = "https://" + url;
            projects.add(new Project(null, p.name().strip(), exactOrNull(p.role()), fuzzyOrNull(p.description()),
                    url, null, null, null, hl, null, Verification.IMPORTED_UNCONFIRMED, p.evidence().strip()));
        }

        Content content = new Content(contact, exactOrNull(ex.headline()), fuzzyOrNull(ex.summary()), links, null, null,
                null, jobs, skills, edus, certs, projects, null);

        List<String> warnings = new ArrayList<>();
        if (droppedItems > 0) {
            warnings.add(droppedItems + " item(s) suggested by the AI were discarded because they could not be found in "
                    + "your document (" + String.join(", ", dropReasons) + "). Add them manually if they are correct.");
        }
        if (droppedFields > 0) {
            warnings.add(droppedFields + " field value(s) were cleared because they did not appear in your document.");
        }
        return new Result(content, warnings, droppedItems, droppedFields);
    }

    private void drop(String what) {
        droppedItems++;
        dropReasons.add(what);
    }

    private String exactOrNull(String v) {
        if (v == null || v.isBlank()) return null;
        if (grounding.containsExact(v)) return v.strip();
        droppedFields++;
        return null;
    }

    private String fuzzyOrNull(String v) {
        if (v == null || v.isBlank()) return null;
        if (grounding.containsExact(v) || grounding.isGrounded(v)) return v.strip();
        droppedFields++;
        return null;
    }

    private String phoneOrNull(String v) {
        if (v == null || v.isBlank()) return null;
        String digits = v.replaceAll("\\D", "");
        if (digits.length() >= 7 && sourceDigits.contains(digits)) return v.strip();
        droppedFields++;
        return null;
    }

    /** A date is kept only when its year (and month name or number, if given) is visible in the source. */
    private PartialDate date(String v) {
        if (v == null || v.isBlank()) return null;
        PartialDate d;
        try {
            d = PartialDate.parse(v);
        } catch (RuntimeException e) {
            droppedFields++;
            return null;
        }
        if (!source.contains(String.valueOf(d.year()))) {
            droppedFields++;
            return null;
        }
        return d;
    }

    /**
     * "Current" is accepted only if the evidence, or the source text right after it (where the date line usually
     * is), says Present/Current/etc.
     */
    private boolean mentionsPresent(String evidence) {
        if (evidence == null) return false;
        String window = evidence;
        String lowerSource = source.toLowerCase(Locale.ROOT);
        String probe = evidence.strip().toLowerCase(Locale.ROOT);
        probe = probe.substring(0, Math.min(40, probe.length()));
        int at = probe.isEmpty() ? -1 : lowerSource.indexOf(probe);
        if (at >= 0) window = source.substring(at, Math.min(source.length(), at + evidence.length() + 120));
        return PRESENT.matcher(window).find();
    }

    private static final java.util.regex.Pattern PRESENT = java.util.regex.Pattern.compile(
            "(?i)\\b(present|current|currently|now|till date|to date|ongoing)\\b");

    private static AchievementKind kind(String k) {
        if (k == null) return AchievementKind.RESPONSIBILITY;
        return switch (k) {
            case "achievement" -> AchievementKind.ACHIEVEMENT;
            case "leadership" -> AchievementKind.LEADERSHIP;
            case "architecture" -> AchievementKind.ARCHITECTURE;
            default -> AchievementKind.RESPONSIBILITY;
        };
    }

    private static String kindOf(String url) {
        String u = url.toLowerCase(Locale.ROOT);
        if (u.contains("github.com")) return "github";
        if (u.contains("linkedin.com")) return "linkedin";
        return "other";
    }
}
