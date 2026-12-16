// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/**
 * Turns the time since an animation started into the seconds its loops run on. A float holds seconds finely enough
 * for smooth motion only up to a few hours, and a kiosk may show the house for weeks, so the seconds come round to 0
 * again after about 18.6 hours. The loops jump once when they do, which nobody watching will notice.
 */
final class Clock {
    /** When the seconds come round again: 2^26 milliseconds, at which a float still tells 16 ms apart. */
    static final long WRAP_MILLIS = 1L << 26;

    private Clock() {}

    /** The loops' seconds {@code elapsedMillis} after the start, 0 to just under {@link #WRAP_MILLIS}. */
    static float seconds(long elapsedMillis) {
        return Math.floorMod(elapsedMillis, WRAP_MILLIS) / 1000f;
    }
}
