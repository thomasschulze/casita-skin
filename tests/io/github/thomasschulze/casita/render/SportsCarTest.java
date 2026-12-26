// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.SkyGradientTest.apart;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.CrashedCars;
import io.github.thomasschulze.casita.animation.Pixelguy.Face;
import io.github.thomasschulze.casita.animation.Pixelguy.Hair;
import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SportsCar;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Pixelguy drives in: how his sports car and the smoke of its burnout are drawn, and the room they have on every usual screen. */
public final class SportsCarTest {
    /** As many rectangles as the car with its wheels and as the smoke may take in a frame. */
    private static final int MOST_FOR_THE_CAR = 1300, MOST_FOR_THE_SMOKE = 375;
    static final CasitaStyle STYLE = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR).withSoftLight(true);
    private static final PropLight LIGHT = PropLight.of(STYLE, HouseLight.TOP_RIGHT);
    /** No light, so that each color tells what it belongs to. */
    private static final PropLight PLAIN = PixelguyTest.PLAIN;
    static final PropLight SUNSET = PropLight.of(STYLE, LightTintTest.sunset(1));
    /** As many of a frame's rectangles as may be a blend, which costs more than a plain fill. */
    private static final int MOST_BLENDS = 120;
    private static final FigureFit FIT = PixelguyClimbTest.FIT;
    private static final Set<Integer> SMOKE_COLORS = colors(TireSmokeFrames.PALETTE);
    private static final int STEP_MS = 10;
    private static final List<ShowFrame> SHOW = show(5);
    /** The frames in which it stands beside the house. */
    private static final Predicate<ShowFrame> STANDS = standsWhere(SHOW);

    public static void main(String[] args) {
        thePalettesAreSmall();
        aFrameTakesFewRectangles();
        itsFramesFollowItsState();
        hisHeadIsAtTheWindowAsItIsOnFoot();
        itStandsOnTheFloorAndMovesAWholeCellAtATime();
        itComesFromAndGoesBeyondEveryScreen();
        standingItFitsEveryScreen();
        itCoversNoEyeAndTheMouthOnlyAsItDrivesOff();
        theSmokeRisesAtTheRearTireAndIsGoneAtTheEnd();
        itIsBeforeTheHouse();
        theNightDarkensIt();
        byDayAndByNightEachColorIsOnlyTinted();
        aLowSunGildsItsSideTowardIt();
        theGoldTakesNoMoreRectangles();
        theGoldRunsOnFromRectangleToRectangle();
        theGoldLiesOnHimAsOnTheCar();
        hisHeadStandsInTheLightOfItsPlace();
        System.out.println("SportsCarTest passed");
    }

    private static Set<Integer> colors(int[] palette) {
        Set<Integer> colors = new HashSet<>();
        for (int i = 1; i < palette.length; i++) colors.add(palette[i]);
        return colors;
    }

    private static List<ShowFrame> show(int seed) { return new ActStage(Act.PIXELGUY_DRIVE_IN, new Random(seed), STEP_MS).actFrames(); }

    private static Predicate<ShowFrame> standsWhere(List<ShowFrame> show) {
        float stop = show.stream().map(ShowFrame::sportsCar).filter(car -> car.turnedToUs() == 1).findFirst().get().x();
        return frame -> frame.sportsCar().showing() && frame.sportsCar().x() == stop;
    }

    /** All of {@code car}, beside every screen too; nothing for no car. */
    static PixelguyTest.Cells draw(SportsCar car, FigureFit fit, PropLight light) { return draw(car, fit, light, Edges.NONE); }

    static PixelguyTest.Cells draw(SportsCar car, FigureFit fit, PropLight light, Edges edges) {
        PixelguyTest.Cells cells = new PixelguyTest.Cells();
        if (car.showing()) new SportsCarRenderer(SpriteSurface.Kind.SPORTS_CAR).draw(cells, car, fit, light, edges);
        return cells;
    }

    /** Those of the act's frames, drawn without a light so that each color tells what it belongs to, that are smoke, or that are not. */
    private static PixelguyTest.Cells part(SportsCar car, FigureFit fit, boolean smoke) {
        PixelguyTest.Cells part = new PixelguyTest.Cells();
        for (float[] rect : draw(car, fit, PLAIN).rects) {
            if (SMOKE_COLORS.contains((int) rect[4]) == smoke) part.rects.add(rect);
        }
        return part;
    }

    static void thePalettesAreSmall() {
        assert SportsCarFrames.PALETTE.length - 1 <= 24 && SportsCarFrames.PALETTE[0] == 0 : "the car's colors: " + (SportsCarFrames.PALETTE.length - 1);
        assert SMOKE_COLORS.size() == 3 && TireSmokeFrames.PALETTE[0] == 0 : "the smoke's colors: " + SMOKE_COLORS.size();
        assert SMOKE_COLORS.stream().noneMatch(colors(SportsCarFrames.PALETTE)::contains) : "each its own";
    }

    static void aFrameTakesFewRectangles() {
        int car = 0, smoke = 0;
        for (ShowFrame frame : SHOW) {
            car = Math.max(car, part(frame.sportsCar(), FIT, false).rects.size());
            smoke = Math.max(smoke, part(frame.sportsCar(), FIT, true).rects.size());
        }
        assert car <= MOST_FOR_THE_CAR && smoke <= MOST_FOR_THE_SMOKE : car + " for the car, " + smoke + " for the smoke";
    }

    /** The act shows every frame of the body but none that is not there, turns the wheels through all of theirs and spins them. */
    static void itsFramesFollowItsState() {
        Set<Integer> bodies = new HashSet<>(), wheels = new HashSet<>();
        for (ShowFrame frame : SHOW) {
            SportsCar car = frame.sportsCar();
            if (!car.showing()) continue;
            int body = SportsCarRenderer.body(car);
            assert body >= 0 && body < SportsCarFrames.ROLLING : car + ": " + body;
            bodies.add(body);
            for (boolean spins : new boolean[] {car.rearSpins(), car.frontSpins()}) {
                int wheel = SportsCarRenderer.wheel(car, spins);
                int first = spins ? SportsCarFrames.SPINNING : SportsCarFrames.ROLLING, count = spins ? SportsCarFrames.SPINS : SportsCarFrames.ROLLS;
                assert wheel >= first && wheel < first + count : car + ": " + wheel;
                wheels.add(wheel);
            }
        }
        assert bodies.size() == SportsCarFrames.ROLLING && wheels.size() == SportsCarFrames.ROLLS + SportsCarFrames.SPINS : bodies + ", " + wheels;
    }

    /**
     * In every look and view he has the head he has on foot, as much of it as the window shows, whichever way the car's
     * nose goes, and so has the crash test dummy; in the act he drives in every view, with his hair swinging.
     */
    static void hisHeadIsAtTheWindowAsItIsOnFoot() {
        PixelguyFigure onFoot = new PixelguyFigure();
        int[] frames = {PixelguyFrames.of(Move.STAND)[0], PixelguyFrames.of(Move.SIT)[0], PixelguyFrames.of(Move.LOOK_RIGHT)[0], PixelguyFrames.of(Move.DUMMY_ROCK)[1]};
        PropLight flat = PropLight.of(CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR), HouseLight.TOP_RIGHT);
        for (int frame : frames) {
            int[] head = PixelguyFrames.HEADS[frame], neck = SportsCarFrames.NECKS[head[0]];
            for (int body = 0; body < SportsCarFrames.ROLLING; body++) {
                int[] window = SportsCarFrames.WINDOWS[body];
                for (Face face : Face.values()) {
                    for (Hair hair : Hair.values()) {
                        onFoot.compose(frame, face, hair);
                        PixelguyTest.Cells cells = new PixelguyTest.Cells();
                        new SportsCarDriver().paint(cells, body, head[0], 1, face, hair, 0, 0, 1, flat, 0.5f, Edges.NONE);
                        Map<Long, Integer> seen = cells.grid(1, SportsCarFrames.FLOOR_ROW + 1);
                        int compared = 0;
                        // Above the hood of his hoodie, which lies over his neck on foot.
                        for (int row = window[0]; row < neck[1] - 5; row++) {
                            for (int column = window[2 * (row - window[0]) + 1]; column < window[2 * (row - window[0]) + 2]; column++) {
                                int on = onFoot.indexAt(head[1] + column - neck[0], head[2] + row - neck[1]);
                                int color = seen.getOrDefault((long) column << 32 | SportsCarFrames.FLOOR_ROW - row, 0);
                                assert color == PixelguyFrames.PALETTE[on] : face + ", " + hair + " in body " + body + " at " + column + ", " + row;
                                if (on != 0) compared++;
                            }
                        }
                        assert compared > 100 : "his head shows: " + compared + " cells";
                    }
                }
            }
        }
        Set<Integer> views = new HashSet<>();
        Set<Hair> hair = new HashSet<>();
        for (ShowFrame frame : SHOW) {
            if (!frame.sportsCar().showing()) continue;
            views.add(SportsCarRenderer.view(frame.sportsCar()));
            hair.add(frame.sportsCar().hair());
        }
        assert views.size() == 3 && hair.size() >= 3 : views + ", " + hair;
    }

    /** Its tires stand on the floor line in every frame, and from frame to frame it is moved by whole cells. */
    static void itStandsOnTheFloorAndMovesAWholeCellAtATime() {
        float cell = PixelguyGrid.cell(FIT), floor = PixelguyGrid.floor(FIT);
        for (ShowFrame frame : SHOW) {
            if (!frame.sportsCar().showing()) continue;
            Map<Long, Integer> grid = part(frame.sportsCar(), FIT, false).grid(cell, floor);
            int lowest = grid.keySet().stream().mapToInt(Long::intValue).min().getAsInt();
            int left = grid.keySet().stream().mapToInt(key -> (int) (key >> 32)).min().getAsInt();
            assert lowest == 0 : "on the floor: " + lowest + " at " + frame.sportsCar();
            assert Math.abs(left - (FIT.centerX() / cell + frame.sportsCar().x() * PixelguyGrid.cells(1) - SportsCarFrames.MIDDLE_COLUMN)) < 6 : "its tail at " + left;
            for (float[] rect : part(frame.sportsCar(), FIT, false).rects) {
                double column = rect[0] / cell, off = Math.abs(column - Math.rint(column));
                assert off < 0.01 || Math.abs(off - PixelLayers.REACH) < 0.01 : "on the grid, or reaching under its neighbour: " + column;
            }
        }
    }

    /** As it appears and as it goes nothing of it is on any usual screen, swayed either way. */
    static void itComesFromAndGoesBeyondEveryScreen() {
        List<SportsCar> cars = SHOW.stream().map(ShowFrame::sportsCar).filter(SportsCar::showing).collect(Collectors.toList());
        assert cars.size() * STEP_MS > 5000 : "it is there for " + cars.size() * STEP_MS + " ms";
        for (int[] screen : PixelguyTest.SCREENS) {
            for (float sway : new float[] {-1, 0, 1}) {
                FigureFit fit = ShowLayout.of(screen[0], screen[1]).houseAt(sway);
                assert part(cars.get(0), fit, false).right() <= 0 : "it comes from beyond " + screen[0] + "x" + screen[1];
                assert part(cars.get(cars.size() - 1), fit, false).left() >= screen[0] : "it goes beyond " + screen[0] + "x" + screen[1];
            }
        }
    }

    /** From its stop to its start all of it is on every usual screen, swayed either way, 3 cells from the edge at least. */
    static void standingItFitsEveryScreen() {
        float least = Float.MAX_VALUE;
        for (int[] screen : PixelguyTest.SCREENS) {
            for (float sway : new float[] {-1, 1}) {
                FigureFit fit = ShowLayout.of(screen[0], screen[1]).houseAt(sway);
                for (ShowFrame frame : SHOW) {
                    if (!STANDS.test(frame)) continue;
                    PixelguyTest.Cells cells = part(frame.sportsCar(), fit, false);
                    least = Math.min(least, Math.min(cells.left(), screen[0] - cells.right()) / PixelguyGrid.cell(fit));
                }
            }
        }
        assert least > 2.99f : least + " cells from the edge";
    }

    /** Neither it nor its smoke is ever before an eye, wide and looking its way; before the mouth it is only as it drives off, for less than 450 ms, in every show. */
    static void itCoversNoEyeAndTheMouthOnlyAsItDrivesOff() {
        int longest = 0;
        for (int seed = 0; seed < 8; seed++) {
            int overTheMouth = 0;
            for (ShowFrame frame : show(seed)) {
                if (!frame.sportsCar().showing()) continue;
                PixelguyTest.Cells cells = draw(frame.sportsCar(), FIT, LIGHT);
                assert !PixelguyClimbTest.coversAnEye(frame.pose(), cells) : "an eye is covered in show " + seed + " at " + frame.seconds() + ": " + frame.sportsCar();
                if (!PixelguyClimbTest.coversTheMouth(frame.pose(), cells)) continue;
                assert !STANDS.test(frame) : "the mouth is covered in show " + seed + " at " + frame.seconds() + ": " + frame.sportsCar();
                overTheMouth += STEP_MS;
            }
            longest = Math.max(longest, overTheMouth);
        }
        assert longest > 0 && longest < 450 : "over the mouth for " + longest + " ms";
    }

    /** The smoke begins at the rear tire, billows up behind the car, stays where it was as the car drives off, and is gone a second before the act ends. */
    static void theSmokeRisesAtTheRearTireAndIsGoneAtTheEnd() {
        float cell = PixelguyGrid.cell(FIT), floor = PixelguyGrid.floor(FIT);
        List<PixelguyTest.Cells> smoke = new ArrayList<>();
        float stop = 0;
        for (ShowFrame frame : SHOW) {
            PixelguyTest.Cells cells = part(frame.sportsCar(), FIT, true);
            if (STANDS.test(frame)) stop = frame.sportsCar().x();
            if (!cells.rects.isEmpty()) smoke.add(cells);
        }
        float tire = PixelguyGrid.column(FIT, stop) + SportsCarFrames.REAR_AXLE;
        PixelguyTest.Cells first = smoke.get(0), last = smoke.get(smoke.size() - 1);
        assert first.left() / cell > tire - 25 && first.right() / cell < tire + 10 && (floor - first.top()) / cell < 25 : "it begins at the tire";
        float highest = 0, furthest = 0;
        for (PixelguyTest.Cells cells : smoke) {
            highest = Math.max(highest, (floor - cells.top()) / cell);
            furthest = Math.max(furthest, cells.right() / cell - tire);
        }
        assert highest > SportsCarFrames.FLOOR_ROW + 10 : "it billows up higher than the car: " + highest;
        assert furthest < 45 : "it stays behind as the car drives off: " + furthest;
        int most = smoke.stream().mapToInt(cells -> cells.grid(cell, floor).size()).max().getAsInt(), left = last.grid(cell, floor).size();
        assert most > 4000 && left < 0.05f * most : "dense, and its last puff is small: " + left + " cells after " + most;
        for (ShowFrame frame : SHOW.subList(SHOW.size() - 1000 / STEP_MS, SHOW.size())) assert !frame.sportsCar().showing() : "nothing left behind";
    }

    /** The scene draws it after the house, so it is in front, and nothing for no car. */
    static void itIsBeforeTheHouse() {
        SportsCar car = SHOW.stream().filter(STANDS).findFirst().get().sportsCar();
        CasitaStyle flat = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR);
        PixelguyTest.Cells plain = scene(SportsCar.NONE, SportsCar.NONE, flat), visited = scene(car, SportsCar.NONE, flat);
        PixelguyTest.Cells alone = draw(car, FIT, PropLight.of(flat, HouseLight.TOP_RIGHT));
        assert visited.rects.size() == plain.rects.size() + alone.rects.size() : "the car and nothing else";
        int last = visited.calls.size() - alone.calls.size();
        assert visited.calls.subList(last, visited.calls.size()).equals(alone.calls) : "the car last, over the house";
    }

    /** What the scene draws with these two cars before a house at rest. */
    static PixelguyTest.Cells scene(SportsCar car, SportsCar other, CasitaStyle style) {
        PixelguyTest.Cells cells = new PixelguyTest.Cells();
        new ShowScene().draw(cells, new ShowFrame.Builder().pose(Pose.NEUTRAL).sportsCar(car).otherCar(other).build(), style, 1280, 800);
        return cells;
    }

    static void theNightDarkensIt() {
        SportsCar car = SHOW.stream().filter(STANDS).findFirst().get().sportsCar();
        double byDay = PixelguyTest.meanLuminance(draw(car, FIT, LIGHT)), byNight = PixelguyTest.meanLuminance(draw(car, FIT, PixelguyTest.NIGHT));
        assert byNight < byDay - 0.05 : "darker by night, as he is: " + byDay + " to " + byNight;
    }

    /** What a frame is painted of, each rectangle with its color, a blend's with those at its two ends across the light. */
    private static final class Gilded extends CasitaRendererTest.Recorder {
        /** Each as left, top, right, bottom. */
        final List<float[]> boxes = new ArrayList<>();
        /** The color each shows at its left and at its right end, half way up. */
        final List<int[]> ends = new ArrayList<>();
        int blends;

        @Override public void fillRoundRect(float left, float top, float right, float bottom, float radius, int argb) {
            boxes.add(new float[] {left, top, right, bottom});
            ends.add(new int[] {argb, argb});
        }
        @Override public void fillRoundedPolygonGradient(float[] points, float[] cornerCuts, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
            float left = points[0], top = points[1], right = points[4], bottom = points[5], y = (top + bottom) / 2;
            boxes.add(new float[] {left, top, right, bottom});
            ends.add(new int[] {along(left, y, fromX, fromY, toX, toY, argbs, shares), along(right, y, fromX, fromY, toX, toY, argbs, shares)});
            blends++;
        }

        private static int along(float x, float y, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
            float dx = toX - fromX, dy = toY - fromY;
            float share = Math.max(0, Math.min(1, ((x - fromX) * dx + (y - fromY) * dy) / (dx * dx + dy * dy)));
            int i = 1;
            while (shares[i] < share) i++;
            return Colors.mix(argbs[i - 1], argbs[i], (share - shares[i - 1]) / (shares[i] - shares[i - 1]));
        }
    }

    private static Gilded gilded(SportsCar car, PropLight light) {
        Gilded gilded = new Gilded();
        if (car.showing()) new SportsCarRenderer(SpriteSurface.Kind.SPORTS_CAR).draw(gilded, car, FIT, light, Edges.NONE);
        return gilded;
    }

    static void byDayAndByNightEachColorIsOnlyTinted() {
        for (ShowFrame frame : SHOW) {
            Gilded plain = gilded(frame.sportsCar(), PLAIN);
            for (PropLight light : new PropLight[] {LIGHT, PixelguyTest.NIGHT}) {
                Gilded lit = gilded(frame.sportsCar(), light);
                assert lit.blends == 0 && lit.ends.size() == plain.ends.size() : "plain fills only";
                for (int i = 0; i < lit.ends.size(); i++) assert lit.ends.get(i)[0] == light.lit(plain.ends.get(i)[0]) : "tinted as a whole";
            }
        }
    }

    /** The sun low on the right, its nose and the smoke's right side are golden, the tail and the smoke's left side are not. */
    static void aLowSunGildsItsSideTowardIt() {
        for (int[] palette : new int[][] {SportsCarFrames.PALETTE, TireSmokeFrames.PALETTE}) {
            boolean smoke = palette == TireSmokeFrames.PALETTE;
            int color = palette[smoke ? 1 : 4], lit = SUNSET.lit(color);
            float nearest = -Float.MAX_VALUE, farthest = Float.MAX_VALUE;
            int near = 0, far = 0;
            SportsCar car = SHOW.stream().map(ShowFrame::sportsCar).filter(c -> c.smoke().showing() && c.smoke().millis() > 1200).findFirst().get();
            Gilded plain = gilded(car, PLAIN), gold = gilded(car, SUNSET);
            for (int i = 0; i < gold.boxes.size(); i++) {
                if (plain.ends.get(i)[0] != color) continue;
                float[] box = gold.boxes.get(i);
                if (box[2] - box[1] > nearest) {
                    nearest = box[2] - box[1];
                    near = gold.ends.get(i)[1];
                }
                if (box[0] - box[3] < farthest) {
                    farthest = box[0] - box[3];
                    far = gold.ends.get(i)[0];
                }
            }
            assert apart(near, lit) > 12 && Colors.luminance(near) > Colors.luminance(lit) : "golden toward the sun: " + Integer.toHexString(lit) + " to " + Integer.toHexString(near);
            assert Colors.luminance(far) < Colors.luminance(lit) && Colors.luminance(far) > 0.9f * Colors.luminance(lit) : "a little dimmer away from it: " + Integer.toHexString(far);
        }
    }

    /** At sunset a frame is made of the very rectangles it is made of by day, few of them blends, wherever the light stands. */
    static void theGoldTakesNoMoreRectangles() {
        int blends = 0;
        for (float degrees = 0; degrees < 180; degrees += 45) {
            PropLight sunset = SUNSET.onTurned(degrees);
            for (ShowFrame frame : SHOW) {
                Gilded day = gilded(frame.sportsCar(), LIGHT), gold = gilded(frame.sportsCar(), sunset);
                assert gold.boxes.size() == day.boxes.size() : gold.boxes.size() + " rectangles, by day " + day.boxes.size();
                for (int i = 0; i < gold.boxes.size(); i++) {
                    for (int side = 0; side < 4; side++) assert Math.abs(gold.boxes.get(i)[side] - day.boxes.get(i)[side]) < 0.001f : "in the same places";
                }
                blends = Math.max(blends, gold.blends);
            }
        }
        assert blends > 0 && blends <= MOST_BLENDS : blends + " blends";
    }

    /** Where two rectangles of one color meet side by side, the gold steps by no more than 12 levels of the three channels together. */
    static void theGoldRunsOnFromRectangleToRectangle() {
        SportsCar car = SHOW.stream().filter(STANDS).findFirst().get().sportsCar();
        Gilded plain = gilded(car, PLAIN), gold = gilded(car, SUNSET);
        float cell = PixelguyGrid.cell(FIT);
        int met = 0, step = 0;
        for (int i = 0; i < gold.boxes.size(); i++) {
            for (int j = 0; j < gold.boxes.size(); j++) {
                float[] left = gold.boxes.get(i), right = gold.boxes.get(j);
                if (plain.ends.get(i)[0] != plain.ends.get(j)[0] || Math.abs(left[2] - right[0]) > 0.6f * cell) continue;
                if (Math.abs((left[1] + left[3]) - (right[1] + right[3])) > 4 * cell || Math.min(left[3], right[3]) <= Math.max(left[1], right[1])) continue;
                met++;
                step = Math.max(step, apart(gold.ends.get(i)[1], gold.ends.get(j)[0]));
            }
        }
        assert met > 20 && step <= 12 : met + " borders, the greatest step " + step;
    }

    /** At the wheel he takes the gold of his place in the car, his head in one tone each, and by day and by night he is only tinted. */
    static void theGoldLiesOnHimAsOnTheCar() {
        SportsCar car = SHOW.stream().filter(STANDS).findFirst().get().sportsCar();
        Gilded plain = gilded(car, PLAIN), gold = gilded(car, SUNSET);
        Set<Integer> golden = new HashSet<>();
        for (int i = 0; i < gold.ends.size(); i++) {
            int own = plain.ends.get(i)[0];
            if (!PixelguyTest.SKIN.contains(own)) continue;
            assert gold.ends.get(i)[0] == gold.ends.get(i)[1] : "one tone";
            assert gold.ends.get(i)[0] != SUNSET.lit(own) && apart(gold.ends.get(i)[0], SUNSET.lit(own)) < 30 : "a slight gold: " + Integer.toHexString(gold.ends.get(i)[0]);
            golden.add(gold.ends.get(i)[0]);
        }
        assert golden.size() >= 3 && golden.size() <= PixelguyTest.SKIN.size() : golden.size() + " golden tones of his skin";
    }

    /** From wherever a low sun shines, each tone of his skin is the one a cell of the car would show there. */
    static void hisHeadStandsInTheLightOfItsPlace() {
        SportsCar car = CrashedCars.whole(0);
        float cell = PixelguyGrid.cell(FIT), left = PixelguyGrid.column(FIT, 0) - SportsCarFrames.MIDDLE_COLUMN, top = PixelguyGrid.floor(FIT) / cell - SportsCarFrames.FLOOR_ROW - 1;
        Gilded plain = gilded(car, PLAIN);
        for (int degrees = 0; degrees < 360; degrees += 45) {
            PropLight light = SUNSET.onTurned(degrees);
            LayerColors ofTheCar = LayerColors.of(PixelguyFrames.PALETTE, light, SportsCarFrames.MIDDLE_COLUMN, SportsCarRenderer.MIDDLE_ROW, SportsCarRenderer.HALF_LENGTH, SportsCarRenderer.HALF_HEIGHT);
            Gilded gold = gilded(car, light);
            int seen = 0;
            for (int i = 0; i < gold.ends.size(); i++) {
                float[] box = plain.boxes.get(i);
                float column = (box[0] + box[2]) / 2 / cell - left, row = (box[1] + box[3]) / 2 / cell - top;
                // Around the middle of his head: it takes one tone all over.
                if (!PixelguyTest.SKIN.contains(plain.ends.get(i)[0]) || Math.abs(column - 106) > 4 || Math.abs(row - 18) > 4) continue;
                int skin = 1;
                while (PixelguyFrames.PALETTE[skin] != plain.ends.get(i)[0]) skin++;
                PixelguyTest.Cells one = new PixelguyTest.Cells();
                ofTheCar.fill(one, skin, column - 0.5f, row - 0.5f, column + 0.5f, row + 0.5f, 0, 0, 1);
                int apart = apart(gold.ends.get(i)[0], (int) one.rects.get(0)[4]);
                assert apart <= 7 : "off by " + apart + " levels in a light turned by " + degrees + " at " + column + ", " + row;
                seen++;
            }
            assert seen > 5 : "looked at " + seen;
        }
    }
}
