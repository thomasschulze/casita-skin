// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * The soft light on the house: where it comes from, its color, how strong it is, how bright the scene is and what color
 * fills the side away from it. It tints the house's color (see {@link LightTint}), gives the house a thin rim of light
 * on its side (see {@link RimLight}) and shades its body lighter toward it and cooler away from it (see {@link
 * Shading}). Immutable.
 */
final class HouseLight {
    /** A warm white, the light of a clear day. */
    static final int WARM_WHITE = 0xFFFFF3DC;
    /** The soft, cool light of the sky that fills the voice skin's house on its side away from the light. */
    static final int VOICE_FILL = 0xFF9DB4E0;
    /** A warm white light from the top right, where the screensaver's sun and moon sit. */
    static final HouseLight TOP_RIGHT = toward(1, -1.25f, WARM_WHITE, 0.5f, 1, VOICE_FILL);

    private final float towardX, towardY;
    private final int color;
    private final float strength;
    private final float exposure;
    private final int fill;

    private HouseLight(float towardX, float towardY, int color, float strength, float exposure, int fill) {
        this.towardX = towardX;
        this.towardY = towardY;
        this.color = color;
        this.strength = strength;
        this.exposure = exposure;
        this.fill = fill;
    }

    /**
     * A light that comes from {@code dx}, {@code dy} (on screen, y down; any length but 0) as seen from the house, of
     * {@code color}, lighting the rim {@code strength} of the way from the house's color to its own, 0 to 1, in a scene as
     * bright as a clear day, its far side filled by white light, which leaves it the lit color.
     */
    static HouseLight toward(float dx, float dy, int color, float strength) {
        return toward(dx, dy, color, strength, 1, 0xFFFFFFFF);
    }

    /**
     * Such a light in a scene {@code exposure} bright (0 to 1, 1 by a clear day), its far side filled by light of
     * {@code fill}.
     */
    static HouseLight toward(float dx, float dy, int color, float strength, float exposure, int fill) {
        float length = (float) Math.hypot(dx, dy);
        if (!(length > 0)) throw new IllegalArgumentException("a light needs a direction");
        return new HouseLight(dx / length, dy / length, color, Easing.clamp01(strength), Easing.clamp01(exposure), fill);
    }

    /** The direction toward the light on screen, a unit vector, y down. */
    float towardX() { return towardX; }
    float towardY() { return towardY; }

    /** The color of the rim on a house that shows {@code body} in this light. */
    int rimColor(int body) { return Colors.mix(body, color, strength); }

    /** The light's own color, for the tests. */
    int color() { return color; }

    /** How strong the light is, 0 to 1: how far it lights the rim toward its color, and how far it shades the body. */
    float strength() { return strength; }

    /** How bright the scene is, 0 to 1: 1 by a clear day and in the voice skin, less by night and under clouds. */
    float exposure() { return exposure; }

    /** The color of the light that fills the house's side away from this one: the top of the sky. */
    int fill() { return fill; }
}
