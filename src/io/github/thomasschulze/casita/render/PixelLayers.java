// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * The frames of a large pixel sprite authored ahead, each laid out as rectangles painted over each other, the larger ones
 * first and the details over them, which takes far fewer fills than {@link PixelRuns}. {@code tools/pixelguy/layers.py}
 * lays them out, so that wherever two rectangles meet one reaches under the other and no seam shows what lies behind. The
 * light only tints each palette color. Immutable; it reads the rectangles once, as it is made.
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
    /** Each frame's rectangles, one after the other. */
    private final float[][] frames;

    /** Frames in the colors of {@code palette}, from index 1, their {@code rectangles} as the tool writes them. */
    PixelLayers(int[] palette, String[] rectangles) {
        this.palette = palette;
        frames = new float[rectangles.length][];
        for (int i = 0; i < frames.length; i++) frames[i] = read(rectangles[i]);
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
    int count(int frame) { return frames[frame].length / SIZE; }

    /** The colors in {@code light}, by their index, for {@link #paint}: ask once a frame, whatever is painted in it. */
    int[] lit(PropLight light) {
        int[] lit = new int[palette.length];
        for (int i = 1; i < lit.length; i++) lit[i] = light.lit(palette[i]);
        return lit;
    }

    /** Paints {@code frame} in the colors {@code lit}, the canvas's top left corner at {@code left}, {@code top}, each cell {@code cell} wide. */
    void paint(Painter painter, int frame, float left, float top, float cell, int[] lit) {
        float[] of = frames[frame];
        for (int i = 0; i < of.length; i += SIZE) {
            painter.fillRoundRect(left + of[i + 1] * cell, top + of[i + 2] * cell, left + of[i + 3] * cell, top + of[i + 4] * cell, 0, lit[(int) of[i]]);
        }
    }
}
