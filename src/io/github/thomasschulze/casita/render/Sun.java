// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.SkyBodyMotion;
import io.github.thomasschulze.casita.animation.SunPosition;

/**
 * The sun: a glow, twelve rays of two lengths and the disc, in the place its elevation gives it (see {@link
 * SkyBodyPlace#ofSun}), which {@link ShowLayout#sunAt} hands it. As it moves, the rays turn a little to and fro while they reach out and the glow swells. Near
 * the horizon it turns orange, and below it, it sinks off the bottom edge of the screen. Clouds, fog or rain fade all
 * of it. Immutable.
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

    /** The sun is fully orange at and below the first elevation, in degrees, and its plain yellow from the second on. */
    static final float ORANGE_DEGREES = 0f, YELLOW_DEGREES = 10f;

    /** How far the rays reach at most, flare included, in disc radii. */
    static float farthestReach() { return LONG_RAY * (1 + RAY_REACH); }

    /** How orange the sun is at {@code elevationDegrees}: 1 on the horizon and below, 0 from {@link #YELLOW_DEGREES} up. */
    static float lowness(float elevationDegrees) {
        return Easing.clamp01((YELLOW_DEGREES - elevationDegrees) / (YELLOW_DEGREES - ORANGE_DEGREES));
    }

    /** Whether any of the sun in {@code place}, its rays at their farthest included, shows above the bottom edge at {@code height}. */
    static boolean reachesScreen(SkyBodyPlace place, float height) {
        return place.centerY() - place.radius() * farthestReach() < height;
    }

    /**
     * Draws the sun in {@code place} on a screen from 0, 0 to {@code width}, {@code height}, if any of it shows
     * there, as orange as {@code sun}'s elevation makes it.
     *
     * @param sunlight how much of the sun shows through the weather, 0 to 1
     */
    void draw(Painter painter, SkyBodyPlace place, SunPosition sun, SkyBodyMotion motion, float width, float height, float sunlight) {
        if (!reachesScreen(place, height)) return;
        float lowness = lowness(sun.elevation()), side = Math.min(width, height);
        float r = place.radius(), cx = place.centerX(), cy = place.centerY();
        float flare = motion.flare();
        int glow = Colors.mix(WeatherPalette.SUN_GLOW, TwilightPalette.SUN_LOW_GLOW, lowness);
        painter.fillCircle(cx, cy, r * GLOW * (1 + GLOW_SWELL * flare), Colors.fade(glow, sunlight));
        int ray = Colors.fade(Colors.mix(WeatherPalette.SUN_RAY, TwilightPalette.SUN_LOW_RAY, lowness), sunlight);
        double turn = Math.toRadians(RAY_TURN_DEGREES * motion.swing());
        float reach = 1 + RAY_REACH * flare;
        for (int i = 0; i < RAYS; i++) {
            double angle = 2 * Math.PI * i / RAYS + turn;
            float from = r * RAY_START, to = r * (i % 2 == 0 ? LONG_RAY : SHORT_RAY) * reach;
            float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle);
            painter.strokeLine(cx + cos * from, cy + sin * from, cx + cos * to, cy + sin * to, RAY_WIDTH * side, ray);
        }
        painter.fillCircle(cx, cy, r, Colors.fade(Colors.mix(WeatherPalette.SUN, TwilightPalette.SUN_LOW, lowness), sunlight));
    }
}
