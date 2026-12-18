// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * The soft light on the house: where it comes from, its color and how strong it is. It gives the house a thin rim of
 * light on that side (see {@link RimLight}) and shades its body lighter toward it and darker away from it (see
 * {@link Shading}); the house's own color stays as it is. Immutable.
 */
final class HouseLight {
    /** A warm white, the light of a clear day. */
    static final int WARM_WHITE = 0xFFFFF3DC;
    /** A warm white light from the top right, where the screensaver's sun and moon sit. */
    static final HouseLight TOP_RIGHT = toward(1, -1.25f, WARM_WHITE, 0.5f);

    private final float towardX, towardY;
    private final int color;
    private final float strength;

    private HouseLight(float towardX, float towardY, int color, float strength) {
        this.towardX = towardX;
        this.towardY = towardY;
        this.color = color;
        this.strength = strength;
    }

    /**
     * A light that comes from {@code dx}, {@code dy} (on screen, y down; any length but 0) as seen from the house, of
     * {@code color}, lighting the rim {@code strength} of the way from the house's color to its own, 0 to 1.
     */
    static HouseLight toward(float dx, float dy, int color, float strength) {
        float length = (float) Math.hypot(dx, dy);
        if (!(length > 0)) throw new IllegalArgumentException("a light needs a direction");
        return new HouseLight(dx / length, dy / length, color, Math.max(0, Math.min(1, strength)));
    }

    /** The direction toward the light on screen, a unit vector, y down. */
    float towardX() { return towardX; }
    float towardY() { return towardY; }

    /** The color of the rim on a house painted {@code body}. */
    int rimColor(int body) { return Colors.mix(body, color, strength); }

    /** The light's own color, for the tests. */
    int color() { return color; }

    /** How strong the light is, 0 to 1: how far it lights the rim toward its color, and how far it shades the body. */
    float strength() { return strength; }
}
