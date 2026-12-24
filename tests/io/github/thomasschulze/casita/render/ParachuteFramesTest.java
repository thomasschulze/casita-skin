// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.Arrays;

/** The frames of Pixelguy's parachute: whole, in few colors with few lone cells, and cheap to paint. */
public final class ParachuteFramesTest {
    /** As many rectangles as a frame may take. */
    private static final int MOST_RECTANGLES = 650;
    /** The grey of the lines, and of the white cloth's edge. */
    private static final int LINE = 0xFF666E86;
    private static final PixelFrames FRAMES = new PixelFrames(ParachuteFrames.CANVAS_WIDTH, ParachuteFrames.PALETTE, ParachuteFrames.NAMES,
            ParachuteFrames.BOXES, ParachuteFrames.RUN_BASE, ParachuteFrames.RUNS);

    public static void main(String[] args) {
        everyFrameFillsItsBox();
        itHasAtMost12Colors();
        itsFramesHaveFewLoneCells();
        noFrameTakesMoreThan650Rectangles();
        System.out.println("ParachuteFramesTest passed");
    }

    /** Each frame's runs fill its box, with a cell on each of the box's edges. */
    static void everyFrameFillsItsBox() {
        for (int frame = 0; frame < ParachuteFrames.NAMES.length; frame++) {
            int[] box = ParachuteFrames.BOXES[frame], extent = {Integer.MAX_VALUE, Integer.MAX_VALUE, -1, -1};
            for (int row = 0; row < ParachuteFrames.CANVAS_HEIGHT; row++) {
                for (int column = 0; column < ParachuteFrames.CANVAS_WIDTH; column++) {
                    if (FRAMES.colorAt(frame, column, row) == 0) continue;
                    extent[0] = Math.min(extent[0], column);
                    extent[1] = Math.min(extent[1], row);
                    extent[2] = Math.max(extent[2], column - box[0] + 1);
                    extent[3] = Math.max(extent[3], row - box[1] + 1);
                }
            }
            assert Arrays.equals(extent, box) : ParachuteFrames.NAMES[frame] + " fills its box: " + Arrays.toString(extent) + " in " + Arrays.toString(box);
        }
    }

    static void itHasAtMost12Colors() {
        assert ParachuteFrames.PALETTE.length - 1 <= 12 && ParachuteFrames.PALETTE[0] == 0 : "colors: " + (ParachuteFrames.PALETTE.length - 1);
    }

    /** Few cells of the cloth share their color with none of their four neighbours, but for the lines, a cell wide. */
    static void itsFramesHaveFewLoneCells() {
        for (int frame = 0; frame < ParachuteFrames.NAMES.length; frame++) {
            int lone = 0;
            for (int row = 0; row < ParachuteFrames.CANVAS_HEIGHT; row++) {
                for (int column = 0; column < ParachuteFrames.CANVAS_WIDTH; column++) {
                    int color = FRAMES.colorAt(frame, column, row);
                    int right = FRAMES.colorAt(frame, column + 1, row), left = FRAMES.colorAt(frame, column - 1, row);
                    int below = FRAMES.colorAt(frame, column, row + 1), above = FRAMES.colorAt(frame, column, row - 1);
                    boolean inside = color != LINE && right != 0 && left != 0 && below != 0 && above != 0;
                    if (inside && color != 0 && color != right && color != left && color != below && color != above) lone++;
                }
            }
            assert lone <= 6 : ParachuteFrames.NAMES[frame] + " has " + lone + " lone cells";
        }
    }

    static void noFrameTakesMoreThan650Rectangles() {
        int[] lit = new int[ParachuteFrames.PALETTE.length], colors = new int[PixelFrames.largest(ParachuteFrames.BOXES)];
        PropLight day = PropLight.of(CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR), HouseLight.TOP_RIGHT);
        for (int frame = 0; frame < ParachuteFrames.NAMES.length; frame++) {
            PixelguyTest.Cells cells = new PixelguyTest.Cells();
            FRAMES.paint(cells, frame, false, 0, 0, 1, day, lit, colors);
            assert !cells.rects.isEmpty() && cells.rects.size() <= MOST_RECTANGLES : ParachuteFrames.NAMES[frame] + " takes " + cells.rects.size() + " rectangles";
        }
    }
}
