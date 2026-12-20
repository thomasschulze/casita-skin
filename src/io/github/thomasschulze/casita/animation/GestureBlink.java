// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Plays the blinks a gesture asks for, such as those that come with large darts of the eyes (see
 * {@link Gesture#blinkOpenness}), the way the {@link Blinker} plays its own: one starts only when the gesture asks for
 * it while its phase lasts, never halfway through on entering the phase, and once started it runs to its end, even if
 * the phase changes. Returns how open the eyes are, from 0 (shut) to 1.
 */
final class GestureBlink {
    private long startedAt = Long.MIN_VALUE;
    /** Whether the gesture asked for a blink in the last frame, so a new one is told from one going on. */
    private boolean asked;

    /** Forgets any blink, as after a pause in the frames. */
    void reset() {
        startedAt = Long.MIN_VALUE;
        asked = false;
    }

    /**
     * How open the eyes are at {@code nowMillis}, given how open the gesture would have them, {@code gestureOpenness},
     * and whether its phase was already on in the last frame, {@code samePhase}.
     */
    float openness(float gestureOpenness, boolean samePhase, long nowMillis) {
        boolean asks = gestureOpenness < 1;
        if (asks && !asked && samePhase) startedAt = nowMillis;
        asked = asks;
        long into = nowMillis - startedAt;
        return startedAt != Long.MIN_VALUE && into < Blinker.BLINK_MS ? Blinker.shape(into) : 1;
    }
}
