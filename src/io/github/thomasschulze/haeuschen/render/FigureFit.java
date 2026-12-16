// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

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

    /** The fit inside the box at {@code left}, {@code top}, with {@code padding} as a share of its shorter side. */
    public static FigureFit within(float left, float top, float width, float height, float padding) {
        float inset = Math.min(width, height) * padding;
        float house = Math.max(0, Math.min((width - 2 * inset) / CasitaGeometry.FIGURE_WIDTH, (height - 2 * inset) / CasitaGeometry.FIGURE_HEIGHT));
        return new FigureFit(left + width / 2, top + height / 2 + CasitaGeometry.FIGURE_DROP * house, house);
    }

    public float centerX() { return centerX; }
    public float centerY() { return centerY; }
    public float houseWidth() { return houseWidth; }
}
