package com.careerforge.profile;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.time.YearMonth;
import java.util.regex.Pattern;

/**
 * A date with month or year precision, serialised as "2021-03" or "2021".
 * Year-only dates are handled conservatively by the experience calculator.
 */
public record PartialDate(int year, Integer month) implements Comparable<PartialDate> {
    private static final Pattern FORMAT = Pattern.compile("(\\d{4})(?:-(\\d{2}))?");

    public PartialDate {
        if (year < 1950 || year > 2100) throw new IllegalArgumentException("year out of range: " + year);
        if (month != null && (month < 1 || month > 12)) throw new IllegalArgumentException("month out of range: " + month);
    }

    @JsonCreator
    public static PartialDate parse(String value) {
        if (value == null || value.isBlank()) return null;
        var m = FORMAT.matcher(value.trim());
        if (!m.matches()) throw new IllegalArgumentException("Expected YYYY or YYYY-MM, got: " + value);
        return new PartialDate(Integer.parseInt(m.group(1)), m.group(2) == null ? null : Integer.parseInt(m.group(2)));
    }

    public static PartialDate of(YearMonth ym) {
        return new PartialDate(ym.getYear(), ym.getMonthValue());
    }

    public boolean hasMonth() {
        return month != null;
    }

    /** Earliest month this date could denote. */
    public YearMonth earliest() {
        return YearMonth.of(year, month == null ? 1 : month);
    }

    /** Latest month this date could denote. */
    public YearMonth latest() {
        return YearMonth.of(year, month == null ? 12 : month);
    }

    @Override
    public int compareTo(PartialDate o) {
        return earliest().compareTo(o.earliest());
    }

    @JsonValue
    @Override
    public String toString() {
        return month == null ? Integer.toString(year) : "%04d-%02d".formatted(year, month);
    }
}
