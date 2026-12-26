// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.CarCrash.Driver;
import io.github.thomasschulze.casita.animation.Pixelguy;
import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import io.github.thomasschulze.casita.animation.RoofLine;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SportsCar;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

/** Pixelguy does a crash test: the two cars, the dummy and the house meet where they are drawn, and have the room on every usual screen. */
public final class PixelguyCrashTestTest {
    private static final int STEP_MS = 10;
    /** As many rectangles as both cars and he may take in a frame. */
    private static final int MOST_RECTANGLES = 3300;
    private static final FigureFit FIT = PixelguyClimbTest.FIT;
    private static final float CELL = PixelguyGrid.cell(FIT), FLOOR = PixelguyGrid.floor(FIT);
    private static final List<List<ShowFrame>> SHOWS = shows();

    public static void main(String[] args) {
        theCarsNoseMeetsTheWallAndStaysAtIt();
        theDummyFliesOutOfTheCarAndOverTheRoof();
        theOrangeNoseGoesUnderTheWreckAndTheWreckComesDownOnTheDummy();
        theDummyIsOnEveryScreen();
        theYellowCarsWindowIsWholeAsTheDummyFliesOutAndTurnsUp();
        bothCarsComeFromAndGoBeyondEveryScreen();
        theFaceIsClearButForMoments();
        aFrameTakesFewRectangles();
        System.out.println("PixelguyCrashTestTest passed");
    }

    private static List<List<ShowFrame>> shows() {
        List<List<ShowFrame>> shows = new ArrayList<>();
        for (int seed = 0; seed < 8; seed++) shows.add(new ActStage(Act.PIXELGUY_CRASH_TEST, new Random(seed), STEP_MS).actFrames());
        return shows;
    }

    private static PixelguyTest.Cells draw(SportsCar car, FigureFit fit) { return SportsCarTest.draw(car, fit, PixelguyTest.PLAIN); }

    /** The columns, from the house's resting middle, and the rows, from the floor up, of the cells drawn. */
    private static Set<Long> cells(PixelguyTest.Cells drawn) { return drawn.grid(CELL, FLOOR).keySet(); }

    /** How far {@code x} on the screen is from the house's resting middle, in cells. */
    private static float cellsFromMiddle(float x) { return (x - FIT.centerX()) / CELL; }

    /** Where the nose of the yellow car ends, in cells from the house's resting middle: on the surface for the weather, to which its flying glass does not belong. */
    private static float noseOf(SportsCar car) {
        SportsCarRenderer renderer = new SportsCarRenderer(SpriteSurface.Kind.SPORTS_CAR);
        renderer.draw(new CasitaRendererTest.Recorder(), car, FIT, PixelguyTest.PLAIN, Edges.NONE);
        assert renderer.surface().showing() : "on its wheels: " + car;
        return cellsFromMiddle(renderer.surface().x(renderer.surface().last() + 1));
    }

    /** How far the wall is behind the car's nose, in cells: more than 0 where the car is before the house. */
    private static float overTheWall(ShowFrame frame) {
        BodyFrame house = new BodyFrame(frame.pose(), 0, 0, 1);
        float wall = Math.min(house.sceneX(-CasitaGeometry.HALF_WIDTH, 0.05f), house.sceneX(-CasitaGeometry.HALF_WIDTH, 0.1f)) * Pixelguy.CELLS_PER_HOUSE;
        return noseOf(frame.sportsCar()) - wall;
    }

    /** The car does not touch the house before the crash; from then on until it is thrown its nose is at the wall, however that gives and springs back. */
    static void theCarsNoseMeetsTheWallAndStaysAtIt() {
        for (List<ShowFrame> show : SHOWS) {
            int before = 0, since = 0;
            for (ShowFrame frame : show) {
                if (frame.sportsCar().crash().isInTheAir()) break;
                float over = overTheWall(frame);
                if (frame.sportsCar().crash().isWrecked()) {
                    since += STEP_MS;
                    if (since < 700) assert Math.abs(over) < 3 : since + " ms after the crash its nose is " + over + " cells before the house at " + frame.sportsCar();
                    else assert Math.abs(over) < 8 : "it rests beside the leaning house: " + over;
                } else {
                    before += STEP_MS;
                    assert over < 0 : "before the crash its nose is " + over + " cells before the house";
                }
            }
            assert before > 1000 && since > 5000 : before + ", " + since;
        }
    }

