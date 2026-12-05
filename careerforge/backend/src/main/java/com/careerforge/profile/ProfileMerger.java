package com.careerforge.profile;

import com.careerforge.profile.ProfileModel.Content;
import com.careerforge.profile.ProfileModel.Contact;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;

/**
 * Merges an imported draft into an existing profile without overwriting anything the user already has:
 * empty contact fields are filled, and list items are appended only when no item with the same identity
 * (e.g. company + title + start) exists. Existing facts are never modified or removed.
 */
public final class ProfileMerger {
    private ProfileMerger() {}

    public record Result(Content content, int added, int skippedDuplicates) {}

    public static Result merge(Content existing, Content imported) {
        int[] counts = new int[2];
        Contact a = existing.contact(), b = imported.contact();
        Contact contact = new Contact(first(a.fullName(), b.fullName()), first(a.email(), b.email()),
                first(a.phone(), b.phone()), first(a.location(), b.location()));
        Content merged = new Content(contact,
                first(existing.headline(), imported.headline()),
                first(existing.summary(), imported.summary()),
                append(existing.links(), imported.links(), l -> norm(l.url()), counts),
                existing.preferredIndustries(), existing.preferredLocations(), existing.targetTitles(),
                append(existing.employments(), imported.employments(),
                        e -> norm(e.company()) + "|" + norm(e.title()) + "|" + e.start(), counts),
                appendAny(existing.skills(), imported.skills(), s -> s.skillId() == null
                        ? List.of("n:" + norm(s.name())) : List.of("n:" + norm(s.name()), "id:" + s.skillId()), counts),
                append(existing.educations(), imported.educations(),
                        e -> norm(e.institution()) + "|" + norm(e.degree()), counts),
                append(existing.certifications(), imported.certifications(), c -> norm(c.name()), counts),
                append(existing.projects(), imported.projects(), p -> norm(p.name()), counts),
                existing.tracks());
        return new Result(merged, counts[0], counts[1]);
    }

    private static <T> List<T> append(List<T> existing, List<T> incoming, Function<T, String> key, int[] counts) {
        List<T> out = new ArrayList<>(existing);
        Set<String> keys = new HashSet<>();
        for (T t : existing) keys.add(key.apply(t));
        for (T t : incoming) {
            if (keys.add(key.apply(t))) {
                out.add(t);
                counts[0]++;
            } else {
                counts[1]++;
            }
        }
        return out;
    }

    /** Like {@link #append} but an item is a duplicate when any of its keys matches (e.g. name or taxonomy id). */
    private static <T> List<T> appendAny(List<T> existing, List<T> incoming, Function<T, List<String>> keys, int[] counts) {
        List<T> out = new ArrayList<>(existing);
        Set<String> seen = new HashSet<>();
        for (T t : existing) seen.addAll(keys.apply(t));
        for (T t : incoming) {
            List<String> k = keys.apply(t);
            if (k.stream().noneMatch(seen::contains)) {
                out.add(t);
                seen.addAll(k);
                counts[0]++;
            } else {
                counts[1]++;
            }
        }
        return out;
    }

    private static String first(String a, String b) {
        return a != null && !a.isBlank() ? a : b;
    }

    private static String norm(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", " ").strip();
    }
}
