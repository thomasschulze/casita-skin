// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.Pixelguy;
import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.RoofLine;
import io.github.thomasschulze.casita.animation.Rope;
import io.github.thomasschulze.casita.animation.ShowFrame;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Pixelguy drops in: the rope he holds, the roof he slides down, the house's side that bumps him and his flight. */
public final class PixelguyDropInTest {
    private static final CasitaStyle STYLE = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR).withSoftLight(true);
    private static final PropLight LIGHT = PropLight.of(STYLE, HouseLight.TOP_RIGHT);
    private static final FigureFit FIT = ShowLayout.of(1280, 800).houseAt(0);
    private static final float CELL = 1 / Pixelguy.CELLS_PER_HOUSE;
    private static final int STEP_MS = 10;
    private static final List<ShowFrame> FRAMES = frames(5);
    private static final Rope HANGING = Rope.of(RoofLine.TIP, 3.4f, 0, 0);
    /** How far his back lies behind his hip, in cells. */
    private static final int BACK = 12;
    /** How high his hip is over his sprite's floor as he shoots past the eave, in cells. */
    private static final int HIP = 45;

    public static void main(String[] args) {
        theRopeReachesTheTopOfEveryScreenInFewRectangles();
        theRopeIsOnHisGridInWholeCells();
        hisHandsStayOnTheRope();
        aHandThatHoldsStaysWhereItGrips();
        theRopeSwingsWithoutGaps();
        theRopeIsBetweenTheHouseAndHim();
        theNightDarkensTheRope();
        slidingHeTouchesTheRoof();
        theHousesSideMeetsHisBack();
        theBumpPushesHimAlong();
        PixelguyClimbTest.heKeepsTheFaceClear(FRAMES);
        onTheHouseAndInTheAirHeFitsEveryScreen();
        aLowSunGildsTheRopesStripOfLight();
        System.out.println("PixelguyDropInTest passed");
    }

    private static List<ShowFrame> frames(int seed) { return new ActStage(Act.PIXELGUY_DROP_IN, new Random(seed), STEP_MS).actFrames(); }

    private static PixelguyTest.Cells draw(Rope rope, FigureFit fit, PropLight light) {
        PixelguyTest.Cells cells = new PixelguyTest.Cells();
        new RopeRenderer().draw(cells, rope, fit, light);
        return cells;
    }

    /** From its end up past the top edge, and never more to draw than Pixelguy himself. */
    static void theRopeReachesTheTopOfEveryScreenInFewRectangles() {
        int most = 0;
        for (ShowFrame frame : FRAMES) if (frame.pixelguy().showing()) most = Math.max(most, PixelguyClimbTest.draw(frame.pixelguy(), frame.pose(), FIT).rects.size());
        for (int[] screen : PixelguyTest.SCREENS) {
            FigureFit fit = ShowLayout.of(screen[0], screen[1]).houseAt(1);
            PixelguyTest.Cells hanging = draw(HANGING, fit, LIGHT);
            float tip = PixelguyGrid.floor(fit) - RoofLine.TIP * fit.houseWidth();
            assert hanging.top() <= 0 && Math.abs(hanging.bottom() - tip) <= PixelguyGrid.cell(fit) : screen[0] + "x" + screen[1] + ": " + hanging.top() + " to " + hanging.bottom();
            for (ShowFrame frame : FRAMES) {
                if (!frame.rope().showing()) continue;
                int rects = draw(frame.rope(), fit, LIGHT).rects.size();
                assert rects < most : rects + " rectangles on " + screen[0] + "x" + screen[1] + ", he has " + most;
            }
            assert PixelguyClimbTest.draw(FRAMES.get(0).pixelguy(), Pose.NEUTRAL, fit).rects.isEmpty() : "nor to draw of him above the screen";
            assert draw(FRAMES.get(0).rope(), fit, LIGHT).rects.isEmpty() : "nothing of it above the screen";
        }
    }

    static void theRopeIsOnHisGridInWholeCells() {
        float cell = PixelguyGrid.cell(FIT);
        for (float[] rect : draw(HANGING, FIT, LIGHT).rects) {
            assert Math.abs(rect[0] / cell - Math.round(rect[0] / cell)) < 2e-3f && Math.abs(rect[2] / cell - Math.round(rect[2] / cell)) < 2e-3f : "whole columns";
            float up = (PixelguyGrid.floor(FIT) - rect[1]) / cell;
            assert Math.abs(up - Math.round(up)) < 2e-3f : "whole rows: " + up;
        }
    }

    /** Wherever the house sways, the rope is as many columns before his hip, and a hand is on it in every frame. */
    static void hisHandsStayOnTheRope() {
        Set<Integer> apart = new HashSet<>();
        Rope rope = FRAMES.get(200).rope();
        float before = FRAMES.get(200).pixelguy().x();
        assert FRAMES.get(200).pixelguy().move() == Move.ROPE && rope.showing();
        for (int[] screen : PixelguyTest.SCREENS) {
            for (float sway = -1; sway <= 1; sway += 0.01f) {
                FigureFit fit = ShowLayout.of(screen[0], screen[1]).houseAt(sway);
                apart.add(PixelguyGrid.column(fit, before) - PixelguyGrid.column(fit, 0));
            }
        }
        assert apart.size() == 1 : "always as far apart: " + apart;
        int column = PixelguyFrames.HIP_COLUMN + apart.iterator().next();
        for (int frame : PixelguyFrames.of(Move.ROPE)) assert !hands(frame, column).isEmpty() : "a hand on the rope in " + PixelguyFrames.NAMES[frame];
    }

    /** The top row of each hand over the canvas column {@code column}: of each stretch of skin there. */
    private static List<Integer> hands(int frame, int column) {
        List<Integer> tops = new ArrayList<>();
        for (int row = 1; row < PixelguyFrames.CANVAS_HEIGHT; row++) {
            if (PixelguyTest.SKIN.contains(PixelguySprite.colorAt(frame, column, row)) && !PixelguyTest.SKIN.contains(PixelguySprite.colorAt(frame, column, row - 1))) tops.add(row);
        }
        return tops;
    }

    /**
     * As he sinks, the hand that holds goes up his picture as fast, so on the rope it slips by at most two cells. The
     * hands change every third picture; in the fourth the near sleeve hides the far hand.
     */
    static void aHandThatHoldsStaysWhereItGrips() {
        int column = PixelguyFrames.HIP_COLUMN + 9, held = 0;
        int[] climb = PixelguyFrames.of(Move.ROPE);
        Pixelguy last = null;
        for (ShowFrame frame : FRAMES) {
            Pixelguy guy = frame.pixelguy();
            if (guy.move() != Move.ROPE || guy.progress() == 0) continue;
            int now = PixelguySprite.frameOf(guy), before = last == null ? now : PixelguySprite.frameOf(last);
            if (now == before && last != null) continue;
            if (before == climb[0] && now == climb[1] || before == climb[1] && now == climb[2] || before == climb[4] && now == climb[5]) {
                float sunk = (last.lift() - guy.lift()) / CELL, slip = Float.MAX_VALUE;
                for (int from : hands(before, column)) for (int to : hands(now, column)) slip = Math.min(slip, Math.abs(from - to - sunk));
                assert slip <= 2 : "the hand holds from picture to picture: " + slip + " cells at " + guy;
                held++;
            }
            last = guy;
        }
        assert held > 10 : "hand under hand: " + held;
    }

    /** From row to row it goes at most a cell aside, however it snakes, so it never breaks. */
    static void theRopeSwingsWithoutGaps() {
        float most = 0;
        for (ShowFrame frame : FRAMES) {
            Rope rope = frame.rope();
            if (!rope.showing()) continue;
            for (float up = Math.max(0, rope.end()); up < 3.4f; up += CELL) most = Math.max(most, Math.abs(rope.swingAt(up + CELL) - rope.swingAt(up)) / CELL);
        }
        assert most > 0.2f && most < 1 : "it snakes softly: " + most + " cells a row";
    }

    /** The scene draws it over the house and him over it, and nothing for no rope. */
    static void theRopeIsBetweenTheHouseAndHim() {
        Pixelguy guy = Pixelguy.of(10 * CELL, 1, true, Move.ROPE, 0);
        CasitaStyle flat = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR);
        PropLight light = PropLight.of(flat, HouseLight.TOP_RIGHT);
        PixelguyTest.Cells plain = scene(Rope.NONE, Pixelguy.NONE, flat), all = scene(HANGING, guy, flat);
        int ropes = draw(HANGING, FIT, light).rects.size(), his = PixelguyClimbTest.draw(guy, Pose.NEUTRAL, FIT).rects.size();
        assert all.rects.size() == plain.rects.size() + ropes + his : "the rope, him and nothing else";
        int first = 0;
        while (first < plain.calls.size() && all.calls.get(first).equals(plain.calls.get(first))) first++;
        assert all.calls.get(first).equals(draw(HANGING, FIT, light).calls.get(0)) : "the rope first, then him";
    }

    private static PixelguyTest.Cells scene(Rope rope, Pixelguy guy, CasitaStyle style) {
        PixelguyTest.Cells cells = new PixelguyTest.Cells();
        new ShowScene().draw(cells, new ShowFrame.Builder().pose(Pose.NEUTRAL).rope(rope).pixelguy(guy).build(), style, 1280, 800);
        return cells;
    }

    static void theNightDarkensTheRope() {
        double byDay = PixelguyTest.meanLuminance(draw(HANGING, FIT, LIGHT)), byNight = PixelguyTest.meanLuminance(draw(HANGING, FIT, PixelguyTest.NIGHT));
        assert byNight < byDay - 0.05 : "darker by night, as he is: " + byDay + " to " + byNight;
    }

    /** Sliding, his seat and his heels are on the roof, neither floating over it nor deep in it. */
    static void slidingHeTouchesTheRoof() {
        int seen = 0;
        for (ShowFrame frame : FRAMES) {
            Pixelguy guy = frame.pixelguy();
            if (guy.move() != Move.SLIDE || guy.grip() < 1 || guy.x() > -0.12f || guy.x() < -0.36f) continue;
            float seat = -Float.MAX_VALUE, heels = -Float.MAX_VALUE;
            for (float[] rect : PixelguyClimbTest.draw(guy, Pose.NEUTRAL, FIT).rects) {
                // Under the end of each run that lies farther down the roof his picture is lowest over it.
                float x = (rect[2] - FIT.centerX()) / FIT.houseWidth(), y = (rect[3] - FIT.centerY()) / FIT.houseWidth();
                float into = (y - CasitaGeometry.FLOOR_Y + RoofLine.heightAt(x)) / CELL;
                if (x > guy.x() - 6 * CELL) seat = Math.max(seat, into);
                else heels = Math.max(heels, into);
            }
            assert seat > 0 && seat < 8 && heels > 0 && heels < 12 : "on the roof: " + seat + ", " + heels + " cells into it, " + guy;
            seen++;
        }
        assert seen > 20 : "he slides: " + seen;
    }

    /**
     * The house's side bumps him: the moment he flies off, the wall is at his back, still on its way to the left, and it
     * neither met him much earlier nor runs through him, in every show, as the house breathes and trails its motion.
     */
    static void theHousesSideMeetsHisBack() {
        for (int seed = 0; seed < 8; seed++) {
            List<ShowFrame> frames = frames(seed);
            int bump = 0;
            while (frames.get(bump).pixelguy().move() != Move.TOSSED) bump++;
            float gap = gap(frames.get(bump));
            assert Math.abs(gap) < 6 : "the wall is at his back: " + gap + " cells, show " + seed;
            float before = wall(frames.get(bump - 2)), after = wall(frames.get(bump));
            float speed = (before - after) / (2 * STEP_MS / 1000f);
            assert speed > 0.8f : "and still swings to the left: " + speed + " house widths a second, show " + seed;
            assert gap(frames.get(bump - 6)) > 6 : "it swings toward him: " + gap(frames.get(bump - 6)) + ", show " + seed;
            for (int i = bump; i < bump + 10; i++) assert gap(frames.get(i)) > -8 : "it never runs through him: " + gap(frames.get(i)) + ", show " + seed;
        }
    }

    /** The bump speeds him up: he is faster to the left right after it than before, and the house does not drag him along as it swings. */
    static void theBumpPushesHimAlong() {
        for (int seed = 0; seed < 8; seed++) {
            List<ShowFrame> frames = frames(seed);
            int bump = 0;
            while (frames.get(bump).pixelguy().move() != Move.TOSSED) bump++;
            float before = drawnX(frames.get(bump - 6)) - drawnX(frames.get(bump - 1)), after = drawnX(frames.get(bump)) - drawnX(frames.get(bump + 5));
            assert before > 0 && after > 1.3f * before : "pushed to the left: from " + before + " to " + after + ", show " + seed;
            for (int i = bump - 30; i < bump; i++) assert drawnX(frames.get(i)) <= drawnX(frames.get(i - 1)) + 1e-4f : "never back to the right, show " + seed;
        }
    }

    /** Where he is drawn, from the house's resting middle: with the roof as far as he holds on to it. */
    private static float drawnX(ShowFrame frame) {
        Pixelguy guy = frame.pixelguy();
        return guy.x() + guy.grip() * new BodyFrame(frame.pose(), 0, 0, 1).roofShiftX(guy.x());
    }

    /** How far to the right of his back the house's left wall is at the height of his hip, in cells. */
    private static float gap(ShowFrame frame) {
        return (wall(frame) - drawnX(frame)) / CELL - BACK;
    }

    private static float wall(ShowFrame frame) {
        float height = Math.min(RoofLine.EAVE, frame.pixelguy().lift() + HIP * CELL);
        return new BodyFrame(frame.pose(), 0, 0, 1).sceneX(-RoofLine.EAVE_X, height);
    }

    /** Seated, sliding, flying and landing, all of him is on the screen. */
    static void onTheHouseAndInTheAirHeFitsEveryScreen() {
        Set<Move> shown = EnumSet.of(Move.SIT, Move.LOOK_LEFT, Move.SLIDE, Move.TOSSED, Move.SOMERSAULT, Move.LAND, Move.CROUCH, Move.STAND);
        PixelguyClimbTest.fitsEveryScreen(FRAMES, frame -> frame.pixelguy().showing() && shown.contains(frame.pixelguy().move())
                && (frame.pixelguy().move() != Move.LOOK_LEFT || frame.pixelguy().grip() == 1));
    }

    static void aLowSunGildsTheRopesStripOfLight() {
        PropLight sunset = PropLight.of(STYLE, LightTintTest.sunset(1));
        PixelguyTest.Cells plain = draw(HANGING, FIT, PixelguyTest.PLAIN), day = draw(HANGING, FIT, LIGHT), gold = draw(HANGING, FIT, sunset);
        int gilded = 0;
        assert gold.rects.size() == plain.rects.size() : "no fill more";
        for (int i = 0; i < plain.rects.size(); i++) {
            int own = (int) plain.rects.get(i)[4], now = (int) gold.rects.get(i)[4];
            assert (int) day.rects.get(i)[4] == LIGHT.lit(own) : "only tinted by day";
            if (now == sunset.lit(own)) continue;
            gilded++;
            assert own == 0xFFE6C48C : "the strip of light only: " + Integer.toHexString(own);
        }
        assert gilded > 0;
    }
}
