// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SunPosition;

/**
 * Where the screensaver's show sits on one screen: the house, just as large and in the same place as the voice skin
 * draws it full screen and swaying to either side by half the padding; the sun and the moon (see {@link
 * SkyBodyPlace}); and the shooting star's path, from the top left of the moon down to the left over the roof. Each
 * comes from fixed shares of the screen, chosen so that on every usual screen shape the sun's rays, the moon and the
 * shooting star keep off the roof and the shooting star off the moon, as ShowSceneTest checks with their sizes. How
 * each looks is left to its drawing. One per screen size; it remembers the sun's place last asked for, so it is not
 * thread safe.
 */
final class ShowLayout {
    /** How far the house sways to either side, as a share of the screen padding around it. */
    static final float SWAY_SHARE = 0.5f;
    /** The shooting star's path, as shares of the screen: from the top, left of the moon, down to the left over the roof. */
    private static final float STAR_FROM_X = 0.72f, STAR_FROM_Y = 0.03f, STAR_TO_X = 0.08f, STAR_TO_Y = 0.33f;

    private final float width;
    private final float height;
    private final FigureFit centered;
    private final float side;
    private final SkyBodyPlace moon;
    private final float starFromX, starFromY, starRunX, starRunY;
    /** The sun last asked for and its place: the clouds and the house ask for the sun of the {@link SunStep step}, which stays for many frames. Not thread safe. */
    private SunPosition lastSun;
    private SkyBodyPlace lastSunPlace;

    private ShowLayout(float width, float height) {
        this.width = width;
        this.height = height;
        side = Math.min(width, height);
        centered = FigureFit.within(0, 0, width, height, FigureFit.FULL_SCREEN_PADDING);
        moon = SkyBodyPlace.inCorner(width, height);
        starFromX = STAR_FROM_X * width;
        starFromY = STAR_FROM_Y * height;
        starRunX = (STAR_TO_X - STAR_FROM_X) * width;
        starRunY = (STAR_TO_Y - STAR_FROM_Y) * height;
    }

    /** The layout of a screen from 0, 0 to {@code width}, {@code height}. */
    static ShowLayout of(float width, float height) {
        return new ShowLayout(width, height);
    }

    /** Whether this is the layout of a screen {@code width} by {@code height}. */
    boolean isFor(float width, float height) {
        return this.width == width && this.height == height;
    }

    /** Where the house goes as it sways to {@code sway}, -1 (left) to 1 (right). */
    FigureFit houseAt(float sway) {
        return centered.shiftedBy(sway * side * FigureFit.FULL_SCREEN_PADDING * SWAY_SHARE);
    }

    /** The moon's place, in the top right corner. */
    SkyBodyPlace moon() { return moon; }

    /** The sun's place where {@code sun} stands: in the moon's corner when high, straight below it when lower. */
    SkyBodyPlace sunAt(SunPosition sun) {
        if (!sun.equals(lastSun)) {
            lastSunPlace = SkyBodyPlace.ofSun(width, height, sun);
            lastSun = sun;
        }
        return lastSunPlace;
    }

    /** How long the screen's shorter side is. */
    float side() { return side; }

    /** How far down the screen the horizon lies: its bottom edge. */
    float horizon() { return height; }

    /** Where the shooting star's head is at {@code progress} along its path, 0 to 1. */
    Spot shootingStarAt(float progress) {
        return new Spot(starFromX + starRunX * progress, starFromY + starRunY * progress);
    }

    /** How far the shooting star's whole path runs to the right, negative to the left, so its tail can trail it. */
    float shootingStarRunX() { return starRunX; }

    /** How far the shooting star's whole path runs down. */
    float shootingStarRunY() { return starRunY; }

    /** A point on the screen. Immutable. */
    static final class Spot {
        private final float x;
        private final float y;

        private Spot(float x, float y) {
            this.x = x;
            this.y = y;
        }

        float x() { return x; }
        float y() { return y; }
    }
}
