// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pixelguy;

/**
 * Pixelguy's frames as pixel art: each frame's cells from {@link PixelguyFrames}, read once as
 * {@link PixelFrames}. Facing left, a frame is its mirror image. Reused from
 * frame to frame on the main thread.
 */
final class PixelguySprite {
    private final int[] lit = new int[PixelguyFrames.PALETTE.length];
    private final int[] colors = new int[PixelFrames.largest(PixelguyFrames.BOXES)];

    /** The frames, read on first use. */
    private static final class Frames {
        static final PixelFrames ALL = new PixelFrames(PixelguyFrames.CANVAS_WIDTH, PixelguyFrames.PALETTE, PixelguyFrames.NAMES,
                PixelguyFrames.BOXES, PixelguyFrames.RUN_BASE, PixelguyFrames.RUNS);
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
    static int colorAt(int frame, int column, int row) { return Frames.ALL.colorAt(frame, column, row); }

    /**
     * Paints {@code frame}, mirrored if it faces left, the canvas's top left corner at {@code left}, {@code top}, each
     * cell {@code cell} wide, in {@code light}. {@code surface} takes the cells it paints.
     */
    void paint(Painter painter, int frame, boolean facingLeft, float left, float top, float cell, PropLight light, SpriteSurface surface) {
        Frames.ALL.paint(painter, frame, facingLeft, left, top, cell, light, lit, colors);
        int[] box = PixelguyFrames.BOXES[frame];
        surface.place(colors, box[2], box[3], left + (facingLeft ? PixelguyFrames.CANVAS_WIDTH - box[0] - box[2] : box[0]) * cell, top + box[1] * cell, cell);
    }
}
