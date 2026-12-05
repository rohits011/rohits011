package com.careerforge.documents.parse;

import com.careerforge.profile.PartialDate;
import com.careerforge.profile.ProfileModel.*;
import com.careerforge.taxonomy.SkillTaxonomy;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Deterministic resume parser (no AI). Produces a draft profile in which every item is marked
 * {@code imported_unconfirmed} and carries the exact source lines it came from. Used directly when no AI provider
 * is configured, and as the baseline/hints for AI extraction.
 */
@Component
public class ResumeTextParser {
    public enum Section { HEADER, SUMMARY, EXPERIENCE, EDUCATION, SKILLS, PROJECTS, CERTIFICATIONS, ACHIEVEMENTS, OTHER }

    private static final Map<String, Section> HEADINGS = new LinkedHashMap<>();
    static {
        for (String h : List.of("summary", "professional summary", "profile", "professional profile", "about", "about me",
                "career summary", "career objective", "objective", "overview", "executive summary")) HEADINGS.put(h, Section.SUMMARY);
        for (String h : List.of("experience", "work experience", "professional experience", "employment", "employment history",
                "work history", "career history", "relevant experience", "professional background")) HEADINGS.put(h, Section.EXPERIENCE);
        for (String h : List.of("education", "academic background", "academics", "education and training", "qualifications",
                "academic qualifications", "educational qualifications")) HEADINGS.put(h, Section.EDUCATION);
        for (String h : List.of("skills", "technical skills", "core skills", "key skills", "core competencies", "competencies",
                "technologies", "tech stack", "technical expertise", "areas of expertise", "skills and tools", "tools and technologies"))
            HEADINGS.put(h, Section.SKILLS);
        for (String h : List.of("projects", "personal projects", "key projects", "selected projects", "side projects", "open source",
                "academic projects")) HEADINGS.put(h, Section.PROJECTS);
        for (String h : List.of("certifications", "certificates", "licenses and certifications", "licenses & certifications",
                "certifications and training", "training")) HEADINGS.put(h, Section.CERTIFICATIONS);
        for (String h : List.of("achievements", "awards", "honors", "honours", "awards and achievements", "accomplishments",
                "key achievements")) HEADINGS.put(h, Section.ACHIEVEMENTS);
        for (String h : List.of("languages", "interests", "hobbies", "publications", "volunteering", "volunteer experience",
                "references", "personal details", "declaration", "extracurricular activities")) HEADINGS.put(h, Section.OTHER);
    }

    private static final Pattern BULLET = Pattern.compile("^\\s*(?:[•●▪◦■□➢➤►‣∙·*–—-]|\\d{1,2}[.)])\\s+");
    private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern PHONE = Pattern.compile("(?<![\\w])(\\+?\\d[\\d ()-]{7,}\\d)(?![\\w])");
    private static final Pattern URL = Pattern.compile("(?i)\\b((?:https?://)?(?:www\\.)?(?:linkedin\\.com/in/|github\\.com/|gitlab\\.com/)[\\w./-]+|https?://[\\w.-]+\\.[a-z]{2,}[\\w./?=&%-]*)");
    private static final Pattern TITLE_WORDS = Pattern.compile("(?i)\\b(engineer|developer|manager|lead|architect|analyst|consultant|intern|scientist|designer|director|head|specialist|administrator|officer|associate|programmer|sde|vp|president|founder|cto|ceo|tester|qa|devops|sre|principal|staff)\\b");
    private static final Pattern DEGREE = Pattern.compile("(?i)\\b(B\\.?\\s?Tech|B\\.?E\\.?|B\\.?Sc\\.?|B\\.?S\\.?|B\\.?A\\.?|BCA|B\\.?Com|Bachelor(?:'s)?(?: of [A-Za-z ]+)?|M\\.?\\s?Tech|M\\.?E\\.?|M\\.?Sc\\.?|M\\.?S\\.?|MCA|MBA|Master(?:'s)?(?: of [A-Za-z ]+)?|Ph\\.?\\s?D\\.?|Doctorate|Diploma|Associate(?:'s)? Degree|High School|HSC|SSC|12th|10th)\\b");
    private static final Pattern INSTITUTION = Pattern.compile("(?i)\\b(University|College|Institute|School|Academy|IIT|NIT|IIIT|BITS|Polytechnic)\\b");
    private static final Pattern SEPARATORS = Pattern.compile("\\s+(?:\\||—|–|-|@|at)\\s+|\\s*\\|\\s*|\\t+|\\s{3,}|,\\s+");
    private static final Pattern STRONG_SEPARATORS = Pattern.compile("\\s+(?:\\||—|–|-|@|at)\\s+|\\s*\\|\\s*|\\t+|\\s{3,}");
    private static final Pattern LOCATION = Pattern.compile("(?i)^(remote|hybrid|on-?site|[A-Z][a-z]+(?:[ -][A-Z][a-z]+)?,\\s*[A-Z][A-Za-z ]+|[A-Z][a-z]+(?:[ -][A-Z][a-z]+)?\\s*\\((?:remote|hybrid)\\))$");
    private static final Pattern METRIC = Pattern.compile("\\d+(?:\\.\\d+)?\\s*(?:%|x\\b|ms\\b|k\\b|m\\b|\\+)|\\$\\s?\\d");

