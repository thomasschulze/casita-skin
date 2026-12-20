// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import java.util.Calendar;
import java.util.TimeZone;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;

/**
 * The time of day on the device, in minutes since its local midnight, for the night rest and, when nothing better
 * tells, the day's or the night's sky. It works out the local time at most every {@link #REFRESH_MS} and follows a
 * change of time zone. Main thread only.
 */
public final class DeviceClock implements IntSupplier {
    /** How long a reading holds: the night starts and ends to the minute, so a few seconds do not matter. */
    static final long REFRESH_MS = 10_000;
    private final LongSupplier wallMillis;
    private Calendar calendar;
    private long readAt = Long.MIN_VALUE;
    private int minuteOfDay;

    /** The device's own clock. */
    public DeviceClock() { this(System::currentTimeMillis); }

    /** A clock that tells the time as {@code wallMillis} gives it, in milliseconds since 1970 as {@link System#currentTimeMillis()}. */
    DeviceClock(LongSupplier wallMillis) { this.wallMillis = wallMillis; }

    /** Minutes since the device's local midnight, 0 to 1439. */
    @Override public int getAsInt() {
        long now = wallMillis.getAsLong();
        if (readAt == Long.MIN_VALUE || Math.abs(now - readAt) >= REFRESH_MS) {
            TimeZone zone = TimeZone.getDefault();
            if (calendar == null || !calendar.getTimeZone().equals(zone)) calendar = Calendar.getInstance(zone);
            calendar.setTimeInMillis(now);
            minuteOfDay = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE);
            readAt = now;
        }
        return minuteOfDay;
    }
}
