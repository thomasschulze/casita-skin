// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * Fills a pixel sprite's colored cells in runs of one color along each row. A run reaches a quarter cell under the next
 * run in its row and under the row below where the sprite goes on there, both drawn after it, so no seam shows what lies
 * behind between cells. Where the cell below the next run is bare, the reach under the next run is a strip of its own,
 * one row high, so no corner of the run lies on what is behind. The disguise, Pixelguy and his parachute share it.
 */
final class PixelRuns {
    /**
     * Fills {@code colors}, {@code columns} by {@code rows} cells row after row, 0 where the sprite is not, on
     * {@code painter}, the first cell's corner at {@code left}, {@code top} and each cell {@code cell} wide.
     */
    static void fill(Painter painter, int[] colors, int columns, int rows, float left, float top, float cell) {
        for (int row = 0; row < rows; row++) {
            for (int column = 0, end; column < columns; column = end) {
                int color = colors[row * columns + column];
                boolean goesOn = goesOnBelow(colors, columns, rows, row, column);
                end = column + 1;
                while (end < columns && colors[row * columns + end] == color && goesOnBelow(colors, columns, rows, row, end) == goesOn) end++;
                if (color == 0) continue;
                float right = end < columns && colors[row * columns + end] != 0 ? PixelGrid.RUN_OVERLAP : 0, down = goesOn ? PixelGrid.RUN_OVERLAP : 0;
                float y = top + row * cell, x = left + end * cell;
                if (right > 0 && down > 0 && !goesOnBelow(colors, columns, rows, row, end)) {
                    painter.fillRoundRect(left + column * cell, y, x, y + (1 + down) * cell, 0, color);
                    painter.fillRoundRect(x - right * cell, y, x + right * cell, y + cell, 0, color);
                } else {
                    painter.fillRoundRect(left + column * cell, y, x + right * cell, y + (1 + down) * cell, 0, color);
                }
            }
        }
    }

    private static boolean goesOnBelow(int[] colors, int columns, int rows, int row, int column) {
        return row + 1 < rows && colors[(row + 1) * columns + column] != 0;
    }

    private PixelRuns() {}
}