    private final SkillTaxonomy taxonomy;

    public ResumeTextParser(SkillTaxonomy taxonomy) {
        this.taxonomy = taxonomy;
    }

    public record ParseResult(Content content, Map<Section, String> sections, List<String> warnings) {}

    public ParseResult parse(String text, YearMonth now) {
        Map<Section, List<String>> sections = split(text);
        List<String> warnings = new ArrayList<>();
        Contact contact = contact(sections.getOrDefault(Section.HEADER, List.of()), text);
        List<Link> links = links(String.join("\n", sections.getOrDefault(Section.HEADER, List.of())));
        String summary = joinParagraph(sections.get(Section.SUMMARY));
        String headline = headline(sections.getOrDefault(Section.HEADER, List.of()), contact);
        List<Employment> employments = experience(sections.getOrDefault(Section.EXPERIENCE, List.of()), now);
        List<Education> educations = education(sections.getOrDefault(Section.EDUCATION, List.of()), now);
        List<ProfileSkill> skills = skills(sections.getOrDefault(Section.SKILLS, List.of()));
        List<Certification> certs = certifications(sections.getOrDefault(Section.CERTIFICATIONS, List.of()));
        List<Project> projects = projects(sections.getOrDefault(Section.PROJECTS, List.of()), now);

        if (!sections.containsKey(Section.EXPERIENCE)) warnings.add("no_experience_heading: No standard \"Experience\" heading was found. ATS rely on standard headings.");
        else if (employments.isEmpty()) warnings.add("experience_unparsed: Experience entries could not be identified; dates may be in an unusual format.");
        if (!sections.containsKey(Section.EDUCATION)) warnings.add("no_education_heading: No \"Education\" heading was found.");
        if (contact.email() == null) warnings.add("no_email: No email address was found.");

        Map<Section, String> joined = new EnumMap<>(Section.class);
        sections.forEach((k, v) -> joined.put(k, String.join("\n", v)));
        return new ParseResult(new Content(contact, headline, summary, links, null, null, null, employments, skills,
                educations, certs, projects, null), joined, warnings);
    }

    // ---------- sections

    static Map<Section, List<String>> split(String text) {
        Map<Section, List<String>> out = new LinkedHashMap<>();
        Section current = Section.HEADER;
        for (String raw : text.split("\n")) {
            String line = raw.strip();
            Optional<Section> h = heading(line);
            if (h.isPresent()) {
                current = h.get();
                out.computeIfAbsent(current, k -> new ArrayList<>());
                continue;
            }
            if (!line.isEmpty()) out.computeIfAbsent(current, k -> new ArrayList<>()).add(line);
        }
        return out;
    }

    static Optional<Section> heading(String line) {
        if (line.isEmpty() || line.length() > 45) return Optional.empty();
        String key = line.toLowerCase(Locale.ROOT).replaceAll("[:|•_=*#]", " ").replace("&", "and").replaceAll("\\s+", " ").strip();
        return Optional.ofNullable(HEADINGS.get(key));
    }

    // ---------- header / contact

    private Contact contact(List<String> header, String full) {
        Matcher em = EMAIL.matcher(full);
        String email = em.find() ? em.group() : null;
        String phone = null;
        for (String l : header) {
            Matcher pm = PHONE.matcher(l);
            if (pm.find() && pm.group(1).replaceAll("\\D", "").length() >= 8) { phone = pm.group(1).strip(); break; }
        }
        String name = null;
        for (String l : header) {
            if (EMAIL.matcher(l).find() || PHONE.matcher(l).find() || URL.matcher(l).find()) continue;
            String[] words = l.split("\\s+");
            if (words.length >= 2 && words.length <= 4 && l.matches("[\\p{L} .'-]+") && !TITLE_WORDS.matcher(l).find()) {
                name = toNameCase(l);
                break;
            }
        }
        String location = null;
        for (String l : header) {
            for (String part : l.split("\\s*[|•·]\\s*")) {
                if (LOCATION.matcher(part.strip()).matches() && !part.equals(name)) { location = part.strip(); break; }
            }
            if (location != null) break;
        }
        return new Contact(name, email, phone, location);
    }

