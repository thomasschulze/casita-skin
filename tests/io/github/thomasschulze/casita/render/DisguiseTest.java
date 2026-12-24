// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.DisguiseSprite.CELL;
import static io.github.thomasschulze.casita.render.DisguiseSprite.COLUMNS;
import static io.github.thomasschulze.casita.render.DisguiseSprite.ROWS;

import io.github.thomasschulze.casita.animation.Disguise;
import io.github.thomasschulze.casita.animation.Pose;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.function.IntPredicate;

/** The novelty disguise the house grows on its face, drawn as a pixel sprite: glasses, a nose, bushy eyebrows and a moustache. */
public final class DisguiseTest {
    private static final CasitaStyle STYLE = CasitaStyle.of(CasitaRendererTest.BODY);
    private static final PropLight FLAT = PropLight.of(STYLE, HouseLight.TOP_RIGHT);
    private static final Disguise WORN = Disguise.of(1, 0);
    /** The row the eyes' middles lie in: the eyebrows above it, the moustache below. */
    private static final int EYES_ROW = rowOf(CasitaGeometry.EYE_Y);

    public static void main(String[] args) {
        itIsDrawnInCellsOfTheBody();
        eachPartHasADarkEdge();
        theNoseIsShadedTowardTheLight();
        theLensesMirrorALandscape();
        theEyesHideUnderItAndTheMoustacheHidesTheMouth();
        theNoseHangsBetweenTheLensesOverTheMoustache();
        theWingsStandOutBesideTheNose();
        itStaysOnTheFace();
        itRidesTheBend();
        theBrowsRiseAsTheyWaggle();
        itGrowsFromNothing();
        itsTonesHoldStillAsTheHouseSwaysALittle();
        theNightDarkensIt();
        aLowSunGildsItButNotTheLenses();
        System.out.println("DisguiseTest passed");
    }

    private static Pose wearing(Disguise disguise) { return Pose.NEUTRAL.toBuilder().disguise(disguise).build(); }

    /** The disguise alone, drawn on {@code painter} on the body of a house in {@code pose}, a house width of 1 at 0, 0. */
    private static DisguiseSprite draw(CasitaRendererTest.Recorder painter, Pose pose, PropLight light) {
        DisguiseRenderer renderer = new DisguiseRenderer();
        BodyFrame frame = new BodyFrame(pose, 0, 0, 1);
        painter.save();
        frame.enter(painter);
        renderer.draw(painter, pose, frame, light);
        painter.restore();
        assert painter.depth == 0 : "every save is restored";
        return renderer.sprite();
    }

    /** Each cell's color, row by row, of the disguise of a house in {@code pose} in {@code light}. */
    private static int[] cells(Pose pose, PropLight light) { return colors(draw(new CasitaRendererTest.Recorder(), pose, light)); }

    /** Each cell's color of {@code sprite} as last painted, row by row. */
    private static int[] colors(DisguiseSprite sprite) {
        int[] colors = new int[COLUMNS * ROWS];
        for (int at = 0; at < colors.length; at++) colors[at] = sprite.color(at % COLUMNS, at / COLUMNS);
        return colors;
    }

    private static int[] cells(Disguise disguise) { return cells(wearing(disguise), FLAT); }

    /** The column and the row the body's point {@code x}, {@code y} lies in. */
    private static int columnOf(float x) { return (int) Math.floor((x - DisguiseSprite.LEFT) / CELL); }
    private static int rowOf(float y) { return (int) Math.floor((y - DisguiseSprite.TOP) / CELL); }

    /** The extent of the cells whose color passes {@code is}, from the row {@code fromRow} up to {@code toRow}. */
    private static Extent extent(int[] cells, IntPredicate is, int fromRow, int toRow) {
        Extent extent = new Extent();
        for (int at = 0; at < cells.length; at++) {
            int row = at / COLUMNS;
            if (row >= fromRow && row < toRow && cells[at] != 0 && is.test(cells[at])) extent.add(at % COLUMNS, row);
        }
        return extent;
    }

