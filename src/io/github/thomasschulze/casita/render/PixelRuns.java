// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * Fills a pixel sprite's colored cells in runs of one color, or of one material under a light, along each row. A run
 * reaches a quarter cell under the next
 * run in its row and under the row below where the sprite goes on there, both drawn after it, so no seam shows what lies
 * behind between cells. Where the cell below the next run is bare, the reach under the next run is a strip of its own,
 * one row high, so no corner of the run lies on what is behind. The disguise, Pixelguy, his head at the wheel
 * and his parachute share it.
 */
final class PixelRuns {
    /** Over how much of a cell one color of a run gives way to the next, too little to see. */
    private static final float STEP = 0.04f;

    /**
     * Fills {@code colors}, {@code columns} by {@code rows} cells row after row, 0 where the sprite is not, on
     * {@code painter}, the first cell's corner at {@code left}, {@code top} and each cell {@code cell} wide.
     */
    static void fill(Painter painter, int[] colors, int columns, int rows, float left, float top, float cell) {
        fill(painter, colors, colors, columns, rows, left, top, cell, Edges.NONE);
    }

    /**
     * The same for cells of a few {@code materials}, 0 where the sprite is not, whose {@code colors} a light changes from
     * place to place: a run goes on through one material, and where its color changes it is filled with a blend that steps
     * from cell to cell, so the light takes no fill more. What lies beside the screen's {@code edges} is left out.
     */
    static void fill(Painter painter, int[] materials, int[] colors, int columns, int rows, float left, float top, float cell, Edges edges) {
        for (int row = 0; row < rows; row++) {
            for (int column = 0, end; column < columns; column = end) {
                int first = row * columns + column, at = first;
                boolean goesOn = goesOnBelow(colors, columns, rows, row, column);
                end = column + 1;
                while (end < columns && (materials[at + 1] == materials[at] || colors[at + 1] == colors[at]) && goesOnBelow(colors, columns, rows, row, end) == goesOn) {
                    end++;
                    at++;
                }
                if (colors[first] == 0) continue;
                float right = end < columns && colors[at + 1] != 0 ? PixelGrid.RUN_OVERLAP : 0, down = goesOn ? PixelGrid.RUN_OVERLAP : 0;
                float y = top + row * cell, from = left + column * cell, x = left + end * cell;
                boolean strip = right > 0 && down > 0 && !goesOnBelow(colors, columns, rows, row, end);
                float to = strip ? x : x + right * cell;
                if (!edges.hide(from, to)) fillRun(painter, colors, first, at, from, y, to, y + (1 + down) * cell, cell);
                if (strip && !edges.hide(x - right * cell, x + right * cell)) painter.fillRoundRect(x - right * cell, y, x + right * cell, y + cell, 0, colors[at]);
            }
        }
    }

    /** Fills the box with the {@code colors} from {@code first} to {@code last}, each a cell wide from its left on. */
    private static void fillRun(Painter painter, int[] colors, int first, int last, float left, float top, float right, float bottom, float cell) {
        int steps = 0, from = 0, to = 0;
        for (int i = first + 1; i <= last; i++) {
            if (colors[i] == colors[i - 1]) continue;
            if (steps++ == 0) from = i;
            to = i;
        }
        if (steps == 0) {
            painter.fillRoundRect(left, top, right, bottom, 0, colors[first]);
            return;
        }
        // Laid from the first step to the last, so that runs that start elsewhere share one blend.
        float length = to - from + STEP;
        int[] argbs = new int[2 * steps];
        float[] shares = new float[2 * steps];
        for (int i = from, k = 0; i <= to; i++) {
            if (colors[i] == colors[i - 1]) continue;
            argbs[k] = colors[i - 1];
            shares[k++] = (i - from) / length;
            argbs[k] = colors[i];
            shares[k++] = i == to ? 1 : (i - from + STEP) / length;
        }
        float start = left + (from - first - STEP / 2) * cell;
        painter.fillRoundedPolygonGradient(new float[] {left, top, right, top, right, bottom, left, bottom}, new float[4],
                start, top, start + length * cell, top, argbs, shares);
    }

    private static boolean goesOnBelow(int[] colors, int columns, int rows, int row, int column) {
        return row + 1 < rows && colors[(row + 1) * columns + column] != 0;
    }

    private PixelRuns() {}
}
