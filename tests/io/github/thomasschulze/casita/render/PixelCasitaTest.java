// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.MouthShape;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Pixel Casita, the house drawn as a pixel sprite: whole cells on a grid in the body, a dithered ramp of tones, no outline and its face in pixels. */
public final class PixelCasitaTest {
    private static final int BODY = 0xFF2A7FD4;
    private static final int WHITE = CasitaStyle.FEATURE_COLOR;
    /** How many cells across the house the coarsest step has, and how wide they are. */
    private static final int ACROSS = 32;
    private static final float COARSEST = 1f / ACROSS;
    /** The rows of the roof's straight slopes, above the eaves and below the round tip, however the house leans. */
    private static final int SLOPE_FROM = ACROSS / 2 + 1, SLOPE_TO = 28;
    private static final CasitaStyle SOFT = CasitaStyle.of(BODY).withSoftLight(true);
    /** Where the light stands as the house leans, in degrees up from the right. */
    private static final float[] LIGHTS = {40, 51, 63, 117, 129, 140};

    public static void main(String[] args) {
        stepsGetCoarserAndHold();
        cellsLieOnTheGridAndCoverTheHouse();
        aBreathLeavesThePixelsAlone();
        itsTonesHoldStillAsTheHouseSwaysALittle();
        aShapeMetAgainIsNotMeasuredAgain();
        shadedInARampOfTonesWithADitherAndNoOutline();
        theHighlightRunsAlongTheRoofsSlopeTowardTheLight();
        theHighlightStaysOffTheSlopeAwayFromTheLightAsTheHouseLeans();
        theHighlightIsWholeAlongTheEdgeTowardTheLightAsTheHouseLeans();
        theHighlightHoldsStillAsTheHouseDucks();
        theHighlightStaysOffTheSlopeAwayFromTheLightAsTheTipDips();
        theRoundMouthIsARingAtEveryStep();
        theEyesShutSquintAndLookAroundInPixels();
        theFaceHasNoNubs();
        bothEyesComeOutAlikeWhereverTheyLook();
        fadesInOverTheSmoothHouseThenAlone();
        everyFrameOfPixelStaysOnItsSmoothHouse();
        withoutSoftLightTheSpriteIsLitFromTheTopRight();
        aLowSunsGoldLeavesItAlone();
        System.out.println("PixelCasitaTest passed");
    }

    /** A rectangle the sprite filled, in body lengths. */
    static final class Fill {
        final float left, top, right, bottom;
        final int argb;
        Fill(float left, float top, float right, float bottom, int argb) {
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
            this.argb = argb;
        }
    }

    /** Records what the renderer draws, in the body's own lengths for a house one wide around 0, 0 that does not lean. */
    static final class Fills extends CasitaRendererTest.Recorder {
        final List<Fill> rects = new ArrayList<>();
        /** The stepped outline the sprite fills in the house's own color under its cells, and that color. */
        float[] underlay;
        int underlayColor;
        @Override public void fillOutline(Outline outline, int argb) {
            super.fillOutline(outline, argb);
            underlay = outline.points(1, Float.MAX_VALUE);
            underlayColor = argb;
        }
        @Override public void fillRoundRect(float left, float top, float right, float bottom, float radius, int argb) {
            super.fillRoundRect(left, top, right, bottom, radius, argb);
            assert radius == 0 : "square cells";
            rects.add(new Fill(left, top, right, bottom, argb));
        }

        /** The color the cell {@code column}, {@code row} of a grid {@code cell} wide ends up with: the last fill over its middle, or 0. */
        int at(int column, int row, float cell) {
            float x = (column + 0.5f) * cell, y = CasitaGeometry.FLOOR_Y - (row + 0.5f) * cell;
            int color = underlay != null && PixelGrid.inside(underlay, x, y) ? underlayColor : 0;
            for (Fill fill : rects) if (x > fill.left && x < fill.right && y > fill.top && y < fill.bottom) color = fill.argb;
            return color;
        }

        /** Every cell's color, row by row, on a grid {@code cell} wide. */
        String picture(float cell) {
            StringBuilder picture = new StringBuilder();
            int half = Math.round(0.6f / cell);
            for (int row = 0; row < 2 * half; row++) {
                for (int column = -half; column < half; column++) picture.append(Integer.toHexString(at(column, row, cell))).append(' ');
                picture.append('\n');
            }
            return picture.toString();
        }

