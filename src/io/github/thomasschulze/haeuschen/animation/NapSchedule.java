// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

import java.util.Random;

/**
 * When the screensaver's house sleeps and when it dozes: it starts asleep, sleeps 40 to 90 seconds, dozes 5 to 8
 * seconds and falls asleep again, the lengths at random. Ask it in time order. Not thread safe.
 */
final class NapSchedule {
    static final long MIN_SLEEP_MS = 40_000;
    static final long MAX_SLEEP_MS = 90_000;
    static final long MIN_DOZE_MS = 5_000;
    static final long MAX_DOZE_MS = 8_000;

    private final Random random;
    private Phase phase = Phase.SLEEPING;
    private long switchAt = Long.MIN_VALUE;

    NapSchedule(Random random) { this.random = random; }

    /** {@link Phase#SLEEPING} or {@link Phase#DOZING} at {@code nowMillis}. */
    Phase phaseAt(long nowMillis) {
        if (switchAt == Long.MIN_VALUE) switchAt = nowMillis + length(MIN_SLEEP_MS, MAX_SLEEP_MS);
        while (nowMillis >= switchAt) {
            boolean dozes = phase == Phase.SLEEPING;
            phase = dozes ? Phase.DOZING : Phase.SLEEPING;
            switchAt += dozes ? length(MIN_DOZE_MS, MAX_DOZE_MS) : length(MIN_SLEEP_MS, MAX_SLEEP_MS);
        }
        return phase;
    }

    private long length(long min, long max) {
        return min + (long) (random.nextFloat() * (max - min));
    }
}
