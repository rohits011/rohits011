package com.careerforge.resume;

import java.util.List;

/** Wire shape of {@code prompts/schemas/resume-polish.v1.json}. */
public record PolishResult(Summary summary, List<Bullet> bullets) {
    public PolishResult {
        bullets = bullets == null ? List.of() : bullets;
    }

    public record Summary(String text, List<String> factIds) {}

    public record Bullet(List<String> factIds, String text) {}
}
