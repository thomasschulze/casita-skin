// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.SunPosition;

/**
 * The voice skin's soft light on the house, by the hour. The skin shows no sky, so the light always comes from the top
 * right and takes no weather, but its color, strength and brightness follow the sun as the screensaver's do under a
 * clear sky (see {@link HourLight}). With no sky to show the sunset, the house alone has to, so a low sun and the
 * twilight color it more than in the screensaver. It lays no golden sheen, as no sky here explains a gold on one side;
 * a color with little red keeps its hue all the same and only dims, spared as far as the screensaver's sheen is strong.
 * From {@link HourLight#WARM_FROM_DEGREES} up it is always the plain {@link HouseLight#TOP_RIGHT}. Pure: the same sun
 * gives the same light.
 */
final class VoiceLight {
    /** How much further than {@link HourLight}'s the light's color moves to the low sky's, at the horizon and through twilight. */
    private static final float GLOW_SHARE = 0.5f;
    /** The {@link SunPosition#dayness() dayness} from which on the glow is full, at -6 degrees; below it fades into the night. */
    private static final float GLOW_FULL_DAYNESS = 1 / 3f;

    private VoiceLight() {}

    /** The light on the house with the sun at {@code sun}. */
    static HouseLight at(SunPosition sun) {
        HouseLight day = HouseLight.TOP_RIGHT;
        if (sun.elevation() >= HourLight.WARM_FROM_DEGREES) return day;
        SkyGradient sky = SkyGradient.at(sun, 1);
        float glow = GLOW_SHARE * HourLight.lowSun(sun) * Easing.clamp01(sun.dayness() / GLOW_FULL_DAYNESS);
        int color = Colors.mix(HourLight.color(sun, sky), HourLight.lowSky(sky), glow);
        float strength = day.strength() * HourLight.strength(sun) / HourLight.DAY_STRENGTH;
        int fill = Colors.mix(sky.top(), day.fill(), sun.dayness());
        return HouseLight.toward(day.towardX(), day.towardY(), color, strength, HourLight.exposure(sun), fill).sparingCool(HourLight.sheen(sun));
    }
}
