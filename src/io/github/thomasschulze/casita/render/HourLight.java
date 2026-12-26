// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.SunPosition;

/**
 * The key light by the hour, one rule for the screensaver ({@link SkyLight}) and the voice skin ({@link VoiceLight}):
 * its color, how strong it is and how bright the scene it lights is, before any weather. By day it is a warm white,
 * warmer and more the color of the low sky as the sun nears the horizon; by night a cool, pale moonlight, fainter, in a
 * dimmer scene; through twilight it blends from one to the other by the sun's {@link SunPosition#dayness() dayness}.
 * Pure.
 */
final class HourLight {
    /** The moon's pale, cool light. */
    static final int MOONLIGHT = 0xFFDCE6FF;
    /** How strong the light is by a clear day and a clear night: how far it shades. */
    static final float DAY_STRENGTH = 0.55f, NIGHT_STRENGTH = 0.35f;
    /** How bright the scene is by a clear night, against a clear day's 1. */
    static final float NIGHT_EXPOSURE = 0.6f;
    /** Below this sun elevation, in degrees, the light warms toward the low sky's color, fully at the horizon. */
    static final float WARM_FROM_DEGREES = 15f;
    /** How much of the low sky's color the light takes at the horizon; the rest stays warm white. */
    private static final float LOW_SKY_SHARE = 0.7f;
    /**
     * Where the low sky's color is taken, as a share of the way down the screen: just above the horizon, between its
     * pale gold and the richer band of ember, rose or orange over it, the color the low sun's light has.
     */
    private static final float LOW_SKY_AT = 0.92f;

    /** The light honey gold the low sky's color is lifted toward for the sheen, so it lies over a blue without greying it. */
    private static final int HONEY = 0xFFFFE08A;
    /** How far the sheen's color moves from the low sky's to {@link #HONEY}. */
    private static final float HONEY_SHARE = 0.5f;
    /** The warm white the sheen's color is lifted a little toward, so a pale gold that leaves Casita's own color the lead. */
    private static final int PALE = 0xFFFFF8F0;
    /** How far the sheen's color is lifted toward {@link #PALE} while the sun is up. */
    private static final float PALE_SHARE = 0.3f;
    /**
     * By this sun elevation, in degrees, the sheen's color is no longer lifted toward {@link #PALE}: the afterglow is a
     * warmer gold than the sun's own light, so a blue under it stays warm and not grey.
     */
    private static final float UNLIFTED_BY_DEGREES = -6f;
    /** Below this sun elevation, in degrees, the sheen fades out, gone at {@link SunPosition#DARK_DEGREES}. */
    private static final float SHEEN_FULL_DOWN_TO_DEGREES = -2f;
    /** How strong the sheen of a rising sun is at the most: the morning's light is softer. */
    private static final float MORNING_SHEEN = 0.85f;

    private HourLight() {}

    /** The light's color with the sun at {@code sun} in the sky {@code sky}. */
    static int color(SunPosition sun, SkyGradient sky) {
        int daylight = Colors.mix(HouseLight.WARM_WHITE, lowSky(sky), LOW_SKY_SHARE * lowSun(sun));
        return Colors.mix(MOONLIGHT, daylight, sun.dayness());
    }

    /** The color of the low sky in {@code sky}, which a low sun's light takes. */
    static int lowSky(SkyGradient sky) { return sky.colorAt(LOW_SKY_AT); }

    /** How strong the light is, 0 to 1. */
    static float strength(SunPosition sun) { return Easing.mix(NIGHT_STRENGTH, DAY_STRENGTH, sun.dayness()); }

    /** How bright the scene is, 0 to 1. */
    static float exposure(SunPosition sun) { return Easing.mix(NIGHT_EXPOSURE, 1, sun.dayness()); }

    /**
     * How strong the low sun's sheen is in the screensaver, 0 to 1, and how far the voice skin, which has none, spares a
     * color with little red the low sun's hue: none from {@link #WARM_FROM_DEGREES} up, growing along a smooth curve,
     * nearly full by 3 degrees, holding to {@link #SHEEN_FULL_DOWN_TO_DEGREES} and fading out by {@link
     * SunPosition#DARK_DEGREES}; a rising sun's at most {@link #MORNING_SHEEN}.
     */
    static float sheen(SunPosition sun) {
        float elevation = sun.elevation();
        float rise = Easing.smooth(warmth(sun));
        float fall = Easing.smooth((elevation - SunPosition.DARK_DEGREES) / (SHEEN_FULL_DOWN_TO_DEGREES - SunPosition.DARK_DEGREES));
        float share = Math.min(rise, fall);
        return (1 - (1 - share) * (1 - share)) * (sun.isRising() ? MORNING_SHEEN : 1);
    }

    /**
     * The color of the screensaver's sheen with the sun at {@code sun} in {@code sky}: its low color lifted toward
     * {@link #HONEY}, then, while the sun is up, a little toward {@link #PALE}, so a pale peach by morning and a pale honey
     * by evening. Below the horizon it is lifted ever less, along a smooth curve, and not at all by
     * {@link #UNLIFTED_BY_DEGREES}.
     */
    static int sheenColor(SunPosition sun, SkyGradient sky) {
        float set = Easing.smooth(sun.elevation() / UNLIFTED_BY_DEGREES);
        return Colors.mix(Colors.mix(lowSky(sky), HONEY, HONEY_SHARE), PALE, PALE_SHARE * (1 - set));
    }

    /** How low the sun is: 0 from {@link #WARM_FROM_DEGREES} up, growing ever faster to 1 at the horizon and below. */
    static float lowSun(SunPosition sun) {
        float warmth = warmth(sun);
        return warmth * warmth;
    }

    /** How far the sun has sunk from {@link #WARM_FROM_DEGREES} to the horizon, 0 to 1. */
    private static float warmth(SunPosition sun) { return 1 - Easing.clamp01(sun.elevation() / WARM_FROM_DEGREES); }
}
