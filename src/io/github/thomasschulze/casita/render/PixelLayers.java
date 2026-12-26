// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.Arrays;

/**
 * The frames of a large pixel sprite authored ahead, each laid out as rectangles painted over each other, the larger ones
 * first and the details over them, which takes far fewer fills than {@link PixelRuns}. {@code tools/pixelguy/layers.py}
 * lays them out, so that wherever two rectangles meet one reaches under the other and no seam shows what lies behind.
 * {@link LayerColors} color them for the light. It reads a frame's rectangles once, as it is first asked for them. Main thread only.
 */
final class PixelLayers {
    /** How far a rectangle reaches under one painted after it, in cells: REACH in the tool. */
    static final float REACH = 0.25f;
    /** How the tool writes a rectangle: as this many digits, counted from the zero, of a number in this base. */
    private static final int DIGITS = 6, ZERO = '#', BASE = 92;
    /** The numbers held in that number, from the last: height, width, top, left and the sides it reaches on. */
    private static final int[] RADICES = {128, 256, 128, 256, 16};
    private static final int LEFT = 1, UP = 2, RIGHT = 4, DOWN = 8;
    /** How many numbers a rectangle takes in {@link #frames}: its color's index, left, top, right and bottom. */
    private static final int SIZE = 5;

    private final int[] palette;
    private final String[] rectangles;
    /** The rectangles, one after the other, of each frame that was asked for. */
    private final float[][] frames;
    /** The cells of each frame that was asked for. */
    private final int[][] found;

    /** Frames in the colors of {@code palette}, from index 1, their {@code rectangles} as the tool writes them. */
    PixelLayers(int[] palette, String[] rectangles) {
        this.palette = palette;
        this.rectangles = rectangles;
        frames = new float[rectangles.length][];
        found = new int[rectangles.length][];
    }

    private float[] frame(int frame) {
        if (frames[frame] == null) frames[frame] = read(rectangles[frame]);
        return frames[frame];
    }

    private static float[] read(String text) {
        float[] out = new float[text.length() / DIGITS * SIZE];
        int[] held = new int[RADICES.length];
        for (int from = 0, to = 0; from < text.length(); from += DIGITS, to += SIZE) {
            long number = 0;
            for (int i = from; i < from + DIGITS; i++) number = number * BASE + text.charAt(i) - ZERO;
            for (int i = 0; i < held.length; i++) {
                held[i] = (int) (number % RADICES[i]);
                number /= RADICES[i];
            }
            int height = held[0], width = held[1], top = held[2], left = held[3], sides = held[4];
            out[to] = number;
            out[to + 1] = left - reach(sides, LEFT);
            out[to + 2] = top - reach(sides, UP);
            out[to + 3] = left + width + reach(sides, RIGHT);
            out[to + 4] = top + height + reach(sides, DOWN);
        }
        return out;
    }

    private static float reach(int sides, int side) { return (sides & side) != 0 ? REACH : 0; }

    /** How many rectangles {@code frame} takes. */
    int count(int frame) { return frame(frame).length / SIZE; }

    /** The cells {@code frame} covers from the canvas's corner on, {@code columns} by {@code rows} of them row after row, 0 where it has none. Found once for each frame, so ask for the same number of cells each time. */
    int[] cells(int frame, int columns, int rows) {
        if (found[frame] == null) found[frame] = findCells(frame, columns, rows);
        return found[frame];
    }

    private int[] findCells(int frame, int columns, int rows) {
        int[] cells = new int[columns * rows];
        float[] of = frame(frame);
        for (int i = 0; i < of.length; i += SIZE) {
            // What a rectangle reaches under the next is less than half a cell.
            int left = Math.max(0, Math.round(of[i + 1])), right = Math.min(columns, Math.round(of[i + 3]));
            for (int row = Math.max(0, Math.round(of[i + 2])); row < Math.min(rows, Math.round(of[i + 4])); row++) {
                Arrays.fill(cells, row * columns + left, row * columns + Math.max(left, right), 1);
            }
        }
        return cells;
    }

    /** The palette's colors in {@code light}, crossing the sprite as {@link LayerColors#of} says, for {@link #paint}: ask once a frame, whatever is painted in it. */
    LayerColors colors(PropLight light, float middleX, float middleY, float halfX, float halfY) {
        return LayerColors.of(palette, light, middleX, middleY, halfX, halfY);
    }

    /** Paints {@code frame} in {@code colors}, mirrored left to right, so that the point at {@code aboutX} on its canvas's upper edge lies at {@code x}, {@code y}, from where {@code colors} count their cells. */
    void paintMirrored(Painter painter, int frame, float aboutX, float x, float y, float cell, LayerColors colors) {
        paint(painter, frame, aboutX, 0, -1, 0, 0, 1, x, y, cell, colors);
    }

    /** The same, but not mirrored and turned about the point {@code aboutX}, {@code aboutY} by so many {@code quarters} of a turn, counterclockwise. */
    void paintTurned(Painter painter, int frame, int quarters, float aboutX, float aboutY, float x, float y, float cell, LayerColors colors) {
        int quarter = Math.floorMod(quarters, 4), cos = quarter == 0 ? 1 : quarter == 2 ? -1 : 0, sin = quarter == 1 ? 1 : quarter == 3 ? -1 : 0;
        paint(painter, frame, aboutX, aboutY, cos, sin, -sin, cos, x, y, cell, colors);
    }

    /** Paints {@code frame} about a point, a cell to the right of it going {@code rightX}, {@code rightY} and one below it {@code downX}, {@code downY}. */
    private void paint(Painter painter, int frame, float aboutX, float aboutY, int rightX, int downX, int rightY, int downY, float x, float y, float cell, LayerColors colors) {
        float[] of = frame(frame);
        for (int i = 0; i < of.length; i += SIZE) {
            float left = of[i + 1] - aboutX, top = of[i + 2] - aboutY, right = of[i + 3] - aboutX, bottom = of[i + 4] - aboutY;
            float x0 = left * rightX + top * downX, y0 = left * rightY + top * downY, x1 = right * rightX + bottom * downX, y1 = right * rightY + bottom * downY;
            colors.fill(painter, (int) of[i], Math.min(x0, x1), Math.min(y0, y1), Math.max(x0, x1), Math.max(y0, y1), x, y, cell);
        }
    }

    /** Paints {@code frame} in {@code colors}, the canvas's top left corner at {@code left}, {@code top}, each cell {@code cell} wide. */
    void paint(Painter painter, int frame, float left, float top, float cell, LayerColors colors) {
        float[] of = frame(frame);
        for (int i = 0; i < of.length; i += SIZE) colors.fill(painter, (int) of[i], of[i + 1], of[i + 2], of[i + 3], of[i + 4], left, top, cell);
    }
}
