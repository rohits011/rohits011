package com.careerforge.shared.web;

/** Optimistic-locking helpers for If-Match / ETag headers carrying an integer version. */
public final class Versions {
    private Versions() {}

    public static Integer parseIfMatch(String ifMatch) {
        if (ifMatch == null || ifMatch.isBlank()) return null;
        String v = ifMatch.trim().replace("W/", "").replace("\"", "");
        try {
            return Integer.valueOf(v);
        } catch (NumberFormatException e) {
            throw ApiException.badRequest("invalid-if-match", "If-Match must contain the resource version.");
        }
    }

    public static String etag(int version) {
        return "\"" + version + "\"";
    }
}