    private static String toNameCase(String s) {
        if (!s.equals(s.toUpperCase(Locale.ROOT))) return s;
        StringBuilder sb = new StringBuilder();
        for (String w : s.toLowerCase(Locale.ROOT).split(" ")) {
            if (!w.isEmpty()) sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1)).append(' ');
        }
        return sb.toString().strip();
    }

    private static String headline(List<String> header, Contact c) {
        for (String l : header) {
            if (l.equals(c.fullName()) || EMAIL.matcher(l).find() || PHONE.matcher(l).find()) continue;
            if (TITLE_WORDS.matcher(l).find() && l.length() <= 120) return l;
        }
        return null;
    }

    private static List<Link> links(String text) {
        Set<String> seen = new LinkedHashSet<>();
        List<Link> out = new ArrayList<>();
        Matcher m = URL.matcher(text);
        while (m.find() && out.size() < 6) {
            String url = m.group(1).replaceAll("[.,)]+$", "");
            if (!url.startsWith("http")) url = "https://" + url;
            if (!seen.add(url.toLowerCase(Locale.ROOT))) continue;
            String kind = url.contains("linkedin.com") ? "linkedin" : url.contains("github.com") ? "github" : "portfolio";
            out.add(new Link(kind, url));
        }
        return out;
    }

    // ---------- experience

    private static final class EntryBuilder {
        final List<String> header = new ArrayList<>();
        final List<String> bullets = new ArrayList<>();
        final List<String> source = new ArrayList<>();
        DateRanges.Range range;
    }

    List<Employment> experience(List<String> lines, YearMonth now) {
        List<EntryBuilder> entries = new ArrayList<>();
        List<String> pending = new ArrayList<>();
        EntryBuilder cur = null;
        for (String line : lines) {
            boolean bullet = BULLET.matcher(line).find();
            Optional<DateRanges.Range> range = bullet ? Optional.empty() : DateRanges.find(line, now);
            if (bullet) {
                if (cur == null) { cur = new EntryBuilder(); entries.add(cur); cur.header.addAll(pending); cur.source.addAll(pending); }
                else if (!pending.isEmpty()) { cur.header.addAll(cur.bullets.isEmpty() ? pending : List.of()); }
                pending.clear();
                cur.bullets.add(BULLET.matcher(line).replaceFirst("").strip());
                cur.source.add(line);
            } else if (range.isPresent()) {
                String rest = (line.substring(0, range.get().matchStart()) + " " + line.substring(range.get().matchEnd()))
                        .replaceAll("^[\\s|,–—-]+|[\\s|,–—-]+$", "").strip();
                if (cur != null && cur.bullets.isEmpty() && cur.range == null) {
                    cur.header.addAll(pending);
                    if (!rest.isEmpty()) cur.header.add(rest);
                    cur.range = range.get();
                    cur.source.addAll(pending);
                    cur.source.add(line);
                } else {
                    cur = new EntryBuilder();
                    entries.add(cur);
                    cur.header.addAll(pending);
                    if (!rest.isEmpty()) cur.header.add(rest);
                    cur.range = range.get();
                    cur.source.addAll(pending);
                    cur.source.add(line);
                }
                pending.clear();
            } else if (cur != null && !cur.bullets.isEmpty() && isContinuation(line, cur.bullets.getLast())) {
                cur.bullets.set(cur.bullets.size() - 1, cur.bullets.getLast() + " " + line);
                cur.source.add(line);
            } else if (cur != null && cur.bullets.isEmpty() && cur.range != null && cur.header.size() < 3) {
                cur.header.add(line);
                cur.source.add(line);
            } else {
                pending.add(line);
            }
        }
        if (cur != null && !pending.isEmpty()) {
            if (cur.bullets.isEmpty()) cur.bullets.addAll(pending); else cur.bullets.addAll(pending);
            cur.source.addAll(pending);
        }
        List<Employment> out = new ArrayList<>();
        for (EntryBuilder e : entries) {
            if (e.range == null) continue; // no dates → not confidently an employment entry
            String[] tc = titleCompany(e.header);
            List<Achievement> achievements = e.bullets.stream()
                    .filter(b -> b.length() >= 3)
                    .map(b -> new Achievement(null, b.length() > 600 ? b.substring(0, 600) : b, kind(b), null,
                            Verification.IMPORTED_UNCONFIRMED, b))
                    .toList();
            out.add(new Employment(null, tc[1] == null ? "Unknown company" : tc[1], tc[0] == null ? "Unknown title" : tc[0],
                    tc[2], null, e.range.start(), e.range.end(), e.range.current(), null, achievements, null,
                    Verification.IMPORTED_UNCONFIRMED, String.join("\n", e.source)));
        }
        return out;
    }

    private static boolean isContinuation(String line, String lastBullet) {
        if (line.isEmpty()) return false;
        if (Character.isLowerCase(line.charAt(0))) return true;
        boolean lastEnded = lastBullet.endsWith(".") || lastBullet.endsWith(";");
        return !lastEnded && line.length() > 45 && !TITLE_WORDS.matcher(line).find();
    }

    /** Returns [title, company, location] from header lines. */
    static String[] titleCompany(List<String> header) {
        List<String> parts = new ArrayList<>();
        for (String h : header) {
            for (String p : STRONG_SEPARATORS.split(h)) {
                if (p.isBlank()) continue;
                if (LOCATION.matcher(p.strip()).matches()) parts.add(p.strip());
                else for (String q : p.split(",\\s+")) if (!q.isBlank()) parts.add(q.strip());
            }
        }
        String title = null, company = null, location = null;
        for (String p : parts) {
            if (location == null && LOCATION.matcher(p).matches()) { location = p; continue; }
            if (title == null && TITLE_WORDS.matcher(p).find()) { title = p; continue; }
            if (company == null) company = p;
        }
        if (title == null && parts.size() >= 2 && company != null) {
            for (String p : parts) if (!p.equals(company) && !p.equals(location)) { title = p; break; }
        }
        return new String[] {title, company, location};
    }

    private static AchievementKind kind(String text) {
        String t = text.toLowerCase(Locale.ROOT);
        if (t.matches(".*\\b(led|mentored|managed|coached|hired|supervised)\\b.*")) return AchievementKind.LEADERSHIP;
        if (t.matches(".*\\b(architected|designed|re-?architected)\\b.*")) return AchievementKind.ARCHITECTURE;
        if (METRIC.matcher(text).find()) return AchievementKind.ACHIEVEMENT;
        return AchievementKind.RESPONSIBILITY;
    }

    // ---------- education / skills / certifications / projects

    List<Education> education(List<String> lines, YearMonth now) {
        List<Education> out = new ArrayList<>();
        List<String> block = new ArrayList<>();
        for (String line : lines) {
            boolean starts = DEGREE.matcher(line).find() || INSTITUTION.matcher(line).find();
            boolean blockHasBoth = block.stream().anyMatch(l -> DEGREE.matcher(l).find()) && block.stream().anyMatch(l -> INSTITUTION.matcher(l).find());
            if (starts && !block.isEmpty() && (blockHasBoth || sameKind(block, line))) {
                toEducation(block, now).ifPresent(out::add);
                block = new ArrayList<>();
            }
            block.add(line);
        }
        if (!block.isEmpty()) toEducation(block, now).ifPresent(out::add);
        return out;
    }

    private static boolean sameKind(List<String> block, String line) {
        boolean lineDegree = DEGREE.matcher(line).find();
        return block.stream().anyMatch(l -> DEGREE.matcher(l).find() == lineDegree && INSTITUTION.matcher(l).find() == INSTITUTION.matcher(line).find());
    }

    private static Optional<Education> toEducation(List<String> block, YearMonth now) {
        String joined = String.join(" | ", block);
        String institution = null, degree = null, field = null;
        for (String l : block) {
            for (String part : SEPARATORS.split(l)) {
                if (institution == null && INSTITUTION.matcher(part).find()) institution = part.strip();
            }
            Matcher d = DEGREE.matcher(l);
            if (degree == null && d.find()) {
                degree = d.group(1).strip();
                String after = l.substring(d.end()).replaceFirst("^\\s*(?:in|of|,|-|–)\\s*", "");
                String f = SEPARATORS.split(after)[0].replaceAll("\\(?\\d{4}.*$", "").strip();
                if (!f.isEmpty() && f.length() < 80 && !INSTITUTION.matcher(f).find()) field = f;
            }
        }
        if (institution == null && degree == null) return Optional.empty();
        Optional<DateRanges.Range> r = DateRanges.find(joined, now);
        PartialDate start = r.map(DateRanges.Range::start).orElse(null);
        PartialDate end = r.map(DateRanges.Range::end).orElseGet(() -> DateRanges.lastYear(joined).orElse(null));
        return Optional.of(new Education(null, institution == null ? "Unknown institution" : institution, degree, field,
                start, end, null, Verification.IMPORTED_UNCONFIRMED, String.join("\n", block)));
    }

    List<ProfileSkill> skills(List<String> lines) {
        Set<String> seen = new LinkedHashSet<>();
        List<ProfileSkill> out = new ArrayList<>();
        for (String line : lines) {
            String body = BULLET.matcher(line).replaceFirst("");
            int colon = body.indexOf(':');
            if (colon > 0 && colon < 40) body = body.substring(colon + 1);
            for (String token : body.split("\\s*[,;|•·/]\\s*|\\s{2,}")) {
                String t = token.replaceAll("^[()\\s.-]+|[()\\s.]+$", "").strip();
                if (t.length() < 1 || t.length() > 40 || t.split("\\s+").length > 4) continue;
                String key = taxonomy.normalize(t).map(s -> s.id()).orElse(t.toLowerCase(Locale.ROOT));
                if (seen.add(key)) out.add(new ProfileSkill(t, null, null, Verification.IMPORTED_UNCONFIRMED));
            }
        }
        return out;
    }

    List<Certification> certifications(List<String> lines) {
        List<Certification> out = new ArrayList<>();
        for (String line : lines) {
            String body = BULLET.matcher(line).replaceFirst("").strip();
            if (body.length() < 4) continue;
            PartialDate year = DateRanges.lastYear(body).orElse(null);
            String name = body.replaceAll("[(,\\s–-]*((?:19|20)\\d{2})\\)?\\s*$", "").strip();
            String issuer = null;
            int comma = name.lastIndexOf(", ");
            if (comma > 0) {
                issuer = name.substring(comma + 2).strip();
                name = name.substring(0, comma).strip();
            } else {
                String[] parts = name.split("\\s*\\|\\s*|\\s+[—]\\s+", 2);
                if (parts.length == 2) { name = parts[0].strip(); issuer = parts[1].strip(); }
            }
            out.add(new Certification(null, name, issuer, year, null, null, null, Verification.IMPORTED_UNCONFIRMED, line));
        }
        return out;
    }

    List<Project> projects(List<String> lines, YearMonth now) {
        List<Project> out = new ArrayList<>();
        String name = null;
        List<String> hl = new ArrayList<>();
        List<String> src = new ArrayList<>();
        for (String line : lines) {
            if (BULLET.matcher(line).find()) {
                if (name == null) name = "Project";
                hl.add(BULLET.matcher(line).replaceFirst("").strip());
                src.add(line);
            } else if (name != null && hl.isEmpty() && line.length() > 60) {
                hl.add(line);
                src.add(line);
            } else {
                if (name != null) out.add(project(name, hl, src, now));
                name = line;
                hl = new ArrayList<>();
                src = new ArrayList<>(List.of(line));
            }
        }
        if (name != null) out.add(project(name, hl, src, now));
        return out;
    }

    private static Project project(String header, List<String> highlights, List<String> src, YearMonth now) {
        Optional<DateRanges.Range> r = DateRanges.find(header, now);
        String name = r.map(x -> header.substring(0, x.matchStart()) + header.substring(x.matchEnd())).orElse(header);
        name = URL.matcher(name).replaceAll("").replaceAll("[\\s|,–—-]+$", "").strip();
        Matcher um = URL.matcher(header);
        String repo = um.find() ? (um.group(1).startsWith("http") ? um.group(1) : "https://" + um.group(1)) : null;
        String[] np = name.split("\\s*[|–—]\\s*|\\s+-\\s+", 2);
        List<Achievement> hl = highlights.stream()
                .map(h -> new Achievement(null, h, kind(h), null, Verification.IMPORTED_UNCONFIRMED, h)).toList();
        return new Project(null, np[0].isBlank() ? "Project" : np[0], null, np.length > 1 ? np[1] : null,
                repo != null && !repo.contains("github.com") ? repo : null, repo != null && repo.contains("github.com") ? repo : null,
                r.map(DateRanges.Range::start).orElse(null), r.map(DateRanges.Range::end).orElse(null), hl, null,
                Verification.IMPORTED_UNCONFIRMED, String.join("\n", src));
    }

    private static String joinParagraph(List<String> lines) {
        if (lines == null || lines.isEmpty()) return null;
        String s = String.join(" ", lines).replaceAll("\\s+", " ").strip();
        return s.length() > 4000 ? s.substring(0, 4000) : s;
    }
}
