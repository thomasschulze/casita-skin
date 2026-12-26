// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.CrashedCars;
import io.github.thomasschulze.casita.animation.Pixelguy.Hair;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SportsCar;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** How the cars of the crash test are drawn: the orange one, the yellow one with the dummy at the wheel, the wreck on its wheels and in the air, and its glass. */
public final class CrashedCarsTest {
    /** No light, so that each color tells what it belongs to. */
    private static final PropLight PLAIN = PixelguyTest.PLAIN;
    private static final FigureFit FIT = PixelguyClimbTest.FIT;
    private static final float CELL = PixelguyGrid.cell(FIT), FLOOR = PixelguyGrid.floor(FIT);
    private static final CasitaStyle STYLE = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR).withSoftLight(true);
    private static final PropLight SUNSET = PropLight.of(STYLE, LightTintTest.sunset(1));
    /** Where the cars stand in most tests, in house widths, and the column of the screen's grid on whose left edge their middle lies there. */
    private static final float X = -0.3f;
    private static final int MIDDLE = PixelguyGrid.column(FIT, X);

    public static void main(String[] args) {
        theOrangeCarIsTheOtherOneFacingLeft();
        theDummyDrivesInHisSuitWhereItWouldBeWhite();
        theWreckIsTheCarWithAShorterNoseAndADarkWindow();
        theDummysHeadRisesInTheWindow();
        turnedByAQuarterItIsTheSamePictureTurned();
        inTheAirItTurnsCounterclockwiseAboutItsMiddle();
        hoppingItIsTheWreckHigherUp();
        theWeatherFindsTheCarAsItIsDrawnButNothingInTheAir();
        theGoldLiesOnTheTossedWreckAsOnTheStandingOne();
        theGlassBurstsOutFallsToTheFloorAndIsGone();
        aFrameTakesFewRectangles();
        theOtherCarIsInFrontOfAllElse();
        theWeatherOnOneCarLeavesTheOtherAlone();
        theWaterRunsToTheNoseOfEach();
        System.out.println("CrashedCarsTest passed");
    }

    private static PixelguyTest.Cells draw(SportsCar car, PropLight light) {
        PixelguyTest.Cells cells = new PixelguyTest.Cells();
        new SportsCarRenderer(SpriteSurface.Kind.SPORTS_CAR).draw(cells, car, FIT, light);
        return cells;
    }

    /** The color of each of the car's cells, by its column from the car's middle and its row from the floor up. */
    private static Map<Long, Integer> cells(SportsCar car) { return cells(car, PLAIN); }

    private static Map<Long, Integer> cells(SportsCar car, PropLight light) {
        Map<Long, Integer> cells = new HashMap<>();
        draw(car, light).grid(CELL, FLOOR).forEach((at, color) -> cells.put(key(column(at) - MIDDLE, row(at)), color));
        return cells;
    }

    private static long key(int column, int row) { return (long) column << 32 | (row & 0xFFFFFFFFL); }
    private static int column(long key) { return (int) (key >> 32); }
    private static int row(long key) { return (int) key; }

    /** The first and the last column, and the lowest and the highest row with a cell. */
    private static int[] box(Map<Long, Integer> cells) {
        int[] box = {Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE};
        for (long at : cells.keySet()) {
            box[0] = Math.min(box[0], column(at));
            box[1] = Math.max(box[1], column(at));
            box[2] = Math.min(box[2], row(at));
            box[3] = Math.max(box[3], row(at));
        }
        return box;
    }

    /** Mirrored about its middle, it is the yellow car cell for cell, in its own paint and with nobody behind its windows; its low nose points left. */
    static void theOrangeCarIsTheOtherOneFacingLeft() {
        Map<Long, Integer> orange = cells(CrashedCars.orange(X)), yellow = cells(CrashedCars.whole(X));
        assert orange.size() == yellow.size() && orange.size() > 7000 : orange.size() + " cells, the yellow one " + yellow.size();
        int alike = 0;
        for (Map.Entry<Long, Integer> cell : yellow.entrySet()) {
            Integer there = orange.get(key(-1 - column(cell.getKey()), row(cell.getKey())));
            assert there != null : "a cell of the yellow one that the orange one lacks: " + column(cell.getKey()) + ", " + row(cell.getKey());
            for (int i = 1; i < SportsCarFrames.PALETTE.length; i++) {
                if (cell.getValue() == SportsCarFrames.PALETTE[i] && there == SportsCarFrames.ORANGE[i]) {
                    alike++;
                    break;
                }
            }
        }
        // Its windows and its spinning wheels differ.
        assert alike > 0.75f * yellow.size() : "the same picture in other colors: " + alike + " of " + yellow.size();
        int[] box = box(orange);
        assert box[0] == -104 && box[2] == 0 : "its nose ends 104 cells to the left, and it stands on the floor: " + box[0] + ", " + box[2];
        assert highest(orange, box[0] + 5) < 25 && highest(orange, box[1] - 5) > 40 : "the wedge points left, the wing stands at the right";
        for (int tone : new int[] {0xFFF6BE1E, 0xFFFFDC48, 0xFFD69214}) assert !orange.containsValue(tone) : "no yellow is left";
        for (int skin : PixelguyTest.SKIN) assert !orange.containsValue(skin) : "nobody is seen in it";
    }

    /** With the dummy at the wheel, the cells that are Pixelguy's white hood are his suit's orange, and his still head is in the window. */
    static void theDummyDrivesInHisSuitWhereItWouldBeWhite() {
        Map<Long, Integer> his = cells(CrashedCars.whole(X)), dummys = cells(CrashedCars.withDummy(X));
        int hood = 0, head = 0;
        for (Map.Entry<Long, Integer> cell : his.entrySet()) {
            int column = column(cell.getKey()), row = row(cell.getKey()), now = dummys.get(cell.getKey());
            boolean inTheWindow = column >= -24 && column < 36 && row >= 37 && row < 54;
            if (!inTheWindow) assert now == cell.getValue() : "nothing else of the car changes: " + column + ", " + row;
            else if (cell.getValue() == 0xFFE8ECF2) {
                hood++;
                assert now != 0xFFE8ECF2 : "white at " + column + ", " + row;
                if (now == 0xFFF58F3C) head++;
            }
        }
        assert hood > 20 && head > 0.7f * hood : "his shoulder in the suit's orange: " + head + " of " + hood;
        assert dummys.containsValue(0xFF86321C) && dummys.values().stream().noneMatch(PixelguyTest.SKIN::contains) : "the dummy's outline, and no skin";
    }

    static void theWreckIsTheCarWithAShorterNoseAndADarkWindow() {
        Map<Long, Integer> whole = cells(CrashedCars.whole(X)), wreck = cells(CrashedCars.wreck(X));
        int[] before = box(whole), after = box(wreck);
        assert after[0] == before[0] && after[1] == before[1] - 14 && after[2] == 0 : "its nose is 14 cells shorter, its tail where it was: " + after[0] + " to " + after[1];
        assert wreck.get(key(0, 40)) == 0xFF14131B && wreck.get(key(-10, 45)) == 0xFF14131B : "nobody is in it";
        assert wreck.values().stream().noneMatch(PixelguyTest.SKIN::contains);
        SportsCar pitched = CrashedCars.pitched(CrashedCars.wreck(X), 2);
        assert cells(pitched).equals(wreck) : "its nose rises no more";
    }

    /** From below the window up to where it is as he drives, more and more of it and never out of the window. */
    static void theDummysHeadRisesInTheWindow() {
        Map<Long, Integer> empty = cells(CrashedCars.wreck(X)), last = empty;
        for (Hair hair : Hair.values()) assert cells(CrashedCars.wreckWithDummy(X, 0, hair)).equals(empty) : "out of sight at first, his hair " + hair;
        int most = 0;
        for (float risen = 0; risen <= 1; risen += 0.125f) {
            int seen = 0;
            Map<Long, Integer> now = cells(CrashedCars.wreckWithDummy(X, risen, Hair.STILL));
            for (Map.Entry<Long, Integer> cell : now.entrySet()) {
                if (cell.getValue().equals(empty.get(cell.getKey()))) continue;
                seen++;
                int column = column(cell.getKey()), row = row(cell.getKey());
                assert column >= -24 && column < 36 && row >= 37 && row < 54 : "in the window: " + column + ", " + row;
            }
            assert now.keySet().equals(empty.keySet()) && seen >= most : seen + " cells after " + most + " at " + risen;
            most = seen;
            last = now;
        }
        assert most > 250 && last.containsValue(0xFF86321C) : "all of his head that the window shows: " + most;
    }

    /** How high the wreck is in the tests in the air, in cells, and the row there on whose lower edge the middle lies about which it turns: half the height of the 58 cells high car. */
    private static final int LIFT = 256, TURNS_ABOUT = LIFT + 29;

    /** At every angle of the twelve, turned on by a quarter, it has the same cells turned about its middle: after four quarters it is itself again. */
    static void turnedByAQuarterItIsTheSamePictureTurned() {
        for (int twelfths = 0; twelfths < 12; twelfths++) {
            Map<Long, Integer> turned = new HashMap<>();
            for (Map.Entry<Long, Integer> cell : cells(CrashedCars.tossed(X, 1, twelfths)).entrySet()) {
                turned.put(key(TURNS_ABOUT - 1 - row(cell.getKey()), TURNS_ABOUT + column(cell.getKey())), cell.getValue());
            }
            assert turned.size() > 6500 && turned.equals(cells(CrashedCars.tossed(X, 1, twelfths + 3))) : "a quarter on from " + twelfths + " twelfths";
        }
    }

    /** Level it is the wreck on its wheels, only higher; turned, it covers what that covers, turned by 30 degrees a step, wheels and all. */
    static void inTheAirItTurnsCounterclockwiseAboutItsMiddle() {
        Map<Long, Integer> level = cells(CrashedCars.wreck(X));
        for (int twelfths = 0; twelfths < 12; twelfths++) {
            Map<Long, Integer> tossed = cells(CrashedCars.tossed(X, 1, twelfths));
            double angle = Math.toRadians(30 * twelfths), cos = Math.cos(angle), sin = Math.sin(angle);
            int covered = 0;
            for (long at : tossed.keySet()) {
                double right = column(at) + 0.5, up = row(at) + 0.5 - TURNS_ABOUT;
                int column = (int) Math.floor(right * cos + up * sin), row = (int) Math.floor(up * cos - right * sin) + TURNS_ABOUT - LIFT;
                if (level.containsKey(key(column, row))) covered++;
            }
            float share = covered / (float) Math.max(tossed.size(), level.size());
            assert share > (twelfths % 3 == 0 ? 0.9999f : 0.97f) : twelfths + " twelfths: " + share + " of it where it should be";
        }
        assert highest(cells(CrashedCars.tossed(X, 1, 3)), 0) > TURNS_ABOUT + 70 : "a quarter turn on, its nose points up";
    }

    /** It keeps to its wheels and to the look it has on the floor, a whole number of rows higher. */
    static void hoppingItIsTheWreckHigherUp() {
        Map<Long, Integer> level = cells(CrashedCars.wreckWithDummy(X, 1, Hair.STILL)), hopping = new HashMap<>();
        cells(CrashedCars.hopping(CrashedCars.wreckWithDummy(X, 1, Hair.STILL), 6.4f / 256)).forEach((at, color) -> hopping.put(key(column(at), row(at) - 6), color));
        assert hopping.equals(level);
    }

    /** On its wheels, hopping too, the weather finds the topmost cell of every column as it is drawn, whichever way the car faces; none is left of a car in the air. */
    static void theWeatherFindsTheCarAsItIsDrawnButNothingInTheAir() {
        SportsCarRenderer renderer = new SportsCarRenderer(SpriteSurface.Kind.OTHER_CAR);
        for (SportsCar car : new SportsCar[] {CrashedCars.withDummy(X), CrashedCars.orange(X), CrashedCars.wreck(X), CrashedCars.hopping(CrashedCars.wreck(X), 12f / 256), CrashedCars.orange(X)}) {
            Map<Long, Integer> cells = cells(car);
            int[] box = box(cells);
            renderer.draw(new CasitaRendererTest.Recorder(), car, FIT, PLAIN);
            SpriteSurface surface = renderer.surface();
            assert surface.showing() && surface.kind() == SpriteSurface.Kind.OTHER_CAR && surface.mirrored() == car.crash().isOrange() : car;
            for (int column = surface.first(); column <= surface.last(); column++) {
                int at = surface.columnAt(surface.x(column)), onScreen = Math.round(surface.x(at) / CELL) - MIDDLE;
                int top = Math.round((FLOOR - surface.y(surface.topAt(column))) / CELL) - 1;
                assert top == highest(cells, onScreen) : car + ": column " + onScreen + " ends at " + highest(cells, onScreen) + ", for the weather at " + top;
            }
            assert Math.round(surface.x(surface.first()) / CELL) - MIDDLE == box[0] && Math.round(surface.x(surface.last()) / CELL) - MIDDLE == box[1] : car;
            assert Math.round((FLOOR - surface.y(surface.ground())) / CELL) == 0 : "what falls off it falls to the floor";
            renderer.draw(new CasitaRendererTest.Recorder(), CrashedCars.tossed(X, 0.1f, 0), FIT, PLAIN);
            assert !renderer.surface().showing() : "nothing hangs where it was";
        }
    }

    /**
     * At sunset the wreck has the same colors as it leaves the floor and as it comes down on it, and at every angle the gold
     * goes over all of it: its paint is as much lighter toward the sun and dimmer away from it as on the standing wreck.
     */
    static void theGoldLiesOnTheTossedWreckAsOnTheStandingOne() {
        Map<Long, Integer> standing = cells(CrashedCars.hopping(CrashedCars.wreck(X), 1), SUNSET), tossed = cells(CrashedCars.tossed(X, 1, 0), SUNSET);
        for (Map.Entry<Long, Integer> cell : standing.entrySet()) {
            assert SkyGradientTest.apart(cell.getValue(), tossed.get(cell.getKey())) <= 3 : "it does not change its light at " + column(cell.getKey()) + ", " + row(cell.getKey());
        }
        int yellow = SportsCarFrames.PALETTE[4];
        for (int twelfths = 0; twelfths < 12; twelfths++) {
            SportsCar car = CrashedCars.tossed(X, 1, twelfths);
            Map<Long, Integer> plain = cells(car), gold = cells(car, SUNSET);
            long dimmest = 0, brightest = 0;
            for (Map.Entry<Long, Integer> cell : plain.entrySet()) {
                if (cell.getValue() != yellow) continue;
                float now = Colors.luminance(gold.get(cell.getKey()));
                if (dimmest == 0 || now < Colors.luminance(gold.get(dimmest))) dimmest = cell.getKey();
                if (brightest == 0 || now > Colors.luminance(gold.get(brightest))) brightest = cell.getKey();
            }
            float range = (Colors.luminance(gold.get(brightest)) - Colors.luminance(gold.get(dimmest))) / Colors.luminance(SUNSET.lit(yellow));
            assert range > 0.06f : "from its dim side to its golden one at " + twelfths + " twelfths: " + range;
            assert column(brightest) + row(brightest) > column(dimmest) + row(dimmest) + 40 : "golden toward the sun, up on the right, at " + twelfths + " twelfths";
        }
    }

    /** What the glass adds to the picture of the car. */
    private static List<float[]> glass(SportsCar car, float x, long ms) {
        List<float[]> all = draw(CrashedCars.shattered(car, x, ms), PLAIN).rects;
        return all.subList(draw(car, PLAIN).rects.size(), all.size());
    }

    /** 18 square pieces of 3 to 5 cells, on the grid and in the car's palest tones, leave from the windscreen, fly up and ahead and are gone within a second, wherever the car is by then. */
    static void theGlassBurstsOutFallsToTheFloorAndIsGone() {
        Set<Integer> tones = new HashSet<>(Arrays.asList(0xFFE8ECF2, 0xFF6F8FB4, 0xFFC6CDDB));
        SportsCar elsewhere = CrashedCars.wreck(X - 0.4f), flying = CrashedCars.tossed(X + 0.5f, 0.7f, 5);
        int last = Integer.MAX_VALUE;
        float highest = 0;
        for (long ms = 0; ms <= 1000; ms += 10) {
            List<float[]> pieces = glass(elsewhere, X, ms);
            assert pieces.size() == glass(flying, X, ms).size() : "whether the wreck stands or flies";
            if (ms == 0) assert pieces.size() == 18 : pieces.size() + " pieces";
            assert pieces.size() <= last && (ms < 910 || pieces.isEmpty()) : pieces.size() + " pieces after " + ms + " ms";
            last = pieces.size();
            for (float[] piece : pieces) {
                float column = piece[0] / CELL - MIDDLE, row = (FLOOR - piece[3]) / CELL, size = (piece[2] - piece[0]) / CELL;
                assert Math.abs(column - Math.rint(column)) < 0.01f && Math.abs(row - Math.rint(row)) < 0.01f && row > -0.01f : "whole cells, above the floor: " + column + ", " + row;
                assert Math.abs(size - (piece[3] - piece[1]) / CELL) < 0.01f && size > 2.9f && size < 5.1f : "a square of " + size;
                assert tones.contains((int) piece[4]) : Integer.toHexString((int) piece[4]);
                if (ms == 0) assert column >= 5 && column <= 36 && row >= 37 && row <= 53 : "from the windscreen: " + column + ", " + row;
                highest = Math.max(highest, row);
            }
        }
        assert highest > 100 && highest < 160 : "up to " + highest + " cells high";
        assert glass(elsewhere, X, -1).isEmpty() : "none before it";
    }

    /** What the act shows at most at once: the wreck in the air with its glass, and the orange car. */
    static void aFrameTakesFewRectangles() {
        int orange = draw(CrashedCars.orange(X), PLAIN).rects.size(), tossed = 0;
        for (int twelfths = 0; twelfths < 12; twelfths++) tossed = Math.max(tossed, draw(CrashedCars.shattered(CrashedCars.tossed(X, 1, twelfths), X, 0), PLAIN).rects.size());
        int driven = Math.max(draw(CrashedCars.withDummy(X), PLAIN).rects.size(), draw(CrashedCars.wreckWithDummy(X, 1, Hair.FLYING), PLAIN).rects.size());
        assert orange <= 1150 && tossed <= 1500 && driven <= 1300 : orange + " for the orange car, " + tossed + " for the wreck in the air, " + driven + " with the dummy at the wheel";
    }

    private static PixelguyTest.Cells scene(SportsCar car, SportsCar other) {
        PixelguyTest.Cells cells = new PixelguyTest.Cells();
        new ShowScene().draw(cells, new ShowFrame.Builder().pose(Pose.NEUTRAL).sportsCar(car).otherCar(other).build(), CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR), 1280, 800);
        return cells;
    }

    /** The scene draws the orange car last, so it passes in front of the yellow one. */
    static void theOtherCarIsInFrontOfAllElse() {
        PixelguyTest.Cells one = scene(CrashedCars.wreck(X), SportsCar.NONE), both = scene(CrashedCars.wreck(X), CrashedCars.orange(X)), alone = draw(CrashedCars.orange(X), PLAIN);
        assert both.calls.size() == one.calls.size() + alone.calls.size() : "the car and nothing else";
        assert both.calls.subList(0, one.calls.size()).equals(one.calls) && both.calls.subList(one.calls.size(), both.calls.size()).equals(alone.calls) : "after all else";
    }

    /** What the weather draws on both cars, frame after frame, is what it draws on each alone: no drop or stone goes over to the other. */
    static void theWeatherOnOneCarLeavesTheOtherAlone() {
        for (Weather weather : new Weather[] {Weather.POURING, Weather.HAIL, Weather.SNOW, Weather.FOG}) {
            AllTraces ofBoth = new AllTraces(), ofOne = new AllTraces(), ofOther = new AllTraces();
            SportsCarRenderer one = new SportsCarRenderer(SpriteSurface.Kind.SPORTS_CAR), other = new SportsCarRenderer(SpriteSurface.Kind.OTHER_CAR);
            int seen = 0;
            for (float seconds = 10; seconds < 20; seconds += 0.04f) {
                ShowFrame frame = new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(weather).sun(SunPosition.TYPICAL_DAY).seconds(seconds).build();
                one.draw(new CasitaRendererTest.Recorder(), CrashedCars.wreck(X), FIT, PLAIN);
                other.draw(new CasitaRendererTest.Recorder(), CrashedCars.orange(X + 0.5f), FIT, PLAIN);
                List<String> both = left(ofBoth, frame, one.surface(), other.surface()), alone = left(ofOne, frame, one.surface());
                alone.addAll(left(ofOther, frame, other.surface()));
                assert both.equals(alone) : weather + " at " + seconds;
                seen += both.size();
            }
            assert seen > 500 : weather + " leaves " + seen + " marks";
        }
    }

    /** What the weather leaves on these, one after the other. */
    private static List<String> left(AllTraces traces, ShowFrame frame, SpriteSurface... surfaces) {
        Marks marks = new Marks(1280, 800);
        if (traces.prepare(frame, DrawnSprite.sky(frame))) for (SpriteSurface surface : surfaces) traces.onSprite(marks, frame, surface);
        return marks.all.stream().map(Marks.Mark::toString).collect(Collectors.toList());
    }

    /** In the rain drops fall to the floor from under the nose of each car, and from nowhere else. */
    static void theWaterRunsToTheNoseOfEach() {
        for (SportsCar car : new SportsCar[] {CrashedCars.wreck(X), CrashedCars.orange(X)}) {
            AllTraces traces = new AllTraces();
            SportsCarRenderer renderer = new SportsCarRenderer(SpriteSurface.Kind.OTHER_CAR);
            int[] box = box(cells(car));
            int fell = 0;
            for (float seconds = 10; seconds < 25; seconds += 0.02f) {
                ShowFrame frame = new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(Weather.POURING).sun(SunPosition.TYPICAL_DAY).seconds(seconds).build();
                renderer.draw(new CasitaRendererTest.Recorder(), car, FIT, PLAIN);
                Marks marks = new Marks(1280, 800);
                if (traces.prepare(frame, DrawnSprite.sky(frame))) traces.onSprite(marks, frame, renderer.surface());
                for (Marks.Mark drop : marks.all) {
                    if ((FLOOR - drop.y) / CELL > 6) continue;
                    fell++;
                    float column = drop.x / CELL - MIDDLE, fromTheNose = car.crash().isOrange() ? column - box[0] : box[1] + 1 - column;
                    assert fromTheNose > 0 && fromTheNose < 6 : car + ": a drop falls " + fromTheNose + " cells behind its nose";
                }
            }
            assert fell > 5 : car + ": " + fell + " drops near the floor";
        }
    }

    private static int highest(Map<Long, Integer> cells, int column) {
        int highest = -1;
        for (long at : cells.keySet()) if (column(at) == column) highest = Math.max(highest, row(at));
        return highest;
    }
}
