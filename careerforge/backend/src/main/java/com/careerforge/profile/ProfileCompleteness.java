package com.careerforge.profile;

import com.careerforge.profile.ProfileModel.Content;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Deterministic profile completeness score shown on the dashboard. */
public final class ProfileCompleteness {
    private static final Pattern METRIC = Pattern.compile("\\d");

    public record Result(int percent, List<String> missing, int unconfirmedFacts) {}

    private ProfileCompleteness() {}

    public static Result of(Content c) {
        int score = 0;
        List<String> missing = new ArrayList<>();
        if (c.contact().fullName() != null && c.contact().email() != null) score += 10; else missing.add("Contact name and email");
        if (c.headline() != null) score += 10; else missing.add("Professional headline");
        if (c.summary() != null) score += 10; else missing.add("Career summary");
        if (!c.employments().isEmpty()) score += 20; else missing.add("Employment history");
        long rolesWithMetrics = c.employments().stream()
                .filter(e -> e.achievements().stream().anyMatch(a -> METRIC.matcher(a.text()).find())).count();
        if (!c.employments().isEmpty() && rolesWithMetrics == c.employments().size()) score += 15;
        else if (!c.employments().isEmpty()) missing.add("Quantified achievements for " + (c.employments().size() - rolesWithMetrics) + " role(s)");
        if (c.skills().size() >= 5) score += 15; else missing.add("At least 5 skills");
        if (!c.educations().isEmpty()) score += 10; else missing.add("Education");
        if (!c.links().isEmpty()) score += 5; else missing.add("GitHub, LinkedIn or portfolio link");
        if (!c.certifications().isEmpty() || !c.projects().isEmpty()) score += 5; else missing.add("Projects or certifications");
        int unconfirmed = 0;
        for (var e : c.employments()) {
            if (e.verification() == ProfileModel.Verification.IMPORTED_UNCONFIRMED) unconfirmed++;
            for (var a : e.achievements()) if (a.verification() == ProfileModel.Verification.IMPORTED_UNCONFIRMED) unconfirmed++;
        }
        for (var ed : c.educations()) if (ed.verification() == ProfileModel.Verification.IMPORTED_UNCONFIRMED) unconfirmed++;
        for (var p : c.projects()) if (p.verification() == ProfileModel.Verification.IMPORTED_UNCONFIRMED) unconfirmed++;
        for (var ce : c.certifications()) if (ce.verification() == ProfileModel.Verification.IMPORTED_UNCONFIRMED) unconfirmed++;
        if (unconfirmed > 0) missing.add(unconfirmed + " imported item(s) awaiting your confirmation");
        return new Result(score, missing, unconfirmed);
    }
}