    private static Extent extent(int[] cells, IntPredicate is) { return extent(cells, is, 0, ROWS); }

    private static final class Extent {
        int count, left = Integer.MAX_VALUE, right = -1, top = Integer.MAX_VALUE, bottom = -1;
        float columns;

        void add(int column, int row) {
            count++;
            columns += column;
            left = Math.min(left, column);
            right = Math.max(right, column);
            top = Math.min(top, row);
            bottom = Math.max(bottom, row);
        }

        float meanColumn() { return columns / count; }
    }

    /** The ramp of {@code material} as {@code light} lights it. */
    private static PixelRamp rampOf(int material, PropLight light) { return new PixelRamp().of(light.lit(material)); }

    /** Whether a color is one of the tones or the edge of {@code material} in {@code FLAT}'s light. */
    private static IntPredicate in(int material) {
        PixelRamp ramp = rampOf(material, FLAT);
        Set<Integer> colors = new HashSet<>();
        for (int i = 0; i < PixelRamp.TONES; i++) colors.add(ramp.tone(i));
        colors.add(ramp.edge());
        return colors::contains;
    }

    /** Whether a color is one of the landscape the lenses mirror, in {@code FLAT}'s light, or their glint. */
    private static IntPredicate inTheLenses() {
        Set<Integer> colors = new HashSet<>();
        for (int material : DisguiseSprite.LANDSCAPE) colors.add(FLAT.lit(material));
        colors.add(CasitaStyle.BULB_CORE);
        return colors::contains;
    }

    /** Whether {@code at} lies on a line of the grid that starts at {@code from}, or a quarter cell to either side of one. */
    private static boolean onTheGrid(float at, float from) {
        float off = (at - from) / CELL - (float) Math.floor((at - from) / CELL + 0.5f);
        return Math.abs(off) < 1e-3f || Math.abs(Math.abs(off) - 0.25f) < 1e-3f;
    }

    /**
     * It is drawn in square cells of the body alone, in runs one row high that reach at most a quarter cell past the
     * grid, to hide the seams, and only into cells of the disguise: no speck of it lies on the bare face.
     */
    static void itIsDrawnInCellsOfTheBody() {
        PixelCasitaTest.Fills drawn = new PixelCasitaTest.Fills();
        for (Disguise disguise : new Disguise[] {WORN, Disguise.of(1, 1), Disguise.of(0.5f, 0)}) {
            drawn.calls.clear();
            drawn.rects.clear();
            int[] cells = colors(draw(drawn, wearing(disguise), FLAT));
            assert drawn.count("roundRect") > 30 && drawn.count("roundRect") == drawn.calls.size() : "runs of cells and nothing else: " + drawn.calls.size();
            float inset = 0.01f * CELL;
            for (PixelCasitaTest.Fill run : drawn.rects) {
                String at = run.left + ", " + run.top + " to " + run.right + ", " + run.bottom;
                assert onTheGrid(run.left, DisguiseSprite.LEFT) && onTheGrid(run.top, DisguiseSprite.TOP) : "a run starts on the grid: " + at;
                assert onTheGrid(run.right, DisguiseSprite.LEFT) && onTheGrid(run.bottom, DisguiseSprite.TOP) : "and ends on it or a quarter cell past: " + at;
                assert run.bottom - run.top < 1.3f * CELL : "one row high: " + (run.bottom - run.top) / CELL;
                for (float x : new float[] {run.left + inset, run.right - inset}) {
                    for (float y : new float[] {run.top + inset, run.bottom - inset}) {
                        assert cells[rowOf(y) * COLUMNS + columnOf(x)] != 0 : disguise + ": the run " + at + " reaches onto the bare face at " + x + ", " + y;
                    }
                }
            }
        }
    }

