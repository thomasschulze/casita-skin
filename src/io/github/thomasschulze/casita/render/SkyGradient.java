// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.SunPosition;

/**
 * The screensaver's sky by the sun's elevation: five colors from the top of the screen down to the horizon at its
 * bottom edge, as the {@link SkyPalette} has them, joined along a smooth curve and blended between fixed steps of the elevation. At -18 degrees and
 * below it is the deep blue night; it lightens through nautical twilight (-12), dawn or dusk (-6), sunrise or sunset
 * (0) and the golden hour (6) to the day from 12 degrees, which deepens toward a high noon sun at 50. The morning glows
 * cooler and pinker than the evening. Clouds, fog or rain turn it toward an overcast sky and a storm toward a teal one,
 * each from its night's to its day's colors by the sun's {@link SunPosition#dayness() dayness}. Immutable.
 */
final class SkyGradient {
    /** One step of the sky: the elevation in degrees and the colors there by morning and by evening. */
    private static final class Step {
        final float degrees;
        final int[] morning, evening;

        Step(float degrees, int[] morning, int[] evening) {
            this.degrees = degrees;
            this.morning = morning;
            this.evening = evening;
        }

        int[] colors(boolean rising) { return rising ? morning : evening; }
    }

    /** The steps from the night to a high noon, by rising elevation. */
    private static final Step[] STEPS = {
        new Step(-18, SkyPalette.NIGHT, SkyPalette.NIGHT),
        new Step(-12, SkyPalette.NAUTICAL_MORNING, SkyPalette.NAUTICAL_EVENING),
        new Step(-6, SkyPalette.DAWN, SkyPalette.DUSK),
        new Step(0, SkyPalette.SUNRISE, SkyPalette.SUNSET),
        new Step(6, SkyPalette.EARLY_DAY, SkyPalette.GOLDEN_HOUR),
        new Step(9, SkyPalette.MORNING, SkyPalette.AFTERNOON),
        new Step(12, SkyPalette.DAY, SkyPalette.DAY),
        new Step(30, SkyPalette.DAY, SkyPalette.DAY),
        new Step(50, SkyPalette.NOON, SkyPalette.NOON),
    };

    /** Where a step's colors sit, as shares of the way down the screen: closer together near the horizon, where it glows. */
    private static final float[] STEP_SHARES = {0, 0.34f, 0.62f, 0.84f, 1};
    /** Into how many pieces the curve through a step's colors is cut, so no crease shows where one color gives way to the next. */
    private static final int PIECES = 12;
    private static final float[] SHARES = new float[PIECES + 1];
    /** How much of each of a step's colors goes into the one at each of the {@link #SHARES}. */
    private static final float[][] WEIGHTS = new float[PIECES + 1][];
    static {
        for (int i = 0; i <= PIECES; i++) {
            SHARES[i] = i / (float) PIECES;
            WEIGHTS[i] = weightsAt(SHARES[i]);
        }
    }

    /** The sky's colors, from the top down, at {@link #SHARES}. */
    private final int[] colors;

    private SkyGradient(int[] colors) { this.colors = colors; }

    /** The sky with the sun at {@code sun}; {@code skyLight}, 0 to 1, is how much of the sky's light the weather lets through. */
    static SkyGradient at(SunPosition sun, float skyLight) { return at(sun, skyLight, false); }

    /** The same sky, where the weather hides it turned toward an overcast one or, {@code stormy}, a storm's. */
    static SkyGradient at(SunPosition sun, float skyLight, boolean stormy) {
        float elevation = sun.elevation(), dayness = sun.dayness();
        int above = 0;
        while (above < STEPS.length - 1 && STEPS[above].degrees < elevation) above++;
        Step low = STEPS[Math.max(0, above - 1)], high = STEPS[above];
        float share = above == 0 ? 1 : (elevation - low.degrees) / (high.degrees - low.degrees);
        int[] from = low.colors(sun.isRising()), to = high.colors(sun.isRising());
        int[] night = stormy ? SkyPalette.STORM_NIGHT : SkyPalette.OVERCAST_NIGHT, day = stormy ? SkyPalette.STORM_DAY : SkyPalette.OVERCAST_DAY;
        int[] step = new int[STEP_SHARES.length];
        for (int i = 0; i < step.length; i++) {
            step[i] = Colors.mix(Colors.mix(from[i], to[i], share), Colors.mix(night[i], day[i], dayness), 1 - skyLight);
        }
        int[] colors = new int[SHARES.length];
        for (int i = 0; i < colors.length; i++) colors[i] = weighted(step, WEIGHTS[i]);
        return new SkyGradient(colors);
    }

    /** The colors together, each as much as its weight; opaque. */
    private static int weighted(int[] colors, float[] weights) {
        int argb = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            float channel = 0;
            for (int i = 0; i < colors.length; i++) channel += weights[i] * ((colors[i] >>> shift) & 0xFF);
            argb |= Math.max(0, Math.min(255, Math.round(channel))) << shift;
        }
        return argb;
    }

    /**
     * How much of each of a step's colors shows {@code share} of the way down: on its own place all of that color, and in
     * between a blend along a curve that runs through them without a corner (a cubic whose slope at each color is that
     * from the one before to the one after).
     */
    private static float[] weightsAt(float share) {
        int count = STEP_SHARES.length, below = 1;
        while (below < count - 1 && STEP_SHARES[below] < share) below++;
        float gap = STEP_SHARES[below] - STEP_SHARES[below - 1], t = (share - STEP_SHARES[below - 1]) / gap;
        float[] weights = new float[count];
        weights[below - 1] += (1 + 2 * t) * (1 - t) * (1 - t);
        weights[below] += t * t * (3 - 2 * t);
        addSlope(weights, below - 1, gap * t * (1 - t) * (1 - t));
        addSlope(weights, below, gap * t * t * (t - 1));
        return weights;
    }

    /** Adds {@code amount} times the curve's slope at the color {@code at} to the weights. */
    private static void addSlope(float[] weights, int at, float amount) {
        int before = Math.max(0, at - 1), after = Math.min(weights.length - 1, at + 1);
        float slope = amount / (STEP_SHARES[after] - STEP_SHARES[before]);
        weights[after] += slope;
        weights[before] -= slope;
    }

    /** The color at the top of the screen. */
    int top() { return colors[0]; }

    /** The color at the bottom of the screen, the horizon. */
    int bottom() { return colors[colors.length - 1]; }

    /** The color {@code share} of the way down the screen, 0 (top) to 1 (bottom), as {@link #draw} paints it there. */
    int colorAt(float share) {
        float piece = Easing.clamp01(share) * PIECES;
        int above = Math.min(PIECES - 1, (int) piece);
        return Colors.mix(colors[above], colors[above + 1], piece - above);
    }

    /** Fills the screen from 0, 0 to {@code width}, {@code height} with the sky. */
    void draw(Painter painter, float width, float height) {
        painter.fillVerticalGradient(0, 0, width, height, colors, SHARES);
    }
}
