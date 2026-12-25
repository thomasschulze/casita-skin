// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * Leads what drifts slowly before the house around its face, as air flows around a thing in its way: it bends aside the
 * more the closer it comes, and back to its own path below. Made for the house at rest with room for its sway. Immutable; one per screen size.
 */
final class FaceClearance {
    /** The face's middle below the house's, and the room kept free to either side and above and below it, in house widths. */
    static final float MIDDLE_Y = 0.12f, HALF_WIDTH = 0.42f, HALF_HEIGHT = 0.34f;
    /** How far from the middle of the face nothing lands on the glass, sideways and up or down, in house widths. */
    private static final float GLASS_WIDE = 0.35f, GLASS_HIGH = 0.27f;

    private final Screen screen;
    private final float centerX, centerY, aside, halfHeight;

    FaceClearance(Screen screen) {
        this.screen = screen;
        FigureFit house = ShowLayout.of(screen).houseAt(0);
        centerX = house.centerX();
        centerY = house.centerY() + MIDDLE_Y * house.houseWidth();
        aside = HALF_WIDTH * house.houseWidth();
        halfHeight = HALF_HEIGHT * house.houseWidth();
    }

    /** Whether {@code x}, {@code y} on the glass lies before the face of the house that {@code fit} places at rest, where nothing lands. */
    static boolean near(FigureFit fit, float x, float y) {
        float house = fit.houseWidth();
        return Math.abs(x - fit.centerX()) < GLASS_WIDE * house && Math.abs(y - fit.centerY() - MIDDLE_Y * house) < GLASS_HIGH * house;
    }

    /** Whether a thing that hits the glass at {@code x}, {@code y} and drops from there would come before that face. */
    static boolean nearOrAbove(FigureFit fit, float x, float y) { return near(fit, x, Math.max(y, fit.centerY() + MIDDLE_Y * fit.houseWidth())); }

    /** Whether this is the clearance on {@code screen}. */
    boolean isFor(Screen screen) { return screen == this.screen; }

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
