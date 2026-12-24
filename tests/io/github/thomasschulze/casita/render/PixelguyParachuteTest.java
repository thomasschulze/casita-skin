// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.Parachute;
import io.github.thomasschulze.casita.animation.Pixelguy;
import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.RoofLine;
import io.github.thomasschulze.casita.animation.ShowFrame;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Predicate;

/** Pixelguy parachutes: his parachute's frames, its lines in his hands, the roof it clears and the room it has on every usual screen. */
public final class PixelguyParachuteTest {
    /** As many rectangles as a frame may take. */
    private static final int MOST_RECTANGLES = 650;
    /** The grey of the lines, and of the white cloth's edge. */
    private static final int LINE = 0xFF666E86;
    private static final CasitaStyle STYLE = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR).withSoftLight(true);
    private static final PropLight LIGHT = PropLight.of(STYLE, HouseLight.TOP_RIGHT);
    private static final FigureFit FIT = ShowLayout.of(1280, 800).houseAt(0);
    private static final float CELL = 1 / Pixelguy.CELLS_PER_HOUSE;
    private static final int STEP_MS = 10;
    private static final List<ShowFrame> SHOW = show(5);

    public static void main(String[] args) {
        everyFrameFillsItsBox();
        itHasAtMost12Colors();
        itsFramesHaveFewLoneCells();
        noFrameTakesMoreThan650Rectangles();
        itsFramesFollowItsStates();
        itsLinesAreInHisHandsWhereverHeIs();
        sinkingHeClearsTheRoof();
        PixelguyClimbTest.heKeepsTheFaceClear(SHOW);
        onceDownHeAndTheParachuteFitEveryScreen();
        fromTheRoofsHeightDownAllOfItIsInView();
        heComesFromBeyondEveryScreen();
        itIsBetweenTheHouseAndHim();
        theNightDarkensIt();
        aLowSunGildsItWithoutMoreRectangles();
        System.out.println("PixelguyParachuteTest passed");
    }

    /** Each frame's runs fill its box, with a cell on each of the box's edges. */
    static void everyFrameFillsItsBox() {
        for (int frame = 0; frame < ParachuteFrames.NAMES.length; frame++) {
            int[] box = ParachuteFrames.BOXES[frame], extent = {Integer.MAX_VALUE, Integer.MAX_VALUE, -1, -1};
            for (int row = 0; row < ParachuteFrames.CANVAS_HEIGHT; row++) {
                for (int column = 0; column < ParachuteFrames.CANVAS_WIDTH; column++) {
                    if (ParachuteRenderer.colorAt(frame, column, row) == 0) continue;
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
                    int color = ParachuteRenderer.colorAt(frame, column, row);
                    int right = ParachuteRenderer.colorAt(frame, column + 1, row), left = ParachuteRenderer.colorAt(frame, column - 1, row);
                    int below = ParachuteRenderer.colorAt(frame, column, row + 1), above = ParachuteRenderer.colorAt(frame, column, row - 1);
                    boolean inside = color != LINE && right != 0 && left != 0 && below != 0 && above != 0;
                    if (inside && color != 0 && color != right && color != left && color != below && color != above) lone++;
                }
            }
            assert lone <= 6 : ParachuteFrames.NAMES[frame] + " has " + lone + " lone cells";
        }
    }

    static void noFrameTakesMoreThan650Rectangles() {
        for (Parachute.State state : Parachute.State.values()) {
            int count = ParachuteFrames.of(state).length;
            for (int k = 0; k < count; k++) {
                int rects = draw(Parachute.of(-0.66f, 0, state, (k + 0.5f) / count), FIT, LIGHT).rects.size();
                assert rects > 0 && rects <= MOST_RECTANGLES : state + " " + k + " takes " + rects + " rectangles";
            }
        }
    }

    private static List<ShowFrame> show(int seed) { return new ActStage(Act.PIXELGUY_PARACHUTE, new Random(seed), STEP_MS).actFrames(); }

    private static PixelguyTest.Cells draw(Parachute parachute, FigureFit fit, PropLight light) {
        PixelguyTest.Cells cells = new PixelguyTest.Cells();
        new ParachuteRenderer().draw(cells, parachute, fit, light);
        return cells;
    }

    /** Each state goes through its frames once, all of them, the first at 0 and the last at 1. */
    static void itsFramesFollowItsStates() {
        int next = 0;
        for (Parachute.State state : Parachute.State.values()) {
            int[] frames = ParachuteFrames.of(state);
            for (int k = 0; k < frames.length; k++, next++) {
                assert frames[k] == next : "every frame belongs to one state, in order";
                assert ParachuteRenderer.frameOf(Parachute.of(0, 0, state, (k + 0.5f) / frames.length)) == frames[k] : state + " frame " + k;
            }
            assert ParachuteRenderer.frameOf(Parachute.of(0, 0, state, 0)) == frames[0] && ParachuteRenderer.frameOf(Parachute.of(0, 0, state, 1)) == frames[frames.length - 1] : state;
        }
        assert next == ParachuteFrames.NAMES.length : "no frame left over";
    }

    /** Hanging on it, his topmost cells, his hands, are right under the lowest one of the parachute, where its lines meet, wherever the house sways. */
    static void itsLinesAreInHisHandsWhereverHeIs() {
        int seen = 0;
        for (ShowFrame frame : SHOW) {
            Pixelguy guy = frame.pixelguy();
            if (guy.move() != Move.PARACHUTE || !guy.showing() || guy.lift() > 0.85f) continue;
            for (float sway = -1; sway <= 1; sway += 0.37f) {
                FigureFit fit = ShowLayout.of(1280, 800).houseAt(sway);
                float cell = PixelguyGrid.cell(fit);
                float[] meet = lowest(draw(frame.parachute(), fit, LIGHT)), hands = highest(PixelguyClimbTest.draw(guy, frame.pose(), fit));
                float below = (hands[1] - meet[3]) / cell, aside = ((hands[0] + hands[2]) / 2 - (meet[0] + meet[2]) / 2) / cell;
                assert below > -3 && below < 1 && Math.abs(aside) < 5 : "the lines end in his hands: " + below + " below, " + aside + " aside at " + guy;
            }
            seen++;
        }
        assert seen > 150 : "he hangs on it: " + seen;
    }

    private static float[] lowest(PixelguyTest.Cells cells) {
        float[] lowest = cells.rects.get(0);
        for (float[] rect : cells.rects) if (rect[3] > lowest[3]) lowest = rect;
        return lowest;
    }

    private static float[] highest(PixelguyTest.Cells cells) {
        float[] highest = cells.rects.get(0);
        for (float[] rect : cells.rects) if (rect[1] < highest[1]) highest = rect;
        return highest;
    }

    /** All the way down neither he nor the parachute comes before the roof or the wall, however the house breathes and bends toward him, in every show. */
    static void sinkingHeClearsTheRoof() {
        for (int seed = 0; seed < 8; seed++) {
            for (ShowFrame frame : show(seed)) {
                if (frame.pixelguy().move() != Move.PARACHUTE || !frame.pixelguy().showing()) continue;
                BodyFrame house = new BodyFrame(frame.pose(), FIT.centerX(), FIT.centerY(), FIT.houseWidth());
                for (PixelguyTest.Cells cells : Arrays.asList(draw(frame.parachute(), FIT, LIGHT), PixelguyClimbTest.draw(frame.pixelguy(), frame.pose(), FIT))) {
                    for (float[] rect : cells.rects) {
                        float x = (rect[2] - FIT.centerX()) / FIT.houseWidth(), up = CasitaGeometry.FLOOR_Y - (rect[3] - FIT.centerY()) / FIT.houseWidth();
                        // The roof's left slope and the wall below it, each where the house has moved them.
                        float wall = house.sceneX(-RoofLine.EAVE_X, Math.max(0, Math.min(up, RoofLine.EAVE)));
                        float resting = Math.min(0, x - house.roofShiftX(x)), roof = RoofLine.heightAt(resting) - house.roofShiftY(resting);
                        assert x < wall + 2 * CELL || up > roof - 2 * CELL : "before the house at " + frame.seconds() + " in show " + seed + ": " + x + ", " + up + ", roof " + roof + ", wall " + wall;
                    }
                }
            }
        }
    }

    /** From his landing until he is up with his pack, all of him, the falling parachute and its heap are in view on every usual screen. */
    static void onceDownHeAndTheParachuteFitEveryScreen() {
        PixelguyClimbTest.fitsEveryScreen(SHOW, frame -> frame.pixelguy().showing() && frame.pixelguy().move() != Move.PARACHUTE && frame.pixelguy().move() != Move.CARRY);
        fitsEveryScreen(frame -> frame.parachute().state() != Parachute.State.OPEN, 0);
    }

    /** He and his parachute sink in from the top edge and are never cut off at a side; on a landscape screen all of both is in view for over a second. */
    static void fromTheRoofsHeightDownAllOfItIsInView() {
        PixelguyClimbTest.fitsEveryScreen(SHOW, frame -> frame.pixelguy().move() == Move.PARACHUTE && frame.pixelguy().showing() && frame.pixelguy().lift() < 0.5f);
        fitsEveryScreen(frame -> frame.parachute().state() == Parachute.State.OPEN, Float.NEGATIVE_INFINITY);
        fitsEveryScreen(frame -> frame.parachute().state() == Parachute.State.OPEN && frame.parachute().lift() < 0.5f, 0);
    }

    /** The parachute is inside the left and the right edge of every usual screen, swayed either way, and no higher than {@code top}, in the frames {@code which} picks. */
    private static void fitsEveryScreen(Predicate<ShowFrame> which, float top) {
        for (int[] screen : PixelguyTest.SCREENS) {
            for (float sway : new float[] {-1, 1}) {
                FigureFit fit = ShowLayout.of(screen[0], screen[1]).houseAt(sway);
                for (ShowFrame frame : SHOW) {
                    if (!frame.parachute().showing() || !which.test(frame)) continue;
                    PixelguyTest.Cells cells = draw(frame.parachute(), fit, LIGHT);
                    if (cells.rects.isEmpty()) continue;
                    assert cells.left() >= 0 && cells.right() <= screen[0] && cells.top() >= top : frame.parachute() + " leaves " + screen[0] + "x" + screen[1]
                            + " by " + Math.min(cells.left(), Math.min(screen[0] - cells.right(), cells.top())) / PixelguyGrid.cell(fit) + " cells";
                }
            }
        }
    }

    /** At first neither he nor the parachute has anything to draw on any screen; on a landscape one he comes into view as the house sees him. */
    static void heComesFromBeyondEveryScreen() {
        ShowFrame first = SHOW.get(0);
        for (int[] screen : PixelguyTest.SCREENS) {
            FigureFit fit = ShowLayout.of(screen[0], screen[1]).houseAt(1);
            assert draw(first.parachute(), fit, LIGHT).rects.isEmpty() && PixelguyClimbTest.draw(first.pixelguy(), first.pose(), fit).rects.isEmpty() : "beyond " + screen[0] + "x" + screen[1];
        }
        int comes = 0;
        while (PixelguyClimbTest.draw(SHOW.get(comes).pixelguy(), Pose.NEUTRAL, FIT).bottom() <= 0) comes++;
        assert Math.abs(comes * STEP_MS - 1600) < 150 : "in view after " + comes * STEP_MS + " ms";
    }

    /** The scene draws it over the house and him over it, and nothing for no parachute. */
    static void itIsBetweenTheHouseAndHim() {
        Pixelguy guy = Pixelguy.of(-0.6f, 0.2f, false, Move.PARACHUTE, 0.5f);
        Parachute parachute = Parachute.of(-0.6f, 0.2f, Parachute.State.OPEN, 0.5f);
        CasitaStyle flat = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR);
        PropLight light = PropLight.of(flat, HouseLight.TOP_RIGHT);
        PixelguyTest.Cells plain = scene(Parachute.NONE, Pixelguy.NONE, flat), all = scene(parachute, guy, flat);
        PixelguyTest.Cells alone = draw(parachute, FIT, light);
        assert all.rects.size() == plain.rects.size() + alone.rects.size() + PixelguyClimbTest.draw(guy, Pose.NEUTRAL, FIT).rects.size() : "the parachute, him and nothing else";
        int first = 0;
        while (first < plain.calls.size() && all.calls.get(first).equals(plain.calls.get(first))) first++;
        assert all.calls.get(first).equals(alone.calls.get(0)) : "the parachute first, then him";
    }

    private static PixelguyTest.Cells scene(Parachute parachute, Pixelguy guy, CasitaStyle style) {
        PixelguyTest.Cells cells = new PixelguyTest.Cells();
        new ShowScene().draw(cells, new ShowFrame.Builder().pose(Pose.NEUTRAL).parachute(parachute).pixelguy(guy).build(), style, 1280, 800);
        return cells;
    }

    static void theNightDarkensIt() {
        Parachute open = Parachute.of(-0.6f, 0.2f, Parachute.State.OPEN, 0.5f);
        double byDay = PixelguyTest.meanLuminance(draw(open, FIT, LIGHT)), byNight = PixelguyTest.meanLuminance(draw(open, FIT, PixelguyTest.NIGHT));
        assert byNight < byDay - 0.05 : "darker by night, as he is: " + byDay + " to " + byNight;
    }

    /** By day and by night the light only tints it; a low sun gilds its side toward it in the very rectangles it has by day. */
    static void aLowSunGildsItWithoutMoreRectangles() {
        PropLight sunset = PropLight.of(STYLE, LightTintTest.sunset(1));
        int blends = 0;
        for (Parachute.State state : Parachute.State.values()) {
            for (int k = 0; k < 20; k++) {
                Parachute parachute = Parachute.of(-0.66f, 0, state, (k + 0.5f) / 20);
                PixelguyTest.Cells plain = draw(parachute, FIT, PixelguyTest.PLAIN), gold = draw(parachute, FIT, sunset);
                for (PropLight light : new PropLight[] {LIGHT, PixelguyTest.NIGHT}) {
                    PixelguyTest.Cells lit = draw(parachute, FIT, light);
                    assert lit.blends.isEmpty() && lit.rects.size() == plain.rects.size() : "only tinted";
                    for (int i = 0; i < lit.rects.size(); i++) assert (int) lit.rects.get(i)[4] == light.lit((int) plain.rects.get(i)[4]) : "only tinted";
                }
                assert gold.rects.size() == plain.rects.size() : gold.rects.size() + " rectangles, by day " + plain.rects.size();
                blends = Math.max(blends, gold.blends.size());
            }
        }
        assert blends > 50 && blends <= 180 : blends + " blends";
        float cell = PixelguyGrid.cell(FIT), floor = PixelguyGrid.floor(FIT);
        Parachute open = Parachute.of(-0.66f, 0, Parachute.State.OPEN, 0.5f);
        Map<Long, Integer> own = draw(open, FIT, PixelguyTest.PLAIN).grid(cell, floor), gold = draw(open, FIT, sunset).grid(cell, floor);
        double[] sums = new double[2];
        int[] counts = new int[2];
        int middle = PixelguyGrid.column(FIT, -0.66f);
        for (Map.Entry<Long, Integer> entry : own.entrySet()) {
            int side = (entry.getKey() >> 32) < middle ? 0 : 1;
            float lit = Colors.luminance(sunset.lit(entry.getValue()));
            if (lit < 0.4f) continue;
            sums[side] += Colors.luminance(gold.get(entry.getKey())) / lit;
            counts[side]++;
        }
        assert counts[0] > 20 && counts[1] > 20 && sums[1] / counts[1] > 1.03 * sums[0] / counts[0] : "lighter toward the sun: " + sums[0] / counts[0] + " of " + counts[0] + ", " + sums[1] / counts[1] + " of " + counts[1];
    }
}
