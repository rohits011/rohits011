package com.careerforge.resume;

import com.careerforge.taxonomy.SkillTaxonomy;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Rejects AI-written text that introduces facts the user never stated. A line passes only if it cites known facts
 * and every number, technology and proper name in it can be found in those facts (or the employment they belong to).
 */
@org.springframework.stereotype.Component
public final class FactGuard {

    /** What a cited fact allows: its own text, the context it belongs to, and the skills linked to it. */
    public record FactContext(String text, String context, Set<String> skillIds) {}

    public record Verdict(boolean ok, List<String> violations) {}

    private static final Pattern NUMBER = Pattern.compile(
            "(?i)([$€£₹])?\\s?(\\d+(?:[.,]\\d+)*)\\s?(%|percent|x|×|ms|milliseconds?|s|sec|seconds?|k|m|mm|bn|b|million|billion|thousand|lakh|crore|\\+)?(?![\\p{L}\\d])");
    private static final Pattern WORD = Pattern.compile("\\b[\\p{Lu}][\\p{L}\\p{N}&.+#-]*[\\p{L}\\p{N}+#]|\\b[\\p{Lu}]\\b");
    private static final Map<String, Integer> WORD_NUMBERS = Map.ofEntries(
            Map.entry("one", 1), Map.entry("two", 2), Map.entry("three", 3), Map.entry("four", 4), Map.entry("five", 5),
            Map.entry("six", 6), Map.entry("seven", 7), Map.entry("eight", 8), Map.entry("nine", 9), Map.entry("ten", 10),
            Map.entry("eleven", 11), Map.entry("twelve", 12), Map.entry("fifteen", 15), Map.entry("twenty", 20),
            Map.entry("dozen", 12), Map.entry("hundred", 100));
    /** Capitalised words that never name an organisation or product on their own. */
    private static final Set<String> GENERIC = Set.of("api", "apis", "ui", "ux", "ci", "cd", "ci/cd", "sla", "slas", "kpi",
            "kpis", "okr", "okrs", "b2b", "b2c", "saas", "paas", "rest", "restful", "etl", "qa", "poc", "mvp", "sdk", "cli",
            "p95", "p99", "p50", "roi", "i", "a", "an", "the", "and", "end-to-end", "q1", "q2", "q3", "q4", "it", "hr",
            "ceo", "cto", "vp", "pm", "pr", "prs", "sre", "oncall", "on-call", "24/7", "us", "eu", "uk", "apac");

    private final SkillTaxonomy taxonomy;

    public FactGuard(SkillTaxonomy taxonomy) {
        this.taxonomy = taxonomy;
    }

    /**
     * @param text      the AI-written line
     * @param cited     contexts of the facts the line cites (must be non-empty)
     * @param extraAllowedText text that may additionally be referenced (e.g. the profile's skills list for a summary)
     */
    public Verdict check(String text, List<FactContext> cited, String extraAllowedText) {
        List<String> v = new ArrayList<>();
        if (cited.isEmpty()) {
            return new Verdict(false, List.of("cites no profile facts"));
        }
        StringBuilder allowedSb = new StringBuilder();
        Set<String> allowedSkills = new HashSet<>();
        for (FactContext f : cited) {
            allowedSb.append(f.text()).append('\n').append(f.context() == null ? "" : f.context()).append('\n');
            allowedSkills.addAll(f.skillIds());
        }
        if (extraAllowedText != null) allowedSb.append(extraAllowedText);
        String allowed = allowedSb.toString();
        allowedSkills.addAll(taxonomy.skillIds(allowed, true));

        Set<BigDecimal> allowedNumbers = new HashSet<>();
        numbers(allowed).forEach(m -> allowedNumbers.addAll(m.values()));
        for (Mention n : numbers(text)) {
            if (n.values().stream().noneMatch(allowedNumbers::contains)) v.add("number \"" + n.raw() + "\" is not in the cited facts");
        }
        for (String skill : taxonomy.skillIds(text, false)) {
            if (!allowedSkills.contains(skill)) {
                v.add("technology \"" + taxonomy.byId(skill).map(s -> s.name()).orElse(skill) + "\" is not in the cited facts");
            }
        }
        String allowedLower = allowed.toLowerCase(Locale.ROOT);
        Matcher m = WORD.matcher(text);
        while (m.find()) {
            String w = m.group();
            if (m.start() == 0 || sentenceStart(text, m.start())) continue;
            String lw = w.toLowerCase(Locale.ROOT);
            if (GENERIC.contains(lw) || containsWord(allowedLower, lw) || lw.matches("[\\d.,%+x]+")) continue;
            if (!taxonomy.find(w, false).isEmpty()) continue; // a technology: handled by the skill check
            v.add("name \"" + w + "\" is not in the cited facts");
        }
        return new Verdict(v.isEmpty(), v);
    }

    private static boolean containsWord(String haystackLower, String wordLower) {
        return Pattern.compile("(?<![\\p{L}\\p{N}])" + Pattern.quote(wordLower) + "(?![\\p{L}\\p{N}])").matcher(haystackLower).find();
    }

    private static boolean sentenceStart(String s, int at) {
        int i = at - 1;
        while (i >= 0 && Character.isWhitespace(s.charAt(i))) i--;
        return i < 0 || ".!?:;•-–—(\"".indexOf(s.charAt(i)) >= 0;
    }

    /** One number as written, with its equivalent canonical values (200ms ≡ 0.2s, 2M ≡ 2,000,000, 1.2k ≡ 1200). */
    record Mention(String raw, Set<BigDecimal> values) {}

    static List<Mention> numbers(String s) {
        List<Mention> out = new ArrayList<>();
        Matcher m = NUMBER.matcher(s);
        while (m.find()) {
            String raw = m.group(2);
            String digits = raw.matches("\\d{1,3}(,\\d{3})+(\\.\\d+)?") ? raw.replace(",", "") : raw.replace(',', '.');
            BigDecimal v;
            try {
                v = new BigDecimal(digits);
            } catch (NumberFormatException e) {
                continue;
            }
            String unit = m.group(3) == null ? "" : m.group(3).toLowerCase(Locale.ROOT);
            Set<BigDecimal> values = new HashSet<>();
            values.add(norm(v));
            switch (unit) {
                case "ms", "millisecond", "milliseconds" -> values.add(norm(v.movePointLeft(3)));   // as seconds
                case "s", "sec", "second", "seconds" -> values.add(norm(v.movePointRight(3)));      // as ms
                case "k", "thousand" -> values.add(norm(v.movePointRight(3)));
                case "m", "mm", "million" -> values.add(norm(v.movePointRight(6)));
                case "b", "bn", "billion" -> values.add(norm(v.movePointRight(9)));
                case "lakh" -> values.add(norm(v.movePointRight(5)));
                case "crore" -> values.add(norm(v.movePointRight(7)));
                default -> { }
            }
            out.add(new Mention(m.group().strip(), values));
        }
        Matcher w = Pattern.compile("(?i)\\b(" + String.join("|", WORD_NUMBERS.keySet()) + ")\\b").matcher(s);
        while (w.find()) {
            out.add(new Mention(w.group(), Set.of(norm(BigDecimal.valueOf(WORD_NUMBERS.get(w.group(1).toLowerCase(Locale.ROOT)))))));
        }
        return out;
    }

    private static BigDecimal norm(BigDecimal v) {
        return v.stripTrailingZeros();
    }
}
