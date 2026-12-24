// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.Pixelguy;
import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.Spell;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Pixelguy casts a spell: his sparks on his grid, at his hands, across to the house and over its front, and him beside it. */
public final class PixelguySpellTest {
    private static final FigureFit FIT = ShowLayout.of(1280, 800).houseAt(0);
    private static final float CELL = PixelguyGrid.cell(FIT);
    private static final List<ShowFrame> FRAMES = new ActStage(Act.PIXELGUY_SPELL, new Random(5), 10).actFrames();
    /** CONJURE's pictures: the first of the sweep, the coil and the first of the thrust. */
    private static final int SWEEP = 4, COIL = 12, THRUST = 13;
    /** The most sparks at once, one rectangle each. */
    private static final int MOST_SPARKS = 80;

    public static void main(String[] args) {
        theSparksAreOpaqueSquaresOnHisGrid();
        theyTrailBothHands();
        aBallGathersBetweenHisHands();
        aStreamCrossesToTheHouseAndBurstsAllOverIt();
        theyLeaveTheFaceClear();
        theyAreBetweenTheHouseAndHim();
        PixelguyClimbTest.heKeepsTheFaceClear(FRAMES);
        besideTheHouseHeFitsEveryScreen();
        System.out.println("PixelguySpellTest passed");
    }

    private static PixelguyTest.Cells draw(Spell spell) {
        PixelguyTest.Cells cells = new PixelguyTest.Cells();
        new SpellRenderer().draw(cells, spell, FIT);
        return cells;
    }

    /** The picture of CONJURE he shows, or -1 in another move. */
    private static int picture(ShowFrame frame) {
        return frame.pixelguy().move() != Move.CONJURE ? -1 : PixelguySprite.frameOf(frame.pixelguy()) - PixelguyFrames.of(Move.CONJURE)[0];
    }

    /** How far {@code atX}, {@code atY} on the screen lies from the middle of a rectangle, in cells. */
    private static double away(float[] rect, float atX, float atY) {
        return Math.hypot((rect[0] + rect[2]) / 2 - atX, (rect[1] + rect[3]) / 2 - atY) / CELL;
    }

    /** Each is a square of 2 to 6 whole cells in a color of its own, and there are plenty, but never too many to draw. */
    static void theSparksAreOpaqueSquaresOnHisGrid() {
        int most = 0;
        for (ShowFrame frame : FRAMES) {
            List<float[]> sparks = draw(frame.spell()).rects;
            assert frame.spell().showing() || sparks.isEmpty() : "none without a spell";
            most = Math.max(most, sparks.size());
            for (float[] rect : sparks) {
                float size = (rect[2] - rect[0]) / CELL, column = rect[0] / CELL, up = (PixelguyGrid.floor(FIT) - rect[3]) / CELL;
                assert Math.abs(size - Math.round(size)) < 2e-3f && size > 1.9f && size < 6.1f && Math.abs((rect[3] - rect[1]) / CELL - size) < 2e-3f : "a square: " + size;
                assert Math.abs(column - Math.round(column)) < 2e-3f && Math.abs(up - Math.round(up)) < 2e-3f : "in whole cells: " + column + ", " + up;
                assert ((int) rect[4]) >>> 24 == 0xFF : "opaque";
            }
        }
        assert most > 60 && most <= MOST_SPARKS : "sparks at most: " + most;
    }

    /** Through the sweep there are sparks at both his hands, wherever they go, and a trail of them behind. */
    static void theyTrailBothHands() {
        Set<Integer> seen = new HashSet<>();
        for (int i = 1; i < FRAMES.size(); i++) {
            int picture = picture(FRAMES.get(i));
            // The end of each picture, by when the sparks have come to where it shows the hands.
            if (picture < SWEEP || picture >= COIL || picture(FRAMES.get(i + 1)) == picture) continue;
            List<float[]> sparks = draw(FRAMES.get(i).spell()).rects;
            int near = 0;
            float[] farthest = hands(FRAMES.get(i));
            for (float[] rect : sparks) {
                if (away(rect, farthest[0], farthest[1]) < 14 || away(rect, farthest[2], farthest[3]) < 14) near++;
            }
            assert near >= 4 : "sparks at his hands in picture " + picture + ": " + near;
            if (picture > SWEEP + 2) assert sparks.size() >= 36 : "a bright trail in picture " + picture + ": " + sparks.size();
            seen.add(picture);
        }
        assert seen.size() == COIL - SWEEP : "in every picture of the sweep: " + seen;
    }

    /** The outermost of his skin to the left and to the right, on the screen: his hands, but in the picture that has both overhead. */
    private static float[] hands(ShowFrame frame) {
        int picture = PixelguySprite.frameOf(frame.pixelguy());
        float hip = FIT.centerX() + frame.pixelguy().x() * FIT.houseWidth();
        float[] left = null, right = null;
        for (int row = 0; row < PixelguyFrames.CANVAS_HEIGHT; row++) {
            for (int column = 0; column < PixelguyFrames.CANVAS_WIDTH; column++) {
                if (!PixelguyTest.SKIN.contains(PixelguySprite.colorAt(picture, column, row))) continue;
                // He faces left, so his picture is mirrored about his hip.
                float x = hip + (PixelguyFrames.HIP_COLUMN - column) * CELL, y = PixelguyGrid.floor(FIT) - (PixelguyFrames.FLOOR_ROW + 0.5f - row) * CELL;
                if (left == null || x < left[0]) left = new float[] {x, y};
                if (right == null || x > right[0]) right = new float[] {x, y};
            }
        }
        return new float[] {left[0], left[1], right[0], right[1]};
    }