        /** The color at the body's point {@code x}, {@code y}. */
        int at(float x, float y, float cell) {
            return at((int) Math.floor(x / cell), (int) Math.floor((CasitaGeometry.FLOOR_Y - y) / cell), cell);
        }
    }

    private static Fills draw(Pose pose) {
        Fills fills = new Fills();
        new CasitaRenderer().draw(fills, pose, CasitaStyle.of(BODY), 0, 0, 1);
        assert fills.depth == 0;
        return fills;
    }

    private static Fills draw(Pose pose, CasitaStyle style, HouseLight light) {
        Fills fills = new Fills();
        new CasitaRenderer().draw(fills, pose, style, FigureFit.within(0, 0, 400, 400, FigureFit.FULL_SCREEN_PADDING), light);
        return fills;
    }

    private static Pose pixel(float pixelation) { return Pose.NEUTRAL.toBuilder().pixelation(pixelation).build(); }

    /** The cells grow in three steps, each held, from 64 across the house to 32. */
    static void stepsGetCoarserAndHold() {
        assert PixelCasita.cellsAcross(0) == 0 : "a smooth house has no cells";
        List<Integer> steps = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            int across = PixelCasita.cellsAcross(i / 100f);
            if (steps.isEmpty() || steps.get(steps.size() - 1) != across) steps.add(across);
        }
        assert steps.toString().equals("[64, 48, 32]") : steps;
        for (int across : steps) assert across % 2 == 0 : "an even number, so the walls and the middle lie on the cells' edges: " + across;
    }

    static void cellsLieOnTheGridAndCoverTheHouse() {
        Fills fills = draw(pixel(1));
        assert fills.count("outline") == 1 && fills.count("shaded") == 0 && fills.count("oval") == 0 && fills.count("strokeArc") == 0
                : "nothing but cells over one stepped outline: " + fills.calls;
        assert fills.rects.size() < 400 : "rows of runs, not a fill per cell: " + fills.rects.size();
        for (int i = 0; i < fills.underlay.length; i += 2) {
            assert onGrid(fills.underlay[i] / COARSEST) && onGrid((CasitaGeometry.FLOOR_Y - fills.underlay[i + 1]) / COARSEST) : "the outline runs along the cells";
        }
        for (Fill fill : fills.rects) {
            assert onGrid(fill.left / COARSEST) && onGrid(fill.right / COARSEST) : "on the columns: " + fill.left + " to " + fill.right;
            assert onGrid((CasitaGeometry.FLOOR_Y - fill.bottom) / COARSEST) || onGrid((CasitaGeometry.FLOOR_Y - fill.bottom) / COARSEST + PixelGrid.RUN_OVERLAP)
                    : "rows from the floor: " + fill.bottom;
            assert onGrid((CasitaGeometry.FLOOR_Y - fill.top) / COARSEST) : "rows from the floor: " + fill.top;
            assert fill.bottom <= CasitaGeometry.FLOOR_Y + 1e-4f : "never below the floor: " + fill.bottom;
        }
        float[] house = CasitaGeometry.HOUSE_POINTS;
        int cells = 0;
        for (int row = 0; row < ACROSS + 2; row++) {
            for (int column = -ACROSS / 2 - 1; column < ACROSS / 2 + 1; column++) {
                float x = (column + 0.5f) * COARSEST, y = CasitaGeometry.FLOOR_Y - (row + 0.5f) * COARSEST;
                boolean in = PixelGrid.inside(house, x, y), drawn = fills.at(column, row, COARSEST) != 0;
                assert in == drawn : "a cell is drawn just where its middle lies in the house: " + column + ", " + row;
                if (in) cells++;
            }
        }
        assert cells > 200 : "the house is " + cells + " cells";
        for (int row = 0; row < ACROSS + 2; row++) {
            for (int column = 0; column < ACROSS / 2 + 1; column++) {
                assert (fills.at(column, row, COARSEST) != 0) == (fills.at(-1 - column, row, COARSEST) != 0) : "mirrored about the middle: " + column + ", " + row;
            }
        }
    }

    private static boolean onGrid(float lines) { return Math.abs(lines - Math.round(lines)) < 1e-3f; }

    /** The grid lies in the body, so the breathing squash only stretches the cells and never moves the pixels. */
    static void aBreathLeavesThePixelsAlone() {
        Fills still = draw(pixel(1)), breathing = draw(pixel(1).toBuilder().scale(0.99f, 1.01f).build());
        assert still.picture(COARSEST).equals(breathing.picture(COARSEST)) : "the same cells in the same colors";
    }

    /**
     * The house's lean turns the light in steps of 15°, as on the disguise, so while it sways or leans a little no cell
     * changes its tone; the top-right light lies just 1.2° from the edge of a step of its own direction.
     */
    static void itsTonesHoldStillAsTheHouseSwaysALittle() {
        String still = draw(pixel(1)).picture(COARSEST);
        for (float tilt : new float[] {-7, -1.5f, 1.5f, 7}) {
            assert draw(pixel(1).toBuilder().tilt(tilt).build()).picture(COARSEST).equals(still) : "leaning " + tilt + "°, every cell holds its tone";
        }
        assert !draw(pixel(1).toBuilder().tilt(15).build()).picture(COARSEST).equals(still) : "leaning far, the light falls elsewhere";
    }

    /**
     * The cells inside a shape and its stepped outline are kept for each shape and step, so as the house leans back and
     * forth the same outline comes again, and a canvas keeps its path.
     */
    static void aShapeMetAgainIsNotMeasuredAgain() {
        final List<Outline> underlays = new ArrayList<>();
        CasitaRendererTest.Recorder painter = new CasitaRendererTest.Recorder() {
            @Override public void fillOutline(Outline outline, int argb) { underlays.add(outline); }
        };
        CasitaRenderer renderer = new CasitaRenderer();
        for (float bend : new float[] {0, 6, 0, 6}) renderer.draw(painter, pixel(1).toBuilder().bend(bend).build(), CasitaStyle.of(BODY), 0, 0, 1);
        assert underlays.size() == 4 && underlays.get(0) != underlays.get(1) : "an outline for each shape: " + underlays.size();
        assert underlays.get(2) == underlays.get(0) && underlays.get(3) == underlays.get(1) : "the same outline when a shape comes again";
    }

    /**
     * Shaded as pixel art: five tones of the house's color, lighter toward the light at the top right and darker away
     * from it, its own color in the middle, a checkerboard where one tone gives way to the next, a highlight one cell wide
     * along the edge that faces the light and no outline.
     */
    static void shadedInARampOfTonesWithADitherAndNoOutline() {
        Fills fills = draw(pixel(1));
        Set<Integer> colors = new HashSet<>();
        for (int row = 0; row < ACROSS; row++) {
            for (int column = -ACROSS / 2; column < ACROSS / 2; column++) {
                int color = fills.at(column, row, COARSEST);
                if (color != 0 && color != WHITE) colors.add(color);
            }
        }
        PixelRamp ramp = new PixelRamp().of(BODY);
        assert colors.equals(tones(ramp)) : "the five tones and no outline in a color of its own: " + colors.size();
        int middle = fills.at(0.03f, -0.05f, COARSEST);
        assert middle == BODY : "the house's own color in the middle: " + hex(middle);
        float wall = 0.5f - COARSEST / 2, floor = CasitaGeometry.FLOOR_Y - COARSEST / 2;
        for (int in = 0; in < 3; in++) {
            assert fills.at(-wall + in * COARSEST, 0.3f, COARSEST) == ramp.tone(0) : "the wall away from the light in the tone inside it, " + in + " cells in";
            assert fills.at(0, floor - in * COARSEST, COARSEST) == ramp.tone(1) : "and the floor, " + in + " cells in";
        }
        assert fills.at(wall, 0.1f, COARSEST) == ramp.tone(4) && fills.at(wall - COARSEST, 0.1f, COARSEST) == ramp.tone(3) : "a tone up on the edge facing the light, one cell wide";
        float nearLight = meanLuminance(fills, 1), farFromIt = meanLuminance(fills, -1);
        assert nearLight > Colors.luminance(BODY) + 0.05f && farFromIt < Colors.luminance(BODY) - 0.05f
                : "lighter toward the light at the top right, darker away: " + nearLight + ", " + farFromIt;
        int checkers = 0;
        for (int row = 1; row < ACROSS - 1; row++) {
            for (int column = -ACROSS / 2 + 1; column < ACROSS / 2 - 3; column++) {
                int a = fills.at(column, row, COARSEST), b = fills.at(column + 1, row, COARSEST);
                if (a != b && a == fills.at(column + 2, row, COARSEST) && b == fills.at(column + 3, row, COARSEST) && a != WHITE && b != WHITE) checkers++;
            }
        }
        assert checkers > 5 : "a checkerboard between tones: " + checkers;
    }

    /**
     * Without it the lit slope melts into the day sky. Each row's outermost cell is held against the one two cells in, which
     * the dither's checkerboard treats alike.
     */
    static void theHighlightRunsAlongTheRoofsSlopeTowardTheLight() {
        Fills fills = draw(pixel(1));
        PixelRamp ramp = new PixelRamp().of(BODY);
        // Upright, the straight slopes begin a row lower than on a house that leans.
        for (int row = SLOPE_FROM - 1; row < SLOPE_TO; row++) {
            int edge = edge(fills, row, 1);
            assert fills.at(edge, row, COARSEST) == ramp.tone(4) && fills.at(edge - 2, row, COARSEST) == ramp.tone(3)
                    : "a tone up on the slope toward the light, in row " + row;
            assert Colors.luminance(fills.at(-1 - edge, row, COARSEST)) <= Colors.luminance(fills.at(1 - edge, row, COARSEST))
                    : "and none on the slope away from it, in row " + row;
        }
    }

    /**
     * Where a lean makes the far slope's steps two cells wide, their cells lie open upward alone, yet they face away as
     * the slope does. At 63° and 117° the lean takes the slope itself past where the highlight begins, and it still stays off.
     */
    static void theHighlightStaysOffTheSlopeAwayFromTheLightAsTheHouseLeans() {
        for (float fromRight : LIGHTS) for (Pose pose : leans()) assertNoHighlightAwayFromTheLight(pose, fromRight);
    }

    /**
     * A dip of the roof's tip makes the slopes flatter; near 65.4° and 114.6°, where the far slope of a house at rest takes the
     * highlight, as on tall portrait screens, it still stays off.
     */
    static void theHighlightStaysOffTheSlopeAwayFromTheLightAsTheTipDips() {
        for (float fromRight : new float[] {64, 65, 115, 116}) {
            for (Pose pose : leans()) assertNoHighlightAwayFromTheLight(pose.toBuilder().roofDip(Pose.MAX_ROOF_DIP).build(), fromRight);
        }
    }

    private static void assertNoHighlightAwayFromTheLight(Pose pose, float fromRight) {
        int away = fromRight < 90 ? -1 : 1;
        Fills fills = draw(pose, SOFT, light(fromRight));
        for (int row = SLOPE_FROM; row < SLOPE_TO; row++) {
            int edge = edge(fills, row, away);
            assert Colors.luminance(fills.at(edge, row, COARSEST)) <= Colors.luminance(fills.at(edge - 2 * away, row, COARSEST))
                    : "lit from " + fromRight + "°, bent " + pose.bend() + "°, dipped by " + pose.roofDip() + ", no highlight at " + edge + ", " + row;
        }
    }

    /** Up the wall, from above the round corner at the floor, and up the slope, no cell of the lit edge misses its highlight. */
    static void theHighlightIsWholeAlongTheEdgeTowardTheLightAsTheHouseLeans() {
        for (float fromRight : LIGHTS) {
            int toward = fromRight < 90 ? 1 : -1, top = new PixelRamp().of(PropLight.of(SOFT, light(fromRight)).lit(BODY)).tone(PixelRamp.TONES - 1);
            for (Pose pose : leans()) {
                Fills fills = draw(pose, SOFT, light(fromRight));
                for (int row = 2; row < SLOPE_TO; row++) {
                    int edge = edge(fills, row, toward);
                    int color = fills.at(edge, row, COARSEST), inside = fills.at(edge - 2 * toward, row, COARSEST);
                    // On a slope's longer steps the highlight takes the third cell too, all in the top tone.
                    assert color == top || Colors.luminance(color) > Colors.luminance(inside)
                            : "lit from " + fromRight + "°, bent " + pose.bend() + "°, a highlight at " + edge + ", " + row;
                }
            }
        }
    }

    /**
     * A duck bows the walls, so each stretch of them faces a little otherwise; near 69° and 111°, where the highlight on an
     * upright wall ends, as on tall portrait screens, the wall still keeps it whole.
     */
    static void theHighlightHoldsStillAsTheHouseDucks() {
        for (float fromRight : new float[] {51, 63, 66, 69, 72, 108, 111, 114, 117}) {
            String upright = draw(pixel(1), SOFT, light(fromRight)).picture(COARSEST);
            for (int percent = 1; percent <= 6; percent++) {
                float duck = percent / 100f;
                Pose ducking = pixel(1).toBuilder().scale(1 / (1 - duck), 1 - duck).build();
                assert draw(ducking, SOFT, light(fromRight)).picture(COARSEST).equals(upright)
                        : "lit from " + fromRight + "°, ducking by " + duck + ", the highlight as on the upright house";
            }
        }
    }

    /** The coarsest sprite bent as far as the acts bend it, either way. */
    private static List<Pose> leans() {
        List<Pose> leans = new ArrayList<>();
        for (float bend = -8; bend <= 8; bend += 0.5f) leans.add(pixel(1).toBuilder().bend(bend).build());
        return leans;
    }

    /** A light {@code fromRight} degrees up from the right. */
    private static HouseLight light(float fromRight) {
        double angle = Math.toRadians(fromRight);
        return HouseLight.toward((float) Math.cos(angle), -(float) Math.sin(angle), HouseLight.WARM_WHITE, 0.5f, 1, HouseLight.VOICE_FILL);
    }

    /** The house's outermost column in {@code row}, on the right ({@code side} 1) or the left (-1). */
    private static int edge(Fills fills, int row, int side) {
        int edge = side * ACROSS;
        while (fills.at(edge, row, COARSEST) == 0) {
            edge -= side;
            assert Math.abs(edge) <= ACROSS : "a cell of the house in row " + row;
        }
        return edge;
    }

    private static Set<Integer> tones(PixelRamp ramp) {
        Set<Integer> tones = new HashSet<>();
        for (int i = 0; i < PixelRamp.TONES; i++) tones.add(ramp.tone(i));
        return tones;
    }

    /** How bright the body's cells are on average, leaving out the face: on the top right ({@code side} 1) or the bottom left (-1). */
    private static float meanLuminance(Fills fills, int side) {
        float sum = 0;
        int count = 0;
        for (int row = 0; row < ACROSS; row++) {
            for (int column = -ACROSS / 2; column < ACROSS / 2; column++) {
                int color = fills.at(column, row, COARSEST);
                float x = (column + 0.5f) * COARSEST, y = CasitaGeometry.FLOOR_Y - (row + 0.5f) * COARSEST;
                if (color == 0 || color == WHITE || (x - y) * side < 0.2f) continue;
                sum += Colors.luminance(color);
                count++;
            }
        }
        return sum / count;
    }

    /** At every step the "O" is a ring of white cells around cells of the body. */
    static void theRoundMouthIsARingAtEveryStep() {
        for (float pixelation : new float[] {0.4f, 0.7f, 1}) {
            float cell = 1f / PixelCasita.cellsAcross(pixelation);
            Fills fills = draw(pixel(pixelation).toBuilder().mouth(MouthShape.ROUND).mouthOpenness(1).build());
            float y = CasitaGeometry.MOUTH_Y + 0.075f, r = 0.085f;
            assert fills.at(cell / 2, y, cell) != WHITE && fills.at(-cell / 2, y, cell) != WHITE : "open in the middle at " + pixelation;
            for (float[] side : new float[][] {{r, 0}, {-r, 0}, {0, r}, {0, -r}}) {
                assert fills.at(side[0] + (side[0] == 0 ? cell / 2 : 0), y + side[1], cell) == WHITE : "white round about at " + pixelation + ": " + side[0] + ", " + side[1];
            }
        }
    }

    static void theEyesShutSquintAndLookAroundInPixels() {
        float eye = CasitaGeometry.EYE_X;
        Pose shut = pixel(1).toBuilder().eyeOpenness(0).build(), squint = pixel(1).toBuilder().eyeSmile(1).build();
        for (Pose pose : new Pose[] {shut, squint, pixel(1)}) {
            Fills fills = draw(pose);
            assert whiteNear(fills, -eye, CasitaGeometry.EYE_Y) && whiteNear(fills, eye, CasitaGeometry.EYE_Y) : "both eyes show";
            assert whiteNear(fills, 0.1f, CasitaGeometry.MOUTH_Y + 0.12f) : "and the smile";
        }
        Fills left = draw(pixel(1).toBuilder().look(-1, 0).build()), right = draw(pixel(1).toBuilder().look(1, 0).build());
        assert !left.picture(COARSEST).equals(right.picture(COARSEST)) : "the eyes move by a pixel as they look around";
    }

    /**
     * No white cell sticks out of the face on its own, as a round shape leaves one where its rim just passes a cell's
     * middle: none hangs by one side from a cell that is white all round, at any step, wherever the eyes look.
     */
    static void theFaceHasNoNubs() {
        for (float pixelation : new float[] {0.4f, 0.7f, 1}) {
            float cell = 1f / PixelCasita.cellsAcross(pixelation);
            for (float look = -1; look <= 1; look += 0.25f) {
                for (float eyes = 1; eyes <= 1.3f; eyes += 0.1f) {
                    Pose pose = pixel(pixelation).toBuilder().look(look, 0.5f * look).eyeSize(eyes).mouth(MouthShape.ROUND).mouthOpenness(1).build();
                    Fills fills = draw(pose);
                    int half = Math.round(0.6f / cell);
                    for (int row = 0; row < 2 * half; row++) {
                        for (int column = -half; column < half; column++) {
                            if (fills.at(column, row, cell) != WHITE || whiteSides(fills, column, row, cell) != 1) continue;
                            for (int[] side : PixelGrid.SIDES) {
                                int c = column + side[0], r = row + side[1];
                                assert fills.at(c, r, cell) != WHITE || whiteSides(fills, c, r, cell) < 4
                                        : "a nub at " + column + ", " + row + " at " + pixelation + " looking " + look + " with eyes " + eyes;
                            }
                        }
                    }
                }
            }
        }
    }

    private static int whiteSides(Fills fills, int column, int row, float cell) {
        int white = 0;
        for (int[] side : PixelGrid.SIDES) if (fills.at(column + side[0], row + side[1], cell) == WHITE) white++;
        return white;
    }

    /** Wherever the eyes look and however wide they are, the two come out in the same cells, one beside the other. */
    static void bothEyesComeOutAlikeWhereverTheyLook() {
        for (float look = -1; look <= 1; look += 0.1f) {
            for (float eyes = 1; eyes <= 1.25f; eyes += 0.05f) {
                Fills fills = draw(pixel(1).toBuilder().look(look, 0.4f * look).eyeSize(eyes).build());
                String left = eyeCells(fills, -1), right = eyeCells(fills, 1);
                assert left.equals(right) : "alike looking " + look + " with eyes " + eyes + ":\n" + left + "\n" + right;
            }
        }
    }

    /** The white cells of the eye on the left ({@code side} -1) or the right, as rows of marks from its own top left. */
    private static String eyeCells(Fills fills, int side) {
        int rowTop = Integer.MAX_VALUE, rowBottom = -1, first = Integer.MAX_VALUE, last = Integer.MIN_VALUE;
        int fromRow = Math.round((CasitaGeometry.FLOOR_Y - CasitaGeometry.MOUTH_Y + 0.04f) * ACROSS);
        for (int row = fromRow; row < ACROSS; row++) {
            for (int column = side < 0 ? -ACROSS / 2 : 0; column < (side < 0 ? 0 : ACROSS / 2); column++) {
                if (fills.at(column, row, COARSEST) != WHITE) continue;
                rowTop = Math.min(rowTop, row);
                rowBottom = Math.max(rowBottom, row);
                first = Math.min(first, column);
                last = Math.max(last, column);
            }
        }
        StringBuilder cells = new StringBuilder();
        for (int row = rowTop; row <= rowBottom; row++) {
            for (int column = first; column <= last; column++) cells.append(fills.at(column, row, COARSEST) == WHITE ? '#' : '.');
            cells.append('\n');
        }
        return cells.toString();
    }

    /** Whether a white cell lies within two cells of the body's point {@code x}, {@code y}. */
    private static boolean whiteNear(Fills fills, float x, float y) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) if (fills.at(x + dx * COARSEST, y + dy * COARSEST, COARSEST) == WHITE) return true;
        }
        return false;
    }

    /** Over the first step the sprite fades in over the smooth house; after it the sprite is drawn alone. */
    static void fadesInOverTheSmoothHouseThenAlone() {
        Fills fading = draw(pixel(0.1f));
        assert fading.count("outline") == 1 && fading.count("oval") == 2 : "the smooth house under it: " + fading.calls;
        boolean translucent = false;
        for (Fill fill : fading.rects) translucent |= fill.argb >>> 24 < 0xFF;
        assert translucent : "the cells still faint";
        Fills whole = draw(pixel(0.4f));
        assert whole.count("shaded") == 0 && whole.count("oval") == 0 && whole.count("outline") == 1 : "the sprite alone: " + whole.calls;
        for (Fill fill : whole.rects) assert fill.argb >>> 24 == 0xFF : "and solid";
        assert draw(pixel(0)).calls.equals(draw(Pose.NEUTRAL).calls) : "no pixels at all when smooth";
    }

    /** Through the act the sprite keeps to its smooth house, half a cell out at most and never below its floor. */
    static void everyFrameOfPixelStaysOnItsSmoothHouse() {
        int sprites = 0;
        for (ShowFrame frame : new ActStage(Act.PIXEL, new Random(4), 16).actFrames()) {
            Pose pose = frame.pose();
            int across = PixelCasita.cellsAcross(pose.pixelation());
            if (across == 0) continue;
            sprites++;
            float half = 0.5f / across;
            float[] points = HouseShape.of(pose).outline().points(8, Float.MAX_VALUE);
            float left = Float.MAX_VALUE, right = -Float.MAX_VALUE, top = Float.MAX_VALUE;
            for (int i = 0; i < points.length; i += 2) {
                left = Math.min(left, points[i]);
                right = Math.max(right, points[i]);
                top = Math.min(top, points[i + 1]);
            }
            Fills fills = draw(pose);
            for (int i = 0; i < fills.underlay.length && opaque(pose); i += 2) {
                assert fills.underlay[i] >= left - half - 1e-4f && fills.underlay[i] <= right + half + 1e-4f && fills.underlay[i + 1] >= top - half - 1e-4f
                        && fills.underlay[i + 1] <= CasitaGeometry.FLOOR_Y + 1e-4f : "its outline on its house";
            }
            for (Fill fill : fills.rects) {
                assert fill.left >= left - half - 1e-4f && fill.right <= right + half + 1e-4f && fill.top >= top - half - 1e-4f
                        && fill.bottom <= CasitaGeometry.FLOOR_Y + 1e-4f : "on its house: " + fill.left + ", " + fill.top + " to " + fill.right + ", " + fill.bottom;
            }
        }
        assert sprites > 200 : "a sprite for most of the act: " + sprites;
    }

    private static boolean opaque(Pose pose) { return PixelCasita.opacity(pose.pixelation()) >= 1; }

    private static String hex(int argb) { return CasitaRendererTest.Recorder.hex(argb); }

    /** Without a soft light the scene's light leaves the sprite's shading alone: it stays lit from the top right, as the props are. */
    static void withoutSoftLightTheSpriteIsLitFromTheTopRight() {
        HouseLight fromTheLeft = HouseLight.toward(-1, -1.25f, HouseLight.WARM_WHITE, 0.5f, 1, HouseLight.VOICE_FILL);
        CasitaStyle flat = CasitaStyle.of(BODY);
        assert cells(flat, fromTheLeft).equals(cells(flat, HouseLight.TOP_RIGHT)) : "a flat house's sprite keeps its light";
        assert !cells(SOFT, fromTheLeft).equals(cells(SOFT, HouseLight.TOP_RIGHT)) : "a soft light turns the sprite's shading with it";
    }

    /** Every cell the sprite fills, where and in which color, for a house in {@code style} under {@code light}. */
    private static String cells(CasitaStyle style, HouseLight light) {
        StringBuilder cells = new StringBuilder();
        for (Fill fill : draw(pixel(1), style, light).rects) {
            cells.append(fill.left).append(',').append(fill.top).append(',').append(fill.right).append(',').append(fill.bottom)
                    .append(' ').append(Integer.toHexString(fill.argb)).append('\n');
        }
        return cells.toString();
    }

    /** Pixel Casita is the house, not a prop: at sunset too it shows only its ramp and its face. */
    static void aLowSunsGoldLeavesItAlone() {
        HouseLight sunset = LightTintTest.sunset(1);
        PixelRamp ramp = new PixelRamp().of(PropLight.of(SOFT, sunset).lit(BODY));
        Set<Integer> own = tones(ramp);
        own.add(WHITE);
        for (Fill fill : draw(pixel(1), SOFT, sunset).rects) assert own.contains(fill.argb) : "a tone of its own: " + Integer.toHexString(fill.argb);
    }
}
