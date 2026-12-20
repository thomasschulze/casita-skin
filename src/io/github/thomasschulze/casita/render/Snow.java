// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * Snow in three depths: fine dust far off, round flakes before it that sway down each on a path of its own, and a few
 * large near ones before the house, some soft, some six-armed crystals turning slowly. The near ones pass around the
 * house's face. Worked out from the clock alone. Main thread only.
 */
final class Snow {
    private static final int X_SALT = 41, START_SALT = 42, PACE_SALT = 43, SIZE_SALT = 44, SWAY_SALT = 45;
    private static final int FLAKES = 46, NEAR_FLAKES = 11;
    /** Every this many near flakes one is a soft blur, the others are crystals. */
    private static final int BLUR_EVERY = 3;
    /** How far a blur's halo and a crystal's arms reach, in the flake's radii. */
    private static final float BLUR = 1.7f, CRYSTAL = 1.2f;
    /** How fast the flakes fall, in screen heights a second. */
    private static final float SPEED = 0.062f, NEAR_SPEED = 0.095f;
    /** A flake's smallest and largest radius and its sway to either side, as shares of the screen's shorter side. */
    private static final float SMALLEST = 0.0036f, LARGEST = 0.0115f, SWAY = 0.022f;
    private static final float NEAR_SMALLEST = 0.013f, NEAR_LARGEST = 0.03f, NEAR_SWAY = 0.034f;
    /** Where the light on the flakes comes from: the sun's and the moon's corner. */
    static final float LIGHT_X = 0.45f, LIGHT_Y = -0.6f;

    private final SnowDust dust = new SnowDust();
    private FaceClearance face;

    /** The snow on {@code layer}'s side of the house, in {@code color}. */
    void draw(Painter painter, float width, float height, float seconds, Layer layer, int color) {
        if (face == null || !face.isFor(width, height)) face = new FaceClearance(width, height);
        float side = Math.min(width, height);
        boolean near = layer == Layer.IN_FRONT;
        if (!near) dust.draw(painter, width, height, seconds, color);
        int shade = shadeOf(color);
        float breeze = SnowDust.breeze(seconds) * side;
        for (int i = 0; i < (near ? NEAR_FLAKES : FLAKES); i++) {
            int flake = near ? -1 - i : i;
            float size = Easing.noise(flake, SIZE_SALT), phase = Easing.noise(flake, SWAY_SALT);
            float radius = side * (near ? Easing.mix(NEAR_SMALLEST, NEAR_LARGEST, size) : Easing.mix(SMALLEST, LARGEST, size * size));
            float sway = (near ? NEAR_SWAY : SWAY) * side, lift = 0.3f * sway, reach = BLUR * radius + lift;
            double speed = (near ? NEAR_SPEED : SPEED) * (0.75 + 0.5 * Easing.noise(flake, PACE_SALT)) * height, run = height + 2 * reach;
            double falls = Easing.noise(flake, START_SALT) + (near ? i / (double) NEAR_FLAKES : 0) + seconds * speed / run;
            int fall = (int) Math.floor(falls);
            // Slower at the ends of its sway and faster through the middle, as a light thing rocks down.
            float swing = (float) (2 * Math.PI * (seconds / (5 + 4 * phase) + phase));
            float y = (float) ((falls - fall) * run) - reach + lift * (float) Math.sin(2 * swing);
            float home = Easing.noise(flake * 7919 + fall, X_SALT) * width, x = home + sway * ((float) Math.sin(swing) + 0.35f * (float) Math.sin(2.3f * swing + 5 * phase)) + breeze;
            if (!near) {
                painter.fillBall(x, y, radius, LIGHT_X, LIGHT_Y, Colors.fade(color, 0.7f + 0.3f * size), Colors.fade(shade, 0.7f + 0.3f * size));
                continue;
            }
            x = face.around(home, x, y);
            if (i % BLUR_EVERY == 0) {
                painter.fillGlow(x, y, BLUR * radius, Colors.fade(shade, 0.4f));
                painter.fillGlow(x, y, 1.15f * radius, Colors.fade(color, 0.75f));
            } else SnowCrystal.draw(painter, x, y, CRYSTAL * radius, 360 * phase + (phase < 0.5f ? 1 : -1) * 14 * seconds % 360, color);
        }
    }

    /** The shaded side of a flake in {@code color}. */
    static int shadeOf(int color) { return Colors.mix(color, WeatherPalette.SNOW_SHADE, 0.6f); }
}
