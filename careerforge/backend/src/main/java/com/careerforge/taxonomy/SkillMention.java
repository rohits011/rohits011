package com.careerforge.taxonomy;

/** A taxonomy skill found in text, with its character span in the original string. */
public record SkillMention(String skillId, String matchedText, int start, int end) {}
