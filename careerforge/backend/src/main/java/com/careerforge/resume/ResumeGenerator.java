package com.careerforge.resume;

import com.careerforge.profile.PartialDate;
import com.careerforge.profile.ProfileModel.Achievement;
import com.careerforge.profile.ProfileModel.AchievementKind;
import com.careerforge.profile.ProfileModel.CareerTrack;
import com.careerforge.profile.ProfileModel.Certification;
import com.careerforge.profile.ProfileModel.Content;
import com.careerforge.profile.ProfileModel.Education;
import com.careerforge.profile.ProfileModel.Employment;
import com.careerforge.profile.ProfileModel.Project;
import com.careerforge.profile.ProfileModel.ProfileSkill;
import com.careerforge.profile.ProfileModel.Verification;
import com.careerforge.resume.ResumeDocument.Bullet;
import com.careerforge.resume.ResumeDocument.Header;
import com.careerforge.resume.ResumeDocument.Item;
import com.careerforge.resume.ResumeDocument.Section;
import com.careerforge.shared.Ids;
import com.careerforge.taxonomy.SkillTaxonomy;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;
import org.springframework.stereotype.Component;

/**
 * Deterministic résumé builder: selects and orders facts from a profile snapshot; never writes new content.
 * Every bullet is a profile achievement verbatim, linked by its fact id.
 */
@Component
public class ResumeGenerator {

    public enum Length {
        @com.fasterxml.jackson.annotation.JsonProperty("one_page") ONE_PAGE,
        @com.fasterxml.jackson.annotation.JsonProperty("two_page") TWO_PAGE,
        @com.fasterxml.jackson.annotation.JsonProperty("full") FULL
    }

    public record Options(UUID trackId, Length length, String templateId, List<String> sectionOrder, int trimLevel) {}

    public record Result(ResumeDocument document, List<String> warnings) {}

    private static final Map<String, String> GROUPS = new LinkedHashMap<>();
    static {
        GROUPS.put("language", "Languages");
        GROUPS.put("backend", "Frameworks & Libraries");
        GROUPS.put("frontend", "Frameworks & Libraries");
        GROUPS.put("mobile", "Frameworks & Libraries");
        GROUPS.put("database", "Data & Databases");
        GROUPS.put("data", "Data & Databases");
        GROUPS.put("cloud", "Cloud & DevOps");
        GROUPS.put("devops", "Cloud & DevOps");
        GROUPS.put("ml", "AI & Machine Learning");
        GROUPS.put("testing", "Testing");
        GROUPS.put("security", "Security");
        GROUPS.put("architecture", "Architecture & Practices");
        GROUPS.put("practice", "Architecture & Practices");
        GROUPS.put("tool", "Tools");
        GROUPS.put("domain", "Domains");
        GROUPS.put("leadership", "Leadership");
        GROUPS.put("soft", "Leadership");
    }

    private final SkillTaxonomy taxonomy;

    public ResumeGenerator(SkillTaxonomy taxonomy) {
        this.taxonomy = taxonomy;
    }

