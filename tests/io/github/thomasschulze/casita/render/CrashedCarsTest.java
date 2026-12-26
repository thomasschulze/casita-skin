// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.PixelguyTest.column;
import static io.github.thomasschulze.casita.render.PixelguyTest.key;
import static io.github.thomasschulze.casita.render.PixelguyTest.row;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.CrashedCars;
import io.github.thomasschulze.casita.animation.Pixelguy.Hair;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SportsCar;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import io.github.thomasschulze.casita.animation.Wetness;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

/** How the cars of the crash test are drawn: the orange one, the yellow one with the dummy at the wheel, the wreck on its wheels and in the air, and its glass. */
public final class CrashedCarsTest {
    /** No light, so that each color tells what it belongs to. */
    private static final PropLight PLAIN = PixelguyTest.PLAIN;
    private static final FigureFit FIT = PixelguyClimbTest.FIT;
    private static final float CELL = PixelguyGrid.cell(FIT), FLOOR = PixelguyGrid.floor(FIT);
    private static final PropLight SUNSET = SportsCarTest.SUNSET;
    /** Where the cars stand in most tests, in house widths, and the column of the screen's grid on whose left edge their middle lies there. */
    private static final float X = -0.3f;
    private static final int MIDDLE = PixelguyGrid.column(FIT, X);

    public static void main(String[] args) {
        theOrangeCarIsTheOtherOneFacingLeft();
        itsWheelsAreABlur();
        aLowSunGildsTheOrangeCarAsTheOtherOne();
        theDummyDrivesInHisSuitWhereItWouldBeWhite();
        theWreckIsTheCarWithAShorterNoseAndADarkWindow();
        theDummysHeadRisesInTheWindow();
        turnedByAQuarterItIsTheSamePictureTurned();
        inTheAirItTurnsCounterclockwiseAboutItsMiddle();
        hoppingItIsTheWreckHigherUp();
        theWeatherFindsTheCarAsItIsDrawnButNothingInTheAir();
        theGoldLiesOnTheTossedWreckAsOnTheStandingOne();
        theGlassBurstsOutFallsToTheFloorAndIsGone();
        aLowSunGildsTheGlass();
        aFrameTakesFewRectangles();
        theOtherCarIsInFrontOfAllElse();
        theWeatherOnOneCarLeavesTheOtherAlone();
        theSceneLaysTheWeatherOnBothCars();
        theWaterRunsToTheNoseOfEach();
        whatHasLetGoOfTheCarFallsOnAsItIsThrown();
        noDropBeginsBelowTheNoseAsTheWreckLands();
        theWeatherComesBackSlowlyOnTheLandedWreck();
        noRunBeginsHalfwayAlongTheLandedWreck();
        noBurstBeginsHalfwayOnTheLandedWreck();
        noFlakeBeginsHalfwayDownToTheLandedWreck();
        System.out.println("CrashedCarsTest passed");
    }

    private static PixelguyTest.Cells draw(SportsCar car, PropLight light) { return SportsCarTest.draw(car, FIT, light); }

    /** The color of each of the car's cells, by its column from the car's middle and its row from the floor up. */
    private static Map<Long, Integer> cells(SportsCar car) { return cells(car, PLAIN); }

    private static Map<Long, Integer> cells(SportsCar car, PropLight light) {
        Map<Long, Integer> cells = new HashMap<>();
        draw(car, light).grid(CELL, FLOOR).forEach((at, color) -> cells.put(key(column(at) - MIDDLE, row(at)), color));
        return cells;
    }

    /** Whether the windows of the yellow car, whole or a wreck, may show a cell. */
    private static boolean inTheWindow(int column, int row) { return column >= -24 && column < 36 && row >= 37 && row < 54; }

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

