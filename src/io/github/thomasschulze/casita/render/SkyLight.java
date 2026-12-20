// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.SunPosition;

/**
 * The screensaver's soft light on the house, from its sky. It comes from the sun by day and from the moon by night,
 * blended through twilight, so from the top right while they stand in their corner and from the lower right while a
 * low sun sinks toward the horizon, more steeply on a portrait screen. By day it is a warm white, warmer and more the
 * color of the low sky as the sun nears the horizon; by night a cool, pale moonlight, fainter; clouds, fog and rain
 * make it softer, fainter and greyer; a flash of lightning makes it bright for the length of the flash. The scene it
 * lights is as bright as the day: dimmer by night and under clouds, fully bright at a flash, and the top of the sky
 * fills the house's side away from it. Pure: the same sky gives the same light.
 */
final class SkyLight {
    /** The moon's pale, cool light. */
    static final int MOONLIGHT = 0xFFDCE6FF;
    /** The soft, neutral light of an overcast sky. */
    static final int OVERCAST = 0xFFE4E8EE;
    /** How strong the light is by a clear day and a clear night: how bright its rim is and how far it shades. */
    static final float DAY_STRENGTH = 0.55f, NIGHT_STRENGTH = 0.35f;
    /** How bright the scene is by a clear night, and how much of that an overcast sky leaves, against a clear day's 1. */
    static final float NIGHT_EXPOSURE = 0.6f, OVERCAST_EXPOSURE = 0.82f;
    /** Below this sun elevation, in degrees, the light warms toward the low sky's color, fully at the horizon. */
    static final float WARM_FROM_DEGREES = 15f;
    /** How much of the low sky's color the light takes at the horizon; the rest stays warm white. */
    private static final float LOW_SKY_SHARE = 0.7f;
    /** How much of the light an overcast sky takes away. */
    private static final float OVERCAST_DIMMING = 0.6f;
    /** The light at the height of a lightning flash. */
    private static final int FLASH_WHITE = 0xFFFFFFFF;
    private static final float FLASH_STRENGTH = 0.9f;

    private SkyLight() {}

    /**
     * The light on the house where {@code house} places it on a screen laid out as {@code layout}, with the sun at
     * {@code sun}, the sky {@code sky}, letting through {@code skyLight} of its light (0 to 1, as the weather has it),
     * and a lightning flash of {@code flash} (0 to 1).
     */
    static HouseLight at(SunPosition sun, ShowLayout layout, FigureFit house, SkyGradient sky, float skyLight, float flash) {
        float[] toSun = toward(layout.sunAt(sun), house), toMoon = toward(layout.moon(), house);
        float day = sun.dayness();
        float dx = Easing.mix(toMoon[0], toSun[0], day), dy = Easing.mix(toMoon[1], toSun[1], day);
        // Should the house ever stand on a disc, or the two blend away to nothing, the light keeps to its corner.
        if (!(Math.hypot(dx, dy) > 1e-4)) {
            dx = HouseLight.TOP_RIGHT.towardX();
            dy = HouseLight.TOP_RIGHT.towardY();
        }
        float warmth = 1 - Easing.clamp01(sun.elevation() / WARM_FROM_DEGREES);
        int daylight = Colors.mix(HouseLight.WARM_WHITE, sky.bottom(), LOW_SKY_SHARE * warmth * warmth);
        int color = Colors.mix(MOONLIGHT, daylight, day);
        float strength = Easing.mix(NIGHT_STRENGTH, DAY_STRENGTH, day);
        float exposure = Easing.mix(NIGHT_EXPOSURE, 1, day);

        float overcast = 1 - Easing.clamp01(skyLight);
        color = Colors.mix(color, OVERCAST, overcast);
        strength *= 1 - OVERCAST_DIMMING * overcast;
        exposure *= Easing.mix(1, OVERCAST_EXPOSURE, overcast);

        color = Colors.mix(color, FLASH_WHITE, flash);
        strength = Math.max(strength, FLASH_STRENGTH * flash);
        exposure = Easing.mix(exposure, 1, flash);
        return HouseLight.toward(dx, dy, color, strength, exposure, Colors.mix(sky.top(), FLASH_WHITE, flash));
    }

    /** The direction from the house's middle to the middle of {@code place}, a unit vector, or 0, 0 on top of it. */
    private static float[] toward(SkyBodyPlace place, FigureFit house) {
        float dx = place.centerX() - house.centerX(), dy = place.centerY() - house.centerY();
        float length = (float) Math.hypot(dx, dy);
        return length > 0 ? new float[] {dx / length, dy / length} : new float[] {0, 0};
    }
}
