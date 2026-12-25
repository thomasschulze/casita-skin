// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.Season;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import java.util.TimeZone;

public final class YearClockTest {
    private static final long HOUR = 3_600_000L;
    private static long now;
    private static YearClock clock;

    public static void main(String[] args) {
        TimeZone before = TimeZone.getDefault();
        try {
            for (String zone : new String[] {"UTC", "Europe/Berlin", "Pacific/Kiritimati", "America/Los_Angeles"}) {
                TimeZone.setDefault(TimeZone.getTimeZone(zone));
                readsTheSeasonFromTheDate();
                readsTheDateAtMostOnceAnHour();
                nothingJumpsOverYearsMidnightsAndLeapDays();
                aWrongClockIsPutRightAtOnce();
            }
            countsTheLocalDay();
        } finally {
            TimeZone.setDefault(before);
        }
        System.out.println("YearClockTest passed");
    }

    private static void startAt(String iso) {
        now = SunReadingTest.at(iso);
        clock = new YearClock(() -> now);
    }

    static void readsTheSeasonFromTheDate() {
        String[] dates = {"2026-04-25T12:00:00Z", "2026-07-19T12:00:00Z", "2026-10-27T12:00:00Z", "2027-01-20T12:00:00Z", "2028-02-29T00:00:00Z", "2028-12-31T12:00:00Z"};
        Season[] north = {Season.SPRING, Season.SUMMER, Season.AUTUMN, Season.WINTER, Season.WINTER, Season.WINTER};
        Season[] south = {Season.AUTUMN, Season.WINTER, Season.SPRING, Season.SUMMER, Season.SUMMER, Season.SUMMER};
        for (int i = 0; i < dates.length; i++) {
            startAt(dates[i]);
            assert clock.timeOfYear(false).share(north[i]) > 0.999f && clock.timeOfYear(true).share(south[i]) > 0.999f : dates[i] + ": " + clock.timeOfYear(false) + ", in the south " + clock.timeOfYear(true);
        }
    }

    /** The day starts at midnight where the device stands, and the time of day counts too. */
    static void countsTheLocalDay() {
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Berlin"));
        startAt("2026-03-14T23:00:00Z");
        TimeOfYear midnight = clock.timeOfYear(false);
        assert midnight.equals(TimeOfYear.at(73)) : "midnight on 15 March in Berlin: " + midnight;
        startAt("2026-03-15T11:00:00Z");
        assert clock.timeOfYear(false).equals(TimeOfYear.at(73.5)) && clock.timeOfYear(true).equals(TimeOfYear.atInSouth(73.5)) : "and noon";
        startAt("2028-12-31T22:59:59Z");
        assert clock.timeOfYear(false).share(Season.WINTER) == 1 : "the 366th day of a leap year";
    }

    /** One object while the reading holds, so no frame makes any and the sky's colors are kept. */
    static void readsTheDateAtMostOnceAnHour() {
        startAt("2026-03-10T12:00:00Z");
        TimeOfYear north = clock.timeOfYear(false), south = clock.timeOfYear(true);
        now += HOUR - 1;
        assert clock.timeOfYear(false) == north && clock.timeOfYear(true) == south : "kept for an hour";
        now += 1;
        TimeOfYear next = clock.timeOfYear(false);
        assert next != north && next.share(Season.SPRING) > north.share(Season.SPRING) : "then a little more spring: " + next;
    }

    /** Five years hour by hour, 2028 with its leap day among them: no share moves by more than a quarter of a percentage point. */
    static void nothingJumpsOverYearsMidnightsAndLeapDays() {
        startAt("2025-12-30T00:00:00Z");
        TimeOfYear north = clock.timeOfYear(false), south = clock.timeOfYear(true);
        for (int hour = 0; hour < 5 * 366 * 24; hour++) {
            now += HOUR;
            TimeOfYear nextNorth = clock.timeOfYear(false), nextSouth = clock.timeOfYear(true);
            for (Season season : Season.values()) {
                // Where summer time ends or starts, an hour counts twice or not at all.
                assert Math.abs(nextNorth.share(season) - north.share(season)) <= 0.0045f && Math.abs(nextSouth.share(season) - south.share(season)) <= 0.0045f : season + " " + hour + " hours after 30 December 2025";
            }
            north = nextNorth;
            south = nextSouth;
        }
    }

    /** A device without a battery for its clock starts in 1970, in winter, until the network tells it the time. */
    static void aWrongClockIsPutRightAtOnce() {
        now = 0;
        clock = new YearClock(() -> now);
        assert clock.timeOfYear(false).share(Season.WINTER) == 1 : "winter in 1970: " + clock.timeOfYear(false);
        now = SunReadingTest.at("2026-07-19T12:00:00Z");
        assert clock.timeOfYear(false).share(Season.SUMMER) == 1 : "summer as soon as the clock is right";
        now = SunReadingTest.at("2025-10-27T12:00:00Z");
        assert clock.timeOfYear(false).share(Season.AUTUMN) == 1 : "and as soon as it is set back";
    }
}
