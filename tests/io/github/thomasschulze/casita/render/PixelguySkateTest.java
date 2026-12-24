// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.Pixelguy;
import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import io.github.thomasschulze.casita.animation.ShowFrame;
import java.util.List;
import java.util.Random;

/** Pixelguy skates: both his tricks and the start of his manual are whole on every usual screen, and he leaves Casita's face to be seen. */
public final class PixelguySkateTest {
    private static final int STEP_MS = 10;
    /** How much sky his tricks keep to the edge of the narrowest usual screen, in cells of his. */
    private static final int MARGIN = 4;
    /** How long his manual is to be seen before he reaches the edge, on the narrowest usual screen and on a 16:10 one. */
    private static final int READS_MS = 800, READS_WIDE_MS = 1500;

    public static void main(String[] args) {
        heCoversNoEyeAndTheMouthOnlyInPassing();
        bothTricksKeepClearOfEveryScreensEdge();
        theManualStaysInViewLongEnoughToRead();
        System.out.println("PixelguySkateTest passed");
    }

    private static List<ShowFrame> frames(long seed) { return new ActStage(Act.PIXELGUY_SKATE, new Random(seed), STEP_MS).actFrames(); }

    /** He never covers an eye, not even in his jumps beside them, and is over the mouth for less than a second, rolling, in every show. */
    static void heCoversNoEyeAndTheMouthOnlyInPassing() {
        for (int seed = 0; seed < 8; seed++) {
            int overTheMouth = 0;
            for (ShowFrame frame : frames(seed)) {
                assert !PixelguyClimbTest.coversAnEye(frame) : "an eye is covered in show " + seed + " at " + frame.seconds() + ": " + frame.pixelguy();
                if (!PixelguyClimbTest.coversTheMouth(frame)) continue;
                assert frame.pixelguy().lift() == 0 : "the mouth is free in his tricks: " + frame.pixelguy();
                overTheMouth += STEP_MS;
            }
            assert overTheMouth > 0 && overTheMouth < 1000 : "over the mouth for " + overTheMouth + " ms in show " + seed;
        }
    }

    /** From the crouch before each trick to the landing after it he keeps a margin to every edge, swayed either way. */
    static void bothTricksKeepClearOfEveryScreensEdge() {
        int checked = 0;
        for (ShowFrame frame : frames(1)) {
            Pixelguy guy = frame.pixelguy();
            boolean crouched = guy.move() == Move.RIDE && guy.progress() == 1;
            if (!guy.showing() || guy.lift() == 0 && !crouched && guy.move() != Move.FAKIE) continue;
            checked++;
            for (int[] screen : PixelguyTest.SCREENS) {
                for (float sway : new float[] {-1, 1}) {
                    FigureFit fit = ShowLayout.of(screen[0], screen[1]).houseAt(sway);
                    float room = room(frame, screen, fit);
                    assert room >= MARGIN : guy + " is " + room + " cells from the edge of " + screen[0] + "x" + screen[1];
                }
            }
        }
        assert checked > 150 : "both tricks: " + checked;
    }

    /** On two wheels his hip stays on the screen long enough to be read, before he rolls out over the right edge. */
    static void theManualStaysInViewLongEnoughToRead() {
        for (int[] screen : PixelguyTest.SCREENS) {
            FigureFit fit = ShowLayout.of(screen[0], screen[1]).houseAt(0);
            float edge = (screen[0] - fit.centerX()) / fit.houseWidth();
            int inView = 0;
            for (ShowFrame frame : frames(1)) if (frame.pixelguy().move() == Move.MANUAL && frame.pixelguy().x() < edge) inView += STEP_MS;
            int needed = screen[0] >= 1.6f * screen[1] ? READS_WIDE_MS : READS_MS;
            assert inView >= needed : "the manual is in view for " + inView + " ms on " + screen[0] + "x" + screen[1];
        }
    }

    /** How far he is from the nearest edge of the screen, in his cells; negative beyond it. */
    private static float room(ShowFrame frame, int[] screen, FigureFit fit) {
        PixelguyTest.Cells cells = PixelguyClimbTest.draw(frame.pixelguy(), frame.pose(), fit);
        return Math.min(Math.min(cells.left(), screen[0] - cells.right()), cells.top()) * Pixelguy.CELLS_PER_HOUSE / fit.houseWidth();
    }
}
