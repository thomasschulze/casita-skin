// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pixelguy.Face;
import io.github.thomasschulze.casita.animation.Pixelguy.Hair;
import java.util.Arrays;

/**
 * Pixelguy's head at the window of his sports car, over the car's body, whose roof and door hide the rest of him: the
 * stamps of {@link PixelguyHeads} as on foot, as far as the window goes. Reused from frame to frame on the main thread; it only
 * works again when the body, the view, how far he has risen, the face or the hair changes.
 */
final class SportsCarDriver {
    /** His head's views, in the order of {@link PixelguyHeads}. */
    static final int SIDE = 0, FRONT = 2, QUARTER = 3, DUMMY = 4;
    /** How many cells further down his head is out of sight, with his hair on end too. */
    private static final int OUT_OF_SIGHT = 28;

    /** The seen cells as color indices in {@link PixelguyFrames#PALETTE}, over the canvas's rows and columns. */
    private final byte[] cells = new byte[SportsCarFrames.WIDTH * (SportsCarFrames.FLOOR_ROW + 1)];
    private final int[] colors = new int[cells.length];
    private int body = -1;
    private int view;
    /** How many cells his head is below its place. */
    private int below;
    private Face face;
    private Hair hair;
    private int left;
    private int top;
    private int right;
    private int bottom;

    /**
     * Paints his head at the window of the car's {@code body}, whose canvas's top left corner is at {@code x}, {@code y},
     * each cell {@code cell} wide, in {@code light}; his head has {@code risen} there so far, 0 (out of sight) to 1. Under a low sun he takes the light {@code share} of the way across the
     * car as a whole, as he is a small part of it. What lies beside the screen's {@code edges} is left out.
     */
    void paint(Painter painter, int body, int view, float risen, Face face, Hair hair, float x, float y, float cell, PropLight light, float share, Edges edges) {
        compose(body, view, Math.round(OUT_OF_SIGHT * (1 - risen)), face, hair);
        if (right == 0) return;
        int columns = right - left, rows = bottom - top;
        int[] lit = new int[PixelguyFrames.PALETTE.length];
        for (int i = 1; i < lit.length; i++) lit[i] = light.across(PixelguyFrames.PALETTE[i], share);
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) colors[row * columns + column] = lit[cells[(top + row) * SportsCarFrames.WIDTH + left + column]];
        }
        PixelRuns.fill(painter, colors, colors, columns, rows, x + left * cell, y + top * cell, cell, edges);
    }

    private void compose(int body, int view, int below, Face face, Hair hair) {
        if (body == this.body && view == this.view && below == this.below && face == this.face && hair == this.hair) return;
        this.body = body;
        this.view = view;
        this.below = below;
        this.face = face;
        this.hair = hair;
        Arrays.fill(cells, (byte) 0);
        left = top = Integer.MAX_VALUE;
        right = bottom = 0;
        putStamp(PixelguyHeads.SKULLS[view]);
        putStamp(PixelguyHeads.FACES[view][face.ordinal()]);
        putStamp(PixelguyHeads.HAIR[view][hair.ordinal()]);
    }

    private void putStamp(int stamp) {
        int[] neck = SportsCarFrames.NECKS[view], box = PixelguyHeads.BOXES[stamp], window = SportsCarFrames.WINDOWS[body];
        byte[] stamped = PixelguyFigure.stamp(stamp);
        for (int i = 0; i < stamped.length; i++) {
            int column = neck[0] + box[0] + i % box[2], row = neck[1] + box[1] + i / box[2] + below, ends = 2 * (row - window[0]) + 1;
            if (stamped[i] == 0 || ends < 1 || ends >= window.length || column < window[ends] || column >= window[ends + 1]) continue;
            cells[row * SportsCarFrames.WIDTH + column] = stamped[i];
            left = Math.min(left, column);
            right = Math.max(right, column + 1);
            top = Math.min(top, row);
            bottom = Math.max(bottom, row + 1);
        }
    }
}
