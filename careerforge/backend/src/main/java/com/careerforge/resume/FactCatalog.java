package com.careerforge.resume;

import com.careerforge.profile.ExperienceCalculator;
import com.careerforge.profile.ProfileModel.Achievement;
import com.careerforge.profile.ProfileModel.Content;
import com.careerforge.profile.ProfileModel.Employment;
import com.careerforge.profile.ProfileModel.Project;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Short aliases (F1, F2, …) for profile facts, as shown to the model, with the context the fact guard needs to
 * check text that cites them. Computed facts (total experience) have no profile id.
 */
public final class FactCatalog {

    public record Fact(String alias, UUID factId, String text, FactGuard.FactContext context) {}

    private final Map<String, Fact> byAlias = new LinkedHashMap<>();
    private final Map<UUID, Fact> byId = new LinkedHashMap<>();
    private final List<Fact> contextFacts = new ArrayList<>();
    private final List<Fact> bulletFacts = new ArrayList<>();
    private final String skillsLine;
    private int next = 1;

    public FactCatalog(Content profile, ResumeDocument doc, YearMonth now) {
        Map<UUID, Employment> employmentOfAchievement = new LinkedHashMap<>();
        Map<UUID, Project> projectOfHighlight = new LinkedHashMap<>();
        Map<UUID, Achievement> achievements = new LinkedHashMap<>();
        for (Employment e : profile.employments()) {
            for (Achievement a : e.achievements()) {
                employmentOfAchievement.put(a.id(), e);
                achievements.put(a.id(), a);
            }
        }
        for (Project p : profile.projects()) {
            for (Achievement a : p.highlights()) {
                projectOfHighlight.put(a.id(), p);
                achievements.put(a.id(), a);
            }
        }
        this.skillsLine = profile.skills().stream().map(s -> s.name()).collect(Collectors.joining(", "));

        var exp = ExperienceCalculator.compute(profile, now);
        long years = exp.totalMonths() / 12;
        if (years > 0) {
            String t = "Total professional experience: " + years + " years (computed from the employment dates)";
            contextFacts.add(add(null, t, new FactGuard.FactContext(t, null, Set.of())));
        }
        for (Employment e : profile.employments()) {
            String t = e.title() + " at " + e.company() + " (" + ResumeGenerator.range(e.start(), e.end(), e.current()) + ")"
                    + (e.location() == null ? "" : ", " + e.location());
            contextFacts.add(add(e.id(), t, new FactGuard.FactContext(t, e.description(), new HashSet<>(e.skillIds()))));
        }
        if (profile.headline() != null) {
            contextFacts.add(add(null, "Headline: " + profile.headline(),
                    new FactGuard.FactContext(profile.headline(), null, Set.of())));
        }
        if (profile.summary() != null) {
            contextFacts.add(add(null, "Own summary: " + profile.summary(),
                    new FactGuard.FactContext(profile.summary(), null, Set.of())));
        }
        for (var s : doc.sections()) {
            for (var it : s.items()) {
                for (var b : it.bullets()) {
                    if (b.factIds().size() != 1 || b.userAuthored()) continue; // only verbatim profile bullets are polished
                    UUID id = b.factIds().get(0);
                    Achievement a = achievements.get(id);
                    if (a == null || byId.containsKey(id)) continue;
                    Employment e = employmentOfAchievement.get(id);
                    Project p = projectOfHighlight.get(id);
                    String ctx = e != null ? e.title() + " at " + e.company() + " " + ResumeGenerator.range(e.start(), e.end(), e.current())
                            + (e.description() == null ? "" : "\n" + e.description())
                            : p != null ? p.name() + (p.description() == null ? "" : "\n" + p.description()) : null;
                    Set<String> skills = new HashSet<>(a.skillIds());
                    if (e != null) skills.addAll(e.skillIds());
                    if (p != null) skills.addAll(p.skillIds());
                    bulletFacts.add(add(id, a.text(), new FactGuard.FactContext(a.text(), ctx, skills)));
                }
            }
        }
    }

    private Fact add(UUID id, String text, FactGuard.FactContext ctx) {
        Fact f = new Fact("F" + next++, id, text, ctx);
        byAlias.put(f.alias(), f);
        if (id != null) byId.putIfAbsent(id, f);
        return f;
    }

    public Fact get(String alias) {
        return byAlias.get(alias);
    }

    public Fact forId(UUID id) {
        return byId.get(id);
    }

    public List<Fact> bulletFacts() {
        return bulletFacts;
    }

    public String skillsLine() {
        return skillsLine;
    }

    public String renderContext() {
        StringBuilder sb = new StringBuilder();
        for (Fact f : contextFacts) sb.append(f.alias()).append(": ").append(f.text()).append('\n');
        if (!skillsLine.isBlank()) sb.append("Skills listed in the profile: ").append(skillsLine).append('\n');
        return sb.toString().strip();
    }

    public String renderBullets() {
        StringBuilder sb = new StringBuilder();
        for (Fact f : bulletFacts) {
            sb.append(f.alias()).append(": ").append(f.text().replace('\n', ' '));
            if (f.context().context() != null) sb.append("   [role: ").append(f.context().context().split("\n")[0]).append(']');
            sb.append('\n');
        }
        return sb.toString().strip();
    }
}