    /** Each part has a dark edge one cell wide where it meets the face or a part behind it, as pixel art outlines a sprite. */
    static void eachPartHasADarkEdge() {
        int[] cells = cells(WORN);
        for (int material : new int[] {CasitaStyle.DISGUISE_HAIR, CasitaStyle.DISGUISE_NOSE, CasitaStyle.DISGUISE_NOSE_WING, CasitaStyle.DISGUISE_FRAME}) {
            int edge = rampOf(material, FLAT).edge();
            assert extent(cells, color -> color == edge).count > 10 : "an edge round " + Integer.toHexString(material);
        }
        int noseEdge = rampOf(CasitaStyle.DISGUISE_NOSE, FLAT).edge();
        Extent nose = extent(cells, in(CasitaStyle.DISGUISE_NOSE));
        int at = (nose.top + 2) * COLUMNS + nose.left;
        while (cells[at] == 0) at++;
        assert cells[at] == noseEdge && cells[at + 1] != noseEdge : "the nose's edge, one cell wide";
    }

    /** The nose climbs its ramp toward the light from the top right: at least three tones, lighter on the right. */
    static void theNoseIsShadedTowardTheLight() {
        int[] cells = cells(WORN);
        PixelRamp ramp = rampOf(CasitaStyle.DISGUISE_NOSE, FLAT);
        int[] tones = new int[PixelRamp.TONES];
        float[] sum = new float[2];
        int[] count = new int[2];
        for (int at = 0; at < cells.length; at++) {
            for (int tone = 0; tone < PixelRamp.TONES; tone++) {
                if (cells[at] != ramp.tone(tone)) continue;
                tones[tone]++;
                int side = at % COLUMNS < COLUMNS / 2 ? 0 : 1;
                sum[side] += tone;
                count[side]++;
            }
        }
        int used = 0;
        for (int n : tones) if (n > 0) used++;
        assert used >= 3 : "at least three tones: " + Arrays.toString(tones);
        assert sum[1] / count[1] > sum[0] / count[0] + 0.5f : "lighter toward the light: " + sum[0] / count[0] + " to " + sum[1] / count[1];
    }

    /** Down each lens lies a landscape: the sky, then the horizon, then the deep ground; and each lens has a glint. */
    static void theLensesMirrorALandscape() {
        int[] cells = cells(WORN);
        for (int side = -1; side <= 1; side += 2) {
            int column = columnOf(side * CasitaGeometry.EYE_X);
            int sky = firstRow(cells, column, FLAT.lit(CasitaStyle.DISGUISE_LENS)), horizon = firstRow(cells, column, FLAT.lit(CasitaStyle.DISGUISE_LENS_HORIZON));
            int ground = firstRow(cells, column, FLAT.lit(CasitaStyle.DISGUISE_LENS_GROUND_DEEP));
            assert sky >= 0 && sky < horizon && horizon < ground : "sky over horizon over ground: " + sky + ", " + horizon + ", " + ground;
        }
        Extent glints = extent(cells, color -> color == CasitaStyle.BULB_CORE);
        assert glints.left < COLUMNS / 2 && glints.right >= COLUMNS / 2 : "a glint on each lens";
    }

    /** The first row down {@code column} in {@code color}, or -1. */
    private static int firstRow(int[] cells, int column, int color) {
        for (int row = 0; row < ROWS; row++) if (cells[row * COLUMNS + column] == color) return row;
        return -1;
    }

    /** Once it shows, the eyes are hidden under the lenses, even while it is small; from a size of 0.6 on the moustache hides the mouth too. */
    static void theEyesHideUnderItAndTheMoustacheHidesTheMouth() {
        String feature = CasitaRendererTest.Recorder.hex(CasitaStyle.FEATURE_COLOR), mouth = "strokeArc " + feature;
        CasitaRendererTest.Recorder bare = new CasitaRendererTest.Recorder();
        new CasitaRenderer().draw(bare, Pose.NEUTRAL, STYLE, 0, 0, 1);
        assert bare.count("oval " + feature) == 2 && bare.count(mouth) == 1 : "two eyes and a smile on the bare house: " + bare.calls;
        for (float size : new float[] {0.05f, 0.3f, 1}) {
            CasitaRendererTest.Recorder drawn = new CasitaRendererTest.Recorder();
            new CasitaRenderer().draw(drawn, wearing(Disguise.of(size, 0)), STYLE, 0, 0, 1);
            for (String call : drawn.calls) assert !call.endsWith(feature) || call.equals(mouth) : size + ": no eye under the lenses: " + call;
            assert drawn.count(mouth) == (size < 0.6f ? 1 : 0) : size + ": the mouth shows only while the moustache is small: " + drawn.calls;
        }
    }

