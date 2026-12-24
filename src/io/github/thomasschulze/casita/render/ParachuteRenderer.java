// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Parachute;

/**
 * Draws Pixelguy's {@link Parachute} from its {@link ParachuteFrames}, in his cells and on his grid, so its lines stay in
 * his hands: upright on the screen, moved a whole cell at a time, its shading drawn in from the top right and a low sun's light
 * laid over it in {@link LightBands}. Reused from frame to frame on the main thread.
 */
final class ParachuteRenderer {
    private final LightBands bands = LightBands.underALowSun(ParachuteFrames.PALETTE);
    private final int[] cells = new int[PixelFrames.largest(ParachuteFrames.BOXES)];

    /** The frames, read on first use. */
    private static final class Frames {
        static final PixelFrames ALL = new PixelFrames(ParachuteFrames.CANVAS_WIDTH, ParachuteFrames.PALETTE, ParachuteFrames.NAMES,
                ParachuteFrames.BOXES, ParachuteFrames.RUN_BASE, ParachuteFrames.RUNS);
    }

    /** The frame {@code parachute} shows: its state goes through its frames once as its progress goes from 0 to 1. */
    static int frameOf(Parachute parachute) {
        int[] frames = ParachuteFrames.of(parachute.state());
        return frames[Math.min(frames.length - 1, (int) (parachute.progress() * frames.length))];
    }

    /** The color of a frame's cell, unlit, by its column and row in the canvas; 0 where the frame has none. */
    static int colorAt(int frame, int column, int row) { return Frames.ALL.colorAt(frame, column, row); }

    /** Draws {@code parachute} beside the house that {@code fit} places, in {@code light}. */
    void draw(Painter painter, Parachute parachute, FigureFit fit, PropLight light) {
        float cell = PixelguyGrid.cell(fit);
        if (!(cell > 0)) return;
        float left = cell * (PixelguyGrid.column(fit, parachute.x()) - ParachuteFrames.HIP_COLUMN);
        float top = PixelguyGrid.floor(fit) - (ParachuteFrames.FLOOR_ROW + 1 + PixelguyGrid.cells(parachute.lift())) * cell;
        int frame = frameOf(parachute);
        int[] box = ParachuteFrames.BOXES[frame];
        // While he is only just coming in, nothing of it shows below the top edge.
        if (top + (box[1] + box[3]) * cell <= 0) return;
        Frames.ALL.paint(painter, frame, left, top, cell, light, bands, cells);
    }
}
