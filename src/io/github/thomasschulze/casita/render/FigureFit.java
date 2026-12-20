// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * Where the house goes in a box: as large as the whole figure, sound waves, bubbles and z's included, fits inside
 * the padding, with the house a little below the middle so the bubbles have room above it. Immutable.
 */
public final class FigureFit {
    /** Voice Only's padding around the mark full screen, as a share of the box's shorter side. */
    public static final float FULL_SCREEN_PADDING = 0.08f;
    /** The padding inside the docked card, as a share of its shorter side. */
    public static final float DOCKED_PADDING = 0.1f;

    private final float centerX;
    private final float centerY;
    private final float houseWidth;

    private FigureFit(float centerX, float centerY, float houseWidth) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.houseWidth = houseWidth;
    }

    /**
     * The fit inside the box from {@code left}, {@code top} to {@code right}, {@code bottom}, the same edges
     * {@link Painter} takes, with {@code paddingFraction} as a share of the box's shorter side, such as
     * {@link #FULL_SCREEN_PADDING}.
     */
    public static FigureFit within(float left, float top, float right, float bottom, float paddingFraction) {
        if (!(paddingFraction >= 0)) {
            throw new IllegalArgumentException("paddingFraction must not be negative, was " + paddingFraction);
        }
        float width = Math.max(0, right - left);
        float height = Math.max(0, bottom - top);
        float inset = Math.min(width, height) * paddingFraction;
        float house = Math.max(0, Math.min((width - 2 * inset) / CasitaGeometry.FIGURE_WIDTH, (height - 2 * inset) / CasitaGeometry.FIGURE_HEIGHT));
        return new FigureFit(left + width / 2, top + height / 2 + CasitaGeometry.FIGURE_DROP * house, house);
    }

    /** The same fit moved {@code dx} to the right, such as for the screensaver's slow sway. */
    public FigureFit shiftedBy(float dx) { return new FigureFit(centerX + dx, centerY, houseWidth); }

    /**
     * The fit {@code amount} of the way from this one to {@code target}, 0 to 1, such as while the house steps aside
     * for KS's result panel: it glides and shrinks rather than jumping.
     */
    public FigureFit towards(FigureFit target, float amount) {
        return new FigureFit(Easing.mix(centerX, target.centerX, amount), Easing.mix(centerY, target.centerY, amount),
                Easing.mix(houseWidth, target.houseWidth, amount));
    }

    /** How far {@code target}'s middle lies to the right of this one's, in this fit's house widths. */
    public float housesAcrossTo(FigureFit target) { return houseWidth > 0 ? (target.centerX - centerX) / houseWidth : 0; }

    /** How far {@code target}'s middle lies below this one's, in this fit's house widths. */
    public float housesDownTo(FigureFit target) { return houseWidth > 0 ? (target.centerY - centerY) / houseWidth : 0; }

    public float centerX() { return centerX; }
    public float centerY() { return centerY; }
    public float houseWidth() { return houseWidth; }
    /** The height of the floor the house stands on at rest. */
    public float floorY() { return centerY + CasitaGeometry.FLOOR_Y * houseWidth; }
}