    /** He starts with his feet in the window, his head above it, and is clear of the roof until he is well past its tip; beside the wall he comes down. */
    static void theDummyFliesOutOfTheCarAndOverTheRoof() {
        for (List<ShowFrame> show : SHOWS) {
            List<ShowFrame> flight = show.stream().filter(frame -> frame.pixelguy().showing() && frame.pixelguy().move() == Move.DUMMY_FLY).collect(Collectors.toList());
            assert flight.size() == 1400 / STEP_MS : flight.size() + " frames";
            ShowFrame first = flight.get(0), last = flight.get(flight.size() - 1);
            PixelguyTest.Cells out = PixelguyClimbTest.drawnIn(first);
            float car = first.sportsCar().x() * Pixelguy.CELLS_PER_HOUSE, feet = (FLOOR - out.bottom()) / CELL;
            assert cellsFromMiddle(out.left()) > car - 40 && cellsFromMiddle(out.right()) < car + 50 && feet > 37 && feet < 54 : "out of the car's window, his feet " + feet + " cells up";
            for (ShowFrame frame : flight) {
                if (frame.pixelguy().x() > 0.25f) break;
                BodyFrame house = new BodyFrame(frame.pose(), FIT.centerX(), FIT.centerY(), FIT.houseWidth());
                for (float[] rect : PixelguyClimbTest.drawnIn(frame).rects) {
                    float x = (rect[2] - FIT.centerX()) / FIT.houseWidth(), up = CasitaGeometry.FLOOR_Y - (rect[3] - FIT.centerY()) / FIT.houseWidth();
                    float wall = house.sceneX(-RoofLine.EAVE_X, Math.max(0, Math.min(up, RoofLine.EAVE))), resting = x - house.roofShiftX(x);
                    assert x < wall || up > RoofLine.heightAt(resting) - house.roofShiftY(resting) : "before the house at " + frame.pixelguy() + ": " + x + ", " + up;
                }
            }
            BodyFrame house = new BodyFrame(last.pose(), FIT.centerX(), FIT.centerY(), FIT.houseWidth());
            assert PixelguyClimbTest.drawnIn(last).left() > FIT.centerX() + (house.sceneX(CasitaGeometry.HALF_WIDTH, 0.1f) - 0.04f) * FIT.houseWidth() : "beside the right wall: " + last.pixelguy();
        }
    }

    /** As the orange car throws the wreck, its low nose is under the wreck's. The dummy is gone only as the wreck stands on its wheels over him and hides nearly all of him. */
    static void theOrangeNoseGoesUnderTheWreckAndTheWreckComesDownOnTheDummy() {
        for (List<ShowFrame> show : SHOWS) {
            int seen = 0;
            for (int i = 1; i < show.size(); i++) {
                ShowFrame before = show.get(i - 1), now = show.get(i);
                if (now.sportsCar().crash().isInTheAir() && !before.sportsCar().crash().isInTheAir()) {
                    float under = noseOf(before.sportsCar()) - cellsFromMiddle(draw(now.otherCar(), FIT).left());
                    assert under > 18 && under < 28 : "under it by " + under + " cells";
                    seen++;
                }
                if (before.pixelguy().showing() && !now.pixelguy().showing()) {
                    Set<Long> dummy = cells(PixelguyClimbTest.drawnIn(before)), wreck = cells(draw(now.sportsCar(), FIT));
                    long hidden = dummy.stream().filter(wreck::contains).count();
                    assert before.sportsCar().crash().isInTheAir() && !now.sportsCar().crash().isInTheAir() && hidden > 0.85f * dummy.size() : "it hides " + hidden + " of his " + dummy.size() + " cells";
                    seen++;
                }
            }
            assert seen == 2 : "both happen: " + seen;
        }
    }

    /** Once he is out of the car, all of him is on every usual screen, swayed either way, over the roof and to where he is buried. */
    static void theDummyIsOnEveryScreen() { PixelguyClimbTest.fitsEveryScreen(SHOWS.get(0), frame -> frame.pixelguy().showing() && frame.pixelguy().x() > -0.7f); }

