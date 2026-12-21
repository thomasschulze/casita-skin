// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * The soft light on the house: where it comes from, its color, how strong it is, how bright the scene is and what color
 * fills the side away from it. It tints the house's color (see {@link LightTint}) and shades its body lighter toward it
 * and darker and cooler away from it (see {@link Shading}). A low sun lays a golden sheen over its side facing the
 * light, where the shading allows (see {@link Shading#sheenShare}). Immutable.
 */
final class HouseLight {
    /** A warm white, the light of a clear day. */
    static final int WARM_WHITE = 0xFFFFF3DC;
    /** The soft, cool light of the sky that fills the voice skin's house by day on its side away from the light. */
    static final int VOICE_FILL = 0xFF9DB4E0;
    /**
     * The voice skin's light by a clear day (see {@link VoiceLight} for the other hours): a warm white from the top
     * right, where the screensaver's sun and moon sit.
     */
    static final HouseLight TOP_RIGHT = toward(1, -1.25f, WARM_WHITE, 0.5f, 1, VOICE_FILL);

    private final float towardX, towardY;
    private final int color;
    private final float strength;
    private final float exposure;
    private final int fill;
    private final int sheenColor;
    private final float sheen;

    private HouseLight(float towardX, float towardY, int color, float strength, float exposure, int fill, int sheenColor, float sheen) {
        this.towardX = towardX;
        this.towardY = towardY;
        this.color = color;
        this.strength = strength;
        this.exposure = exposure;
        this.fill = fill;
        this.sheenColor = sheenColor;
        this.sheen = sheen;
    }

    /**
     * A light that comes from {@code dx}, {@code dy} (on screen, y down; any length but 0) as seen from the house, of
     * {@code color}, shading the house as a light {@code strength} strong (0 to 1, see {@link Shading}), in a scene
     * {@code exposure} bright (0 to 1, 1 by a clear day), its far side filled by light of {@code fill}.
     */
    static HouseLight toward(float dx, float dy, int color, float strength, float exposure, int fill) {
        return toward(dx, dy, color, strength, exposure, fill, color, 0);
    }

    /** The same light with a low sun's sheen of {@code sheenColor} on the house's side facing it, {@code sheen} strong (0 for none to 1). */
    static HouseLight toward(float dx, float dy, int color, float strength, float exposure, int fill, int sheenColor, float sheen) {
        float length = (float) Math.hypot(dx, dy);
        if (!(length > 0)) throw new IllegalArgumentException("a light needs a direction");
        return new HouseLight(dx / length, dy / length, color, Easing.clamp01(strength), Easing.clamp01(exposure), fill, sheenColor, Easing.clamp01(sheen));
    }

    /** The direction toward the light on screen, a unit vector, y down. */
    float towardX() { return towardX; }
    float towardY() { return towardY; }

    /** The light's own color, which tints the house (see {@link LightTint}). */
    int color() { return color; }

    /** How strong the light is, 0 to 1: how far it shades the body. */
    float strength() { return strength; }

    /** How bright the scene is, 0 to 1: 1 by a clear day, less by night and under clouds. */
    float exposure() { return exposure; }

    /** The color of the light that fills the house's side away from this one: the sky's. */
    int fill() { return fill; }

    /** The color of the low sun's sheen. */
    int sheenColor() { return sheenColor; }

    /** How strong the low sun's sheen is, 0 (none, by day and by night) to 1. */
    float sheen() { return sheen; }
}
