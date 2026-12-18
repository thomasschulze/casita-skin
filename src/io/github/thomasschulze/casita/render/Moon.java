// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SkyBodyMotion;

/**
 * The night's crescent moon. As it moves, the crescent rocks a little one way and back and swells a little. Clouds,
 * fog or rain dim it like the stars. Immutable.
 */
final class Moon {
    /** How far the crescent rocks at a full swing, in degrees. */
    static final float ROCK_DEGREES = 15f;
    /** How much larger the moon swells at a full flare, as a share of its rest size. */
    static final float SWELL = 0.08f;
    /** Where the sky's disc that cuts the crescent sits from the moon's middle, and its radius, in disc radii. */
    private static final float CUT_X = 0.45f, CUT_Y = -0.2f, CUT_RADIUS = 0.9f;

    /**
     * Draws the moon in its place: the moon, then the sky over most of it. The cut is drawn in the sky's color at the
     * moon's height, so it does not show, also with the moon dimmed.
     *
     * @param starlight how much of the moon shows through, 0 to 1
     * @param skyColor the sky's color at the moon's height
     */
    void draw(Painter painter, SkyBodyPlace place, SkyBodyMotion motion, float starlight, int skyColor) {
        float r = place.radius() * (1 + SWELL * motion.flare()), cx = place.centerX(), cy = place.centerY();
        painter.fillCircle(cx, cy, r, Colors.fade(NightPalette.MOON, starlight));
        double rock = Math.toRadians(ROCK_DEGREES * motion.swing());
        float cos = (float) Math.cos(rock), sin = (float) Math.sin(rock);
        float cutX = CUT_X * cos - CUT_Y * sin, cutY = CUT_X * sin + CUT_Y * cos;
        painter.fillCircle(cx + r * cutX, cy + r * cutY, r * CUT_RADIUS, skyColor);
    }
}