    /** It races through, so its wheels show no holes: they are the spinning ones of the yellow car, not its rolling ones. */
    static void itsWheelsAreABlur() {
        Map<Long, Integer> orange = cells(CrashedCars.orange(X)), rolling = cells(CrashedCars.whole(X)), spinning = cells(CrashedCars.racing(X));
        int differ = 0;
        for (Map.Entry<Long, Integer> cell : spinning.entrySet()) {
            if (cell.getValue().equals(rolling.get(cell.getKey()))) continue;
            differ++;
            assert cell.getValue().equals(orange.get(key(-1 - column(cell.getKey()), row(cell.getKey())))) : "a wheel that rolls, at " + column(cell.getKey()) + ", " + row(cell.getKey());
        }
        assert differ > 50 : "the two differ in " + differ + " cells";
    }

    /** At sunset it is the mirror image of the yellow car in a mirrored light: what has the same color on both takes the same gold, from the nose to the tail. */
    static void aLowSunGildsTheOrangeCarAsTheOtherOne() {
        for (PropLight light : new PropLight[] {SUNSET, SUNSET.onMirrored()}) {
            Map<Long, Integer> orange = cells(CrashedCars.orange(X)), yellow = cells(CrashedCars.racing(X)), orangeGold = cells(CrashedCars.orange(X), light), yellowGold = cells(CrashedCars.racing(X), light.onMirrored());
            int seen = 0, first = Integer.MAX_VALUE, last = Integer.MIN_VALUE;
            for (Map.Entry<Long, Integer> cell : yellow.entrySet()) {
                long there = key(-1 - column(cell.getKey()), row(cell.getKey()));
                if (Colors.luminance(cell.getValue()) < 0.3f || !cell.getValue().equals(orange.get(there))) continue;
                seen++;
                first = Math.min(first, column(there));
                last = Math.max(last, column(there));
                int apart = SkyGradientTest.apart(orangeGold.get(there), yellowGold.get(cell.getKey()));
                assert apart <= 3 : "another gold, by " + apart + " levels, at " + column(there) + ", " + row(there);
            }
            assert seen > 200 && first < -60 && last > 60 : "looked at " + seen + " from " + first + " to " + last;
        }
    }

