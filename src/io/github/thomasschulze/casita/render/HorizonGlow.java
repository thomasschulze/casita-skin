// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.SunPosition;

/**
 * The light of a low sun along the horizon, the bottom edge of the screen: a belt across the whole screen and a
 * stronger, smaller glow within it, both around where the sun stands. It comes up from 14 degrees down, is strongest
 * from 4 degrees to 2 below the horizon and, when the sun has set, stays as a belt of rose or ember light until -14 degrees.
 * Clouds, fog or rain hide it by the sky's light they let through. Immutable.
 */
final class HorizonGlow {
    /** The elevations, in degrees, between which it shows and between which it is strongest. */
    private static final float LOWEST = -14f, FULL_FROM = -2f, FULL_TO = 4f, HIGHEST = 14f;
    /** Above the first elevation the sun's own gold colors it, below the second the afterglow. */
    private static final float GOLD_DEGREES = 2f, AFTERGLOW_DEGREES = -5f;
    /** How far the belt and the core within it reach to either side and up, as shares of the screen's width and height. */
    private static final float BELT_WIDTH = 1.1f, BELT_HEIGHT = 0.46f, CORE_WIDTH = 0.5f, CORE_HEIGHT = 0.3f;
    private static final float BELT_OPACITY = 0.5f, CORE_OPACITY = 0.6f;

    /**
     * Draws the light of {@code sun}, which stands in {@code place}, on a screen from 0, 0 to {@code width}, {@code height}.
     *
     * @param skyLight how much of the sky's light the weather lets through, 0 to 1
     */
    void draw(Painter painter, SkyBodyPlace place, SunPosition sun, float width, float height, float skyLight) {
        float strength = strength(sun.elevation()) * skyLight;
        if (strength <= 0) return;
        float gold = Easing.smooth((sun.elevation() - AFTERGLOW_DEGREES) / (GOLD_DEGREES - AFTERGLOW_DEGREES));
        int belt = sun.isRising() ? Colors.mix(SkyPalette.DAWN_BELT, SkyPalette.SUNRISE_BELT, gold) : Colors.mix(SkyPalette.DUSK_BELT, SkyPalette.SUNSET_BELT, gold);
        int core = sun.isRising() ? Colors.mix(SkyPalette.DAWN_CORE, SkyPalette.SUNRISE_CORE, gold) : Colors.mix(SkyPalette.DUSK_CORE, SkyPalette.SUNSET_CORE, gold);
        painter.save();
        painter.translate(place.centerX(), height);
        painter.scale(BELT_WIDTH * width, BELT_HEIGHT * height);
        painter.fillGlow(0, 0, 1, Colors.fade(belt, BELT_OPACITY * strength));
        painter.scale(CORE_WIDTH / BELT_WIDTH, CORE_HEIGHT / BELT_HEIGHT);
        painter.fillGlow(0, 0, 1, Colors.fade(core, CORE_OPACITY * strength));
        painter.restore();
    }

    private static float strength(float elevation) {
        return elevation < FULL_FROM ? Easing.smooth((elevation - LOWEST) / (FULL_FROM - LOWEST)) : Easing.smooth((HIGHEST - elevation) / (HIGHEST - FULL_TO));
    }
}