    public Result generate(Content profile, Options opt) {
        List<String> warnings = new ArrayList<>();
        CareerTrack track = opt.trackId() == null ? null : profile.tracks().stream()
                .filter(t -> opt.trackId().equals(t.id())).findFirst()
                .orElseThrow(() -> com.careerforge.shared.web.ApiException.badRequest("unknown-track", "Career track not found."));
        Set<UUID> include = track == null ? Set.of() : new HashSet<>(track.includedFactIds());
        Limits lim = Limits.of(opt.length(), opt.trimLevel());

        var c = profile.contact();
        Header header = new Header(c.fullName(), firstNonBlank(track == null ? null : track.headline(), profile.headline()),
                c.email(), c.phone(), c.location(),
                profile.links().stream().map(l -> l.url().replaceFirst("^https?://(www\\.)?", "")).toList());

        Map<String, Section> byKind = new LinkedHashMap<>();
        String summary = firstNonBlank(track == null ? null : track.summary(), profile.summary());
        if (summary != null) {
            byKind.put("summary", new Section("summary", "Summary",
                    List.of(new Item(Ids.newId(), null, null, null, null, summary.strip(), List.of(), List.of()))));
        }

        List<Employment> jobs = profile.employments().stream()
                .filter(e -> include.isEmpty() || include.contains(e.id()) || e.achievements().stream().anyMatch(a -> include.contains(a.id())))
                .sorted(EMPLOYMENT_ORDER).toList();
        List<Item> expItems = new ArrayList<>();
        for (int i = 0; i < jobs.size() && i < lim.maxRoles(); i++) {
            Employment e = jobs.get(i);
            List<Achievement> pool = e.achievements();
            if (!include.isEmpty() && pool.stream().anyMatch(a -> include.contains(a.id()))) {
                pool = pool.stream().filter(a -> include.contains(a.id())).toList();
            }
            List<Bullet> bullets = select(pool, lim.bulletsFor(i)).stream()
                    .map(a -> new Bullet(a.text().strip(), List.of(a.id()), false)).toList();
            String text = bullets.isEmpty() && e.description() != null && !e.description().isBlank() ? e.description().strip() : null;
            expItems.add(new Item(Ids.newId(), e.title(), e.company(), e.location(), range(e.start(), e.end(), e.current()),
                    text, bullets, List.of(e.id())));
        }
        if (jobs.size() > lim.maxRoles()) {
            warnings.add((jobs.size() - lim.maxRoles()) + " older role(s) were left out to fit the selected length.");
        }
        if (!expItems.isEmpty()) byKind.put("experience", new Section("experience", "Experience", expItems));

        List<Item> skillItems = skillGroups(profile.skills(), lim.maxSkills());
        if (!skillItems.isEmpty()) byKind.put("skills", new Section("skills", "Skills", skillItems));

        List<Project> projects = profile.projects().stream()
                .filter(p -> include.isEmpty() || include.contains(p.id())).limit(lim.maxProjects()).toList();
        List<Item> projItems = new ArrayList<>();
        for (Project p : projects) {
            List<Bullet> hl = select(p.highlights(), lim.projectBullets()).stream()
                    .map(a -> new Bullet(a.text().strip(), List.of(a.id()), false)).toList();
            String link = p.repoUrl() != null ? p.repoUrl() : p.url();
            String desc = p.description();
            projItems.add(new Item(Ids.newId(), p.name(), p.role(), link == null ? null : link.replaceFirst("^https?://(www\\.)?", ""),
                    range(p.start(), p.end(), false), desc == null || desc.isBlank() ? null : desc.strip(), hl, List.of(p.id())));
        }
        if (!projItems.isEmpty()) byKind.put("projects", new Section("projects", "Projects", projItems));

        List<Item> eduItems = profile.educations().stream()
                .filter(e -> include.isEmpty() || include.contains(e.id()))
                .sorted(Comparator.comparing((Education e) -> e.end() == null ? PartialDate.parse("9999") : e.end()).reversed())
                .map(e -> new Item(Ids.newId(), degree(e), e.institution(), null, range(e.start(), e.end(), false),
                        e.grade() == null ? null : e.grade().strip(), List.of(), List.of(e.id())))
                .toList();
        if (!eduItems.isEmpty()) byKind.put("education", new Section("education", "Education", eduItems));

        List<Item> certItems = profile.certifications().stream()
                .filter(ce -> include.isEmpty() || include.contains(ce.id()))
                .sorted(Comparator.comparing((Certification ce) -> ce.issuedOn() == null ? PartialDate.parse("0001") : ce.issuedOn()).reversed())
                .map(ce -> new Item(Ids.newId(), ce.name(), ce.issuer(), null, ce.issuedOn() == null ? null : format(ce.issuedOn()),
                        null, List.of(), List.of(ce.id())))
                .toList();
        if (!certItems.isEmpty()) byKind.put("certifications", new Section("certifications", "Certifications", certItems));

        List<String> order = opt.sectionOrder() != null && !opt.sectionOrder().isEmpty() ? opt.sectionOrder()
                : track != null && !track.sectionOrder().isEmpty() ? track.sectionOrder()
                : TemplateCatalog.get(opt.templateId()).defaultSectionOrder();
        List<Section> sections = new ArrayList<>();
        for (String k : order) if (byKind.containsKey(k)) sections.add(byKind.remove(k));
        sections.addAll(byKind.values()); // anything not named in the order goes last

        long unconfirmed = countUnconfirmed(profile);
        if (unconfirmed > 0) {
            warnings.add(unconfirmed + " imported fact(s) in your profile are not yet confirmed. Review them in the profile "
                    + "editor before sending this résumé.");
        }
        if (c.email() == null || c.email().isBlank()) warnings.add("Your profile has no e-mail address.");
        if (expItems.isEmpty()) warnings.add("Your profile has no work experience yet.");
        return new Result(new ResumeDocument(header, sections), warnings);
    }

    /** Most recent first: current roles, then by end date, then by start date. */
    static final Comparator<Employment> EMPLOYMENT_ORDER = Comparator
            .comparing((Employment e) -> e.current() ? 1 : 0).reversed()
            .thenComparing(e -> e.end() == null ? YearMonth.of(9999, 12) : e.end().latest(), Comparator.reverseOrder())
            .thenComparing(e -> e.start() == null ? YearMonth.of(1, 1) : e.start().earliest(), Comparator.reverseOrder());

