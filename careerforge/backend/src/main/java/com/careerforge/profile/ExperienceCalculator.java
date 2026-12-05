package com.careerforge.profile;

import com.careerforge.profile.ProfileModel.Content;
import com.careerforge.profile.ProfileModel.Employment;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Deterministic experience arithmetic. Month-inclusive intervals (Jan–Dec of one year = 12 months), overlapping
 * roles are merged (no double counting), internships are reported separately, and year-only dates are interpreted
 * conservatively (start → December, end → January) and flagged as approximate.
 */
public final class ExperienceCalculator {

    public record Interval(YearMonth start, YearMonth end) {
        long months() {
            return ChronoUnit.MONTHS.between(start, end) + 1;
        }
    }

    public record SkillExperience(String skillId, long months, YearMonth firstUsed, YearMonth lastUsed) {}

    public record Summary(long totalMonths, long internshipMonths, boolean approximate,
                          Map<String, SkillExperience> bySkill) {
        public double totalYears() {
            return Math.round(totalMonths / 12.0 * 10) / 10.0;
        }
    }

    private ExperienceCalculator() {}

    public static Summary compute(Content content, YearMonth now) {
        List<Interval> professional = new ArrayList<>();
        List<Interval> internships = new ArrayList<>();
        Map<String, List<Interval>> perSkill = new TreeMap<>();
        boolean approximate = false;
        for (Employment e : content.employments()) {
            Interval iv = interval(e, now);
            if (iv == null) continue;
            approximate |= !e.start().hasMonth() || (e.end() != null && !e.end().hasMonth());
            boolean intern = "internship".equals(e.employmentType());
            (intern ? internships : professional).add(iv);
            if (intern) continue;
            for (String skill : skillsOf(e)) perSkill.computeIfAbsent(skill, k -> new ArrayList<>()).add(iv);
        }
        Map<String, SkillExperience> bySkill = new TreeMap<>();
        perSkill.forEach((skill, ivs) -> {
            List<Interval> merged = merge(ivs);
            bySkill.put(skill, new SkillExperience(skill, sum(merged), merged.getFirst().start(), merged.getLast().end()));
        });
        return new Summary(sum(merge(professional)), sum(merge(internships)), approximate, bySkill);
    }

    static Interval interval(Employment e, YearMonth now) {
        if (e.start() == null) return null;
        YearMonth start = e.start().hasMonth() ? e.start().earliest() : e.start().latest();
        YearMonth end;
        if (e.current()) end = now;
        else if (e.end() == null) end = start; // unknown end: count only the start month
        else end = e.end().hasMonth() ? e.end().latest() : e.end().earliest();
        if (end.isAfter(now)) end = now;
        if (start.isAfter(now)) return null;
        if (end.isBefore(start)) end = start;
        return new Interval(start, end);
    }

    static List<Interval> merge(List<Interval> in) {
        List<Interval> sorted = new ArrayList<>(in);
        sorted.sort(Comparator.comparing(Interval::start));
        List<Interval> out = new ArrayList<>();
        for (Interval iv : sorted) {
            if (!out.isEmpty() && !iv.start().isAfter(out.getLast().end())) {
                Interval last = out.removeLast();
                out.add(new Interval(last.start(), last.end().isAfter(iv.end()) ? last.end() : iv.end()));
            } else {
                out.add(iv);
            }
        }
        return out;
    }

    private static long sum(List<Interval> ivs) {
        return ivs.stream().mapToLong(Interval::months).sum();
    }

    private static Set<String> skillsOf(Employment e) {
        Set<String> s = new LinkedHashSet<>(e.skillIds());
        e.achievements().forEach(a -> s.addAll(a.skillIds()));
        return s;
    }
}
