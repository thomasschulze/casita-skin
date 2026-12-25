// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.Arrays;

/**
 * Where the year stands: how much of each {@link Season} there is. For most of the year one season is there in full; each
 * comes over {@link #PASSING_DAYS} days while the last one goes, so nothing jumps from one day to the next. Immutable.
 */
public final class TimeOfYear {
    /** How long a year is here, in days: the dates of a leap year are moved onto it. */
    public static final int DAYS = 365;
    /** No season, as nobody has told the date: the open sky keeps the colors every season's tone leans from. */
    public static final TimeOfYear NONE = new TimeOfYear(new float[4]);
    /** How many days a season takes to come. */
    private static final int PASSING_DAYS = 28;
    /** Kept, as {@link Season#values()} makes a new array each time. */
    private static final Season[] SEASONS = Season.values();

    /** By season. Nobody writes to it. */
    private final float[] shares;

    private TimeOfYear(float[] shares) { this.shares = shares; }

    /**
     * The time of year in the north {@code day} days after the start of 1 January, with the time of day as a fraction, so
     * 0.5 is noon on 1 January. Whole years are left out.
     */
    public static TimeOfYear at(double day) {
        double inYear = (day % DAYS + DAYS) % DAYS;
        if (Double.isNaN(inYear)) throw new IllegalArgumentException("day must be a number of days, was " + day);
        float[] come = new float[SEASONS.length], shares = new float[SEASONS.length];
        for (Season season : SEASONS) come[season.ordinal()] = Easing.smooth((float) ((inYear - season.comesOnDay) / PASSING_DAYS));
        // The year starts in winter, so what has not come yet is winter's too.
        for (int i = 0; i < come.length - 1; i++) shares[i] = come[i] - come[i + 1];
        shares[Season.WINTER.ordinal()] = 1 - come[0] + come[come.length - 1];
        return new TimeOfYear(shares);
    }

    /** The time of year in the south on the same day: the north's half a year on. */
    public static TimeOfYear atInSouth(double day) { return at(day + DAYS / 2.0); }

    /** How much of {@code season} there is, 0 to 1. */
    public float share(Season season) { return shares[season.ordinal()]; }

    /** The season that {@code number}, 0 to below 1, picks, each as often as its share says; null for {@link #NONE}. */
    public Season seasonAt(float number) {
        float left = number;
        for (Season season : SEASONS) {
            left -= share(season);
            if (left < 0) return season;
        }
        return null;
    }

    @Override public boolean equals(Object other) { return other instanceof TimeOfYear && Arrays.equals(shares, ((TimeOfYear) other).shares); }

    @Override public int hashCode() { return Arrays.hashCode(shares); }

    @Override public String toString() { return "TimeOfYear" + Arrays.toString(shares); }
}
