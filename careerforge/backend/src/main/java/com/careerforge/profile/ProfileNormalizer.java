package com.careerforge.profile;

import com.careerforge.profile.ProfileModel.*;
import com.careerforge.shared.Ids;
import com.careerforge.shared.web.ApiException;
import com.careerforge.taxonomy.SkillTaxonomy;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Server-side normalisation applied on every save: assigns fact ids, trims text, enforces date sanity, maps skill
 * names to taxonomy ids and derives skill ids from achievement text (deterministically — users cannot inject them).
 */
@Component
public class ProfileNormalizer {
    private final SkillTaxonomy taxonomy;

    public ProfileNormalizer(SkillTaxonomy taxonomy) {
        this.taxonomy = taxonomy;
    }

    public Content normalize(Content c) {
        Set<UUID> seen = new HashSet<>();
        List<Employment> employments = new ArrayList<>();
        for (Employment e : c.employments()) {
            if (e.current() && e.end() != null) e = withEnd(e);
            checkRange(e.start(), e.end(), "Employment at " + e.company());
            List<Achievement> achievements = e.achievements().stream().map(a -> achievement(a, seen)).toList();
            String text = join(e.description(), achievements.stream().map(Achievement::text).toList());
            employments.add(new Employment(id(e.id(), seen), t(e.company()), t(e.title()), t(e.location()),
                    e.employmentType(), e.start(), e.end(), e.current(), t(e.description()), achievements,
                    taxonomy.skillIds(text, false), e.verification(), e.sourceSnippet()));
        }
        List<Project> projects = c.projects().stream().map(p -> {
            checkRange(p.start(), p.end(), "Project " + p.name());
            List<Achievement> hl = p.highlights().stream().map(a -> achievement(a, seen)).toList();
            String text = join(p.name() + ". " + (p.description() == null ? "" : p.description()),
                    hl.stream().map(Achievement::text).toList());
            return new Project(id(p.id(), seen), t(p.name()), t(p.role()), t(p.description()), t(p.url()),
                    t(p.repoUrl()), p.start(), p.end(), hl, taxonomy.skillIds(text, false), p.verification(), p.sourceSnippet());
        }).toList();
        List<Education> educations = c.educations().stream().map(ed -> {
            checkRange(ed.start(), ed.end(), "Education at " + ed.institution());
            return new Education(id(ed.id(), seen), t(ed.institution()), t(ed.degree()), t(ed.field()), ed.start(),
                    ed.end(), t(ed.grade()), ed.verification(), ed.sourceSnippet());
        }).toList();
        List<Certification> certs = c.certifications().stream().map(ce -> new Certification(id(ce.id(), seen),
                t(ce.name()), t(ce.issuer()), ce.issuedOn(), ce.expiresOn(), t(ce.credentialUrl()),
                taxonomy.skillIds(ce.name(), true), ce.verification(), ce.sourceSnippet())).toList();
        List<ProfileSkill> skills = dedupeSkills(c.skills());
        List<CareerTrack> tracks = c.tracks().stream().map(tr -> new CareerTrack(id(tr.id(), seen), t(tr.name()),
                t(tr.headline()), t(tr.summary()), tr.includedFactIds(), tr.sectionOrder())).toList();
        return new Content(c.contact(), t(c.headline()), t(c.summary()), c.links(), c.preferredIndustries(),
                c.preferredLocations(), c.targetTitles(), employments, skills, educations, certs, projects, tracks);
    }

    private Achievement achievement(Achievement a, Set<UUID> seen) {
        return new Achievement(id(a.id(), seen), t(a.text()), a.kind(), taxonomy.skillIds(a.text(), false),
                a.verification(), a.sourceSnippet());
    }

    private List<ProfileSkill> dedupeSkills(List<ProfileSkill> in) {
        Set<String> keys = new LinkedHashSet<>();
        List<ProfileSkill> out = new ArrayList<>();
        for (ProfileSkill s : in) {
            String name = t(s.name());
            String skillId = taxonomy.normalize(name).map(sk -> sk.id()).orElse(null);
            String key = skillId != null ? skillId : name.toLowerCase(Locale.ROOT);
            if (keys.add(key)) out.add(new ProfileSkill(name, skillId, s.proficiency(), s.verification()));
        }
        return out;
    }

    private static Employment withEnd(Employment e) {
        return new Employment(e.id(), e.company(), e.title(), e.location(), e.employmentType(), e.start(), null, true,
                e.description(), e.achievements(), e.skillIds(), e.verification(), e.sourceSnippet());
    }

    private static void checkRange(PartialDate start, PartialDate end, String what) {
        if (start != null && end != null && end.latest().isBefore(start.earliest())) {
            throw ApiException.badRequest("invalid-date-range", what + ": end date is before start date.");
        }
    }

    /** Keeps a client-supplied id unless it is duplicated within the aggregate; otherwise assigns a new one. */
    private static UUID id(UUID given, Set<UUID> seen) {
        UUID id = given == null || seen.contains(given) ? Ids.newId() : given;
        seen.add(id);
        return id;
    }

    private static String join(String head, List<String> lines) {
        StringBuilder sb = new StringBuilder(head == null ? "" : head);
        lines.forEach(l -> sb.append('\n').append(l));
        return sb.toString();
    }

    private static String t(String s) {
        if (s == null) return null;
        String x = s.strip();
        return x.isEmpty() ? null : x;
    }
}
