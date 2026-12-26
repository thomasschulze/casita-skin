// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.ActsShowing;
import io.github.thomasschulze.casita.animation.Pixelguy;
import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.IntPredicate;

/** Pixelguy: a hand-pixeled sprite on the house's floor line, a cell at a time, his frames following his moves. */
public final class PixelguyTest {
    private static final CasitaStyle STYLE = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR).withSoftLight(true);
    private static final FigureFit FIT = FigureFit.within(0, 0, 1280, 800, FigureFit.FULL_SCREEN_PADDING);
    private static final PropLight DAY = PropLight.of(STYLE, HouseLight.TOP_RIGHT);
    /** No light, so that each cell shows its own color. */
    static final PropLight PLAIN = PropLight.of(CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR), HouseLight.TOP_RIGHT);
    static final PropLight NIGHT = PropLight.of(STYLE, LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE));
    /** Where Pixelguy stands in his act while he looks up and waves, in house widths from the house's middle. */
    private static final float BESIDE = waveSpot();
    /** The usual screens, landscape and portrait, down to a phone's 22:9. */
    static final int[][] SCREENS = {{1280, 800}, {800, 480}, {1920, 1080}, {2400, 1080}, {2520, 1080}, {1024, 768}, {800, 800}, {480, 800}, {800, 1280},
        {1080, 1920}, {1080, 2520}, {1080, 2640}, {600, 1024}};
    /** The four tones of his skin and the white of his eyes, as the author tool's palette has them. */
    static final Set<Integer> SKIN = new HashSet<>(Arrays.asList(0xFFBC745A, 0xFFCF8B66, 0xFFECAF87, 0xFFF8CFAB));
    private static final int EYE_WHITE = 0xFFF4F1EA;
    /** The outline of the crash test dummy's head and hands, darker than its suit's. */
    private static final int DUMMY_OUTLINE = 0xFF86321C;
    /** The dark edge of the board's wheels, and of his hoodie. */
    private static final int WHEEL_EDGE = 0xFF666E86;
    /** The most cells of a frame that share their color with none of their four neighbours, as measured. */
    private static final int MOST_LONE_CELLS = 90;

    /** Records each rectangle filled: left, top, right, bottom and its color. */
    static final class Cells extends CasitaRendererTest.Recorder {
        final List<float[]> rects = new ArrayList<>();
        @Override public void fillRoundRect(float left, float top, float right, float bottom, float radius, int argb) {
            rects.add(new float[] {left, top, right, bottom, argb});
            super.fillRoundRect(left, top, right, bottom, radius, argb);
        }
        /** The blends among {@link #rects}, whose own color is the one at their middle. */
        final Map<float[], Blend> blends = new IdentityHashMap<>();
        @Override public void fillRoundedPolygonGradient(float[] points, float[] cornerCuts, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
            Blend blend = new Blend(fromX, fromY, toX, toY, argbs, shares);
            float[] rect = {points[0], points[1], points[4], points[5], blend.at((points[0] + points[4]) / 2, (points[1] + points[5]) / 2)};
            rects.add(rect);
            blends.put(rect, blend);
            super.fillRoundedPolygonGradient(points, cornerCuts, fromX, fromY, toX, toY, argbs, shares);
        }
        float left() { return extreme(0, false); }
        float top() { return extreme(1, false); }
        float right() { return extreme(2, true); }
        float bottom() { return extreme(3, true); }
        private float extreme(int at, boolean most) {
            float value = most ? -Float.MAX_VALUE : Float.MAX_VALUE;
            for (float[] rect : rects) value = most ? Math.max(value, rect[at]) : Math.min(value, rect[at]);
            return value;
        }

        /** The color of each cell drawn, keyed by its column on the screen's grid and its row up from {@code floor}. */
        Map<Long, Integer> grid(float cell, float floor) {
            Map<Long, Integer> grid = new HashMap<>();
            for (float[] rect : rects) {
                for (int column = (int) Math.ceil(rect[0] / cell - 0.5f); (column + 0.5f) * cell < rect[2]; column++) {
                    for (int row = (int) Math.ceil((floor - rect[3]) / cell - 0.5f); floor - (row + 0.5f) * cell > rect[1]; row++) {
                        grid.put(key(column, row), blends.containsKey(rect) ? blends.get(rect).at((column + 0.5f) * cell, floor - (row + 0.5f) * cell) : (int) rect[4]);
                    }
                }
            }
            return grid;
        }
    }

    /** The colors a blend shows along its line. */
    static final class Blend {
        private final float fromX, fromY, toX, toY;
        final int[] argbs;
        final float[] shares;

        Blend(float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
            this.fromX = fromX;
            this.fromY = fromY;
            this.toX = toX;
            this.toY = toY;
            this.argbs = argbs.clone();
            this.shares = shares.clone();
        }

        int at(float x, float y) {
            float dx = toX - fromX, dy = toY - fromY;
            float share = Math.max(0, Math.min(1, ((x - fromX) * dx + (y - fromY) * dy) / (dx * dx + dy * dy)));
            int i = 1;
            while (shares[i] < share) i++;
            return Colors.mix(argbs[i - 1], argbs[i], (share - shares[i - 1]) / (shares[i] - shares[i - 1]));
        }
    }

    /** A cell in {@link Cells#grid}, and its column and its row. */
    static long key(int column, int row) { return (long) column << 32 | (row & 0xFFFFFFFFL); }
    static int column(long key) { return (int) (key >> 32); }
    static int row(long key) { return (int) key; }

    public static void main(String[] args) {
        everyFrameFillsItsBox();
        everyFrameRestsOnTheFloorRow();
        itHasAtMost29Colors();
        itsPaletteTellsSkinAndHair();
        itsFramesHaveFewLoneCells();
        itStandsInCellsOnTheFloorLine();
        itIsAThirdAsTallAsTheHouse();
        itMovesAWholeCellAtATime();
        facingLeftItIsMirroredAboutItsHip();
        liftRaisesItWholeRows();
        itsFramesFollowItsMoves();
        itWavesWithTheHandUpAtTheEyeAndSkyBetween();
        onTheBoardItsWheelsRollOnTheFloorRow();
        theHeelflipShowsTheGripThenTheWheelsThenTheMaple();
        seatedItFacesUsAndLooksAside();
        conjuringItSweepsBothArmsRoundThenThrustsThemAhead();
        gigglingItHoldsAHandOverItsMouth();
        besideTheHouseItCoversNeitherEyeNorMouth();
        hisActsStartAndEndOffEveryScreen();
        runningThroughHeCoversNoEyeAndTheMouthOnlyBriefly();
        hisActStopsHimBesideTheHouse();
        theNightDarkensIt();
        theSceneDrawsItInFrontOfTheHouse();
        System.out.println("PixelguyTest passed");
    }

    private static Cells draw(Pixelguy guy, FigureFit fit, PropLight light) {
        Cells cells = new Cells();
        new PixelguyRenderer().draw(cells, guy, Pose.NEUTRAL, fit, light);
        return cells;
    }

    private static Cells draw(Pixelguy guy) { return draw(guy, FIT, DAY); }

    private static Pixelguy standing(float x) { return Pixelguy.of(x, 0, false, Move.STAND, 0); }

    private static float cell(FigureFit fit) { return fit.houseWidth() / Pixelguy.CELLS_PER_HOUSE; }

    private static float floor(FigureFit fit) { return fit.centerY() + CasitaGeometry.FLOOR_Y * fit.houseWidth(); }

    private static int frames() { return PixelguyFrames.NAMES.length; }

    /** The first and last column and row of a frame's cells in the canvas. */
    private static int[] extent(int frame) { return extent(frame, color -> color != 0); }

    /** The first and last column and row of a frame's cells of the colors {@code of} picks, in the canvas. */
    private static int[] extent(int frame, IntPredicate of) {
        int[] extent = {Integer.MAX_VALUE, -1, Integer.MAX_VALUE, -1};
        for (int row = 0; row < PixelguyFrames.CANVAS_HEIGHT; row++) {
            for (int column = 0; column < PixelguyFrames.CANVAS_WIDTH; column++) {
                if (!of.test(PixelguySprite.colorAt(frame, column, row))) continue;
                extent[0] = Math.min(extent[0], column);
                extent[1] = Math.max(extent[1], column);
                extent[2] = Math.min(extent[2], row);
                extent[3] = Math.max(extent[3], row);
            }
        }
        return extent;
    }

    /** The first and last column and row of the white of a frame's eyes, in the canvas. */
    private static int[] eyes(int frame) { return extent(frame, color -> color == EYE_WHITE); }

    /** Each frame without its head fills its box exactly, with a cell on each of the box's edges; with it, it has only palette colors. */
    static void everyFrameFillsItsBox() {
        assert frames() == PixelguyFrames.BOXES.length && frames() == PixelguyFrames.RUNS.length;
        Set<Integer> palette = new HashSet<>();
        for (int color : PixelguyFrames.PALETTE) palette.add(color);
        byte[][] bodies = PixelFrames.read(PixelguyFrames.NAMES, PixelguyFrames.BOXES, PixelguyFrames.RUN_BASE, PixelguyFrames.RUNS);
        for (int frame = 0; frame < frames(); frame++) {
            int[] box = PixelguyFrames.BOXES[frame], extent = {Integer.MAX_VALUE, -1, Integer.MAX_VALUE, -1};
            for (int i = 0; i < box[2] * box[3]; i++) {
                if (bodies[frame][i] == 0) continue;
                int column = box[0] + i % box[2], row = box[1] + i / box[2];
                extent = new int[] {Math.min(extent[0], column), Math.max(extent[1], column), Math.min(extent[2], row), Math.max(extent[3], row)};
            }
            String name = PixelguyFrames.NAMES[frame];
            assert extent[0] == box[0] && extent[1] == box[0] + box[2] - 1 && extent[2] == box[1] && extent[3] == box[1] + box[3] - 1
                    : name + " fills its box: " + Arrays.toString(extent) + " in " + Arrays.toString(box);
            for (int row = 0; row < PixelguyFrames.CANVAS_HEIGHT; row++) {
                for (int column = 0; column < PixelguyFrames.CANVAS_WIDTH; column++) {
                    assert palette.contains(PixelguySprite.colorAt(frame, column, row)) : name + " has only palette colors";
                }
            }
        }
        assert PixelguySprite.colorAt(0, -1, 0) == 0 && PixelguySprite.colorAt(0, 0, PixelguyFigure.HEIGHT) == 0 : "nothing off the canvas";
    }

    /**
     * Every frame stands on the floor row, a toe tipped down reaching at most the row below, but for a gait's frames in
     * flight, which float over it, and the moves in which the house carries him.
     */
    static void everyFrameRestsOnTheFloorRow() {
        Set<Integer> inFlight = new HashSet<>();
        for (int frame = 0; frame < frames(); frame++) {
            int bottom = extent(frame)[3];
            assert bottom <= PixelguyFrames.FLOOR_ROW + 1 : PixelguyFrames.NAMES[frame] + " sinks into the floor: " + bottom;
            if (bottom < PixelguyFrames.FLOOR_ROW) inFlight.add(frame);
        }
        Set<Integer> aloft = new HashSet<>();
        for (Move move : EnumSet.of(Move.RUN, Move.JOG, Move.LEAP, Move.HANG, Move.PULL_UP, Move.CLIMB, Move.SIT,
                Move.LOOK_RIGHT, Move.LOOK_LEFT, Move.ROPE, Move.SLIDE, Move.TOSSED, Move.HEELFLIP, Move.PARACHUTE)) for (int frame : PixelguyFrames.of(move)) aloft.add(frame);
        assert aloft.containsAll(inFlight) && !inFlight.isEmpty() : "only running, jogging, climbing, dropping in, the heelflip and parachuting leave the floor: " + inFlight;
        int[] stand = PixelguyFrames.of(Move.STAND);
        assert extent(stand[0])[3] == PixelguyFrames.FLOOR_ROW : "standing, the soles fill the floor row";
    }

    /** The surface tells his hair, and where nothing lies, his skin and the outline of the dummy's head and hands, by where the author tool puts them in the palette. */
    static void itsPaletteTellsSkinAndHair() {
        Set<Integer> hair = new HashSet<>(Arrays.asList(0xFF14131B, 0xFF201F2B, 0xFF303040, 0xFF4B4E66));
        for (int i = 0; i < PixelguyFrames.PALETTE.length; i++) {
            assert PixelguyFigure.isSkin(i) == (SKIN.contains(PixelguyFrames.PALETTE[i]) || PixelguyFrames.PALETTE[i] == DUMMY_OUTLINE) : "skin at " + i;
            assert PixelguyFigure.isHair(i) == hair.contains(PixelguyFrames.PALETTE[i]) : "hair at " + i;
        }
    }

    /** Pixel art keeps a small palette: at most 29 colors, 5 of them the dummy's. */
    static void itHasAtMost29Colors() {
        assert PixelguyFrames.PALETTE.length - 1 <= 29 : "colors: " + (PixelguyFrames.PALETTE.length - 1);
        assert PixelguyFrames.PALETTE[0] == 0 : "index 0 is no cell";
    }

    /** Few cells share their color with none of their four neighbours: the shading reads as areas, not as noise. */
    static void itsFramesHaveFewLoneCells() {
        for (int frame = 0; frame < frames(); frame++) {
            int lone = 0;
            for (int row = 0; row < PixelguyFrames.CANVAS_HEIGHT; row++) {
                for (int column = 0; column < PixelguyFrames.CANVAS_WIDTH; column++) {
                    int color = PixelguySprite.colorAt(frame, column, row);
                    if (color != 0 && color != PixelguySprite.colorAt(frame, column + 1, row) && color != PixelguySprite.colorAt(frame, column - 1, row)
                            && color != PixelguySprite.colorAt(frame, column, row + 1) && color != PixelguySprite.colorAt(frame, column, row - 1)) lone++;
                }
            }
            assert lone <= MOST_LONE_CELLS : PixelguyFrames.NAMES[frame] + " has " + lone + " lone cells";
        }
    }

    /** He draws whole cells, the soles' bottom on the house's resting floor line. */
    static void itStandsInCellsOnTheFloorLine() {
        for (float sway : new float[] {-1, 0, 1}) {
            FigureFit fit = ShowLayout.of(1280, 800).houseAt(sway);
            Cells cells = draw(standing(BESIDE), fit, DAY);
            assert cells.rects.size() > 100 : "he draws: " + cells.rects.size();
            assert Math.abs(cells.bottom() - floor(fit)) < 1e-3f : "on the floor: " + cells.bottom() + " not " + floor(fit);
            float rows = (cells.bottom() - cells.top()) / cell(fit);
            assert Math.abs(rows - Math.round(rows)) < 1e-3f : "whole rows: " + rows;
        }
    }

    /** Standing, he is about a third as tall as the house and much narrower. */
    static void itIsAThirdAsTallAsTheHouse() {
        for (Pixelguy guy : new Pixelguy[] {standing(0), Pixelguy.of(0, 0, false, Move.WAVE, 0.5f)}) {
            Cells cells = draw(guy);
            float house = 2 * CasitaGeometry.FLOOR_Y * FIT.houseWidth(), tall = (cells.bottom() - cells.top()) / house;
            assert tall > 0.3f && tall < 0.36f : "a third as tall: " + tall;
            assert cells.right() - cells.left() < FIT.houseWidth() / 4 : "narrow: " + (cells.right() - cells.left()) / FIT.houseWidth();
        }
    }

    /** As pixel art does, he moves on the screen's grid a whole cell at a time, drawn alike wherever he stands. */
    static void itMovesAWholeCellAtATime() {
        float cell = cell(FIT);
        Cells home = draw(standing(0));
        int stand = PixelguyFrames.of(Move.STAND)[0];
        for (int step = 0; step < 40; step++) {
            float x = step * 0.1f * cell / FIT.houseWidth();
            Cells moved = draw(standing(x));
            float shift = (moved.left() - home.left()) / cell;
            assert Math.abs(shift - Math.round(shift)) < 1e-3f : "whole cells: " + shift;
            assert Math.abs(moved.left() / cell - Math.round(moved.left() / cell)) < 1e-3f : "on the screen's grid: " + moved.left() / cell;
            float hip = moved.left() + (PixelguyFrames.HIP_COLUMN + 0.5f - extent(stand)[0]) * cell, stands = FIT.centerX() + x * FIT.houseWidth();
            assert Math.abs(hip - stands) <= cell / 2 + 1e-3f : "his hip in the cell nearest where he stands: " + (hip - stands) / cell;
            assert moved.rects.size() == home.rects.size() : "the same drawing";
            for (int i = 0; i < home.rects.size(); i++) {
                assert Math.abs(moved.rects.get(i)[0] - home.rects.get(i)[0] - shift * cell) < 1e-3f && moved.rects.get(i)[4] == home.rects.get(i)[4];
            }
        }
    }

    /** Facing left, every frame is the same frame mirrored about the hip's cell, which stays where it was. */
    static void facingLeftItIsMirroredAboutItsHip() {
        float cell = cell(FIT), floor = floor(FIT);
        for (Move move : new Move[] {Move.STAND, Move.WAVE, Move.RUN, Move.SOMERSAULT}) {
            Pixelguy right = Pixelguy.of(BESIDE, 0, false, move, 0.5f), left = Pixelguy.of(BESIDE, 0, true, move, 0.5f);
            Map<Long, Integer> rightCells = draw(right, FIT, PLAIN).grid(cell, floor), leftCells = draw(left, FIT, PLAIN).grid(cell, floor);
            int hip = Math.round((FIT.centerX() + BESIDE * FIT.houseWidth()) / cell - 0.5f);
            assert rightCells.size() == leftCells.size() && rightCells.size() > 1000 : move + " draws as many cells: " + rightCells.size() + ", " + leftCells.size();
            for (Map.Entry<Long, Integer> entry : rightCells.entrySet()) {
                int column = (int) (entry.getKey() >> 32), row = (int) (long) entry.getKey();
                assert entry.getValue().equals(leftCells.get(key(2 * hip - column, row))) : move + " mirrored at " + column + ", " + row;
            }
        }
    }

    /** His lift raises the whole drawing by whole rows, the nearest to it. */
    static void liftRaisesItWholeRows() {
        float cell = cell(FIT);
        Cells ground = draw(Pixelguy.of(0, 0, false, Move.SOMERSAULT, 0.5f));
        for (float lift : new float[] {1 / 256f, 0.1f, 0.25f}) {
            Cells up = draw(Pixelguy.of(0, lift, false, Move.SOMERSAULT, 0.5f));
            float rows = (ground.bottom() - up.bottom()) / cell;
            assert Math.abs(rows - Math.round(lift * Pixelguy.CELLS_PER_HOUSE)) < 1e-3f : "raised " + rows + " rows by " + lift;
            assert Math.abs(up.left() - ground.left()) < 1e-3f : "straight up";
        }
    }

    /**
     * A gait shows each of its frames for an equal share of two steps, the same again two steps on; the wave swings out
     * and in by turns; a move that runs once goes through its frames in order, from its first at 0 to its last at 1.
     */
    static void itsFramesFollowItsMoves() {
        for (Move move : Move.values()) {
            int[] frames = PixelguyFrames.of(move);
            assert frames.length > 0 : move;
            if (move.loops()) {
                for (int k = 0; k < frames.length; k++) {
                    float progress = 2 * (k + 0.5f) / frames.length;
                    assert PixelguySprite.frameOf(Pixelguy.of(0, 0, false, move, progress)) == frames[k] : move + " frame " + k;
                    assert PixelguySprite.frameOf(Pixelguy.of(0, 0, false, move, progress + 6)) == frames[k] : move + " the same three cycles on";
                }
            } else {
                assert PixelguySprite.frameOf(Pixelguy.of(0, 0, false, move, 0)) == frames[0] : move + " starts at its first frame";
                assert PixelguySprite.frameOf(Pixelguy.of(0, 0, false, move, 1)) == frames[frames.length - 1] : move + " ends at its last frame";
                for (int k = 0; k < frames.length; k++) {
                    assert PixelguySprite.frameOf(Pixelguy.of(0, 0, false, move, (k + 0.5f) / frames.length)) == frames[k] : move + " frame " + k;
                }
            }
        }
        Set<Integer> wave = new HashSet<>();
        for (float swing : new float[] {0.5f, 1.5f}) wave.add(PixelguySprite.frameOf(Pixelguy.of(0, 0, false, Move.WAVE, swing)));
        assert wave.size() == 2 : "out, then in";
    }

    /** Waving, his hand is up at his eye and away from his face, with sky between them. */
    static void itWavesWithTheHandUpAtTheEyeAndSkyBetween() {
        for (int frame : PixelguyFrames.of(Move.WAVE)) {
            int[] eye = eyes(frame);
            assert eye[1] >= 0 : "an eye in " + PixelguyFrames.NAMES[frame];
            boolean apart = false;
            for (int row = eye[2]; row <= eye[3] && !apart; row++) {
                int column = eye[1];
                while (column < PixelguyFrames.CANVAS_WIDTH && PixelguySprite.colorAt(frame, column, row) != 0) column++;
                int sky = column;
                while (column < PixelguyFrames.CANVAS_WIDTH && PixelguySprite.colorAt(frame, column, row) == 0) column++;
                apart = column > sky && column < PixelguyFrames.CANVAS_WIDTH && SKIN.contains(PixelguySprite.colorAt(frame, column, row));
            }
            assert apart : "the hand at the eye's height with sky between in " + PixelguyFrames.NAMES[frame];
        }
    }

    /** Riding, some wheel, drawn in the hoodie's white or its edge, fills the floor row; on the back wheels only behind his hip. */
    static void onTheBoardItsWheelsRollOnTheFloorRow() {
        for (Move move : EnumSet.of(Move.PUSH, Move.RIDE, Move.FAKIE, Move.POP, Move.SKATE_TURN, Move.MANUAL)) {
            for (int frame : PixelguyFrames.of(move)) {
                int first = Integer.MAX_VALUE, last = -1;
                for (int column = 0; column < PixelguyFrames.CANVAS_WIDTH; column++) {
                    if (PixelguySprite.colorAt(frame, column, PixelguyFrames.FLOOR_ROW) != WHEEL_EDGE) continue;
                    first = Math.min(first, column);
                    last = column;
                }
                String name = PixelguyFrames.NAMES[frame];
                assert last >= 0 : name + " rolls on the floor";
                if (move == Move.MANUAL || move == Move.POP) assert last < PixelguyFrames.HIP_COLUMN && last - first < 5 : name + " is on its back wheels: " + first + " to " + last;
            }
        }
    }

    /**
     * In the heelflip the board turns its grip toward us first, then lies on its back, its wheels up, then shows its maple:
     * the other way round from a kickflip. All the while there is sky between his soles and the board.
     */
    static void theHeelflipShowsTheGripThenTheWheelsThenTheMaple() {
        int[] flip = PixelguyFrames.of(Move.HEELFLIP);
        int[] grip = new int[flip.length], maple = new int[flip.length];
        for (int i = 0; i < flip.length; i++) {
            int gap = -1;
            for (int row = PixelguyFrames.FLOOR_ROW; row > 100 && gap < 0; row--) {
                boolean sky = true;
                for (int column = 0; column < PixelguyFrames.CANVAS_WIDTH; column++) sky &= PixelguySprite.colorAt(flip[i], column, row) == 0;
                if (sky && row < extent(flip[i])[3]) gap = row;
            }
            assert gap > 0 : "sky under his soles in " + PixelguyFrames.NAMES[flip[i]];
            for (int row = gap; row <= PixelguyFrames.FLOOR_ROW; row++) {
                int color = PixelguySprite.colorAt(flip[i], PixelguyFrames.HIP_COLUMN, row);
                if (color != 0) if (SKIN.contains(color)) maple[i]++; else grip[i]++;
            }
        }
        String faces = "grip " + Arrays.toString(grip) + ", maple " + Arrays.toString(maple);
        assert grip[1] > 9 && maple[1] == 0 : "the grip faces us first: " + faces;
        assert maple[4] > 9 && grip[4] == 0 : "then the maple: " + faces;
        int upturned = flip[3], top = PixelguyFrames.FLOOR_ROW, wheels = PixelguyFrames.FLOOR_ROW;
        while (PixelguySprite.colorAt(upturned, PixelguyFrames.HIP_COLUMN, top) == 0) top--;
        while (PixelguySprite.colorAt(upturned, PixelguyFrames.HIP_COLUMN, top) != 0) top--;
        for (int row = top; row > top - 5; row--) {
            for (int column = 0; column < PixelguyFrames.CANVAS_WIDTH; column++) if (PixelguySprite.colorAt(upturned, column, row) == WHEEL_EDGE) wheels = row;
        }
        assert wheels < top : "on its back between them, its wheels up: " + wheels + ", " + top;
    }

    /**
     * Conjuring, his eye stays clear in every frame while his bare hands reach far out to both sides, then up over his
     * hair, then low behind him, and at last both far ahead, one above the other with sky between.
     */
    static void conjuringItSweepsBothArmsRoundThenThrustsThemAhead() {
        int[] frames = PixelguyFrames.of(Move.CONJURE);
        int hip = PixelguyFrames.HIP_COLUMN, standing = extent(PixelguyFrames.of(Move.STAND)[0])[2];
        boolean wide = false, high = false;
        for (int frame : frames) {
            assert eyes(frame)[1] > hip : "his eye shows in " + PixelguyFrames.NAMES[frame];
            int[] skin = extent(frame, SKIN::contains);
            wide |= skin[0] < hip - 28 && skin[1] > hip + 28;
            high |= skin[2] < standing - 8;
        }
        assert wide : "both arms flung wide";
        assert high : "both hands over his hair";
        assert extent(frames[12], SKIN::contains)[0] < hip - 28 : "coiled, his hands are behind him";
        for (int frame : new int[] {frames[13], frames[14]}) {
            int reach = extent(frame, SKIN::contains)[1], hands = 0;
            assert reach > hip + 36 && extent(frame)[1] == reach : "nothing reaches further ahead than his hands: " + reach;
            boolean inHand = false;
            for (int row = 0; row < PixelguyFrames.CANVAS_HEIGHT; row++) {
                boolean skin = SKIN.contains(PixelguySprite.colorAt(frame, reach - 6, row));
                if (skin && !inHand) hands++;
                inHand = skin;
            }
            assert hands >= 2 : "one hand above the other in " + PixelguyFrames.NAMES[frame];
        }
    }

    /** Giggling, he bobs up and down, his eye to be seen over the hand that covers his mouth. */
    static void gigglingItHoldsAHandOverItsMouth() {
        int[] giggle = PixelguyFrames.of(Move.GIGGLE);
        assert giggle.length == 2 && extent(giggle[0])[2] < extent(giggle[1])[2] : "up, then down";
        for (int frame : giggle) {
            int[] eye = eyes(frame);
            assert eye[1] > PixelguyFrames.HIP_COLUMN : "his eye shows in " + PixelguyFrames.NAMES[frame];
            for (int row = eye[3] + 3; row <= eye[3] + 9; row++) {
                assert SKIN.contains(PixelguySprite.colorAt(frame, eye[1] + 2, row)) : "the hand before his mouth in " + PixelguyFrames.NAMES[frame];
            }
        }
    }

    /**
     * Seated he shows us his face, an eye on either side of his hip and one leg as much as the other, and swings his legs by
     * turns. Looking aside he turns his head halfway, both eyes over to that side, then into profile, one eye to be seen, his body lit as before.
     */
    static void seatedItFacesUsAndLooksAside() {
        int[] sit = PixelguyFrames.of(Move.SIT);
        int hip = PixelguyFrames.HIP_COLUMN;
        assert sit.length == 4 && sit[0] == sit[2] && sit[1] != sit[3] : "the legs hang, one swings, they hang, the other swings";
        for (int frame : sit) {
            int[] eyes = eyes(frame);
            assert eyes[0] < hip && eyes[0] + eyes[1] == 2 * hip : "an eye on either side in " + PixelguyFrames.NAMES[frame];
        }
        int[] body = extent(sit[0]);
        assert body[0] + body[1] == 2 * hip : "his hip in the middle, so nothing jumps as he turns to either side: " + Arrays.toString(body);
        int shoulders = body[2] + 25; // below the head, whose hair falls to one side
        for (int row = shoulders; row < PixelguyFrames.CANVAS_HEIGHT; row++) {
            for (int column = 0; column <= hip; column++) {
                assert (PixelguySprite.colorAt(sit[1], column, row) == 0) == (PixelguySprite.colorAt(sit[3], 2 * hip - column, row) == 0)
                        : "one leg swings as the other does: " + column + ", " + row;
            }
        }
        for (int side = -1; side <= 1; side += 2) {
            int[] aside = PixelguyFrames.of(side < 0 ? Move.LOOK_LEFT : Move.LOOK_RIGHT), halfway = eyes(aside[0]), profile = eyes(aside[1]);
            assert aside.length == 2 && side * (halfway[0] + halfway[1] - 2 * hip) > 4 : "halfway, both eyes over to the side: " + Arrays.toString(halfway);
            assert side * (profile[0] - hip) > 0 && side * (profile[1] - hip) > 0 && profile[1] - profile[0] < 5 : "in profile, one eye: " + Arrays.toString(profile);
            int changed = 0;
            for (int row = shoulders; row < PixelguyFrames.CANVAS_HEIGHT; row++) {
                for (int column = 0; column < PixelguyFrames.CANVAS_WIDTH; column++) {
                    if (PixelguySprite.colorAt(sit[0], column, row) != PixelguySprite.colorAt(aside[0], column, row)) changed++;
                }
            }
            assert changed < 100 : "his light stays as he turns, whichever way: " + changed + " cells of his body change";
        }
    }

    /**
     * Standing beside the house, looking up or waving, he covers neither eye, wide and looking his way, nor the mouth,
     * as a smile or a round "o", with the body bent toward him.
     */
    static void besideTheHouseItCoversNeitherEyeNorMouth() {
        float house = FIT.houseWidth();
        for (Pixelguy guy : new Pixelguy[] {standing(BESIDE), Pixelguy.of(BESIDE, 0, false, Move.LOOK_UP, 0),
                Pixelguy.of(BESIDE, 0, false, Move.WAVE, 0.5f), Pixelguy.of(BESIDE, 0, false, Move.WAVE, 1.5f)}) {
            Cells cells = draw(guy);
            float right = (cells.right() - FIT.centerX()) / house, top = (cells.top() - FIT.centerY()) / house;
            for (float bend : new float[] {0, -5}) {
                BentAxis axis = HouseShape.of(Pose.NEUTRAL.toBuilder().bend(bend).build()).axis();
                float eyeLeft = axis.x(-CasitaGeometry.EYE_X - 0.035f, CasitaGeometry.EYE_Y) - 1.15f * CasitaGeometry.EYE_RADIUS;
                float eyeBottom = axis.y(-CasitaGeometry.EYE_X, CasitaGeometry.EYE_Y) + 0.03f + 1.15f * CasitaGeometry.EYE_RADIUS;
                assert right < eyeLeft || top > eyeBottom : "clear of the eye: " + guy + " at " + right + ", " + top;
                float mouthLeft = axis.x(-0.131f - CasitaGeometry.STROKE / 2, CasitaGeometry.MOUTH_Y);
                assert right < mouthLeft - 0.02f : "clear of the mouth: " + guy + " reaches " + right + ", the mouth " + mouthLeft;
            }
        }
    }

    /** His act's frames, played on their own. */
    private static List<ShowFrame> actFrames() { return new ActStage(Act.PIXELGUY, new Random(5), 20).actFrames(); }

    /** Where he waves in his act. */
    private static float waveSpot() {
        for (ShowFrame frame : actFrames()) if (frame.pixelguy().move() == Move.WAVE && frame.pixelguy().showing()) return frame.pixelguy().x();
        throw new AssertionError("he waves in his act");
    }

    /**
     * Each of his acts on foot brings him from beyond an edge, the top one on a rope or a parachute, and takes him there again, on every usual screen, swayed either way.
     * But the crash test, to which he comes in a car and from which he goes in one: PixelguyCrashTestTest asks it of the cars.
     */
    static void hisActsStartAndEndOffEveryScreen() {
        for (Act act : ActsShowing.pixelguyOnFoot()) if (act != Act.PIXELGUY_CRASH_TEST) startsAndEndsOffEveryScreen(act);
    }

    private static void startsAndEndsOffEveryScreen(Act act) {
        List<Pixelguy> showing = new ArrayList<>();
        for (ShowFrame frame : new ActStage(act, new Random(5), 20).actFrames()) if (frame.pixelguy().showing()) showing.add(frame.pixelguy());
        assert showing.size() > 100 : "he shows in " + act + ": " + showing.size();
        for (Pixelguy guy : new Pixelguy[] {showing.get(0), showing.get(showing.size() - 1)}) {
            for (int[] screen : SCREENS) {
                for (float sway : new float[] {-1, 0, 1}) {
                    Cells cells = draw(guy, ShowLayout.of(screen[0], screen[1]).houseAt(sway), DAY);
                    assert cells.right() <= 0 || cells.left() >= screen[0] || cells.bottom() <= 0 : act + ": " + guy + " off " + screen[0] + "x" + screen[1] + ", swayed " + sway;
                }
            }
        }
    }

    /** Running past the house he stays below its eyes, wide as they are, and is over its mouth for less than 450 ms, in every show. */
    static void runningThroughHeCoversNoEyeAndTheMouthOnlyBriefly() {
        for (int seed = 0; seed < 8; seed++) {
            int overTheMouth = 0;
            for (ShowFrame frame : new ActStage(Act.PIXELGUY_RUN_THROUGH, new Random(seed), 10).actFrames()) {
                assert !PixelguyClimbTest.coversAnEye(frame) : "an eye is covered in show " + seed + " at " + frame.seconds() + ": " + frame.pixelguy();
                if (PixelguyClimbTest.coversTheMouth(frame)) overTheMouth += 10;
            }
            assert overTheMouth > 0 && overTheMouth < 450 : "over the mouth for " + overTheMouth + " ms in show " + seed;
        }
    }

    /** He looks up and waves from one place, facing the house, the place {@link #besideTheHouseItCoversNeitherEyeNorMouth} checks. */
    static void hisActStopsHimBesideTheHouse() {
        int waving = 0;
        for (ShowFrame frame : actFrames()) {
            Pixelguy guy = frame.pixelguy();
            if (guy.move() != Move.WAVE && guy.move() != Move.LOOK_UP || !guy.showing()) continue;
            assert guy.x() == BESIDE && !guy.facingLeft() : "beside the house, facing it: " + guy;
            waving++;
        }
        assert waving > 50 : "he waves: " + waving;
    }

    /** By moonlight he is darker than by day. */
    static void theNightDarkensIt() {
        double byDay = meanLuminance(draw(standing(0), FIT, DAY)), byNight = meanLuminance(draw(standing(0), FIT, NIGHT));
        assert byNight < byDay - 0.05 : "darker by night, as the disguise is: " + byDay + " to " + byNight;
    }

    static double meanLuminance(Cells cells) {
        double sum = 0, area = 0;
        for (float[] rect : cells.rects) {
            double size = (rect[2] - rect[0]) * (rect[3] - rect[1]);
            sum += size * Colors.luminance((int) rect[4]);
            area += size;
        }
        return sum / area;
    }

    /** The scene draws Pixelguy after the house, so he is in front of it, and draws nothing for no Pixelguy. */
    static void theSceneDrawsItInFrontOfTheHouse() {
        ShowFrame without = new ShowFrame.Builder().pose(Pose.NEUTRAL).build();
        ShowFrame with = new ShowFrame.Builder().pose(Pose.NEUTRAL).pixelguy(standing(BESIDE)).build();
        // Without a soft light he keeps his own colors, so he is drawn alike alone.
        CasitaStyle flat = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR);
        Cells plain = new Cells(), visited = new Cells();
        new ShowScene().draw(plain, without, flat, 1280, 800);
        new ShowScene().draw(visited, with, flat, 1280, 800);
        Cells alone = draw(standing(BESIDE), ShowLayout.of(1280, 800).houseAt(0), PropLight.of(flat, HouseLight.TOP_RIGHT));
        assert visited.rects.size() == plain.rects.size() + alone.rects.size() : "his cells and nothing else";
        int house = visited.calls.indexOf(plain.calls.stream().filter(c -> c.startsWith("shaded")).reduce((a, b) -> b).orElse("none"));
        int firstCell = -1;
        for (int i = 0; i < visited.calls.size() && firstCell < 0; i++) {
            if (i >= plain.calls.size() || !visited.calls.get(i).equals(plain.calls.get(i))) firstCell = i;
        }
        assert house >= 0 && firstCell > house : "after the house: " + firstCell + " after " + house;
    }
}
