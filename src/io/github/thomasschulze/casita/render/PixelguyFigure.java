// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pixelguy.Face;
import io.github.thomasschulze.casita.animation.Pixelguy.Hair;
import java.util.Arrays;

/**
 * Pixelguy put together, before any light: a frame's body from {@link PixelguyFrames} with a head from
 * {@link PixelguyHeads}, turned or mirrored as the frame has it, as color indices in the frames' canvas and the room for
 * hanging hair below it. The head goes behind the cells that lie over it. Reused from frame to frame on the main thread;
 * it only works again when the frame, the face or the hair changes.
 */
final class PixelguyFigure {
    static final int WIDTH = PixelguyFrames.CANVAS_WIDTH, HEIGHT = PixelguyFrames.CANVAS_HEIGHT + PixelguyFrames.HAIR_ROOM;

    /** The bodies and the stamps of the heads, read on first use. */
    private static final class Drawn {
        static final byte[][] BODIES = PixelFrames.read(PixelguyFrames.NAMES, PixelguyFrames.BOXES, PixelguyFrames.RUN_BASE, PixelguyFrames.RUNS);
        static final byte[][] STAMPS = PixelFrames.read(PixelguyHeads.NAMES, PixelguyHeads.BOXES, PixelguyFrames.RUN_BASE, PixelguyHeads.RUNS);
    }

    private final byte[] cells = new byte[WIDTH * HEIGHT];
    private int frame = -1;
    private Face face;
    private Hair hair;
    private int left;
    private int top;
    private int right;
    private int bottom;

    /** Puts {@code frame} together with this face and hair. */
    void compose(int frame, Face face, Hair hair) {
        if (frame == this.frame && face == this.face && hair == this.hair) return;
        this.frame = frame;
        this.face = face;
        this.hair = hair;
        Arrays.fill(cells, (byte) 0);
        putBody();
        int view = PixelguyFrames.HEADS[frame][0];
        putStamp(PixelguyHeads.SKULLS[view]);
        putStamp(PixelguyHeads.FACES[view][face.ordinal()]);
        putStamp(PixelguyHeads.HAIR[view][hair.ordinal()]);
    }

    private void putBody() {
        int[] box = PixelguyFrames.BOXES[frame];
        left = box[0];
        top = box[1];
        right = left + box[2];
        bottom = top + box[3];
        for (int row = 0; row < box[3]; row++) System.arraycopy(Drawn.BODIES[frame], row * box[2], cells, (top + row) * WIDTH + left, box[2]);
    }

    /**
     * Puts a stamp of the head on, each cell turned about the neck by the quarter turns, then by three shears for the
     * rest, so every cell survives. Halves round to even, as in the tool, whose pictures it has to match.
     */
    private void putStamp(int stamp) {
        int[] head = PixelguyFrames.HEADS[frame], box = PixelguyHeads.BOXES[stamp];
        boolean mirrored = head[3] == 1;
        double[] shear = PixelguyFrames.SHEARS[head[5]];
        byte[] colors = Drawn.STAMPS[stamp];
        for (int i = 0; i < colors.length; i++) {
            if (colors[i] == 0) continue;
            int x = box[0] + i % box[2], y = box[1] + i / box[2];
            if (mirrored) x = -x;
            for (int quarter = 0; quarter < head[4]; quarter++) {
                int across = x;
                x = -y;
                y = across;
            }
            x += (int) Math.rint(y * shear[0]);
            y += (int) Math.rint(x * shear[1]);
            x += (int) Math.rint(y * shear[0]);
            put(head[1] + x, head[2] + y, colors[i]);
        }
    }

    /** The cells of one of {@link PixelguyHeads}' stamps, row after row in its box, as color indices, 0 for none. */
    static byte[] stamp(int stamp) { return Drawn.STAMPS[stamp]; }

    private void put(int column, int row, byte color) {
        int at = row * WIDTH + column;
        if (cells[at] > PixelguyFrames.OVER_HEAD) return;
        cells[at] = color;
        left = Math.min(left, column);
        right = Math.max(right, column + 1);
        top = Math.min(top, row);
        bottom = Math.max(bottom, row + 1);
    }

    /** The index of a cell's color in {@link PixelguyFrames#PALETTE}, 0 for no cell. */
    int indexAt(int column, int row) {
        int index = cells[row * WIDTH + column];
        return index > PixelguyFrames.OVER_HEAD ? index - PixelguyFrames.OVER_HEAD : index;
    }

    /** The outline of his head and hands as a crash test dummy, by its color's index in the palette. */
    private static final int DUMMY_OUTLINE = 29;

    /** Whether nothing the weather leaves lies on a color, by its index in the palette: his skin, or the dummy's outline. */
    static boolean isSkin(int index) { return index >= 1 && index <= 4 || index == DUMMY_OUTLINE; }
    /** Whether a color's index in the palette is one of his hair's. */
    static boolean isHair(int index) { return index >= 5 && index <= 8; }

    /** The first column with a cell. */
    int left() { return left; }
    /** The first row with a cell. */
    int top() { return top; }
    /** How many columns the figure takes. */
    int columns() { return right - left; }
    /** How many rows the figure takes. */
    int rows() { return bottom - top; }
}
