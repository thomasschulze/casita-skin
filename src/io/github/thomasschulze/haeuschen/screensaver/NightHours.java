// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.screensaver;

/**
 * The hours of the night's rest on the device's clock, from one full hour to another; they may run past midnight,
 * such as from 22 to 7 o'clock. Immutable.
 */
public final class NightHours {
    /** No night: the house is awake all day. */
    public static final NightHours NONE = new NightHours(0, 0);
    static final int MINUTES_PER_DAY = 24 * 60;

    private final int fromHour;
    private final int untilHour;

    private NightHours(int fromHour, int untilHour) {
        this.fromHour = fromHour;
        this.untilHour = untilHour;
    }

    /** The night from {@code fromHour} until {@code untilHour}, each 0 to 23; the same hour twice means no night. */
    public static NightHours between(int fromHour, int untilHour) {
        if (fromHour < 0 || fromHour > 23 || untilHour < 0 || untilHour > 23) {
            throw new IllegalArgumentException("hours must be 0 to 23, were " + fromHour + " and " + untilHour);
        }
        return fromHour == untilHour ? NONE : new NightHours(fromHour, untilHour);
    }

    /** Whether {@code minuteOfDay}, 0 (midnight) to 1439, is in the night. */
    public boolean contains(int minuteOfDay) {
        int minute = Math.floorMod(minuteOfDay, MINUTES_PER_DAY);
        int from = fromHour * 60, until = untilHour * 60;
        if (from == until) return false;
        return from < until ? minute >= from && minute < until : minute >= from || minute < until;
    }

    public int fromHour() { return fromHour; }
    public int untilHour() { return untilHour; }

    @Override public boolean equals(Object other) {
        return other instanceof NightHours && ((NightHours) other).fromHour == fromHour && ((NightHours) other).untilHour == untilHour;
    }

    @Override public int hashCode() { return 31 * fromHour + untilHour; }

    @Override public String toString() { return this == NONE || fromHour == untilHour ? "no night" : fromHour + " to " + untilHour + " o'clock"; }
}
