// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import java.util.OptionalLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the times Home Assistant and Kiosk Satellite write, ISO 8601 with a date, a time and a UTC offset, such as
 * 2026-12-19T06:31:08+00:00 or 2026-12-18T07:11:20.123Z. It needs neither java.time nor the device's time zone, so it
 * reads the same on every Android version.
 */
final class IsoInstant {
    private static final Pattern FORMAT = Pattern.compile(
            "(\\d{4})-(\\d{2})-(\\d{2})[T ](\\d{2}):(\\d{2})(?::(\\d{2})(?:[.,](\\d+))?)?(Z|z|[+-]\\d{2}(?::?\\d{2})?)");
    private static final long MS_PER_MINUTE = 60_000L, MS_PER_DAY = 86_400_000L;

    private IsoInstant() {}

    /** {@code text} in milliseconds since 1970 UTC, or empty if it is no such time. */
    static OptionalLong parse(Object text) {
        if (!(text instanceof String)) return OptionalLong.empty();
        Matcher m = FORMAT.matcher(((String) text).trim());
        if (!m.matches()) return OptionalLong.empty();
        int year = Integer.parseInt(m.group(1)), month = Integer.parseInt(m.group(2)), day = Integer.parseInt(m.group(3));
        int hour = Integer.parseInt(m.group(4)), minute = Integer.parseInt(m.group(5));
        int second = m.group(6) == null ? 0 : Integer.parseInt(m.group(6));
        if (month < 1 || month > 12 || day < 1 || day > 31 || hour > 23 || minute > 59 || second > 60) return OptionalLong.empty();
        long millis = daysFromEpoch(year, month, day) * MS_PER_DAY + ((hour * 60L + minute) * 60 + second) * 1000 + millisOf(m.group(7));
        return OptionalLong.of(millis - offsetMinutes(m.group(8)) * MS_PER_MINUTE);
    }

    /** The fraction of a second, to the millisecond. */
    private static long millisOf(String fraction) {
        if (fraction == null) return 0;
        String three = (fraction + "00").substring(0, 3);
        return Long.parseLong(three);
    }

    private static long offsetMinutes(String zone) {
        if (zone.equalsIgnoreCase("Z")) return 0;
        String digits = zone.substring(1).replace(":", "");
        long minutes = Long.parseLong(digits.substring(0, 2)) * 60 + (digits.length() > 2 ? Long.parseLong(digits.substring(2)) : 0);
        return zone.charAt(0) == '-' ? -minutes : minutes;
    }

    /** Days from 1970-01-01 to the given date of the proleptic Gregorian calendar (Howard Hinnant's days_from_civil). */
    static long daysFromEpoch(long year, int month, int day) {
        long y = month <= 2 ? year - 1 : year;
        long era = Math.floorDiv(y, 400);
        long yearOfEra = y - era * 400;
        long dayOfYear = (153 * (month + (month > 2 ? -3 : 9)) + 2) / 5 + day - 1;
        long dayOfEra = yearOfEra * 365 + yearOfEra / 4 - yearOfEra / 100 + dayOfYear;
        return era * 146_097 + dayOfEra - 719_468;
    }
}
