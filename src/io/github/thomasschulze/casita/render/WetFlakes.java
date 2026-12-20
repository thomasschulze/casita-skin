// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * Sleet's wet snow: heavy, clotted flakes over many small ones far off, that drop in the rain rather than drift, leaning with it and trailing water.
 * Worked out from the clock alone. Main thread only.
 */
final class WetFlakes {
    private static final int SIZE_SALT = 71, TURN_SALT = 72;
    private static final int FLAKES = 16, NEAR_FLAKES = 4;
    /** How fast they fall, in screen heights a second. */
    private static final float SPECK_PACE = 0.2f, PACE = 0.3f, NEAR_PACE = 0.42f;
    /** The smallest and largest radius, as shares of the screen's shorter side. */
    private static final float SMALLEST = 0.005f, LARGEST = 0.0108f, NEAR_SMALLEST = 0.0115f, NEAR_LARGEST = 0.016f;
    /** How long the water trails, in radii. */
    private static final float TRAIL = 7;
    private static final Tail TAIL = new Tail(TRAIL);

    private final PatchField specks = PatchField.ofDots(1.35f, 92, 0.0029f, 73);
    private final LeaningFall falls = new LeaningFall();

    /** The wet flakes in {@code rainfall} on {@code layer}'s side of the house, in {@code color}. */
    void draw(Painter painter, float width, float height, float seconds, Rainfall rainfall, Layer layer, int color) {
        boolean near = layer == Layer.IN_FRONT;
        float side = Math.min(width, height);
        int shade = Colors.mix(color, WeatherPalette.SNOW_SHADE, 0.6f);
        falls.enter(painter, width, height, seconds, rainfall.lean, rainfall.gust);
        if (!near) {
            double speed = SPECK_PACE * height;
            specks.draw(painter, width, height, -falls.blown(speed, seconds), speed * seconds, falls.cos(), falls.sin(), 0, seconds, Colors.fade(color, 0.6f));
        }
        for (int k = 0; k < (near ? NEAR_FLAKES : FLAKES); k++) {
            int i = near ? -1 - k : k;
            float size = Easing.noise(i, SIZE_SALT), radius = side * (near ? Easing.mix(NEAR_SMALLEST, NEAR_LARGEST, size) : Easing.mix(SMALLEST, LARGEST, size));
            falls.place(i, near ? NEAR_PACE : PACE, (TRAIL + 3) * radius);
            // The clot hangs to one side of the flake and slowly rolls around it.
            float turn = 6.28f * (Easing.noise(i, TURN_SALT) + 0.25f * seconds), unit = Tail.UNITS;
            falls.standAtThing(painter, 1.5f * radius, radius / unit);
            TAIL.draw(painter, Colors.fade(color, 0.26f));
            painter.fillCircle(0.72f * unit * (float) Math.cos(turn), 0.72f * unit * (float) Math.sin(turn), 0.62f * unit, shade);
            painter.fillBall(0, 0, unit, 0.45f, -0.6f, color, shade);
        }
        painter.restore();
    }
}
