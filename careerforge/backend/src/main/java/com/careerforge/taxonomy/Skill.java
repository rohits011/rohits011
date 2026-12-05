package com.careerforge.taxonomy;

import java.util.List;

public record Skill(String id, String name, String category, MatchRule rule, List<String> aliases,
                   List<String> rejectFollowing) {

    public enum MatchRule {
        /** Case-insensitive, word-bounded. */
        DEFAULT,
        /** Case-sensitive (e.g. "React" vs "react to incidents"). */
        CASE_SENSITIVE,
        /** Case-sensitive and only accepted near another skill or inside a skills list (e.g. Go, R, C, Swift). */
        CONTEXT
    }

    public boolean isSoft() {
        return "soft".equals(category) || "leadership".equals(category);
    }
}
