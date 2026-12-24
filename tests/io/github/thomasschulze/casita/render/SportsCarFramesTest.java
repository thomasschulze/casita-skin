// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.Arrays;

/** The frames of Pixelguy's sports car: whole, in few colors with few lone cells, and cheap to paint. */
public final class SportsCarFramesTest {
    /** As many rectangles as the body and its two wheels may take. */
    private static final int MOST_RECTANGLES = 1750;
    /** The black of the strands and edges of his hair, and of the car's. */
    private static final int HAIR_LINE = 0xFF14131B;
    private static final PixelFrames FRAMES = new PixelFrames(SportsCarFrames.CANVAS_WIDTH, SportsCarFrames.PALETTE, SportsCarFrames.NAMES,
            SportsCarFrames.BOXES, SportsCarFrames.RUN_BASE, SportsCarFrames.RUNS);

    public static void main(String[] args) {
        everyFrameFillsItsBox();
        itHasAtMost24Colors();
        itsFramesHaveFewLoneCells();
        theCarTakesAtMost1750Rectangles();
        System.out.println("SportsCarFramesTest passed");
    }

    /** Each frame's runs fill its box, with a cell on each of the box's edges. */
    static void everyFrameFillsItsBox() {
        for (int frame = 0; frame < SportsCarFrames.NAMES.length; frame++) {
            int[] box = SportsCarFrames.BOXES[frame], extent = {Integer.MAX_VALUE, Integer.MAX_VALUE, -1, -1};
            for (int row = 0; row < SportsCarFrames.CANVAS_HEIGHT; row++) {
                for (int column = 0; column < SportsCarFrames.CANVAS_WIDTH; column++) {
                    if (FRAMES.colorAt(frame, column, row) == 0) continue;
                    extent[0] = Math.min(extent[0], column);
                    extent[1] = Math.min(extent[1], row);
                    extent[2] = Math.max(extent[2], column - box[0] + 1);
                    extent[3] = Math.max(extent[3], row - box[1] + 1);
                }
            }
            assert Arrays.equals(extent, box) : SportsCarFrames.NAMES[frame] + " fills its box: " + Arrays.toString(extent) + " in " + Arrays.toString(box);
        }
    }

    static void itHasAtMost24Colors() {
        assert SportsCarFrames.PALETTE.length - 1 <= 24 && SportsCarFrames.PALETTE[0] == 0 : "colors: " + (SportsCarFrames.PALETTE.length - 1);
    }

    /** Few cells inside a frame share their color with none of their four neighbours, but for the lines in his hair. */
    static void itsFramesHaveFewLoneCells() {
        for (int frame = 0; frame < SportsCarFrames.NAMES.length; frame++) {
            int lone = 0;
            for (int row = 0; row < SportsCarFrames.CANVAS_HEIGHT; row++) {
                for (int column = 0; column < SportsCarFrames.CANVAS_WIDTH; column++) {
                    int color = FRAMES.colorAt(frame, column, row);
                    int right = FRAMES.colorAt(frame, column + 1, row), left = FRAMES.colorAt(frame, column - 1, row);
                    int below = FRAMES.colorAt(frame, column, row + 1), above = FRAMES.colorAt(frame, column, row - 1);
                    boolean inside = color != HAIR_LINE && right != 0 && left != 0 && below != 0 && above != 0;
                    if (inside && color != 0 && color != right && color != left && color != below && color != above) lone++;
                }
            }
            assert lone <= 8 : SportsCarFrames.NAMES[frame] + " has " + lone + " lone cells";
        }
    }

    /** Whichever body and wheel come together. */
    static void theCarTakesAtMost1750Rectangles() {
        int body = 0, wheel = 0;
        for (int frame = 0; frame < SportsCarFrames.NAMES.length; frame++) {
            int rectangles = rectangles(frame);
            assert rectangles > 0 : SportsCarFrames.NAMES[frame];
            if (frame < SportsCarFrames.ROLLING) body = Math.max(body, rectangles);
            else wheel = Math.max(wheel, rectangles);
        }
        assert body + 2 * wheel <= MOST_RECTANGLES : "rectangles: " + body + " and twice " + wheel;
    }

    private static int rectangles(int frame) {
        PixelguyTest.Cells cells = new PixelguyTest.Cells();
        PropLight day = PropLight.of(CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR), HouseLight.TOP_RIGHT);
        FRAMES.paint(cells, frame, false, 0, 0, 1, day, new int[SportsCarFrames.PALETTE.length], new int[PixelFrames.largest(SportsCarFrames.BOXES)]);
        return cells.rects.size();
    }
}
