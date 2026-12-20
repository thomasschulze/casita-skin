// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * Casita's color under a {@link HouseLight}. The light's color multiplies the house's, as light does a surface, a share
 * of it so the house keeps its own color. As in a renderer, that color is first divided by its own luminance, so it
 * moves the house's hue and leaves its brightness; the scene's brightness ({@link HouseLight#exposure()}) alone dims
 * it, by night and under clouds. The side away from the light leans toward the color the light that fills it gives it
 * ({@link HouseLight#fill()}), the top of the sky. Two caps keep the color a person chose for the house recognizable:
 * the light's hue takes no channel below {@link #TINT_FLOOR} of what it was, and the house stays at least
 * {@link #MIN_LUMINANCE} as bright as its own color. Stateless.
 */
final class LightTint {
    /** How much of the light's hue colors the house; the rest of the light is white. */
    static final float TINT_SHARE = 0.8f;
    /** The least of any channel the light's hue leaves, so a deep orange or blue light only leans the color. */
    static final float TINT_FLOOR = 0.6f;
    /** The least of its own brightness the house keeps, however dim the scene. */
    static final float MIN_LUMINANCE = 0.72f;
    /** How far the side away from the light moves toward the fill light's color. */
    static final float FILL_SHARE = 0.35f;

    private LightTint() {}

    /** The color the house painted {@code body} shows in {@code light}. */
    static int lit(int body, HouseLight light) {
        int color = light.color();
        float luminance = Colors.luminance(color), exposure = light.exposure();
        int lit = Colors.scaled(body, tint(color, 16, luminance) * exposure, tint(color, 8, luminance) * exposure,
                tint(color, 0, luminance) * exposure);
        float floor = MIN_LUMINANCE * Colors.luminance(body), seen = Colors.luminance(lit);
        return seen < floor && seen > 0 ? Colors.scaled(lit, floor / seen) : lit;
    }

    /** How much of one channel of the body, at {@code shift} in its ARGB, the light of {@code color} lets through. */
    private static float tint(int color, int shift, float luminance) {
        float hue = luminance > 0 ? ((color >>> shift) & 0xFF) / 255f / luminance : 1;
        return Math.max(TINT_FLOOR, Easing.mix(1, hue, TINT_SHARE));
    }

    /** The shade of {@code lit}, the house's color in {@code light}, on its side away from the light. */
    static int shadow(int lit, HouseLight light) {
        return Colors.mix(lit, Colors.multiply(lit, Colors.normalized(light.fill())), FILL_SHARE);
    }
}
