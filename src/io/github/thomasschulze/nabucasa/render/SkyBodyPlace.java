// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.render;

/**
 * Where the sun by day and the moon at night sit: the same disc in the same place, high in the top right corner and
 * as far from the top edge as from the right one, clear of the house's roof and thought bubbles on landscape and
 * portrait screens. The far reach of the sun's rays stays on the screen. Immutable.
 */
final class SkyBodyPlace {
    /** The disc's radius, as a share of the screen's shorter side. */
    static final float RADIUS = 0.065f;
    /** How far the disc's middle sits from the top edge and from the right edge, as a share of the shorter side. */
    static final float INSET = 0.17f;

    private final float centerX;
    private final float centerY;
    private final float radius;

    private SkyBodyPlace(float centerX, float centerY, float radius) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.radius = radius;
    }

    /** The place on a screen from 0, 0 to {@code width}, {@code height}. */
    static SkyBodyPlace inCorner(float width, float height) {
        float side = Math.min(width, height);
        return new SkyBodyPlace(width - INSET * side, INSET * side, RADIUS * side);
    }

    float centerX() { return centerX; }
    float centerY() { return centerY; }
    float radius() { return radius; }
}
