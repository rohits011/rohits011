package com.careerforge.documents.parse;

import com.careerforge.profile.PartialDate;
import java.time.YearMonth;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parses employment-style date ranges: "Jan 2020 – Present", "03/2019 - 11/2021", "2018 to 2020", "2020-01 – 2022-06". */
public final class DateRanges {
    private static final String MONTH = "(Jan(?:uary)?|Feb(?:ruary)?|Mar(?:ch)?|Apr(?:il)?|May|June?|July?|Aug(?:ust)?|Sep(?:t(?:ember)?)?|Oct(?:ober)?|Nov(?:ember)?|Dec(?:ember)?)\\.?";
    private static final String DATE = "(?:" + MONTH + "\\s*[',]?\\s*(\\d{4}|'\\d{2})"
            + "|(0?[1-9]|1[0-2])\\s*[/.-]\\s*(\\d{4})"
            + "|(\\d{4})\\s*[/.-]\\s*(0[1-9]|1[0-2]|[1-9])(?!\\d)"
            + "|((?:19|20)\\d{2}))";
    private static final String CURRENT = "(Present|Current(?:ly)?|Now|Today|Ongoing|Till\\s+date|To\\s+date|Date)";
    private static final Pattern RANGE = Pattern.compile("(?i)(?<![\\w/])" + DATE + "\\s*(?:-|–|—|~|to|until|till)\\s*(?:" + DATE + "|" + CURRENT + ")(?![\\w/])");
    private static final Map<String, Integer> MONTHS = Map.ofEntries(
            Map.entry("jan", 1), Map.entry("feb", 2), Map.entry("mar", 3), Map.entry("apr", 4), Map.entry("may", 5),
            Map.entry("jun", 6), Map.entry("jul", 7), Map.entry("aug", 8), Map.entry("sep", 9), Map.entry("oct", 10),
            Map.entry("nov", 11), Map.entry("dec", 12));
    private static final Pattern YEAR = Pattern.compile("(?<!\\d)((?:19|20)\\d{2})(?!\\d)");

    public record Range(PartialDate start, PartialDate end, boolean current, int matchStart, int matchEnd) {}

    private DateRanges() {}

    public static Optional<Range> find(String line, YearMonth now) {
        Matcher m = RANGE.matcher(line);
        while (m.find()) {
            try {
                PartialDate start = date(m, 1, now);
                boolean current = m.group(15) != null;
                PartialDate end = current ? null : date(m, 8, now);
                if (start == null || (!current && end == null)) continue;
                if (end != null && end.latest().isBefore(start.earliest())) continue;
                return Optional.of(new Range(start, end, current, m.start(), m.end()));
            } catch (IllegalArgumentException e) {
                // out-of-range year or month: not a date range
            }
        }
        return Optional.empty();
    }

    /** Groups: base+0 month name, +1 year after month, +2 numeric month, +3 year, +4 year, +5 month, +6 bare year. */
    private static PartialDate date(Matcher m, int base, YearMonth now) {
        if (m.group(base) != null) {
            int month = MONTHS.get(m.group(base).substring(0, 3).toLowerCase(Locale.ROOT));
            return new PartialDate(year(m.group(base + 1), now), month);
        }
        if (m.group(base + 2) != null) return new PartialDate(Integer.parseInt(m.group(base + 3)), Integer.parseInt(m.group(base + 2)));
        if (m.group(base + 4) != null) return new PartialDate(Integer.parseInt(m.group(base + 4)), Integer.parseInt(m.group(base + 5)));
        if (m.group(base + 6) != null) return new PartialDate(Integer.parseInt(m.group(base + 6)), null);
        return null;
    }

    private static int year(String y, YearMonth now) {
        if (y.startsWith("'")) {
            int two = Integer.parseInt(y.substring(1));
            int century = 2000 + two > now.getYear() + 1 ? 1900 : 2000;
            return century + two;
        }
        return Integer.parseInt(y);
    }

    /** Last plausible year in a line (e.g. graduation year), used for education and certifications. */
    public static Optional<PartialDate> lastYear(String line) {
        Matcher m = YEAR.matcher(line);
        String last = null;
        while (m.find()) last = m.group(1);
        return Optional.ofNullable(last).map(y -> new PartialDate(Integer.parseInt(y), null));
    }
}