    /** Picks up to {@code n} bullets, preferring measurable results, then keeps the user's original order. */
    static List<Achievement> select(List<Achievement> all, int n) {
        if (all.size() <= n) return all;
        List<Integer> idx = IntStream.range(0, all.size()).boxed()
                .sorted(Comparator.comparingInt((Integer i) -> priority(all.get(i))).thenComparingInt(i -> i))
                .limit(n).sorted().toList();
        return idx.stream().map(all::get).toList();
    }

    private static int priority(Achievement a) {
        if (a.kind() == AchievementKind.ACHIEVEMENT || a.text().matches(".*\\d.*")) return 0;
        if (a.kind() == AchievementKind.LEADERSHIP || a.kind() == AchievementKind.ARCHITECTURE) return 1;
        return 2;
    }

    private List<Item> skillGroups(List<ProfileSkill> skills, int max) {
        Map<String, List<String>> groups = new LinkedHashMap<>();
        for (String label : GROUPS.values()) groups.putIfAbsent(label, new ArrayList<>());
        groups.put("Other", new ArrayList<>());
        int n = 0;
        for (ProfileSkill s : skills) {
            if (n++ >= max) break;
            String label = s.skillId() == null ? "Other"
                    : taxonomy.byId(s.skillId()).map(k -> GROUPS.getOrDefault(k.category(), "Other")).orElse("Other");
            groups.get(label).add(s.name());
        }
        List<Item> out = new ArrayList<>();
        groups.forEach((label, names) -> {
            if (!names.isEmpty()) out.add(new Item(Ids.newId(), label, null, null, null, String.join(", ", names), List.of(), List.of()));
        });
        return out;
    }

    private static String degree(Education e) {
        if (e.degree() == null) return e.field();
        if (e.field() == null || e.degree().toLowerCase(Locale.ROOT).contains(e.field().toLowerCase(Locale.ROOT))) return e.degree();
        return e.degree() + ", " + e.field();
    }

    static String range(PartialDate start, PartialDate end, boolean current) {
        String s = start == null ? null : format(start);
        String e = current ? "Present" : end == null ? null : format(end);
        if (s == null) return e;
        if (e == null || e.equals(s)) return s;
        return s + " – " + e;
    }

    static String format(PartialDate d) {
        if (!d.hasMonth()) return String.valueOf(d.year());
        return Month.of(d.month()).getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + d.year();
    }

    private static long countUnconfirmed(Content p) {
        long n = 0;
        for (Employment e : p.employments()) {
            if (e.verification() == Verification.IMPORTED_UNCONFIRMED) n++;
            n += e.achievements().stream().filter(a -> a.verification() == Verification.IMPORTED_UNCONFIRMED).count();
        }
        n += p.educations().stream().filter(e -> e.verification() == Verification.IMPORTED_UNCONFIRMED).count();
        n += p.certifications().stream().filter(e -> e.verification() == Verification.IMPORTED_UNCONFIRMED).count();
        n += p.projects().stream().filter(e -> e.verification() == Verification.IMPORTED_UNCONFIRMED).count();
        n += p.skills().stream().filter(e -> e.verification() == Verification.IMPORTED_UNCONFIRMED).count();
        return n;
    }

    private static String firstNonBlank(String a, String b) {
        return a != null && !a.isBlank() ? a.strip() : b != null && !b.isBlank() ? b.strip() : null;
    }

    /** Per-length limits; each trim level removes a little more, used when the rendered PDF overflows. */
    record Limits(int maxRoles, int[] bullets, int maxSkills, int maxProjects, int projectBullets) {
        int bulletsFor(int roleIndex) {
            return roleIndex < bullets.length ? bullets[roleIndex] : bullets[bullets.length - 1];
        }

        static Limits of(Length length, int trim) {
            int t = Math.max(0, trim);
            return switch (length) {
                case ONE_PAGE -> new Limits(Math.max(2, 4 - t / 2), new int[] {Math.max(2, 5 - t), Math.max(1, 4 - t),
                        Math.max(1, 2 - t / 2)}, Math.max(12, 36 - 6 * t), Math.max(0, 2 - t / 2), Math.max(1, 2 - t / 3));
                case TWO_PAGE -> new Limits(Math.max(4, 8 - t), new int[] {Math.max(3, 7 - t), Math.max(3, 6 - t),
                        Math.max(2, 5 - t), Math.max(1, 3 - t)}, Math.max(20, 60 - 8 * t), Math.max(1, 4 - t / 2), Math.max(1, 3 - t / 2));
                case FULL -> new Limits(100, new int[] {100}, 300, 100, 100);
            };
        }
    }
}
