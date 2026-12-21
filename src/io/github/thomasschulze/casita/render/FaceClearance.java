// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * Leads what drifts slowly before the house around its face, as air flows around a thing in its way: it bends aside the
 * more the closer it comes, and back to its own path below. Made for the house at rest with room for its sway. Immutable; one per screen size.
 */
final class FaceClearance {
    /** The face's middle below the house's, and the room kept free to either side and above and below it, in house widths. */
    private static final float MIDDLE_Y = 0.12f, HALF_WIDTH = 0.42f, HALF_HEIGHT = 0.34f;

    private final float width, height, centerX, centerY, aside, halfHeight;

    FaceClearance(float width, float height) {
        this.width = width;
        this.height = height;
        FigureFit house = ShowLayout.of(width, height).houseAt(0);
        centerX = house.centerX();
        centerY = house.centerY() + MIDDLE_Y * house.houseWidth();
        aside = HALF_WIDTH * house.houseWidth();
        halfHeight = HALF_HEIGHT * house.houseWidth();
    }

    /** Whether this is the clearance on a screen {@code width} by {@code height}. */
    boolean isFor(float width, float height) { return this.width == width && this.height == height; }

    /**
     * Where a thing on its way down at {@code x} is at {@code y}, led around the face on the side of {@code homeX}, which
     * it keeps as it sways.
     */
    float around(float homeX, float x, float y) {
        float off = (y - centerY) / halfHeight, push = aside * (float) Math.exp(-0.18f * off * off * off * off);
        float side = homeX < centerX ? -1 : 1, out = side * (x - centerX);
        return centerX + side * (out + (float) Math.sqrt(out * out + 4 * push * push)) / 2;
    }
}
