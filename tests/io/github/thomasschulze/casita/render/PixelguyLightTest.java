// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pixelguy.Face;
import io.github.thomasschulze.casita.animation.Pixelguy.Hair;
import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import io.github.thomasschulze.casita.animation.Pixelguy;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The scene's light on Pixelguy: three bands of whole cells across him, with a low sun's gold in them. */
public final class PixelguyLightTest {
    private static final CasitaStyle STYLE = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR).withSoftLight(true);
    private static final PropLight DAY = PropLight.of(STYLE, HouseLight.TOP_RIGHT);
    private static final PropLight SUNSET = PropLight.of(STYLE, LightTintTest.sunset(1));
    private static final float[] SHARES = {0.17f, 0.42f, 0.8f};
    /** As many of his fills as may be blends that step from one band to the next, and as many different ones among them, of the 128 a painter keeps. */
    private static final int MOST_BLENDS = 130, MOST_DIFFERENT = 40;
    private static final int ROWS = PixelguyFigure.HEIGHT;

    public static void main(String[] args) {
        eachCellShowsOneOfThreeTones();
        itIsLighterTowardTheLightAndDimmerAwayFromIt();
        itsGoldComesOnlyWithALowSun();
        hisHairAndTrousersStayDark();
        theBandsLieWhereHeIsAndNotOnHisParts();
        facingLeftHeIsNotLitFromTheLeft();
        theLightTakesNoMoreRectangles();
        swayingWithTheHouseHisCellsKeepTheirTones();
        System.out.println("PixelguyLightTest passed");
    }

    private static PixelguyTest.Cells draw(int frame, Face face, Hair hair, boolean facingLeft, PropLight light) {
        PixelguyTest.Cells cells = new PixelguyTest.Cells();
        new PixelguySprite().paint(cells, frame, face, hair, facingLeft, 0, 0, 1, light);
        return cells;
    }

    private static Map<Long, Integer> grid(int frame, Face face, Hair hair, boolean facingLeft, PropLight light) {
        return draw(frame, face, hair, facingLeft, light).grid(1, ROWS);
    }

    private static int standing() { return PixelguyFrames.of(Move.STAND)[0]; }

    static void eachCellShowsOneOfThreeTones() {
        Map<Long, Integer> own = grid(standing(), Face.NEUTRAL, Hair.STILL, false, PixelguyTest.PLAIN);
        for (PropLight light : new PropLight[] {DAY, SUNSET, PixelguyTest.NIGHT}) {
            Map<Long, Integer> lit = grid(standing(), Face.NEUTRAL, Hair.STILL, false, light);
            assert lit.keySet().equals(own.keySet()) : "the same cells";
            Set<Integer> seen = new HashSet<>();
            for (Map.Entry<Long, Integer> cell : lit.entrySet()) {
                int band = 0;
                while (band < 3 && light.shaded(own.get(cell.getKey()), SHARES[band]) != cell.getValue()) band++;
                assert band < 3 : Integer.toHexString(cell.getValue()) + " for " + Integer.toHexString(own.get(cell.getKey()));
                seen.add(band);
            }
            assert seen.size() == 3 : "all three: " + seen;
        }
        assert own.values().stream().allMatch(color -> Arrays.stream(PixelguyFrames.PALETTE).anyMatch(c -> c == color)) : "without a soft light his own colors";
    }

    /** The white of his hoodie, by the light from the top right: up to 5 % lighter on the right, 5 % dimmer on the left. */
    static void itIsLighterTowardTheLightAndDimmerAwayFromIt() {
        int white = 0xFFC6CDDB;
        float lit = Colors.luminance(DAY.lit(white)), near = Colors.luminance(DAY.shaded(white, SHARES[0])), far = Colors.luminance(DAY.shaded(white, SHARES[2]));
        assert near > 1.03f * lit && near < 1.08f * lit && far < 0.97f * lit && far > 0.92f * lit : near + ", " + lit + ", " + far;
        Map<Long, Integer> own = grid(standing(), Face.NEUTRAL, Hair.STILL, false, PixelguyTest.PLAIN), day = grid(standing(), Face.NEUTRAL, Hair.STILL, false, DAY);
        for (Map.Entry<Long, Integer> cell : own.entrySet()) {
            if (cell.getValue() != white) continue;
            int column = (int) (cell.getKey() >> 32) - PixelguyFrames.HIP_COLUMN, up = ROWS - 1 - (int) (long) cell.getKey();
            if (Math.abs(up - 106) > 10 || Math.abs(column) < 6) continue;
            assert day.get(cell.getKey()) == DAY.shaded(white, column > 0 ? SHARES[0] : SHARES[2]) : "at " + column;
        }
    }

    static void itsGoldComesOnlyWithALowSun() {
        for (int i = 1; i < PixelguyFrames.PALETTE.length; i++) {
            int color = PixelguyFrames.PALETTE[i], lit = DAY.shaded(color, SHARES[0]);
            assert SkyGradientTest.apart(lit, Colors.scaled(DAY.lit(color), 1 + Shading.DEPTH * 0.66f)) <= 3 : "by day only lighter";
        }
        int white = 0xFFC6CDDB, golden = SUNSET.shaded(white, SHARES[0]), far = SUNSET.shaded(white, SHARES[2]), lit = SUNSET.lit(white);
        float warmer = SkyGradientTest.red(golden) / (float) SkyGradientTest.blue(golden), before = SkyGradientTest.red(lit) / (float) SkyGradientTest.blue(lit);
        assert warmer > 1.04f * before : "golden toward the sun: " + Integer.toHexString(lit) + " to " + Integer.toHexString(golden);
        assert Math.abs(SkyGradientTest.red(far) / (float) SkyGradientTest.blue(far) - before) < 0.02f : "none on the far side";
    }

    static void hisHairAndTrousersStayDark() {
        for (int dark : new int[] {0xFF14131B, 0xFF201F2B, 0xFF303040, 0xFF1C1F2E, 0xFF292D41}) {
            float golden = Colors.luminance(SUNSET.shaded(dark, SHARES[0]));
            assert golden < 0.2f && golden - Colors.luminance(SUNSET.lit(dark)) < 0.02f : Integer.toHexString(SUNSET.shaded(dark, SHARES[0]));
        }
    }

    /** Whatever his face and hair do and whichever frame he shows, a color looks the same in the same place, so neither his neck nor his swinging hair shows a step. */
    static void theBandsLieWhereHeIsAndNotOnHisParts() {
        Map<List<Object>, Integer> tones = new HashMap<>();
        for (Move move : new Move[] {Move.STAND, Move.LOOK_UP, Move.RUN, Move.CARTWHEEL, Move.MANUAL}) {
            for (int frame : PixelguyFrames.of(move)) {
                for (Hair hair : Hair.values()) {
                    for (Face face : new Face[] {Face.NEUTRAL, Face.JOY}) {
                        Map<Long, Integer> own = grid(frame, face, hair, false, PixelguyTest.PLAIN);
                        for (Map.Entry<Long, Integer> cell : grid(frame, face, hair, false, SUNSET).entrySet()) {
                            Integer before = tones.put(Arrays.<Object>asList(cell.getKey(), own.get(cell.getKey())), cell.getValue());
                            assert before == null || before.equals(cell.getValue()) : move + " with " + hair;
                        }
                    }
                }
            }
        }
    }

    static void facingLeftHeIsNotLitFromTheLeft() {
        int white = 0xFFC6CDDB;
        for (boolean facingLeft : new boolean[] {false, true}) {
            Map<Long, Integer> own = grid(standing(), Face.NEUTRAL, Hair.STILL, facingLeft, PixelguyTest.PLAIN), lit = grid(standing(), Face.NEUTRAL, Hair.STILL, facingLeft, SUNSET);
            double left = 0, right = 0;
            int leftCells = 0, rightCells = 0;
            for (Map.Entry<Long, Integer> cell : own.entrySet()) {
                if (cell.getValue() != white) continue;
                boolean onRight = (cell.getKey() >> 32) > (facingLeft ? PixelguyFigure.WIDTH - 1 - PixelguyFrames.HIP_COLUMN : PixelguyFrames.HIP_COLUMN);
                if (onRight) {
                    right += Colors.luminance(lit.get(cell.getKey()));
                    rightCells++;
                } else {
                    left += Colors.luminance(lit.get(cell.getKey()));
                    leftCells++;
                }
            }
            assert right / rightCells > 1.03 * left / leftCells : "the sun stands on the right, facing left " + facingLeft;
        }
    }

    /** In any light each of his looks is made of the rectangles he is made of without one, a few of them blends. */
    static void theLightTakesNoMoreRectangles() {
        int blends = 0, different = 0;
        for (float degrees = 0; degrees < 180; degrees += 30) {
            PropLight light = SUNSET.onTurned(degrees);
            for (int frame = 0; frame < PixelguyFrames.NAMES.length; frame++) {
                for (Hair hair : new Hair[] {Hair.STILL, Hair.FLYING}) {
                    PixelguyTest.Cells plain = draw(frame, Face.JOY, hair, false, PixelguyTest.PLAIN), lit = draw(frame, Face.JOY, hair, false, light);
                    assert lit.rects.size() == plain.rects.size() : PixelguyFrames.NAMES[frame] + ": " + lit.rects.size() + ", unlit " + plain.rects.size();
                    for (int i = 0; i < lit.rects.size(); i++) {
                        for (int side = 0; side < 4; side++) assert Math.abs(lit.rects.get(i)[side] - plain.rects.get(i)[side]) < 1e-3f : "in the same places";
                    }
                    Set<String> kinds = new HashSet<>();
                    for (PixelguyTest.Blend blend : lit.blends.values()) kinds.add(Arrays.toString(blend.argbs) + Arrays.toString(blend.shares));
                    blends = Math.max(blends, lit.blends.size());
                    different = Math.max(different, kinds.size());
                }
            }
        }
        assert blends > 0 && blends <= MOST_BLENDS && different <= MOST_DIFFERENT : blends + " blends, " + different + " different ones";
    }

    static void swayingWithTheHouseHisCellsKeepTheirTones() {
        Map<Long, Integer> before = null;
        for (float sway = -1; sway <= 1; sway += 0.05f) {
            PixelguyTest.Cells plain = new PixelguyTest.Cells(), visited = new PixelguyTest.Cells();
            ShowFrame.Builder frame = new ShowFrame.Builder().pose(Pose.NEUTRAL).sun(SunPosition.setting(0)).weather(Weather.UNKNOWN).sway(sway);
            new ShowScene().draw(plain, frame.build(), STYLE, 1280, 800);
            new ShowScene().draw(visited, frame.pixelguy(Pixelguy.of(0.66f, 0, false, Move.STAND, 0)).build(), STYLE, 1280, 800);
            FigureFit fit = ShowLayout.of(1280, 800).houseAt(sway);
            float cell = PixelguyGrid.cell(fit);
            visited.rects.subList(0, plain.rects.size()).clear();
            Map<Long, Integer> now = new HashMap<>();
            for (Map.Entry<Long, Integer> entry : visited.grid(cell, PixelguyGrid.floor(fit)).entrySet()) {
                now.put(entry.getKey() - ((long) PixelguyGrid.column(fit, 0.66f) << 32), entry.getValue());
            }
            assert now.size() > 1000 && (before == null || before.equals(now)) : "at a sway of " + sway;
            before = now;
        }
    }
}
