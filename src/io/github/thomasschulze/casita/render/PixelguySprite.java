// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pixelguy;

/**
 * Pixelguy's frames as pixel art: each frame's cells from {@link PixelguyFrames}, read once, their shading drawn in by
 * hand, so the light only tints each palette color once a frame. Facing left, a frame is its mirror image. Reused from
 * frame to frame on the main thread.
 */
final class PixelguySprite {
    private final int[] lit = new int[PixelguyFrames.PALETTE.length];
    private final int[] colors = new int[largestBox()];

    /** Each frame's cells, row by row through its box, as indices into the palette, read on first use. */
    private static final class Cells {
        static final byte[][] ALL = read();
    }

    private static byte[][] read() {
        byte[][] cells = new byte[PixelguyFrames.RUNS.length][];
        for (int frame = 0; frame < cells.length; frame++) {
            String runs = PixelguyFrames.RUNS[frame];
            int[] box = PixelguyFrames.BOXES[frame];
            cells[frame] = new byte[box[2] * box[3]];
            int at = 0;
            for (int i = 0; i < runs.length(); i += 2) {
                byte color = (byte) (runs.charAt(i) - PixelguyFrames.RUN_BASE);
                for (int end = at + runs.charAt(i + 1) - PixelguyFrames.RUN_BASE + 1; at < end; at++) cells[frame][at] = color;
            }
            if (at != cells[frame].length) throw new IllegalStateException(PixelguyFrames.NAMES[frame] + " has " + at + " cells, not " + cells[frame].length);
        }
        return cells;
    }

    private static int largestBox() {
        int largest = 0;
        for (int[] box : PixelguyFrames.BOXES) largest = Math.max(largest, box[2] * box[3]);
        return largest;
    }

    /**
     * The frame {@code guy} shows: a move that loops shows each of its frames for an equal share of a cycle, two steps
     * of a gait or two swings of the wave or of his legs as he sits; any other move goes through its frames once as its
     * progress goes from 0 to 1.
     */
    static int frameOf(Pixelguy guy) {
        int[] frames = PixelguyFrames.of(guy.move());
        int count = frames.length;
        if (guy.move().loops()) return frames[(int) Math.floor(guy.progress() * count / 2) % count];
        return frames[Math.min(count - 1, (int) (guy.progress() * count))];
    }

    /** The color of a frame's cell, unlit, by its column and row in the canvas; 0 where the frame has none. */
    static int colorAt(int frame, int column, int row) {
        int[] box = PixelguyFrames.BOXES[frame];
        int x = column - box[0], y = row - box[1];
        if (x < 0 || y < 0 || x >= box[2] || y >= box[3]) return 0;
        return PixelguyFrames.PALETTE[Cells.ALL[frame][y * box[2] + x]];
    }

    /**
     * Paints {@code frame}, mirrored if it faces left, the canvas's top left corner at {@code left}, {@code top}, each
     * cell {@code cell} wide, in {@code light}.
     */
    void paint(Painter painter, int frame, boolean facingLeft, float left, float top, float cell, PropLight light) {
        for (int i = 1; i < lit.length; i++) lit[i] = light.lit(PixelguyFrames.PALETTE[i]);
        int[] box = PixelguyFrames.BOXES[frame];
        int columns = box[2], rows = box[3];
        byte[] cells = Cells.ALL[frame];
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                colors[row * columns + column] = lit[cells[row * columns + (facingLeft ? columns - 1 - column : column)]];
            }
        }
        int boxLeft = facingLeft ? PixelguyFrames.CANVAS_WIDTH - box[0] - columns : box[0];
        PixelRuns.fill(painter, colors, columns, rows, left + boxLeft * cell, top + box[1] * cell, cell);
    }
}
