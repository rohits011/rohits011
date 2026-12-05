package com.careerforge.taxonomy;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * Deterministic skill normalisation and matching. Never uses an LLM.
 *
 * <p>Matching rules: aliases are word-bounded (so "Java" does not match "JavaScript", "C" does not match "C++"/"C#"),
 * longest match wins on overlap ("React Native" beats "React"), case-sensitive rules protect common English words,
 * and CONTEXT rules require a nearby unambiguous skill or a skills-list context.
 */
@Component
public class SkillTaxonomy {
    public static final String VERSION = "skills-v1";
    private static final int CONTEXT_WINDOW = 80;
    // Characters that may not touch a match: letters, digits, '_', '+', '#'. A '.' may follow only if not followed by a word char.
    private static final String LEFT = "(?<![\\p{L}\\p{N}_+#.@/])";
    private static final String RIGHT = "(?![\\p{L}\\p{N}_+#]|\\.[\\p{L}\\p{N}])";

    private final Map<String, Skill> byId = new LinkedHashMap<>();
    private final Map<String, String> aliasIndex = new HashMap<>();
    private final List<CompiledAlias> compiled = new ArrayList<>();

    private record CompiledAlias(Skill skill, String alias, Pattern pattern) {}

    public SkillTaxonomy() {
        this("taxonomy/skills-v1.txt");
    }

    SkillTaxonomy(String resource) {
        try (var in = new BufferedReader(new InputStreamReader(new ClassPathResource(resource).getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue;
                add(parse(line));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load taxonomy " + resource, e);
        }
        compiled.sort(Comparator.comparingInt((CompiledAlias c) -> c.alias.length()).reversed());
    }

    private static Skill parse(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 6) throw new IllegalStateException("Bad taxonomy line: " + line);
        Skill.MatchRule rule = switch (p[3].trim()) {
            case "" -> Skill.MatchRule.DEFAULT;
            case "cs" -> Skill.MatchRule.CASE_SENSITIVE;
            case "ctx" -> Skill.MatchRule.CONTEXT;
            default -> throw new IllegalStateException("Bad rule in: " + line);
        };
        return new Skill(p[0].trim(), p[1].trim(), p[2].trim(), rule, split(p[4]), split(p[5]));
    }

    private static List<String> split(String s) {
        return s.isBlank() ? List.of() : Arrays.stream(s.split(";")).map(String::trim).filter(x -> !x.isEmpty()).toList();
    }

    private void add(Skill s) {
        if (byId.putIfAbsent(s.id(), s) != null) throw new IllegalStateException("Duplicate skill id " + s.id());
        Set<String> aliases = new LinkedHashSet<>();
        aliases.add(s.name());
        aliases.addAll(s.aliases());
        for (String a : aliases) {
            aliasIndex.putIfAbsent(key(a), s.id());
            int flags = s.rule() == Skill.MatchRule.DEFAULT ? Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE : 0;
            compiled.add(new CompiledAlias(s, a, Pattern.compile(LEFT + Pattern.quote(a) + RIGHT, flags)));
        }
    }

    static String key(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }

    public Optional<Skill> byId(String id) {
        return Optional.ofNullable(byId.get(id));
    }

    public Collection<Skill> all() {
        return byId.values();
    }

    /** Exact alias lookup for a user-entered skill name ("k8s" → kubernetes). */
    public Optional<Skill> normalize(String rawName) {
        if (rawName == null) return Optional.empty();
        String id = aliasIndex.get(key(rawName));
        return Optional.ofNullable(id).map(byId::get);
    }

    /**
     * Finds skill mentions in free text.
     *
     * @param listContext true when the text is a skills list (e.g. a "Skills" section), which satisfies CONTEXT rules.
     */
    public List<SkillMention> find(String text, boolean listContext) {
        if (text == null || text.isBlank()) return List.of();
        List<SkillMention> candidates = new ArrayList<>();
        List<SkillMention> contextual = new ArrayList<>();
        boolean[] taken = new boolean[text.length()];
        for (CompiledAlias ca : compiled) { // longest aliases first
            Matcher m = ca.pattern.matcher(text);
            while (m.find()) {
                if (overlaps(taken, m.start(), m.end())) continue;
                if (rejectedByFollowing(text, m.end(), ca.skill.rejectFollowing())) continue;
                SkillMention mention = new SkillMention(ca.skill.id(), m.group(), m.start(), m.end());
                if (ca.skill.rule() == Skill.MatchRule.CONTEXT && !listContext) {
                    contextual.add(mention);
                } else {
                    candidates.add(mention);
                }
                mark(taken, m.start(), m.end());
            }
        }
        for (SkillMention c : contextual) {
            boolean supported = candidates.stream().anyMatch(o -> Math.abs(o.start() - c.start()) <= CONTEXT_WINDOW
                    && byId.get(o.skillId()).rule() != Skill.MatchRule.CONTEXT);
            if (supported) candidates.add(c);
        }
        candidates.sort(Comparator.comparingInt(SkillMention::start));
        return List.copyOf(candidates);
    }

    /** Distinct skill ids in order of first appearance. */
    public List<String> skillIds(String text, boolean listContext) {
        return find(text, listContext).stream().map(SkillMention::skillId).distinct().toList();
    }

    private static boolean rejectedByFollowing(String text, int end, List<String> rejects) {
        if (rejects.isEmpty()) return false;
        String rest = text.substring(end, Math.min(text.length(), end + 24));
        String trimmed = rest.stripLeading();
        for (String r : rejects) {
            boolean punct = !Character.isLetterOrDigit(r.charAt(0));
            String target = punct ? rest : trimmed;
            if (target.regionMatches(true, 0, r, 0, r.length())) {
                int after = r.length();
                if (punct || after >= target.length() || !Character.isLetterOrDigit(target.charAt(after))) return true;
            }
        }
        return false;
    }

    private static boolean overlaps(boolean[] taken, int s, int e) {
        for (int i = s; i < e; i++) if (taken[i]) return true;
        return false;
    }

    private static void mark(boolean[] taken, int s, int e) {
        for (int i = s; i < e; i++) taken[i] = true;
    }
}
