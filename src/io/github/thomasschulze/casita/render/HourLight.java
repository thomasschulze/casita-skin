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

    private HourLight() {}

    /** The light's color with the sun at {@code sun} in the sky {@code sky}. */
    static int color(SunPosition sun, SkyGradient sky) {
        int daylight = Colors.mix(HouseLight.WARM_WHITE, sky.bottom(), LOW_SKY_SHARE * lowSun(sun));
        return Colors.mix(MOONLIGHT, daylight, sun.dayness());
    }

    /** How strong the light is, 0 to 1. */
    static float strength(SunPosition sun) { return Easing.mix(NIGHT_STRENGTH, DAY_STRENGTH, sun.dayness()); }

    /** How bright the scene is, 0 to 1. */
    static float exposure(SunPosition sun) { return Easing.mix(NIGHT_EXPOSURE, 1, sun.dayness()); }

    /** How low the sun is: 0 from {@link #WARM_FROM_DEGREES} up, growing ever faster to 1 at the horizon and below. */
    static float lowSun(SunPosition sun) {
        float warmth = 1 - Easing.clamp01(sun.elevation() / WARM_FROM_DEGREES);
        return warmth * warmth;
    }
}
