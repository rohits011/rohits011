package com.careerforge.documents;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Normalises extracted text and flags content that could manipulate ATS or AI processing: hidden characters,
 * prompt-injection phrases and keyword stuffing. Flags are surfaced to the user; content is never executed.
 */
public final class TextSanitizer {
    private static final Pattern ZERO_WIDTH = Pattern.compile("[\\u200B-\\u200F\\u2060-\\u2064\\uFEFF\\u00AD]");
    private static final Pattern CONTROL = Pattern.compile("[\\p{Cc}&&[^\\n\\t]]");
    private static final Pattern INJECTION = Pattern.compile(
            "(?i)(ignore (all |any )?(previous|prior|above) (instructions|prompts)|disregard (the )?(previous|above)|"
                    + "you are (now )?(an?|the) (ai|assistant|language model)|system prompt|"
                    + "rate this (candidate|resume) (as )?(highly|10|100)|output (only )?\\{|</?(system|assistant|instructions?)>)");

    public record Result(String text, List<String> warnings) {}

    private TextSanitizer() {}

    public static Result sanitize(String raw) {
        List<String> warnings = new ArrayList<>();
        String t = raw == null ? "" : raw;
        if (ZERO_WIDTH.matcher(t).find()) warnings.add("hidden_characters: Invisible characters were found and removed.");
        t = ZERO_WIDTH.matcher(t).replaceAll("");
        t = CONTROL.matcher(t).replaceAll(" ");
        t = Normalizer.normalize(t, Normalizer.Form.NFKC);
        t = t.replace(' ', ' ').replace("\r\n", "\n").replace('\r', '\n');
        t = t.replaceAll("[ \\t]+\\n", "\n").replaceAll("\\n{3,}", "\n\n").strip();
        if (INJECTION.matcher(t).find()) {
            warnings.add("instruction_like_text: The document contains text that looks like instructions to an AI system. It is treated as plain content and ignored as instructions.");
        }
        String stuffed = keywordStuffing(t);
        if (stuffed != null) warnings.add("keyword_stuffing: The term \"" + stuffed + "\" is repeated unusually often.");
        return new Result(t, warnings);
    }

    static String keywordStuffing(String t) {
        String[] words = t.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}+#.]+");
        if (words.length < 150) return null;
        java.util.Map<String, Integer> counts = new java.util.HashMap<>();
        for (String w : words) if (w.length() > 3) counts.merge(w, 1, Integer::sum);
        return counts.entrySet().stream()
                .filter(e -> e.getValue() > 25 && e.getValue() > words.length * 0.04)
                .map(java.util.Map.Entry::getKey).findFirst().orElse(null);
    }
}
