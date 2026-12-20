// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.SkyBodyMotion;
import io.github.thomasschulze.casita.animation.SunPosition;

/**
 * The sun: a disc with a hot core in a tight corona and a wide bloom, and twelve soft rays of uneven length that taper
 * and fade toward their tips, in the place its elevation gives it (see {@link SkyBodyPlace#ofSun}), which {@link
 * ShowLayout#sunAt} hands it. As it moves, the rays turn a little to and fro and breathe, each in its own measure, and
 * the glow swells. Near the horizon it turns red gold and glows wider, and below it, it sinks off the bottom edge of
 * the screen. Behind clouds, fog or rain it loses its rays and its gold: a pale disc with a halo, fainter the thicker
 * they are. Immutable.
 */
final class Sun {
    static final int RAYS = 12;
    /** How far the rays turn at a full swing, in degrees: half the gap between two rays. */
    private static final float RAY_TURN_DEGREES = 15f;
    /** How much longer the rays reach at most and how much wider the glow swells at a full flare, as a share of their rest size. */
    private static final float RAY_REACH = 0.14f, GLOW_SWELL = 0.12f;
    /** Where the longest ray ends at rest, in disc radii. */
    private static final float LONGEST_RAY = 2.2f;
    /** Each ray's length as a share of the longest's, so no two beside each other match. */
    private static final float[] RAY_LENGTHS = {1, 0.84f, 0.93f, 0.79f, 0.98f, 0.87f, 0.8f, 0.96f, 0.82f, 1, 0.86f, 0.91f};
    /** How far, in degrees, each ray stands off its even place. */
    private static final float[] RAY_OFFSETS = {0, 2.5f, -2, 1.5f, 3, -2.5f, 1, -1.5f, 2, -3, 0.5f, -1};
    /** Where a ray starts, under the disc, and how wide it is to either side, as shares of its length: a streak of light without an edge. */
    private static final float RAY_START = 0.3f, RAY_HALF_WIDTH = 0.12f;
    /** How much of a ray's length can be seen before it has faded out. */
    private static final float RAY_SHOWS = 0.95f;
    /** How far the hot core shines, a little past the disc's edge, in disc radii. */
    private static final float CORE = 1.25f;
    /** How far the corona and the bloom reach, in disc radii, and how strong they are; the low sun's bloom is wider. */
    private static final float CORONA = 2.5f, CORONA_OPACITY = 0.7f, BLOOM = 6.5f, LOW_BLOOM = 9f, BLOOM_OPACITY = 0.42f;

    /** The sun is fully orange at and below the first elevation, in degrees, and its plain gold from the second on. */
    static final float ORANGE_DEGREES = 0f, YELLOW_DEGREES = 10f;
    /** How much sunlight leaves the sun its rays and its gold, and below how much it has lost both. */
    private static final float CLEAR_LIGHT = 0.8f, VEILED_LIGHT = 0.4f;
    /** How the disc shows behind clouds: this many times the light they let through, less what the thickest keep to themselves. */
    private static final float DISC_SHOWS = 2, DISC_HIDDEN = 0.12f;

    /** How far the rays reach at most, flare included, in disc radii. */
    static float farthestReach() { return LONGEST_RAY * (1 + RAY_REACH); }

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
        if (sunlight <= 0 || !reachesScreen(place, height)) return;
        float lowness = lowness(sun.elevation()), veil = 1 - Easing.smooth((sunlight - VEILED_LIGHT) / (CLEAR_LIGHT - VEILED_LIGHT));
        float r = place.radius(), cx = place.centerX(), cy = place.centerY();
        float shown = Easing.clamp01(DISC_SHOWS * sunlight - DISC_HIDDEN), swell = 1 + GLOW_SWELL * motion.flare();
        // The glow is wider than the rays, so it goes down to nothing as the last of them does.
        float risen = Easing.smooth((height - cy) / (r * farthestReach()) + 1), halo = shown * risen;
        int bloom = color(SunPalette.BLOOM, SunPalette.LOW_BLOOM, lowness, SunPalette.VEILED_GLOW, veil);
        painter.fillGlow(cx, cy, r * Easing.mix(BLOOM, LOW_BLOOM, lowness) * swell, Colors.fade(bloom, BLOOM_OPACITY * halo));
        int corona = color(SunPalette.CORONA, SunPalette.LOW_CORONA, lowness, SunPalette.VEILED_GLOW, veil);
        painter.fillGlow(cx, cy, r * CORONA * swell, Colors.fade(corona, CORONA_OPACITY * halo));
        if (veil < 1) drawRays(painter, cx, cy, r, motion, Colors.fade(Colors.mix(SunPalette.RAY, SunPalette.LOW_RAY, lowness), 1 - veil), height);
        if (cy - r * CORE >= height) return;
        int core = Colors.fade(color(SunPalette.CORE, SunPalette.LOW_CORE, lowness, SunPalette.VEILED_CORE, veil), shown);
        painter.fillBall(cx, cy, r, 0, 0, core, Colors.fade(color(SunPalette.RIM, SunPalette.LOW_RIM, lowness, SunPalette.VEILED_RIM, veil), shown));
        painter.fillGlow(cx, cy, r * CORE, core);
    }

    private static int color(int high, int low, float lowness, int veiled, float veil) { return Colors.mix(Colors.mix(high, low, lowness), veiled, veil); }

    /** The rays that show above the bottom edge at {@code height}. */
    private static void drawRays(Painter painter, float cx, float cy, float r, SkyBodyMotion motion, int color, float height) {
        for (int i = 0; i < RAYS; i++) {
            float degrees = 360f * i / RAYS + RAY_OFFSETS[i] + RAY_TURN_DEGREES * motion.swing();
            // Each ray reaches out in its own measure.
            float breath = motion.flare() * (0.65f + 0.35f * Easing.noise(i, RAYS)) * RAY_REACH;
            float length = r * LONGEST_RAY * RAY_LENGTHS[i] * (1 + breath);
            if (cy + RAY_SHOWS * length * (float) Math.sin(Math.toRadians(degrees)) > height && cy > height) continue;
            painter.save();
            painter.translate(cx, cy);
            painter.rotate(degrees);
            painter.scale((1 - RAY_START) / 2 * length, RAY_HALF_WIDTH * length);
            painter.fillGlow((1 + RAY_START) / (1 - RAY_START), 0, 1, color);
            painter.restore();
        }
    }
}
