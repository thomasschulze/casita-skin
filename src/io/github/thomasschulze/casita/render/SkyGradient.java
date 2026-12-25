// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;

/**
 * The screensaver's sky by the sun's elevation: five colors from the top of the screen down to the horizon at its
 * bottom edge, as the {@link SkyPalette} has them, joined along a smooth curve and blended between fixed steps of the
 * elevation. At -18 degrees and below it is the deep blue night; it lightens through nautical twilight (-12), dawn or
 * dusk (-6), sunrise or sunset (0) and the golden hour (6) to the day from 12 degrees, which deepens toward a high noon
 * sun at 50. The morning glows cooler and pinker than the evening. Clouds, fog or rain turn it toward an overcast sky and a storm toward a teal one,
 * each from its night's to its day's colors by the sun's {@link SunPosition#dayness() dayness}. Where the sky is open it leans
 * toward the {@link SeasonTone tone} of the season. Immutable.
 */
final class SkyGradient {
    /** Where the colors of the {@link SkyPalette} sit, as shares of the way down the screen: closer together near the horizon, where it glows. */
    private static final float[] PALETTE_SHARES = {0, 0.34f, 0.62f, 0.84f, 1};
    /** Into how many pieces the curve through them is cut, so no crease shows where one color gives way to the next. */
    private static final int PIECES = 12;
    private static final float[] SHARES = new float[PIECES + 1];
    static {
        for (int i = 0; i <= PIECES; i++) SHARES[i] = i / (float) PIECES;
    }

    /** Up to which elevation the day keeps its blue, and from which on a high noon has all of its deeper one. */
    static final float DAY_UNTIL_DEGREES = 30, NOON_DEGREES = 50;

    /** One step of the sky: the elevation in degrees and the colors there by morning and by evening, at the {@link #SHARES}. */
    private static final class Step {
        final float degrees;
        final int[] morning, evening;

        Step(float degrees, int[] morning, int[] evening) {
            this.degrees = degrees;
            this.morning = spread(morning);
            this.evening = spread(evening);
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
        new Step(DAY_UNTIL_DEGREES, SkyPalette.DAY, SkyPalette.DAY),
        new Step(NOON_DEGREES, SkyPalette.NOON, SkyPalette.NOON),
    };

    private static final int[] OVERCAST_NIGHT = spread(SkyPalette.OVERCAST_NIGHT), OVERCAST_DAY = spread(SkyPalette.OVERCAST_DAY);
    private static final int[] STORM_NIGHT = spread(SkyPalette.STORM_NIGHT), STORM_DAY = spread(SkyPalette.STORM_DAY);

    /** The sky's colors, from the top down, at {@link #SHARES}. */
    private final int[] colors;

    private SkyGradient(int[] colors) { this.colors = colors; }

    /** The sky with the sun at {@code sun}; {@code skyLight}, 0 to 1, is how much of the sky's light the weather lets through. */
    static SkyGradient at(SunPosition sun, float skyLight) { return at(sun, skyLight, false, TimeOfYear.NONE); }

    /**
     * The same sky, where the weather hides it turned toward an overcast one or, {@code stormy}, a storm's, and as far as it
     * is open in the tones of {@code year}'s seasons.
     */
    static SkyGradient at(SunPosition sun, float skyLight, boolean stormy, TimeOfYear year) {
        float elevation = sun.elevation(), dayness = sun.dayness();
        int above = 0;
        while (above < STEPS.length - 1 && STEPS[above].degrees < elevation) above++;
        Step low = STEPS[Math.max(0, above - 1)], high = STEPS[above];
        float share = above == 0 ? 1 : (elevation - low.degrees) / (high.degrees - low.degrees);
        int[] from = low.colors(sun.isRising()), to = high.colors(sun.isRising());
        int[] night = stormy ? STORM_NIGHT : OVERCAST_NIGHT, day = stormy ? STORM_DAY : OVERCAST_DAY;
        int[] colors = new int[SHARES.length];
        for (int i = 0; i < colors.length; i++) colors[i] = Colors.mix(from[i], to[i], share);
        SeasonTone.lean(colors, elevation, year);
        for (int i = 0; i < colors.length; i++) colors[i] = Colors.mix(colors[i], Colors.mix(night[i], day[i], dayness), 1 - skyLight);
        return new SkyGradient(colors);
    }

    /** The colors of one sky of the palette at each of the {@link #SHARES}. */
    private static int[] spread(int[] palette) { return spread(palette, 1); }

    /** The same, where the curve bends by {@code bend} of its full slopes: at 0 each color eases straight into the next. */
    static int[] spread(int[] palette, float bend) {
        int[] colors = new int[SHARES.length];
        for (int i = 0; i < colors.length; i++) colors[i] = onCurve(palette, SHARES[i], bend);
        return colors;
    }

    /**
     * The color {@code share} of the way down one sky of the palette, on a curve that runs through its colors without a
     * corner: a cubic whose slope at each color is that from the one before to the one after, times {@code bend}.
     */
    private static int onCurve(int[] palette, float share, float bend) {
        int below = 1;
        while (below < PALETTE_SHARES.length - 1 && PALETTE_SHARES[below] < share) below++;
        float gap = PALETTE_SHARES[below] - PALETTE_SHARES[below - 1], t = (share - PALETTE_SHARES[below - 1]) / gap;
        int argb = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            float from = channel(palette, below - 1, shift), to = channel(palette, below, shift);
            float value = from + (to - from) * Easing.smooth(t) + bend * gap * t * (1 - t) * ((1 - t) * slope(palette, below - 1, shift) - t * slope(palette, below, shift));
            argb |= Math.max(0, Math.min(255, Math.round(value))) << shift;
        }
        return argb;
    }

    private static float slope(int[] palette, int at, int shift) {
        int before = Math.max(0, at - 1), after = Math.min(palette.length - 1, at + 1);
        return (channel(palette, after, shift) - channel(palette, before, shift)) / (PALETTE_SHARES[after] - PALETTE_SHARES[before]);
    }

    private static int channel(int[] palette, int at, int shift) { return (palette[at] >>> shift) & 0xFF; }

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
