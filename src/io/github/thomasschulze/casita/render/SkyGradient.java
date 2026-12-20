// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;

/**
 * The screensaver's sky by the sun's elevation: a color at the top and one at the bottom of the screen, blended
 * between fixed steps of the elevation. At -18 degrees and below it is the dark night sky; it lightens through
 * nautical twilight (-12), dawn or dusk (-6), sunrise or sunset (0) and the golden hour (6) to the plain day sky from
 * 12 degrees, which deepens toward a high noon sun at 50. In the morning the bottom glows rose and peach, in the
 * evening ember and orange. Clouds, fog or rain grey it toward an overcast sky, as dark as the night until the sun's
 * {@link SunPosition#dayness() dayness} lightens it. Stars and moon shine by the sun's {@link SunPosition#starlight()
 * starlight}. Immutable.
 */
final class SkyGradient {
    /** One step of the sky: the elevation in degrees and the colors there, at the top and, by morning and by evening, at the bottom. */
    private static final class Stop {
        final float degrees;
        final int top;
        final int morningBottom;
        final int eveningBottom;

        Stop(float degrees, int top, int morningBottom, int eveningBottom) {
            this.degrees = degrees;
            this.top = top;
            this.morningBottom = morningBottom;
            this.eveningBottom = eveningBottom;
        }

        int bottom(boolean rising) { return rising ? morningBottom : eveningBottom; }
    }

    /** The steps from the night to a high noon, by rising elevation. */
    private static final Stop[] STOPS = {
        new Stop(-18, NightPalette.SKY, NightPalette.SKY, NightPalette.SKY),
        new Stop(-12, TwilightPalette.NAUTICAL_SKY, TwilightPalette.NAUTICAL_LOW_MORNING, TwilightPalette.NAUTICAL_LOW_EVENING),
        new Stop(-6, TwilightPalette.CIVIL_SKY, TwilightPalette.CIVIL_LOW_MORNING, TwilightPalette.CIVIL_LOW_EVENING),
        new Stop(0, TwilightPalette.HORIZON_SKY, TwilightPalette.HORIZON_LOW_MORNING, TwilightPalette.HORIZON_LOW_EVENING),
        new Stop(6, TwilightPalette.GOLDEN_SKY, TwilightPalette.GOLDEN_LOW_MORNING, TwilightPalette.GOLDEN_LOW_EVENING),
        new Stop(12, WeatherPalette.DAY_SKY, WeatherPalette.DAY_SKY_LOW, WeatherPalette.DAY_SKY_LOW),
        new Stop(30, WeatherPalette.DAY_SKY, WeatherPalette.DAY_SKY_LOW, WeatherPalette.DAY_SKY_LOW),
        new Stop(50, TwilightPalette.NOON_SKY, TwilightPalette.NOON_SKY_LOW, TwilightPalette.NOON_SKY_LOW),
    };

    /** Where the sky's colors sit, as shares of the way down the screen. */
    private static final float[] SHARES = {0, 1};

    /** The sky's colors, from the top down, at {@link #SHARES}. */
    private final int[] colors;

    private SkyGradient(int top, int bottom) {
        colors = new int[] {top, bottom};
    }

    /** The sky with the sun at {@code sun}; {@code skyLight}, 0 to 1, is how much of the sky's light the weather lets through. */
    static SkyGradient at(SunPosition sun, float skyLight) {
        float elevation = sun.elevation(), dayness = sun.dayness(), overcast = 1 - skyLight;
        int overcastTop = Colors.mix(NightPalette.SKY, WeatherPalette.OVERCAST_SKY, dayness);
        int overcastBottom = Colors.mix(NightPalette.SKY, WeatherPalette.OVERCAST_SKY_LOW, dayness);
        int clearTop, clearBottom;
        int above = 0;
        while (above < STOPS.length && STOPS[above].degrees < elevation) above++;
        if (above == 0 || above == STOPS.length) {
            Stop held = STOPS[above == 0 ? 0 : STOPS.length - 1];
            clearTop = held.top;
            clearBottom = held.bottom(sun.isRising());
        } else {
            Stop low = STOPS[above - 1], high = STOPS[above];
            float share = (elevation - low.degrees) / (high.degrees - low.degrees);
            clearTop = Colors.mix(low.top, high.top, share);
            clearBottom = Colors.mix(low.bottom(sun.isRising()), high.bottom(sun.isRising()), share);
        }
        return new SkyGradient(Colors.mix(clearTop, overcastTop, overcast), Colors.mix(clearBottom, overcastBottom, overcast));
    }

    /** The color at the top of the screen. */
    int top() { return colors[0]; }

    /** The color at the bottom of the screen. */
    int bottom() { return colors[1]; }

    /** The color {@code share} of the way down the screen, 0 (top) to 1 (bottom). */
    int colorAt(float share) { return Colors.mix(top(), bottom(), share); }

    /** Fills the screen from 0, 0 to {@code width}, {@code height} with the sky; one color without a gradient where it is all one. */
    void draw(Painter painter, float width, float height) {
        if (top() == bottom()) painter.fillRoundRect(0, 0, width, height, 0, top());
        else painter.fillVerticalGradient(0, 0, width, height, colors, SHARES);
    }
}
