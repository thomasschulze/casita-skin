// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/**
 * Where the screensaver's house floats: a slow, smooth loop over the whole screen whose two directions never repeat
 * in step, so the house wanders everywhere and no pixel holds it for long. Stateless.
 */
final class DriftPath {
    static final float PERIOD_X_SECONDS = 97f;
    static final float PERIOD_Y_SECONDS = 83f;

    private DriftPath() {}

    /** Across the room there is, 0 (left) to 1 (right). Starts in the middle. */
    static float xAt(float seconds) {
        return 0.5f + 0.5f * Easing.wave(seconds, PERIOD_X_SECONDS);
    }

    /** Down the room there is, 0 (top) to 1 (bottom). Starts in the middle. */
    static float yAt(float seconds) {
        return 0.5f + 0.5f * Easing.wave(seconds, PERIOD_Y_SECONDS);
    }
}
