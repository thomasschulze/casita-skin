// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.Pixelguy;
import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.RoofLine;
import io.github.thomasschulze.casita.animation.ShowFrame;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;

/** Pixelguy on the roof: he goes wherever the house takes him, keeps its face clear and fits every usual screen. */
public final class PixelguyClimbTest {
    private static final CasitaStyle STYLE = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR);
    private static final PropLight LIGHT = PropLight.of(STYLE, HouseLight.TOP_RIGHT);
    static final FigureFit FIT = ShowLayout.of(1280, 800).houseAt(0);
    private static final float CELL = 1 / Pixelguy.CELLS_PER_HOUSE;
    private static final List<ShowFrame> FRAMES = new ActStage(Act.PIXELGUY_CLIMB, new Random(5), 20).actFrames();
    /** Him seated on the tip, facing us. */
    private static final Pixelguy SEATED = FRAMES.stream().map(ShowFrame::pixelguy).filter(guy -> guy.move() == Move.SIT).findFirst().get();

    public static void main(String[] args) {
        theRoofLineIsTheDrawnRoof();
        theRoofTakesHimWhereItIsDrawn();
        lettingGoHeStaysInTheScene();
        heMovesInWholeCellsOnTheRoof();
        climbingHeTouchesTheRoof();
        heSitsOnTheTip();
        heKeepsTheFaceClear(FRAMES);
        onTheHouseHeFitsEveryScreen();
        System.out.println("PixelguyClimbTest passed");
    }

    static PixelguyTest.Cells draw(Pixelguy guy, Pose pose, FigureFit fit) {
        PixelguyTest.Cells cells = new PixelguyTest.Cells();
        new PixelguyRenderer().draw(cells, guy, pose, fit, LIGHT);
        return cells;
    }

    /** The bends, squashes and dips of the roof the act and the house's follow-through bring. */
    private static Pose[] poses() {
        return new Pose[] {Pose.NEUTRAL, new Pose.Builder().bend(7).tilt(1.5f).build(), new Pose.Builder().bend(-7).tilt(-1.5f).build(),
            new Pose.Builder().scale(1.1f, 0.9f).roofDip(0.03f).build(), new Pose.Builder().scale(0.97f, 1.03f).roofDip(-0.02f).build(),
            new Pose.Builder().offset(0.05f, -0.03f).bend(4).scale(1.05f, 0.95f).build()};
    }

    /** How far the point {@code x}, {@code y} in the scene lies from the outline of the house drawn in {@code pose}. */
    private static float fromOutline(Pose pose, float x, float y) {
        float[] body = HouseShape.of(pose).points(), scene = new float[body.length];
        double turn = Math.toRadians(pose.tilt()), height = pose.drawnScaleY() * HouseShape.of(pose).heightScale();
        for (int i = 0; i < body.length; i += 2) {
            double across = body[i] * pose.drawnScaleX(), down = (body[i + 1] - CasitaGeometry.FLOOR_Y) * height;
            scene[i] = (float) (pose.offsetX() + across * Math.cos(turn) - down * Math.sin(turn));
            scene[i + 1] = (float) (pose.offsetY() + CasitaGeometry.FLOOR_Y + across * Math.sin(turn) + down * Math.cos(turn));
        }
        return Math.abs(CasitaRendererTest.gap(scene, x, y));
    }

    /** From wall to wall, but for the eaves' rounding, the line he climbs is the roof the resting house is drawn with. */
    static void theRoofLineIsTheDrawnRoof() {
        for (float x = -0.42f; x <= 0.42f; x += 0.01f) {
            float off = fromOutline(Pose.NEUTRAL, x, CasitaGeometry.FLOOR_Y - RoofLine.heightAt(x));
            assert off < 0.5f * CELL : "within half a cell at " + x + ": " + off / CELL;
        }
        for (float x : new float[] {-0.7f, 0.5f, 0.7f}) assert Math.abs(RoofLine.heightAt(x) - RoofLine.EAVE) < 1e-6f : "beside the house, the eaves: " + x;
    }

    /** However the house bends, leans, squashes and dips its tip, the place on the roof he holds on to stays on the drawn roof. */
    static void theRoofTakesHimWhereItIsDrawn() {
        for (Pose pose : poses()) {
            BodyFrame house = new BodyFrame(pose, 0, 0, 1);
            for (float x = -0.42f; x <= 0.42f; x += 0.02f) {
                float off = fromOutline(pose, x + house.roofShiftX(x), CasitaGeometry.FLOOR_Y - RoofLine.heightAt(x) + house.roofShiftY(x));
                assert off < 1.5f * CELL : "on the roof at " + x + ", bent " + pose.bend() + ", squashed " + pose.scaleY() + ": " + off / CELL;
            }
        }
    }

    /** Without a hold the house moves without him; with half a hold he goes half as far. */
    static void lettingGoHeStaysInTheScene() {
        Pixelguy free = Pixelguy.of(0, 0.8f, true, Move.SIT, 0);
        Pose bent = new Pose.Builder().bend(7).build();
        PixelguyTest.Cells rest = draw(free, Pose.NEUTRAL, FIT);
        assert draw(free, bent, FIT).left() == rest.left() && draw(free, bent, FIT).top() == rest.top() : "he stays";
        assert draw(free.holding(1), Pose.NEUTRAL, FIT).left() == rest.left() : "a resting house takes him nowhere";
        float half = draw(free.holding(0.5f), bent, FIT).left() - rest.left(), all = draw(free.holding(1), bent, FIT).left() - rest.left();
        assert all > 0.05f * FIT.houseWidth() && Math.abs(half - all / 2) <= 1.01f * CELL * FIT.houseWidth() : half + ", " + all;
    }

    /** Carried by the house he still moves a whole cell at a time, upright, the same drawing. */
    static void heMovesInWholeCellsOnTheRoof() {
        Pixelguy guy = Pixelguy.of(0.2f, 0.7f, true, Move.CLIMB, 0).holding(1);
        PixelguyTest.Cells rest = draw(guy, Pose.NEUTRAL, FIT);
        float cell = CELL * FIT.houseWidth();
        for (Pose pose : poses()) {
            PixelguyTest.Cells moved = draw(guy, pose, FIT);
            float right = (moved.left() - rest.left()) / cell, down = (moved.top() - rest.top()) / cell;
            assert Math.abs(right - Math.round(right)) < 2e-3f && Math.abs(down - Math.round(down)) < 2e-3f : "whole cells: " + right + ", " + down;
            assert moved.rects.size() == rest.rects.size() && Math.abs(moved.right() - moved.left() - rest.right() + rest.left()) < 1e-2f : "the same drawing";
        }
    }

    /**
     * On all fours his soles and hands are on the roof on either side, neither floating over it nor deep in it: how far
     * his sprite's floor lies below the roof fits the poses of {@code tools/pixelguy/author.py}.
     */
    static void climbingHeTouchesTheRoof() {
        int seen = 0;
        for (ShowFrame frame : FRAMES) {
            Pixelguy guy = frame.pixelguy();
            if (!guy.showing() || guy.move() != Move.CLIMB || Math.abs(guy.x()) < 0.15f) continue;
            float deepest = -Float.MAX_VALUE;
            for (float[] rect : draw(guy, Pose.NEUTRAL, FIT).rects) {
                float x = ((rect[0] + rect[2]) / 2 - FIT.centerX()) / FIT.houseWidth(), y = (rect[3] - FIT.centerY()) / FIT.houseWidth();
                deepest = Math.max(deepest, (y - CasitaGeometry.FLOOR_Y + RoofLine.heightAt(x)) / CELL);
            }
            assert deepest > 2 && deepest < 12 : "on the roof: " + deepest + " cells into it, " + guy;
            seen++;
        }
        assert seen > 60 : "he climbs: " + seen;
    }

    /** Sitting, he is on the roof's tip: his trousers' seat on it within two cells, his head well above, his soles below. */
    static void heSitsOnTheTip() {
        int seen = 0;
        for (ShowFrame frame : FRAMES) {
            Pixelguy guy = frame.pixelguy();
            if (guy.lift() != SEATED.lift() || guy.move() != Move.SIT && guy.move() != Move.LOOK_RIGHT && guy.move() != Move.LOOK_LEFT) continue;
            BodyFrame house = new BodyFrame(frame.pose(), FIT.centerX(), FIT.centerY(), FIT.houseWidth());
            float tip = FIT.centerY() + house.hungY(0, CasitaGeometry.ROOF_TIP_Y) * FIT.houseWidth(), cell = CELL * FIT.houseWidth();
            float hip = FIT.centerX() + house.hungX(0, CasitaGeometry.ROOF_TIP_Y) * FIT.houseWidth(), seat = -Float.MAX_VALUE;
            PixelguyTest.Cells cells = draw(guy, frame.pose(), FIT);
            for (float[] rect : cells.rects) if (rect[0] <= hip && rect[2] > hip) seat = Math.max(seat, rect[3]);
            // The rounding cuts the tip's corner by about 7 cells.
            float below = (seat - tip) / cell;
            assert below > 0 && below < 14 : "seated on the tip: " + below + " cells below its corner at " + frame.seconds();
            assert (tip - cells.top()) / cell > 40 && cells.bottom() > seat : "his body above it, his legs before it";
            seen++;
        }
        assert seen > 200 : "he sits: " + seen;
    }

    /** All through the act he covers neither eye, wide and looking his way, nor the mouth. */
    static void heKeepsTheFaceClear(List<ShowFrame> frames) {
        for (ShowFrame frame : frames) {
            assert !coversAnEye(frame) : "an eye is covered at " + frame.seconds() + ": " + frame.pixelguy();
            assert !coversTheMouth(frame) : "the mouth is covered at " + frame.seconds() + ": " + frame.pixelguy();
        }
    }

    static boolean coversAnEye(ShowFrame frame) { return coversAnEye(frame.pose(), drawnIn(frame)); }

    static boolean coversTheMouth(ShowFrame frame) { return coversTheMouth(frame.pose(), drawnIn(frame)); }

    /** What is drawn of him in {@code frame} beside the house on {@link #FIT}, if anything. */
    private static PixelguyTest.Cells drawnIn(ShowFrame frame) {
        return frame.pixelguy().showing() ? draw(frame.pixelguy(), frame.pose(), FIT) : new PixelguyTest.Cells();
    }

    /** Whether {@code cells}, drawn beside the house on {@link #FIT}, cover part of an eye in {@code pose}. */
    static boolean coversAnEye(Pose pose, PixelguyTest.Cells cells) {
        float x = CasitaGeometry.LOOK_X * pose.lookX(), y = CasitaGeometry.EYE_Y + CasitaGeometry.LOOK_Y * pose.lookY();
        float reach = CasitaGeometry.EYE_RADIUS * pose.eyeSize();
        return covers(pose, cells, x - CasitaGeometry.EYE_X, y, reach) || covers(pose, cells, x + CasitaGeometry.EYE_X, y, reach);
    }

    static boolean coversTheMouth(Pose pose, PixelguyTest.Cells cells) { return covers(pose, cells, 0, CasitaGeometry.MOUTH_Y, 0.16f); }

    /** Whether {@code cells} lie over the disc of {@code reach} around {@code x}, {@code y} on the house's front, in house widths. */
    private static boolean covers(Pose pose, PixelguyTest.Cells cells, float x, float y, float reach) {
        BodyFrame house = new BodyFrame(pose, FIT.centerX(), FIT.centerY(), FIT.houseWidth());
        float atX = FIT.centerX() + house.sceneX(x, CasitaGeometry.FLOOR_Y - y) * FIT.houseWidth();
        float atY = FIT.centerY() + house.sceneY(x, CasitaGeometry.FLOOR_Y - y) * FIT.houseWidth();
        for (float[] rect : cells.rects) {
            double away = Math.hypot(Math.max(0, Math.max(rect[0] - atX, atX - rect[2])), Math.max(0, Math.max(rect[1] - atY, atY - rect[3])));
            if (away <= reach * FIT.houseWidth()) return true;
        }
        return false;
    }

    /** From his grab to his drop all of him is on the screen, landscape and portrait, swayed either way. */
    static void onTheHouseHeFitsEveryScreen() {
        fitsEveryScreen(FRAMES, frame -> frame.pixelguy().grip() == 1);
    }

    /** All of him is on every usual screen, swayed either way, in those of {@code frames} that {@code which} picks. */
    static void fitsEveryScreen(List<ShowFrame> frames, Predicate<ShowFrame> which) {
        for (int[] screen : PixelguyTest.SCREENS) {
            for (float sway : new float[] {-1, 1}) {
                FigureFit fit = ShowLayout.of(screen[0], screen[1]).houseAt(sway);
                float cell = CELL * fit.houseWidth();
                for (ShowFrame frame : frames) {
                    if (!which.test(frame)) continue;
                    PixelguyTest.Cells cells = draw(frame.pixelguy(), frame.pose(), fit);
                    assert cells.left() >= 0 && cells.right() <= screen[0] && cells.top() >= 0 : frame.pixelguy() + " leaves " + screen[0] + "x" + screen[1]
                            + " by " + Math.min(cells.left(), Math.min(screen[0] - cells.right(), cells.top())) / cell + " cells";
                }
            }
        }
    }
}