    /** With the dummy at the wheel, the cells that are Pixelguy's white hood are his suit's orange, and his still head is in the window. */
    static void theDummyDrivesInHisSuitWhereItWouldBeWhite() {
        Map<Long, Integer> his = cells(CrashedCars.whole(X)), dummys = cells(CrashedCars.withDummy(X));
        int hood = 0, head = 0;
        for (Map.Entry<Long, Integer> cell : his.entrySet()) {
            int column = column(cell.getKey()), row = row(cell.getKey()), now = dummys.get(cell.getKey());
            if (!inTheWindow(column, row)) assert now == cell.getValue() : "nothing else of the car changes: " + column + ", " + row;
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
                assert inTheWindow(column, row) : "in the window: " + column + ", " + row;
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
            renderer.draw(new CasitaRendererTest.Recorder(), car, FIT, PLAIN, Edges.NONE);
            SpriteSurface surface = renderer.surface();
            assert surface.showing() && surface.kind() == SpriteSurface.Kind.OTHER_CAR && surface.mirrored() == car.crash().isOrange() : car;
            for (int column = surface.first(); column <= surface.last(); column++) {
                int at = surface.columnAt(surface.x(column)), onScreen = Math.round(surface.x(at) / CELL) - MIDDLE;
                int top = Math.round((FLOOR - surface.y(surface.topAt(column))) / CELL) - 1;
                assert top == highest(cells, onScreen) : car + ": column " + onScreen + " ends at " + highest(cells, onScreen) + ", for the weather at " + top;
            }
            assert Math.round(surface.x(surface.first()) / CELL) - MIDDLE == box[0] && Math.round(surface.x(surface.last()) / CELL) - MIDDLE == box[1] : car;
            assert Math.round((FLOOR - surface.y(surface.ground())) / CELL) == 0 : "what falls off it falls to the floor";
            renderer.draw(new CasitaRendererTest.Recorder(), CrashedCars.tossed(X, 0.1f, 0), FIT, PLAIN, Edges.NONE);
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
    private static List<float[]> glass(SportsCar car, float x, long ms) { return glass(car, x, ms, PLAIN); }

    private static List<float[]> glass(SportsCar car, float x, long ms, PropLight light) {
        List<float[]> all = draw(CrashedCars.shattered(car, x, ms), light).rects;
        return all.subList(draw(car, light).rects.size(), all.size());
    }

    /** Too small for sides, each piece takes the low sun's gold as a whole, as the sparkles do; by day none. */
    static void aLowSunGildsTheGlass() {
        SportsCar wreck = CrashedCars.wreck(X);
        for (PropLight light : new PropLight[] {SUNSET, PropLight.of(SportsCarTest.STYLE, HouseLight.TOP_RIGHT)}) {
            List<float[]> plain = glass(wreck, X, 200), lit = glass(wreck, X, 200, light);
            assert plain.size() == lit.size() && !lit.isEmpty() : lit.size() + " pieces";
            for (int i = 0; i < lit.size(); i++) {
                int tinted = light.lit((int) plain.get(i)[4]), now = (int) lit.get(i)[4];
                assert now == light.gildedWhole(tinted) && (now != tinted) == light.gilds() : Integer.toHexString(tinted) + " to " + Integer.toHexString(now);
            }
        }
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

    private static PixelguyTest.Cells scene(SportsCar car, SportsCar other) { return SportsCarTest.scene(car, other, CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR)); }

    /** The scene draws the orange car last, so it passes in front of the yellow one, whether that stands or flies. */
    static void theOtherCarIsInFrontOfAllElse() {
        PixelguyTest.Cells alone = draw(CrashedCars.orange(X), PLAIN);
        for (SportsCar yellow : new SportsCar[] {CrashedCars.wreck(X), CrashedCars.tossed(X, 0.2f, 2)}) {
            PixelguyTest.Cells one = scene(yellow, SportsCar.NONE), both = scene(yellow, CrashedCars.orange(X));
            assert both.calls.size() == one.calls.size() + alone.calls.size() : "the car and nothing else";
            assert both.calls.subList(0, one.calls.size()).equals(one.calls) && both.calls.subList(one.calls.size(), both.calls.size()).equals(alone.calls) : "after all else";
        }
    }

    /** What the weather draws on both cars, frame after frame, is what it draws on each alone: no drop or stone goes over to the other. */
    static void theWeatherOnOneCarLeavesTheOtherAlone() {
        for (Weather weather : new Weather[] {Weather.POURING, Weather.HAIL, Weather.SNOW, Weather.FOG}) {
            AllTraces ofBoth = new AllTraces(), ofOne = new AllTraces(), ofOther = new AllTraces();
            SportsCarRenderer one = new SportsCarRenderer(SpriteSurface.Kind.SPORTS_CAR), other = new SportsCarRenderer(SpriteSurface.Kind.OTHER_CAR);
            int seen = 0;
            for (float seconds = 10; seconds < 20; seconds += 0.04f) {
                ShowFrame frame = frame(weather, seconds);
                one.draw(new CasitaRendererTest.Recorder(), CrashedCars.wreck(X), FIT, PLAIN, Edges.NONE);
                other.draw(new CasitaRendererTest.Recorder(), CrashedCars.orange(X + 0.5f), FIT, PLAIN, Edges.NONE);
                List<String> both = named(left(ofBoth, frame, one.surface(), other.surface())), alone = named(left(ofOne, frame, one.surface()));
                alone.addAll(named(left(ofOther, frame, other.surface())));
                assert both.equals(alone) : weather + " at " + seconds;
                seen += both.size();
            }
            assert seen > 500 : weather + " leaves " + seen + " marks";
        }
    }

    /** The scene has the weather leave its traces on both cars at once, and on each what it leaves there when the other one is not in the picture. */
    static void theSceneLaysTheWeatherOnBothCars() {
        for (Weather weather : new Weather[] {Weather.POURING, Weather.HAIL}) {
            ShowScene empty = new ShowScene(), withOne = new ShowScene(), withOther = new ShowScene(), withBoth = new ShowScene();
            SportsCar one = CrashedCars.wreck(X), other = CrashedCars.orange(X + 0.5f);
            int onOne = 0, onOther = 0;
            for (float seconds = 10; seconds < 16; seconds += 0.04f) {
                List<String> none = traces(empty, weather, seconds, SportsCar.NONE, SportsCar.NONE), both = traces(withBoth, weather, seconds, one, other);
                List<String> ofOne = traces(withOne, weather, seconds, one, SportsCar.NONE), ofOther = traces(withOther, weather, seconds, SportsCar.NONE, other);
                onOne += ofOne.size() - none.size();
                onOther += ofOther.size() - none.size();
                both.addAll(none);
                ofOne.addAll(ofOther);
                Collections.sort(both);
                Collections.sort(ofOne);
                assert both.equals(ofOne) : weather + " at " + seconds;
            }
            assert onOne > 200 && onOther > 200 : weather + " leaves " + onOne + " marks on the yellow car and " + onOther + " on the orange one";
        }
    }

    /** The marks that the weather leaves in the whole scene with these two cars, which are all that is drawn in shapes. */
    private static List<String> traces(ShowScene scene, Weather weather, float seconds, SportsCar car, SportsCar other) {
        Marks marks = new Marks(1280, 800);
        ShowFrame frame = new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(weather).sun(SunPosition.TYPICAL_DAY).seconds(seconds).sportsCar(car).otherCar(other).build();
        scene.draw(marks, frame, SportsCarTest.STYLE, 1280, 800);
        return named(marks.of("shape"));
    }

    /** The yellow {@code car} for the weather to land on. It is good for every frame that shows the car like this, as the weather only reads it. */
    private static SpriteSurface surface(SportsCar car) {
        SportsCarRenderer renderer = new SportsCarRenderer(SpriteSurface.Kind.SPORTS_CAR);
        renderer.draw(new CasitaRendererTest.Recorder(), car, FIT, PLAIN, Edges.NONE);
        // It looks at its cells only when asked whether any shows, and tells their columns and rows only after that.
        renderer.surface().showing();
        return renderer.surface();
    }

    /** What the weather leaves on these, one after the other. */
    private static List<Marks.Mark> left(AllTraces traces, ShowFrame frame, SpriteSurface... surfaces) {
        Marks marks = new Marks(1280, 800);
        if (traces.prepare(frame, DrawnSprite.sky(frame))) for (SpriteSurface surface : surfaces) traces.onSprite(marks, frame, surface);
        return marks.all;
    }

    private static List<String> named(List<Marks.Mark> marks) { return marks.stream().map(Marks.Mark::toString).collect(Collectors.toList()); }

    private static ShowFrame frame(Weather weather, float seconds) { return new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(weather).sun(SunPosition.TYPICAL_DAY).seconds(seconds).build(); }

    /** In the rain drops fall to the floor from under the nose of each car, and from nowhere else. */
    static void theWaterRunsToTheNoseOfEach() {
        for (SportsCar car : new SportsCar[] {CrashedCars.wreck(X), CrashedCars.orange(X)}) {
            AllTraces traces = new AllTraces();
            SportsCarRenderer renderer = new SportsCarRenderer(SpriteSurface.Kind.OTHER_CAR);
            int[] box = box(cells(car));
            int fell = 0;
            for (float seconds = 10; seconds < 25; seconds += 0.02f) {
                ShowFrame frame = frame(Weather.POURING, seconds);
                renderer.draw(new CasitaRendererTest.Recorder(), car, FIT, PLAIN, Edges.NONE);
                for (Marks.Mark drop : left(traces, frame, renderer.surface())) {
                    if ((FLOOR - drop.y) / CELL > 6) continue;
                    fell++;
                    float column = drop.x / CELL - MIDDLE, fromTheNose = car.crash().isOrange() ? column - box[0] : box[1] + 1 - column;
                    assert fromTheNose > 0 && fromTheNose < 6 : car + ": a drop falls " + fromTheNose + " cells behind its nose";
                }
            }
            assert fell > 5 : car + ": " + fell + " drops near the floor";
        }
    }

    /**
     * As the wreck is thrown, the drops and stones that have let go of it fall on just where they fall off one that stays, and all else is
     * gone: those still on their way to it, those that burst or run on it. None is new until all are gone.
     */
    static void whatHasLetGoOfTheCarFallsOnAsItIsThrown() {
        for (Weather weather : new Weather[] {Weather.POURING, Weather.HAIL}) {
            int fell = 0;
            for (int go = 0; go < 160; go++) {
                float throwsAt = 11 + 0.113f * go;
                AllTraces thrown = new AllTraces(), stays = new AllTraces();
                SportsCarRenderer car = new SportsCarRenderer(SpriteSurface.Kind.SPORTS_CAR), other = new SportsCarRenderer(SpriteSurface.Kind.SPORTS_CAR);
                List<Marks.Mark> before = new ArrayList<>(), last = new ArrayList<>();
                for (int i = -50; i < 60; i++) {
                    ShowFrame frame = frame(weather, throwsAt + 0.02f * i);
                    SportsCar flies = i < 0 ? CrashedCars.wreck(X) : CrashedCars.tossed(X + 0.02f * i, 0.03f * i, i / 5);
                    car.draw(new CasitaRendererTest.Recorder(), flies, FIT, PLAIN, Edges.NONE);
                    other.draw(new CasitaRendererTest.Recorder(), CrashedCars.wreck(X), FIT, PLAIN, Edges.NONE);
                    SpriteSurface standing = other.surface();
                    List<Marks.Mark> now = left(thrown, frame, car.surface()), there = left(stays, frame, standing);
                    String at = weather + ", thrown at " + throwsAt + ", " + 0.02f * i + " s later: ";
                    if (i < 0) assert named(now).equals(named(there)) : at + "the same car";
                    if (i == 0) {
                        for (Marks.Mark mark : there) {
                            // Of the four shapes of a stone one is as tall as that.
                            if (weather == Weather.HAIL && mark.tall() < 3.9f * CELL) continue;
                            // A stone comes down at 9 cells a frame and hops off at 1, up to 3 cells high; a drop that has let go is under the nose.
                            float under = (mark.top - standing.y(standing.underAt(standing.last() - 3))) / CELL, over = (standing.y(standing.topAt(standing.columnAt(mark.x))) - mark.bottom) / CELL;
                            boolean letGo = weather == Weather.HAIL ? among(before, mark, 3) : under > 0.5f, onIt = weather == Weather.HAIL ? !letGo && over > 6 : under < -0.5f;
                            if (letGo) assert named(now).contains(mark.toString()) : at + "gone with the car: " + mark;
                            if (onIt) assert !named(now).contains(mark.toString()) : at + "left of the car itself: " + mark;
                        }
                        fell += now.size();
                    }
                    if (i > 0) for (Marks.Mark mark : now) assert among(last, mark, 11) : at + "a new one: " + mark;
                    if (i > 45) assert now.isEmpty() : at + now;
                    before = there;
                    last = now;
                }
            }
            assert fell > 10 : weather + ": " + fell + " fell on";
        }
    }

    /** A drop falls only if it was seen to let go of the nose, so none is halfway down as the wreck lands; the next ones fall as ever. */
    static void noDropBeginsBelowTheNoseAsTheWreckLands() {
        SpriteSurface thrown = surface(CrashedCars.tossed(X, 0.1f, 0)), wreck = surface(CrashedCars.wreck(X));
        int nose = wreck.last() - 3, fell = 0;
        for (int go = 0; go < 160; go++) {
            float landsAt = 11 + 0.113f * go;
            AllTraces traces = new AllTraces();
            List<Marks.Mark> last = new ArrayList<>();
            for (int i = -70; i < 250; i++) {
                List<Marks.Mark> now = left(traces, frame(Weather.POURING, landsAt + 0.02f * i), i < 0 ? thrown : wreck);
                if (i >= 0) {
                    for (Marks.Mark mark : now) {
                        if (Math.abs(mark.left - wreck.x(nose)) > 0.5f * CELL || mark.top < wreck.y(wreck.underAt(nose)) + 1.5f * CELL) continue;
                        fell++;
                        assert among(last, mark, 11) : "landed at " + landsAt + ", " + 0.02f * i + " s later a drop begins in the air: " + mark;
                    }
                }
                last = now;
            }
        }
        assert fell > 1000 : fell + " seen to fall";
    }

    /** In the act the wreck comes down bare, and what the weather leaves gathers on it again: a little by the time the dummy turns up, more as he drives off. */
    static void theWeatherComesBackSlowlyOnTheLandedWreck() {
        List<SpriteSurface> car = thrownInTheAct();
        int landed = landing(car);
        for (Weather weather : new Weather[] {Weather.SNOW, Weather.SLEET, Weather.POURING, Weather.FOG}) {
            int before = 0, first = 0, soon = 0, later = 0;
            for (int clock = 0; clock < 40; clock++) {
                AllTraces traces = new AllTraces();
                for (int i = 0; i < car.size(); i++) {
                    int marks = left(traces, frame(weather, 10 + 1.37f * clock + 0.02f * i), car.get(i)).size();
                    if (i == 0) before += marks;
                    if (i == landed) first += marks;
                    if (i == landed + 40) soon += marks;
                    if (i == landed + 90) later += marks;
                }
            }
            String seen = weather + ": " + before + " marks before it is thrown, " + first + " as it lands, " + soon + " and " + later + " after 0.8 and 1.8 seconds";
            assert before > 200 && first <= 0.1f * before : seen;
            assert soon > first && soon < 0.5f * before && later > soon && later > 0.2f * before : seen;
        }
    }

    /** The yellow car in the act, every 20 ms from just before it is thrown until 1.8 seconds after it has landed. */
    private static List<SpriteSurface> thrownInTheAct() {
        List<ShowFrame> act = new ActStage(Act.PIXELGUY_CRASH_TEST, new Random(3), 20).actFrames();
        int tossed = 0;
        while (!act.get(tossed).sportsCar().crash().isInTheAir()) tossed++;
        int landed = tossed;
        while (act.get(landed).sportsCar().crash().isInTheAir()) landed++;
        List<SpriteSurface> car = new ArrayList<>();
        for (int i = tossed - 1; i <= landed + 90; i++) car.add(surface(act.get(i).sportsCar()));
        return car;
    }

    /** Which of those is the first that is down again. */
    private static int landing(List<SpriteSurface> car) {
        int landed = 1;
        while (car.get(landed).gone()) landed++;
        return landed;
    }

    /**
     * More and more drops burst on the landed wreck, and none turns up halfway through: a burst keeps its cells for 0.07 seconds, so any that show now, and
     * just before on a wreck that carries all there is, showed just before on this one too.
     */
    static void noBurstBeginsHalfwayOnTheLandedWreck() {
        List<SpriteSurface> car = thrownInTheAct(), full = thrownInTheAct();
        int landed = landing(car);
        for (SpriteSurface wreck : full) wreck.carry(1);
        for (Weather weather : new Weather[] {Weather.SLEET, Weather.RAIN, Weather.POURING, Weather.STORM}) {
            int seen = 0;
            for (int clock = 0; clock < 40; clock++) {
                RainOnSprites rain = new RainOnSprites(), onFull = new RainOnSprites();
                Set<String> last = new HashSet<>(), lastOnFull = new HashSet<>();
                for (int i = landed; i < car.size(); i++) {
                    float seconds = 10 + 1.37f * clock + 0.02f * i;
                    Set<String> now = bursts(rain, frame(weather, seconds), car.get(i));
                    for (String mark : now) {
                        if (!lastOnFull.contains(mark)) continue;
                        seen++;
                        assert last.contains(mark) : weather + " at " + seconds + ", " + 0.02f * (i - landed) + " s after the landing a burst begins halfway: " + mark;
                    }
                    last = now;
                    lastOnFull = bursts(onFull, frame(weather, seconds), full.get(i));
                }
            }
            assert seen > 500 : weather + ": " + seen + " cells that stay";
        }
    }

    /** The small cells of what bursts on this in the {@code rain}, which each burst has and no drop on its way down. */
    private static Set<String> bursts(RainOnSprites rain, ShowFrame frame, SpriteSurface surface) {
        Marks marks = new Marks(1280, 800);
        SteppedSky sky = DrawnSprite.sky(frame);
        rain.draw(marks, surface, false, frame.seconds(), frame.wetness(), sky.look().rainfall, new WaterLook());
        return marks.all.stream().filter(mark -> mark.wide() < 1.5f * CELL).map(Marks.Mark::toString).collect(Collectors.toSet());
    }

    /** A flake that settles on the landed wreck is seen all the way down, some 34 cells: none that was on its way as the wreck landed turns up lower. */
    static void noFlakeBeginsHalfwayDownToTheLandedWreck() {
        List<SpriteSurface> car = thrownInTheAct();
        int landed = landing(car), seen = 0;
        for (int clock = 0; clock < 40; clock++) {
            AllTraces traces = new AllTraces();
            List<Marks.Mark> last = new ArrayList<>();
            for (int i = 0; i < car.size(); i++) {
                SpriteSurface wreck = car.get(i);
                float seconds = 10 + 1.37f * clock + 0.02f * i;
                List<Marks.Mark> now = left(traces, frame(Weather.SNOW, seconds), wreck);
                for (Marks.Mark flake : now) {
                    // What lies on the car is no higher than its roof.
                    if (i < landed || flake.bottom > wreck.y(wreck.highest()) - CELL) continue;
                    seen++;
                    float above = (wreck.y(wreck.topAt(wreck.columnAt(flake.left))) - flake.top) / CELL;
                    assert above > 28 || among(last, flake, 4) : "at " + seconds + ", " + 0.02f * (i - landed) + " s after the landing a flake begins " + above + " cells above the car: " + flake;
                }
                last = now;
            }
        }
        assert seen > 500 : seen + " times a flake";
    }

    /** Water runs along the car from its roof, so none is halfway down the bonnet as the wreck lands: each bead was near by just before, or is where the runs start. */
    static void noRunBeginsHalfwayAlongTheLandedWreck() {
        SpriteSurface thrown = surface(CrashedCars.tossed(X, 0.1f, 0)), wreck = surface(CrashedCars.wreck(X));
        int roof = wreck.first(), nose = wreck.last() - 3, seen = 0;
        while (wreck.topAt(roof) != wreck.highest()) roof++;
        for (int go = 0; go < 160; go++) {
            float landsAt = 11 + 0.113f * go;
            AllTraces traces = new AllTraces();
            List<Marks.Mark> last = new ArrayList<>();
            for (int i = -70; i < 250; i++) {
                // After the rain the water still runs, but nothing bursts on the car any more.
                float seconds = landsAt + 0.02f * i;
                List<Marks.Mark> now = left(traces, wetFrame(seconds), i < 0 ? thrown : wreck);
                if (i >= 0) {
                    for (Marks.Mark bead : now) {
                        if (bead.top >= wreck.y(wreck.underAt(nose))) continue;
                        seen++;
                        float way = (wreck.columnAt(bead.left) - roof) / (float) (nose - roof);
                        assert way <= 0.37f || among(last, bead, 11) : "landed at " + landsAt + ", " + 0.02f * i + " s later a run begins at " + way + " of its way: " + bead;
                    }
                }
                last = now;
            }
        }
        assert seen > 10_000 : seen + " beads";
    }

    /** Wet from pouring rain that is over. */
    private static ShowFrame wetFrame(float seconds) {
        return new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(Weather.SUNNY).sun(SunPosition.TYPICAL_DAY).seconds(seconds).wetness(Wetness.settled(Weather.POURING, seconds)).build();
    }

    /** Whether one of the {@code marks} is within so many cells of this one. */
    private static boolean among(List<Marks.Mark> marks, Marks.Mark mark, float cells) {
        for (Marks.Mark other : marks) if (Math.hypot(other.x - mark.x, other.y - mark.y) <= cells * CELL) return true;
        return false;
    }

    private static int highest(Map<Long, Integer> cells, int column) {
        int highest = -1;
        for (long at : cells.keySet()) if (column(at) == column) highest = Math.max(highest, row(at));
        return highest;
    }
}