    /** On narrow screens the yellow car is not all in the picture, but its whole window is as the dummy flies out of it and from when he turns up there again until he drives off. */
    static void theYellowCarsWindowIsWholeAsTheDummyFliesOutAndTurnsUp() {
        List<ShowFrame> show = SHOWS.get(0), windows = new ArrayList<>();
        boolean flew = false;
        float standsAt = Float.NaN;
        for (ShowFrame frame : show) {
            SportsCar car = frame.sportsCar();
            if (frame.pixelguy().showing() && !flew) windows.add(frame);
            flew |= frame.pixelguy().showing();
            if (!flew || !car.showing() || car.crash().driver() != Driver.DUMMY) continue;
            if (Float.isNaN(standsAt)) standsAt = car.x();
            if (car.x() == standsAt) windows.add(frame);
        }
        assert windows.size() > 900 / STEP_MS : "he flies out in one frame and is at the window in " + (windows.size() - 1);
        int first = Integer.MAX_VALUE, end = 0;
        int[] window = SportsCarFrames.WINDOWS[SportsCarFrames.LEVEL];
        for (int i = 1; i < window.length; i += 2) {
            first = Math.min(first, window[i]);
            end = Math.max(end, window[i + 1]);
        }
        for (int[] screen : PixelguyTest.SCREENS) {
            for (float sway : new float[] {-1, 1}) {
                FigureFit fit = ShowLayout.of(screen[0], screen[1]).houseAt(sway);
                for (ShowFrame frame : windows) {
                    int car = PixelguyGrid.column(fit, frame.sportsCar().x()) - SportsCarFrames.MIDDLE_COLUMN;
                    float left = (car + first) * PixelguyGrid.cell(fit), right = (car + end) * PixelguyGrid.cell(fit);
                    assert left >= 0 && right <= screen[0] : "from " + left + " to " + right + " on " + screen[0] + "x" + screen[1] + ", " + frame.sportsCar();
                }
            }
        }
    }

    /** As each comes and goes nothing of it is on any usual screen, swayed either way: the yellow car comes from the left, the orange one from the right, and they part the other way. */
    static void bothCarsComeFromAndGoBeyondEveryScreen() {
        List<SportsCar> yellow = SHOWS.get(0).stream().map(ShowFrame::sportsCar).filter(SportsCar::showing).collect(Collectors.toList());
        List<SportsCar> orange = SHOWS.get(0).stream().map(ShowFrame::otherCar).filter(SportsCar::showing).collect(Collectors.toList());
        for (int[] screen : PixelguyTest.SCREENS) {
            for (float sway : new float[] {-1, 0, 1}) {
                FigureFit fit = ShowLayout.of(screen[0], screen[1]).houseAt(sway);
                String on = " " + screen[0] + "x" + screen[1];
                assert draw(yellow.get(0), fit).right() <= 0 && draw(yellow.get(yellow.size() - 1), fit).left() >= screen[0] : "the yellow car from the left to the right of" + on;
                assert draw(orange.get(0), fit).left() >= screen[0] && draw(orange.get(orange.size() - 1), fit).right() <= 0 : "the orange car from the right to the left of" + on;
            }
        }
    }

    /**
     * The house's face shows its feelings: the dummy covers neither eye nor mouth, the orange car no eye and the mouth for
     * less than 450 ms, and the yellow car only in the air part of an eye, for less than 350 ms.
     */
    static void theFaceIsClearButForMoments() {
        for (List<ShowFrame> show : SHOWS) {
            int overTheMouth = 0, overAnEye = 0;
            for (ShowFrame frame : show) {
                PixelguyTest.Cells dummy = PixelguyClimbTest.drawnIn(frame), yellow = draw(frame.sportsCar(), FIT), orange = draw(frame.otherCar(), FIT);
                assert !PixelguyClimbTest.coversAnEye(frame.pose(), dummy) && !PixelguyClimbTest.coversTheMouth(frame.pose(), dummy) : "the dummy is before the face: " + frame.pixelguy();
                assert !PixelguyClimbTest.coversAnEye(frame.pose(), orange) : "the orange car is before an eye: " + frame.otherCar();
                assert !PixelguyClimbTest.coversTheMouth(frame.pose(), yellow) : "the yellow car is before the mouth: " + frame.sportsCar();
                if (PixelguyClimbTest.coversTheMouth(frame.pose(), orange)) overTheMouth += STEP_MS;
                if (!PixelguyClimbTest.coversAnEye(frame.pose(), yellow)) continue;
                assert frame.sportsCar().crash().isInTheAir() : "the yellow car is before an eye: " + frame.sportsCar();
                overAnEye += STEP_MS;
            }
            assert overTheMouth > 0 && overTheMouth < 450 && overAnEye < 350 : "over the mouth for " + overTheMouth + " ms, over an eye for " + overAnEye;
        }
    }

    static void aFrameTakesFewRectangles() {
        int most = 0;
        for (ShowFrame frame : SHOWS.get(0)) {
            most = Math.max(most, draw(frame.sportsCar(), FIT).rects.size() + draw(frame.otherCar(), FIT).rects.size() + PixelguyClimbTest.drawnIn(frame).rects.size());
        }
        assert most <= MOST_RECTANGLES : most;
    }
}
