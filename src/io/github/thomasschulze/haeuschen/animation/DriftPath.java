// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/**
 * Where the screensaver's house sways: slowly from side to side and back, so the same pixels do not hold the house
 * for hours. Stateless.
 */
final class DriftPath {
    static final float PERIOD_X_SECONDS = 97f;

    private DriftPath() {}

    /** Across the room there is, 0 (left) to 1 (right). Starts in the middle. */
    static float xAt(float seconds) {
        return 0.5f + 0.5f * Easing.wave(seconds, PERIOD_X_SECONDS);
    }
}
