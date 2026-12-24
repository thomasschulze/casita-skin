// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.TimeOfYear;
import java.util.Calendar;
import java.util.function.LongSupplier;

/**
 * The time of year by the date on the device, in the north and in the south. It works them out at most every
 * {@link #REFRESH_MS}, so most frames make nothing, and at once when the clock was set. Main thread only.
 */
final class YearClock {
    /** How long a reading holds. While one season gives way to the next, an hour moves no channel of the sky by more than 2 of 255. */
    static final long REFRESH_MS = 3_600_000;
    private static final double MINUTES_A_DAY = 24 * 60;
    private final LongSupplier wallMillis;
    private long readAt;
    private TimeOfYear north, south;

    /** @param wallMillis the time now, in milliseconds since 1970 UTC, as {@link System#currentTimeMillis()} gives it */
    YearClock(LongSupplier wallMillis) { this.wallMillis = wallMillis; }

    /** The time of year now, as the north has it. */
    TimeOfYear north() {
        read();
        return north;
    }

    /** The time of year now, as the south has it. */
    TimeOfYear south() {
        read();
        return south;
    }

    private void read() {
        long now = wallMillis.getAsLong();
        if (north != null && Math.abs(now - readAt) < REFRESH_MS) return;
        Calendar local = Calendar.getInstance();
        local.setTimeInMillis(now);
        double day = local.get(Calendar.DAY_OF_YEAR) - 1 + (local.get(Calendar.HOUR_OF_DAY) * 60 + local.get(Calendar.MINUTE)) / MINUTES_A_DAY;
        // A leap year's 366 days fill the same year, so its seasons come within a day of any other's.
        day *= (double) TimeOfYear.DAYS / local.getActualMaximum(Calendar.DAY_OF_YEAR);
        north = TimeOfYear.at(day);
        south = TimeOfYear.atInSouth(day);
        readAt = now;
    }
}
