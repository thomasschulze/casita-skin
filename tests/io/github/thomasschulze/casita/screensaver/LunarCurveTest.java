// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import static io.github.thomasschulze.casita.screensaver.SunReadingTest.at;

import io.github.thomasschulze.casita.animation.MoonPhase;

/** The moon's phase by the clock, against the phase times of the US Naval Observatory, in UT. */
public final class LunarCurveTest {
    private static final long HOUR_MS = 3_600_000L;
    /**
     * Elongation and time, from https://aa.usno.navy.mil/api/moon/phases/year?year=2026 and the same for 2000 and 2050:
     * of each year and phase the time the curve misses by the most, and a few that are nearer.
     */
    private static final Object[][] USNO = {
            {0, "2000-01-06T18:14:00Z"}, {0, "2000-11-25T23:11:00Z"}, {90, "2000-07-08T12:53:00Z"}, {180, "2000-11-11T21:15:00Z"},
            {180, "2000-12-11T09:03:00Z"}, {270, "2000-07-24T11:02:00Z"},
            {0, "2026-02-17T12:01:00Z"}, {0, "2026-04-17T11:52:00Z"}, {90, "2026-01-26T04:47:00Z"}, {90, "2026-07-21T11:05:00Z"},
            {180, "2026-11-24T14:53:00Z"}, {180, "2026-12-24T01:28:00Z"}, {270, "2026-01-10T15:48:00Z"}, {270, "2026-05-09T21:10:00Z"},
            {0, "2050-01-23T04:57:00Z"}, {90, "2050-03-30T04:17:00Z"}, {180, "2050-09-30T17:31:00Z"}, {180, "2050-12-28T05:15:00Z"},
            {270, "2050-06-12T04:39:00Z"}};

    public static void main(String[] args) {
        isWithinAnHourOfTheObservatory();
        litAsMuchAsTheEphemerisSays();
        movesOnSteadily();
        tellsAPhaseWhateverTheClock();
        System.out.println("LunarCurveTest passed");
    }

    /** How far the moon is past {@code degrees} at {@code millis}, -180 to 180. */
    private static double past(double degrees, long millis) {
        return Math.IEEEremainder(LunarCurve.phaseAt(millis).elongation() - degrees, 360);
    }

    static void isWithinAnHourOfTheObservatory() {
        for (Object[] phase : USNO) {
            int degrees = (Integer) phase[0];
            long millis = at((String) phase[1]);
            double before = past(degrees, millis - HOUR_MS), after = past(degrees, millis + HOUR_MS);
            assert before < 0 && before > -2 && after > 0 && after < 2 : phase[1] + ": " + before + " an hour before " + degrees + " and " + after + " an hour after";
        }
    }

    /** JPL Horizons gives 86.6 % for this moment (docs/research/moon-phase.md). */
    static void litAsMuchAsTheEphemerisSays() {
        MoonPhase phase = LunarCurve.phaseAt(at("2026-12-21T00:00:00Z"));
        assert Math.abs(phase.litFraction() - 0.866) < 0.004 && phase.isWaxing() : phase + ", " + phase.litFraction() + " lit";
        assert !phase.isFromSouth() : "as the north sees it";
    }

    /**
     * Through a whole year by 10.5 to 15 degrees a day, so it neither stands still nor jumps: the moon gets away from the sun
     * by about 10.8 to 14.4.
     */
    static void movesOnSteadily() {
        long start = at("2026-01-01T00:00:00Z");
        for (int hour = 0; hour < 365 * 24; hour++) {
            long now = start + hour * HOUR_MS;
            double moved = past(LunarCurve.phaseAt(now).elongation(), now + HOUR_MS) * 24;
            assert moved > 10.5 && moved < 15 : "at hour " + hour + " by " + moved + " degrees a day";
        }
    }

    /** Also before 1970, where a device without the time may start, and at the ends of what a clock can say. */
    static void tellsAPhaseWhateverTheClock() {
        for (long millis : new long[] {0, -1, at("1969-07-20T20:17:00Z"), at("1900-01-01T00:00:00Z"), Long.MIN_VALUE, Long.MAX_VALUE}) {
            double elongation = LunarCurve.phaseAt(millis).elongation();
            assert elongation >= 0 && elongation < 360 : millis + ": " + elongation;
        }
        assert LunarCurve.phaseAt(at("1969-07-20T20:17:00Z")).isWaxing() : "a waxing crescent at the first moon landing";
    }
}
