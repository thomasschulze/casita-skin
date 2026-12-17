// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.render;

import io.github.thomasschulze.nabucasa.animation.SkyBodyMotion;

/**
 * The day's sun: a glow, twelve rays of two lengths and the disc. As it moves, the rays turn a little to and fro
 * while they reach out and the glow swells. Clouds, fog or rain fade all of it. Immutable.
 */
final class Sun {
    static final int RAYS = 12;
    /** How far the rays turn at a full swing, in degrees: half the gap between two rays. */
    static final float RAY_TURN_DEGREES = 15f;
    /** How much longer the rays reach and wider the glow swells at a full flare, as a share of their rest size. */
    static final float RAY_REACH = 0.15f, GLOW_SWELL = 0.15f;
    /** How far the long rays reach at rest, in disc radii; the short ones and the glow less. */
    static final float LONG_RAY = 1.95f;
    private static final float SHORT_RAY = 1.7f, RAY_START = 1.35f, GLOW = 1.7f;
    /** The rays' width, as a share of the screen's shorter side. */
    static final float RAY_WIDTH = 0.012f;

    /** How far the rays reach at most, flare included, in disc radii. */
    static float farthestReach() { return LONG_RAY * (1 + RAY_REACH); }

    /**
     * Draws the sun in its place.
     *
     * @param side the screen's shorter side, which the rays' width follows
     * @param sunlight how much of the sun shows through, 0 to 1
     */
    void draw(Painter painter, SkyBodyPlace place, SkyBodyMotion motion, float side, float sunlight) {
        float r = place.radius(), cx = place.centerX(), cy = place.centerY();
        float flare = motion.flare();
        painter.fillCircle(cx, cy, r * GLOW * (1 + GLOW_SWELL * flare), Colors.fade(WeatherPalette.SUN_GLOW, sunlight));
        int ray = Colors.fade(WeatherPalette.SUN_RAY, sunlight);
        double turn = Math.toRadians(RAY_TURN_DEGREES * motion.swing());
        float reach = 1 + RAY_REACH * flare;
        for (int i = 0; i < RAYS; i++) {
            double angle = 2 * Math.PI * i / RAYS + turn;
            float from = r * RAY_START, to = r * (i % 2 == 0 ? LONG_RAY : SHORT_RAY) * reach;
            float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle);
            painter.strokeLine(cx + cos * from, cy + sin * from, cx + cos * to, cy + sin * to, RAY_WIDTH * side, ray);
        }
        painter.fillCircle(cx, cy, r, Colors.fade(WeatherPalette.SUN, sunlight));
    }
}
