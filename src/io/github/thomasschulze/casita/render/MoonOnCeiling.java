// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;


/** The moon behind a closed sky's ceiling: a faint, wide patch of its light, which comes on as the sun's glow leaves the clouds. Immutable. */
final class MoonOnCeiling {
    /** How far the patch reaches, as a share of the screen's shorter side, and how strong it is at most. */
    private static final float REACH = 0.3f, STRENGTH = 0.3f;
    /** Below which elevation of the sun, in degrees, it comes on, and below which it is full. */
    private static final float FROM = -6, FULL = -12;

    private final float x, y, radius;
    private final int color;

    /**
     * The patch of the moon in {@code place} on {@code screen}, in {@code light}, with the sun {@code elevation} degrees high and the stars as
     * bright as {@code starlight}, 0 to 1, while a lightning flash of {@code flash} outshines it.
     */
    MoonOnCeiling(SkyBodyPlace place, Screen screen, int light, float elevation, float starlight, float flash) {
        x = place.centerX();
        y = place.centerY();
        radius = REACH * screen.side;
        float shows = starlight * Easing.smooth((FROM - elevation) / (FROM - FULL)) * (1 - flash);
        color = shows > 0.01f ? Colors.fade(light, STRENGTH * shows) : 0;
    }

    void draw(Painter painter) {
        if (color != 0) painter.fillGlow(x, y, radius, color);
    }
}
