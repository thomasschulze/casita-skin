// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pixelguy;

/** The screen's grid of cells in which Pixelguy, his rope, his parachute, his spell and the sports cars are drawn, all on it, so his hands stay on what they hold. */
final class PixelguyGrid {
    private PixelguyGrid() {}

    /** How large a cell is on the screen beside the house that {@code fit} places. */
    static float cell(FigureFit fit) { return fit.houseWidth() / Pixelguy.CELLS_PER_HOUSE; }

    /** The house's resting floor line on the screen, on which the rows of cells stand. */
    static float floor(FigureFit fit) { return fit.centerY() + CasitaGeometry.FLOOR_Y * fit.houseWidth(); }

    /**
     * The column in which {@code x} house widths from the house's middle lies. Two places a whole number of cells apart
     * are always as many columns apart.
     */
    static int column(FigureFit fit, float x) {
        return (int) Math.round(fit.centerX() / (double) cell(fit) + (double) x * Pixelguy.CELLS_PER_HOUSE - 0.5);
    }

    /** The whole cells nearest to {@code length} house widths: how many rows up a height lies. */
    static int cells(float length) { return Math.round(length * Pixelguy.CELLS_PER_HOUSE); }
}