    /** The nose hangs in the middle from between the lenses, well down past them, its tip over the moustache. */
    static void theNoseHangsBetweenTheLensesOverTheMoustache() {
        int[] cells = cells(WORN);
        Extent nose = extent(cells, in(CasitaStyle.DISGUISE_NOSE)), lenses = extent(cells, inTheLenses());
        Extent moustache = extent(cells, in(CasitaStyle.DISGUISE_HAIR), EYES_ROW, ROWS);
        assert nose.left + nose.right == COLUMNS - 1 : "in the middle of the face: " + nose.left + " to " + nose.right;
        assert nose.top < lenses.bottom && nose.bottom > lenses.bottom + 4 : "from between the lenses well down past them: rows " + nose.top + " to " + nose.bottom;
        int lensWidth = (lenses.right - lenses.left + 1) / 2;
        assert nose.right - nose.left + 1 < 0.7f * lensWidth : "a column narrower than a lens: " + (nose.right - nose.left + 1);
        assert moustache.top > lenses.bottom && moustache.top < nose.bottom : "the moustache under the nose, its tip over it: " + moustache.top;
        assert (moustache.right - moustache.left + 1) * CELL > 0.4f : "a bushy moustache";
    }

    /** The wings stand out either side of the nose's lower half, alike on either side. */
    static void theWingsStandOutBesideTheNose() {
        int[] cells = cells(WORN);
        Extent nose = extent(cells, in(CasitaStyle.DISGUISE_NOSE)), wings = extent(cells, in(CasitaStyle.DISGUISE_NOSE_WING));
        Extent noseAtTop = extent(cells, in(CasitaStyle.DISGUISE_NOSE), nose.top, nose.top + 4);
        assert wings.left < noseAtTop.left - 2 && wings.right > noseAtTop.right + 2 : "standing out on either side: " + wings.left + " to " + wings.right;
        assert wings.top > nose.top + (nose.bottom - nose.top) / 3 : "beside its lower half: " + wings.top + " by " + nose.top;
        assert wings.left + wings.right == COLUMNS - 1 : "alike on either side";
    }

    /** Popped past its size, or with the eyebrows raised high, every cell lies on the house. */
    static void itStaysOnTheFace() {
        for (Disguise disguise : new Disguise[] {Disguise.of(1.1f, 0), Disguise.of(1, 1)}) {
            Pose pose = wearing(disguise);
            int[] cells = cells(pose, FLAT);
            float[] house = HouseShape.of(pose).points();
            for (int at = 0; at < cells.length; at++) {
                if (cells[at] == 0) continue;
                float x = DisguiseSprite.LEFT + (at % COLUMNS + 0.5f) * CELL, y = DisguiseSprite.TOP + (at / COLUMNS + 0.5f) * CELL;
                assert PixelGrid.inside(house, x, y) : disguise + ": the cell " + at % COLUMNS + ", " + at / COLUMNS + " on the house";
            }
        }
    }

    /** It rides the bend: bent to the right, the glasses sit further right on the grid. */
    static void itRidesTheBend() {
        float upright = extent(cells(WORN), inTheLenses()).meanColumn();
        float bent = extent(cells(Pose.NEUTRAL.toBuilder().bend(15).disguise(WORN).build(), FLAT), inTheLenses()).meanColumn();
        assert bent > upright + 1 : "the glasses ride the bend: " + upright + " to " + bent;
    }

