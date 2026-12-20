// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * Sleet's wet snow: heavy, clotted flakes over many small ones far off, faint by night, that drop in the rain rather than
 * drift, leaning with it.
 * Worked out from the clock alone. Main thread only.
 */
final class WetFlakes {
    private static final int SIZE_SALT = 71, TURN_SALT = 72;
    private static final int FLAKES = 11, NEAR_FLAKES = 4;
    /** How fast they fall, in screen heights a second. */
    private static final float SPECK_PACE = 0.2f, PACE = 0.3f, NEAR_PACE = 0.42f;
    /** How strong the far specks show by day. */
    private static final float SPECKS = 0.6f;
    /** The smallest and largest radius, as shares of the screen's shorter side. */
    private static final float SMALLEST = 0.005f, LARGEST = 0.0108f, NEAR_SMALLEST = 0.0115f, NEAR_LARGEST = 0.016f;

    private final PatchField specks = PatchField.ofDots(1.35f, 120, 0.0029f, 73);
    private final LeaningFall falls = new LeaningFall();

    /** The wet flakes in {@code rainfall} on {@code layer}'s side of the house, in {@code color}, by {@code daylight} from 0 (night) to 1. */
    void draw(Painter painter, float width, float height, float seconds, Rainfall rainfall, Layer layer, int color, float daylight) {
        boolean near = layer == Layer.IN_FRONT;
        float side = Math.min(width, height);
        int shade = Snow.shadeOf(color);
        falls.enter(painter, width, height, seconds, rainfall.lean, rainfall.gust);
        if (!near) {
            falls.drawField(painter, specks, SPECK_PACE, 0, Colors.fade(color, SPECKS * Easing.mix(Hail.NIGHT_PELLETS, 1, daylight)));
        }
        int few = near ? NEAR_FLAKES : FLAKES;
        for (int k = 0; k < few; k++) {
            int i = near ? -1 - k : k;
            float size = Easing.noise(i, SIZE_SALT), radius = side * (near ? Easing.mix(NEAR_SMALLEST, NEAR_LARGEST, size) : Easing.mix(SMALLEST, LARGEST, size));
            // They keep apart: two side by side would fall together as one bright clump.
            falls.placeApart(i, k, few, near ? NEAR_PACE : PACE, 3 * radius);
            // The clot hangs to one side of the flake and slowly rolls around it.
            float turn = 6.28f * (Easing.noise(i, TURN_SALT) + 0.25f * seconds);
            falls.standAtThing(painter, 1.5f * radius, 1);
            painter.fillCircle(0.72f * radius * (float) Math.cos(turn), 0.72f * radius * (float) Math.sin(turn), 0.62f * radius, shade);
            painter.fillBall(0, 0, radius, Snow.LIGHT_X, Snow.LIGHT_Y, color, shade);
        }
        painter.restore();
    }
}
