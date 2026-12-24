// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pixelguy;
import io.github.thomasschulze.casita.animation.Rope;

/**
 * Draws the {@link Rope} from the top of the screen down to its knotted end, as pixel art in Pixelguy's cells and on his
 * grid, so his hands stay on it: five cells wide with a dark edge, a strip of light toward the top right and a twist every
 * {@link #TWIST} rows, counted from its end so the twists travel with it. Where it hangs straight one strip fills many
 * rows, as a tall screen shows some 600 of them. Stateless.
 */
final class RopeRenderer {
    /** How far the rope reaches to either side of its middle column, its knot too, in cells. */
    private static final int HALF_WIDTH = 2, KNOT_HALF_WIDTH = 3;
    /** How many rows the knot at its end is high, and how many lie between two twists. */
    private static final int KNOT = 6, TWIST = 8;
    private static final int EDGE = 0xFF5B3D24, FIBRE = 0xFFC4955A, GLEAM = 0xFFE6C48C, GROOVE = 0xFF8E6236;

    /** How far across the rope a low sun's gold lies on its strip of light; the rest of it is too dark to take any that shows. */
    private static final float GLEAM_SHARE = 0.05f;

    /** Draws {@code rope} beside the house that {@code fit} places, in {@code light}. */
    void draw(Painter painter, Rope rope, FigureFit fit, PropLight light) {
        float cell = PixelguyGrid.cell(fit);
        if (!(cell > 0)) return;
        float floor = PixelguyGrid.floor(fit);
        int end = PixelguyGrid.cells(rope.end()), top = (int) Math.ceil(floor / cell);
        if (end >= top) return;
        int middle = PixelguyGrid.column(fit, 0);
        int edge = light.lit(EDGE), fibre = light.lit(FIBRE), gleam = light.gilded(light.lit(GLEAM), GLEAM_SHARE), groove = light.lit(GROOVE);
        // From the top down, each stretch that hangs straight in one piece, reaching a little under the next.
        for (int above = top, below; above > end; above = below) {
            int column = middle + swing(rope, above - 1);
            below = above - 1;
            while (below > end && middle + swing(rope, below - 1) == column) below--;
            float overlap = below > end ? PixelGrid.RUN_OVERLAP : 0;
            fill(painter, column - HALF_WIDTH, column + HALF_WIDTH, above, below - overlap, floor, cell, edge);
            fill(painter, column - HALF_WIDTH + 1, column + HALF_WIDTH - 1, above, below - overlap, floor, cell, fibre);
            fill(painter, column + 1, column + 1, above, below - overlap, floor, cell, gleam);
        }
        for (int row = end + KNOT; row < top; row += TWIST) {
            for (int step = 0; step < 3; step++) {
                int column = middle + swing(rope, row + step) - 1 + step;
                fill(painter, column, column, row + step + 1, row + step, floor, cell, groove);
            }
        }
        int column = middle + swing(rope, end);
        fill(painter, column - KNOT_HALF_WIDTH, column + KNOT_HALF_WIDTH, end + KNOT - 1, end + 1, floor, cell, edge);
        fill(painter, column - KNOT_HALF_WIDTH + 1, column + KNOT_HALF_WIDTH - 1, end + KNOT, end, floor, cell, edge);
        fill(painter, column - KNOT_HALF_WIDTH + 1, column + KNOT_HALF_WIDTH - 1, end + KNOT - 1, end + 1, floor, cell, fibre);
        fill(painter, column, column + 1, end + KNOT - 1, end + KNOT - 3, floor, cell, gleam);
    }

    /** How many cells the rope is to the right of its middle in the row that lies {@code row} rows above the floor. */
    private static int swing(Rope rope, int row) {
        return PixelguyGrid.cells(rope.swingAt(row / Pixelguy.CELLS_PER_HOUSE));
    }

    /** Fills the columns {@code first} to {@code last} from {@code above} rows over the floor down to {@code below}. */
    private static void fill(Painter painter, int first, int last, int above, float below, float floor, float cell, int color) {
        painter.fillRoundRect(first * cell, floor - above * cell, (last + 1) * cell, floor - below * cell, 0, color);
    }
}