    /** Raised, the eyebrows reach at least two rows higher; at rest the rims cover their lower edge. */
    static void theBrowsRiseAsTheyWaggle() {
        Extent down = extent(cells(Disguise.of(1, 0)), in(CasitaStyle.DISGUISE_HAIR), 0, EYES_ROW);
        Extent up = extent(cells(Disguise.of(1, 1)), in(CasitaStyle.DISGUISE_HAIR), 0, EYES_ROW);
        assert down.count > 20 && up.count > 20 : "two eyebrows";
        assert up.top <= down.top - 2 : "raised: rows " + down.top + " to " + up.top;
    }

    /** Half grown, it covers about a quarter as many cells; gone, it draws nothing. */
    static void itGrowsFromNothing() {
        float whole = extent(cells(WORN), color -> true).count, half = extent(cells(Disguise.of(0.5f, 0)), color -> true).count;
        assert Math.abs(half / whole - 0.25f) < 0.07f : "grows as a whole: " + half / whole;
        for (Disguise gone : new Disguise[] {Disguise.NONE, Disguise.of(0.005f, 0)}) {
            CasitaRendererTest.Recorder drawn = new CasitaRendererTest.Recorder();
            draw(drawn, wearing(gone), FLAT);
            assert drawn.calls.isEmpty() : "nothing while it is gone: " + drawn.calls;
        }
    }

    /** The house's lean turns the light in steps of 15°, so while it sways or wobbles a little no cell changes its tone. */
    static void itsTonesHoldStillAsTheHouseSwaysALittle() {
        int[] still = cells(WORN);
        for (float tilt : new float[] {-7, -1.5f, 1.5f, 7}) {
            assert Arrays.equals(cells(Pose.NEUTRAL.toBuilder().tilt(tilt).disguise(WORN).build(), FLAT), still) : "leaning " + tilt + "°, every cell holds its tone";
        }
        assert !Arrays.equals(cells(Pose.NEUTRAL.toBuilder().tilt(15).disguise(WORN).build(), FLAT), still) : "leaning far, the light falls elsewhere";
    }

    /** It stands in the scene's light: by moonlight it is darker than by day. */
    static void theNightDarkensIt() {
        CasitaStyle soft = STYLE.withSoftLight(true);
        PropLight day = PropLight.of(soft, HouseLight.TOP_RIGHT), night = PropLight.of(soft, LightTintTest.moonlight(HourLight.NIGHT_EXPOSURE));
        float byDay = meanLuminance(cells(wearing(WORN), day)), byNight = meanLuminance(cells(wearing(WORN), night));
        assert byNight < byDay - 0.05f : "darker by night: " + byDay + " to " + byNight;
    }

    /** A low sun's gold lies in the ramps' upper tones; the landscape in the lenses, their glint and every edge stay as they were. */
    static void aLowSunGildsItButNotTheLenses() {
        PropLight sunset = PropLight.of(STYLE.withSoftLight(true), LightTintTest.sunset(1));
        PixelRamp plain = rampOf(CasitaStyle.DISGUISE_NOSE, sunset), gilded = new PixelRamp().of(sunset.lit(CasitaStyle.DISGUISE_NOSE), sunset);
        assert gilded.edge() == plain.edge() && gilded.tone(0) == plain.tone(0) : "the dark tones stay";
        Set<Integer> allowed = new HashSet<>(), seen = new HashSet<>();
        for (int argb : cells(wearing(WORN), sunset)) seen.add(argb);
        assert gilded.tone(PixelRamp.TONES - 1) != plain.tone(PixelRamp.TONES - 1) && seen.contains(gilded.tone(PixelRamp.TONES - 1)) : "the nose is golden toward the sun";
        for (int material : DisguiseSprite.LANDSCAPE) allowed.add(sunset.lit(material));
        assert seen.containsAll(allowed) : "the landscape in its own colors";
    }

    private static float meanLuminance(int[] cells) {
        float sum = 0;
        int count = 0;
        for (int color : cells) {
            if (color == 0) continue;
            sum += Colors.luminance(color);
            count++;
        }
        return sum / count;
    }
}
