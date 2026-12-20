// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.SunPosition;

/**
 * The screensaver's soft light on the house, from its sky. It comes from the sun by day and from the moon by night,
 * blended through twilight, so from the top right while they stand in their corner and from the lower right while a
 * low sun sinks toward the horizon, more steeply on a portrait screen. Its color, strength and the scene's brightness
 * follow the hour (see {@link HourLight}); clouds, fog and rain make it softer, fainter and greyer and the scene dimmer;
 * a flash of lightning makes both bright for the length of the flash. The top of the sky fills the house's side away
 * from it. A low sun lays the same golden sheen as in the voice skin ({@link HourLight#sheen}), from where it stands:
 * while the sheen glows the light keeps to the sun, and turns to the moon only as it fades. Clouds take the sheen away
 * by the sky light they leave, from {@link #SHEEN_GONE_AT_SKY_LIGHT} down none, and a flash is white, not gold. Pure:
 * the same sky gives the same light.
 */
final class SkyLight {
    /** The soft, neutral light of an overcast sky. */
    static final int OVERCAST = 0xFFE4E8EE;
    /** How much of the scene's brightness an overcast sky leaves. */
    static final float OVERCAST_EXPOSURE = 0.82f;
    /** How much of the light an overcast sky takes away. */
    private static final float OVERCAST_DIMMING = 0.6f;
    /** The light at the height of a lightning flash. */
    private static final int FLASH_WHITE = 0xFFFFFFFF;
    private static final float FLASH_STRENGTH = 0.9f;
    /** The sky light at and below which clouds leave no sheen; above it the sheen grows to its full under a clear sky. */
    static final float SHEEN_GONE_AT_SKY_LIGHT = 0.3f;

    private SkyLight() {}

    /**
     * The light on the house where {@code house} places it on a screen laid out as {@code layout}, with the sun at
     * {@code sun}, the sky {@code sky}, letting through {@code skyLight} of its light (0 to 1, as the weather has it),
     * and a lightning flash of {@code flash} (0 to 1).
     */
    static HouseLight at(SunPosition sun, ShowLayout layout, FigureFit house, SkyGradient sky, float skyLight, float flash) {
        float[] toSun = toward(layout.sunAt(sun), house), toMoon = toward(layout.moon(), house);
        float sheen = HourLight.sheen(sun);
        // While the low sun's sheen glows the light keeps to the sun, so the sheen lies on the side facing it.
        float day = Easing.mix(sun.dayness(), 1, sheen);
        float dx = Easing.mix(toMoon[0], toSun[0], day), dy = Easing.mix(toMoon[1], toSun[1], day);
        // Should the house ever stand on a disc, or the two blend away to nothing, the light keeps to its corner.
        if (!(Math.hypot(dx, dy) > 1e-4)) {
            dx = HouseLight.TOP_RIGHT.towardX();
            dy = HouseLight.TOP_RIGHT.towardY();
        }
        int color = HourLight.color(sun, sky);
        float strength = HourLight.strength(sun);
        float exposure = HourLight.exposure(sun);

        float overcast = 1 - Easing.clamp01(skyLight);
        color = Colors.mix(color, OVERCAST, overcast);
        strength *= 1 - OVERCAST_DIMMING * overcast;
        exposure *= Easing.mix(1, OVERCAST_EXPOSURE, overcast);

        color = Colors.mix(color, FLASH_WHITE, flash);
        strength = Math.max(strength, FLASH_STRENGTH * flash);
        exposure = Easing.mix(exposure, 1, flash);
        sheen *= Easing.clamp01((skyLight - SHEEN_GONE_AT_SKY_LIGHT) / (1 - SHEEN_GONE_AT_SKY_LIGHT)) * (1 - Easing.clamp01(flash));
        return HouseLight.toward(dx, dy, color, strength, exposure, Colors.mix(sky.top(), FLASH_WHITE, flash))
                .withSheen(HourLight.sheenColor(sky), sheen);
    }

    /** The direction from the house's middle to the middle of {@code place}, a unit vector, or 0, 0 on top of it. */
    private static float[] toward(SkyBodyPlace place, FigureFit house) {
        float dx = place.centerX() - house.centerX(), dy = place.centerY() - house.centerY();
        float length = (float) Math.hypot(dx, dy);
        return length > 0 ? new float[] {dx / length, dy / length} : new float[] {0, 0};
    }
}