    /** As he coils, sparks come in from around and end up in a ball behind his hip. */
    static void aBallGathersBetweenHisHands() {
        ShowFrame last = null;
        for (ShowFrame frame : FRAMES) if (picture(frame) == COIL) last = frame;
        float hip = FIT.centerX() + last.pixelguy().x() * FIT.houseWidth(), floor = PixelguyGrid.floor(FIT);
        int inTheBall = 0;
        for (float[] rect : draw(last.spell()).rects) if (away(rect, hip + 18 * CELL, floor - 35 * CELL) < 14) inTheBall++;
        assert inTheBall >= 30 : "a ball of sparks between his hands: " + inTheBall;
    }

    /** While he holds his hands out there are always sparks in the gap, and they burst on every part of the front. */
    static void aStreamCrossesToTheHouseAndBurstsAllOverIt() {
        float wall = FIT.centerX() + CasitaGeometry.HALF_WIDTH * FIT.houseWidth();
        Set<Integer> parts = new HashSet<>();
        int since = 0;
        for (ShowFrame frame : FRAMES) {
            if (picture(frame) < THRUST) continue;
            int inTheGap = 0;
            for (float[] rect : draw(frame.spell()).rects) {
                if (rect[0] > wall) inTheGap++;
                else parts.add((rect[0] < FIT.centerX() ? 0 : 1) + (rect[1] < FIT.centerY() ? 0 : 2));
            }
            since += 10;
            if (since > 100 && since < 850) assert inTheGap >= 4 : "a stream, " + since + " ms into the thrust: " + inTheGap;
        }
        assert parts.size() == 4 : "all over the front: " + parts;
        assert !FRAMES.get(FRAMES.size() - 1).spell().showing() : "none left behind";
        for (ShowFrame frame : FRAMES) if (frame.pixelguy().move() == Move.RUN || !frame.pixelguy().showing()) assert !frame.spell().showing() : "all gone as he runs off";
    }

    /** They fly past the face but never hide it: at any moment they cover less than a quarter of an eye. */
    static void theyLeaveTheFaceClear() {
        for (ShowFrame frame : FRAMES) {
            if (!frame.spell().showing()) continue;
            for (int side = -1; side <= 1; side += 2) {
                float x = FIT.centerX() + side * CasitaGeometry.EYE_X * FIT.houseWidth(), y = FIT.centerY() + CasitaGeometry.EYE_Y * FIT.houseWidth();
                float radius = CasitaGeometry.EYE_RADIUS * FIT.houseWidth(), covered = 0;
                for (float[] rect : draw(frame.spell()).rects) {
                    float wide = Math.min(rect[2], x + radius) - Math.max(rect[0], x - radius), high = Math.min(rect[3], y + radius) - Math.max(rect[1], y - radius);
                    if (wide > 0 && high > 0) covered += wide * high;
                }
                assert covered < 0.25f * Math.PI * radius * radius : "an eye shows at " + frame.seconds() + ": " + covered / (Math.PI * radius * radius);
            }
        }
    }

    /** The scene draws them over the house and him over them, so they never hide his hands, and in their own colors at night. */
    static void theyAreBetweenTheHouseAndHim() {
        Spell spell = null;
        Pixelguy guy = null;
        for (ShowFrame frame : FRAMES) {
            if (picture(frame) != THRUST) continue;
            spell = frame.spell();
            guy = frame.pixelguy();
        }
        PixelguyTest.Cells plain = scene(Spell.NONE, Pixelguy.NONE), all = scene(spell, guy);
        List<String> sparks = draw(spell).calls;
        int first = 0;
        while (first < plain.calls.size() && all.calls.get(first).equals(plain.calls.get(first))) first++;
        assert all.calls.subList(first, first + sparks.size()).equals(sparks) : "the sparks right after the house, in their own colors";
        assert all.rects.size() > plain.rects.size() + sparks.size() + 100 : "then him";
    }

    /** One moment of the show at night, in its light. */
    private static PixelguyTest.Cells scene(Spell spell, Pixelguy guy) {
        PixelguyTest.Cells cells = new PixelguyTest.Cells();
        new ShowScene().draw(cells, new ShowFrame.Builder().pose(Pose.NEUTRAL).spell(spell).pixelguy(guy).build(),
                CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR).withSoftLight(true), 1280, 800);
        return cells;
    }

    /** From the look up to the crouch before he runs off, all of him is on every usual screen, his flung hands too. */
    static void besideTheHouseHeFitsEveryScreen() {
        Set<Move> shown = EnumSet.of(Move.LOOK_UP, Move.CONJURE, Move.GIGGLE, Move.CROUCH);
        PixelguyClimbTest.fitsEveryScreen(FRAMES, frame -> frame.pixelguy().showing() && shown.contains(frame.pixelguy().move()));
    }
}
