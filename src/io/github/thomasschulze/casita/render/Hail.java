// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * Hail: little balls of ice, glassy with a bright spot, that shoot down with a soft trail and quiver as they go; far off
 * only small ones, a few large ones before the house. Worked out from the clock alone. Main thread only.
 */
final class Hail {
    private static final int SIZE_SALT = 61, QUIVER_SALT = 62;
    private static final int STONES = 28, NEAR_STONES = 7;
    /** How fast they fall, in screen heights a second, and how far they lean and the gusts pull at them. */
    private static final float GRAIN_PACE = 0.75f, PACE = 1.1f, NEAR_PACE = 1.5f, LEAN = 0.07f, GUST = 0.05f;
    /** The smallest and largest radius, as shares of the screen's shorter side. */
    private static final float SMALLEST = 0.0048f, LARGEST = 0.0095f, NEAR_SMALLEST = 0.0125f, NEAR_LARGEST = 0.0175f;
    /** How long the trail is, in radii, and how strong. */
    private static final float TRAIL = 12, TRAIL_STRENGTH = 0.4f;
    private static final Tail TAIL = new Tail(TRAIL);
    /** How much a stone swells and shrinks, and how often a second. */
    private static final float QUIVER = 0.13f, QUIVERS = 3.1f;

    /** The grains far off: a little drop of a shape each, its foot round, in patches. */
    private static final float[] GRAIN = {0.0016f, 0.0078f, 0.0012f, 0.0102f, 0, 0.011f, -0.0012f, 0.0102f, -0.0016f, 0.0078f};

    private final PatchField grains = new PatchField(1.25f, 0.015f, PatchField.patch(63, 90, GRAIN, 0.6f, 1.3f), PatchField.patch(64, 90, GRAIN, 0.6f, 1.3f));
    private final LeaningFall falls = new LeaningFall();

    /** The hail on {@code layer}'s side of the house, in {@code color}. */
    void draw(Painter painter, float width, float height, float seconds, Layer layer, int color) {
        float side = Math.min(width, height);
        falls.enter(painter, width, height, seconds, LEAN, GUST);
        if (layer == Layer.IN_FRONT) {
            for (int i = 0; i < NEAR_STONES; i++) drawStone(painter, seconds, -1 - i, NEAR_PACE, side * Easing.mix(NEAR_SMALLEST, NEAR_LARGEST, Easing.noise(-1 - i, SIZE_SALT)), color);
        } else {
            double speed = GRAIN_PACE * height;
            grains.draw(painter, width, height, -falls.blown(speed, seconds), speed * seconds, falls.cos(), falls.sin(), 0, seconds, Colors.fade(color, 0.55f));
            for (int i = 0; i < STONES; i++) drawStone(painter, seconds, i, PACE, side * Easing.mix(SMALLEST, LARGEST, Easing.noise(i, SIZE_SALT)), color);
        }
        painter.restore();
    }

    private void drawStone(Painter painter, float seconds, int i, float pace, float full, int color) {
        falls.place(i, pace, (TRAIL + 2) * full);
        float quiver = 1 + QUIVER * Easing.wave(seconds * QUIVERS + Easing.noise(i, QUIVER_SALT), 1);
        falls.standAtThing(painter, full * (1 + QUIVER), full / Tail.UNITS);
        TAIL.draw(painter, Colors.fade(color, TRAIL_STRENGTH));
        painter.fillBall(0, 0, quiver * Tail.UNITS, 0.45f, -0.6f, color, WeatherPalette.HAIL_SHADE);
        if (i < 0) painter.fillCircle(0.34f * Tail.UNITS, -0.4f * Tail.UNITS, 0.24f * Tail.UNITS, WeatherPalette.HAIL_HIGHLIGHT);
    }
}
