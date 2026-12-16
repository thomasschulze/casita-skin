// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

import java.util.Random;

/** Blinks every 2.5 to 6 seconds at random. Returns how open the eyes are, from 0 (shut) to 1. */
final class Blinker {
    static final long MIN_GAP_MS = 2500;
    static final long MAX_GAP_MS = 6000;
    static final long BLINK_MS = 160;
    private final Random random;
    private long nextBlinkAt = -1;

    Blinker(Random random) { this.random = random; }

    float openness(long nowMillis) {
        if (nextBlinkAt < 0) nextBlinkAt = nowMillis + gap();
        long into = nowMillis - nextBlinkAt;
        if (into < 0) return 1;
        if (into >= BLINK_MS) {
            nextBlinkAt = nowMillis + gap();
            return 1;
        }
        return 1 - Easing.bump(into / (float) BLINK_MS);
    }

    private long gap() {
        return MIN_GAP_MS + (long) (random.nextFloat() * (MAX_GAP_MS - MIN_GAP_MS));
    }
}
