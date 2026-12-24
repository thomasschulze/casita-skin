// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * The frames of a sprite authored ahead, their shading drawn in, so the light only tints each palette color once a frame:
 * each frame's cells, row by row through its box in the canvas, as indices into the palette. Pixelguy's parachute is one;
 * he, whose head is a layer of its own, shares only how the runs are read. Immutable; it reads the runs once, as it is
 * made.
 */
final class PixelFrames {
    private final int canvasWidth;
    private final int[] palette;
    private final int[][] boxes;
    private final byte[][] cells;

    /**
     * Frames cut from a canvas {@code canvasWidth} cells wide: their colors, from index 1, each one's name for messages,
     * its box (left, top, width, height) and its cells as runs, a char for the color's index and a char for the length less
     * one, both counted from {@code runBase}.
     */
    PixelFrames(int canvasWidth, int[] palette, String[] names, int[][] boxes, char runBase, String[] runs) {
        this.canvasWidth = canvasWidth;
        this.palette = palette;
        this.boxes = boxes;
        cells = read(names, boxes, runBase, runs);
    }

    /** The cells of pictures, row by row through each one's box, as the indices their runs count (see the constructor). */
    static byte[][] read(String[] names, int[][] boxes, char runBase, String[] runs) {
        byte[][] cells = new byte[runs.length][];
        for (int i = 0; i < cells.length; i++) cells[i] = read(runs[i], runBase, boxes[i], names[i]);
        return cells;
    }

    private static byte[] read(String runs, char runBase, int[] box, String name) {
        byte[] cells = new byte[box[2] * box[3]];
        int at = 0;
        for (int i = 0; i < runs.length(); i += 2) {
            byte color = (byte) (runs.charAt(i) - runBase);
            for (int end = at + runs.charAt(i + 1) - runBase + 1; at < end; at++) cells[at] = color;
        }
        if (at != cells.length) throw new IllegalStateException(name + " has " + at + " cells, not " + cells.length);
        return cells;
    }

    /** How many cells the largest of {@code boxes} has, which is how many colors {@link #paint} works on. */
    static int largest(int[][] boxes) {
        int largest = 0;
        for (int[] box : boxes) largest = Math.max(largest, box[2] * box[3]);
        return largest;
    }

    /** The color of a frame's cell, unlit, by its column and row in the canvas; 0 where the frame has none. */
    int colorAt(int frame, int column, int row) {
        int[] box = boxes[frame];
        int x = column - box[0], y = row - box[1];
        if (x < 0 || y < 0 || x >= box[2] || y >= box[3]) return 0;
        return palette[cells[frame][y * box[2] + x]];
    }

    /**
     * Paints {@code frame}, or its mirror image in the canvas, the canvas's top left corner at {@code left}, {@code top},
     * each cell {@code cell} wide, in {@code light}. It works on {@code lit}, as long as the palette, and {@code colors},
     * as long as the {@link #largest} box, which the caller keeps from frame to frame.
     */
    void paint(Painter painter, int frame, boolean mirrored, float left, float top, float cell, PropLight light, int[] lit, int[] colors) {
        for (int i = 1; i < lit.length; i++) lit[i] = light.lit(palette[i]);
        int[] box = boxes[frame];
        int columns = box[2], rows = box[3];
        byte[] indices = cells[frame];
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                colors[row * columns + column] = lit[indices[row * columns + (mirrored ? columns - 1 - column : column)]];
            }
        }
        int boxLeft = mirrored ? canvasWidth - box[0] - columns : box[0];
        PixelRuns.fill(painter, colors, columns, rows, left + boxLeft * cell, top + box[1] * cell, cell);
    }
}
