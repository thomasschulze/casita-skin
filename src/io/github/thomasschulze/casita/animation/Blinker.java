// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.Random;

/**
 * Blinks every 2.5 to 6 seconds at random, now and then twice in a row. Like a real eyelid it shuts quickly and opens
 * more slowly. Returns how open the eyes are, from 0 (shut) to 1.
 */
final class Blinker {
    static final long MIN_GAP_MS = 2500;
    static final long MAX_GAP_MS = 6000;
    /** How long the lid takes to shut, and then to open again. */
    static final long CLOSE_MS = 55, OPEN_MS = 105;
    static final long BLINK_MS = CLOSE_MS + OPEN_MS;
    /** How long after one blink the second of a double blink starts. */
    static final long DOUBLE_GAP_MS = 120;
    /** The chance, 0 to 1, that a blink comes twice in a row. */
    private static final float DOUBLE_CHANCE = 0.15f;
    private final Random random;
    private long nextBlinkAt = -1;
    /** Whether the coming blink is the second of a double blink, which is never followed by a third. */
    private boolean second;

    Blinker(Random random) { this.random = random; }

    float openness(long nowMillis) {
        if (nextBlinkAt < 0) nextBlinkAt = nowMillis + gap();
        long into = nowMillis - nextBlinkAt;
        if (into < 0) return 1;
        if (into >= BLINK_MS) {
            second = !second && random.nextFloat() < DOUBLE_CHANCE;
            nextBlinkAt = nowMillis + (second ? DOUBLE_GAP_MS : gap());
            return 1;
        }
        return shape(into);
    }

    /** How open the eyes are {@code into} milliseconds into a blink: shutting fast, then opening more slowly. */
    static float shape(long into) {
        if (into < CLOSE_MS) return 1 - Easing.smooth(into / (float) CLOSE_MS);
        return Easing.smooth((into - CLOSE_MS) / (float) OPEN_MS);
    }

    private long gap() {
        return MIN_GAP_MS + (long) (random.nextFloat() * (MAX_GAP_MS - MIN_GAP_MS));
    }
}
