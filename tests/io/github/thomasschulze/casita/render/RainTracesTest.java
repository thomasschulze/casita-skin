// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.ActsShowing;
import io.github.thomasschulze.casita.animation.CrashedCars;
import io.github.thomasschulze.casita.animation.Disguise;
import io.github.thomasschulze.casita.animation.Parachute;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.Rope;
import io.github.thomasschulze.casita.animation.ShowAnimator;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.ShowProgram;
import io.github.thomasschulze.casita.animation.SportsCar;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import io.github.thomasschulze.casita.animation.Wetness;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class RainTracesTest {
    private static final Set<Weather> RAINS = EnumSet.of(Weather.SLEET, Weather.RAIN, Weather.POURING, Weather.STORM);
    private static final float WIDTH = 1280, HEIGHT = 800;
    private static final Screen SCREEN = Screen.of(WIDTH, HEIGHT);
    private static final FigureFit FIT = DrawnHouse.FIT;
    private static final float HOUSE = FIT.houseWidth();

    public static void main(String[] args) {
        aDrySceneIsLeftAlone();
        theRunsStayOnTheFrontInEveryAct();
        theRunsKeepOffTheFace();
        theRunsFadeUpward();
        nothingLandsOnceTheRainIsOver();
        theGlassKeepsClearOfTheFace();
        noDropVanishesFromTheGlass();
        heStaysDryUnderHisParachute();
        noDropRunsOverHisFace();
        noTwoRunnersShareALane();
        aLooseDropFallsStraightFromHim();
        noDropBeginsInMidAir();
        aDropFromTheRopeFallsStraight();
        noDropStaysBehindUpOnTheRope();
        noRunBeginsHalfwayAsTheRainGrows();
        noDropBeginsHalfwayDownTheRope();
        dropsFromTheParachuteReachTheFloor();
        aLooseDropLeavesTheHouse();
        theDeckCatchesWhatFallsOnIt();
        theRunsFadeWhereTheDisguiseGrows();
        System.out.println("RainTracesTest passed");
    }

    private static ShowFrame.Builder frame(Weather weather, float seconds) { return new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(weather).sun(SunPosition.TYPICAL_DAY).seconds(seconds); }

    /** The traces of the rain in {@code frame}, or null if it leaves none. */
    private static RainTraces traces(ShowFrame frame) {
        SteppedSky sky = new SteppedSky();
        sky.update(frame.sun(), frame.weather(), frame.timeOfYear(), ShowLayout.of(WIDTH, HEIGHT), 0);
        RainTraces traces = new RainTraces();
        return traces.prepare(frame, sky) ? traces : null;
    }

    private static List<Marks.Mark> glass(ShowFrame frame) {
        Marks marks = new Marks(WIDTH, HEIGHT);
        RainTraces traces = traces(frame);
        if (traces != null) traces.onGlass(marks, frame, SCREEN, FIT);
        return marks.all;
    }

    static void aDrySceneIsLeftAlone() {
        for (Weather weather : Weather.values()) assert (traces(frame(weather, 5).build()) != null) == RAINS.contains(weather) : weather;
        assert traces(frame(Weather.SUNNY, 5).wetness(Wetness.settled(Weather.RAIN, 5)).build()) != null : "after the rain it still is wet";
    }

    /** Bent, bowed, leaning, turned or upside down: whatever runs down the front lies on the house, in any light it is drawn in. */
    static void theRunsStayOnTheFrontInEveryAct() {
        int[] seen = {0};
        double[] clock = {0};
        DrawnHouse.inEveryAct((pose, surface, house, at) -> {
            for (int k = 0; k < 4; k++) {
                WaterShapes water = new WaterShapes();
                WallRuns runs = new WallRuns(water);
                clock[0] += 2.17;
                for (int i = 0; i < 4; i++) runs.add(surface, clock[0], i, 1);
                for (ShapeBatch film : water.films) film.paint(new CasitaRendererTest.Recorder() {
                    @Override public void fillShapes(float[] points, int corners, int count, boolean soft, int argb) {
                        seen[0] += count;
                        for (int p = 0; p < 2 * corners * count; p += 2) assert house.filled.contains(points[p], points[p + 1]) : at + ", clock " + clock[0] + ": water beside the house at " + points[p] + ", " + points[p + 1];
                    }
                }, true, -1);
            }
        });
        assert seen[0] > 5000 : "looked at " + seen[0];
    }

    static void theRunsKeepOffTheFace() {
        HouseSurface surface = DrawnHouse.surface(Pose.NEUTRAL);
        Marks drawn = new Marks(WIDTH, HEIGHT);
        new CasitaRenderer().draw(drawn, Pose.NEUTRAL, ShowSceneTest.STYLE, FIT, HouseLight.TOP_RIGHT);
        List<Marks.Mark> face = new ArrayList<>();
        for (Marks.Mark mark : drawn.all) if ((mark.argb & 0xFFFFFF) == (ShowSceneTest.STYLE.featureColor() & 0xFFFFFF)) face.add(mark);
        assert face.size() >= 3 : "two eyes and a mouth: " + face;
        for (double clock = 0; clock < 400; clock += 0.31) {
            WaterShapes water = new WaterShapes();
            WallRuns runs = new WallRuns(water);
            for (int i = 0; i < 4; i++) runs.add(surface, clock, i, 1);
            double at = clock;
            water.films[0].paint(new CasitaRendererTest.Recorder() {
                @Override public void fillShapes(float[] points, int corners, int count, boolean soft, int argb) {
                    for (int p = 0; p < 2 * corners * count; p += 2) {
                        for (Marks.Mark part : face) {
                            double across = (points[p] - part.x) / (part.wide() / 2), down = (points[p + 1] - part.y) / (part.tall() / 2);
                            assert Math.hypot(across, down) > 1 : "over the face after " + at + " s, at " + points[p] + ", " + points[p + 1];
                        }
                    }
                }
            }, true, -1);
        }
    }

    /** The films lie over each other at the bead and leave off one by one above it. */
    static void theRunsFadeUpward() {
        WaterShapes water = new WaterShapes();
        new WallRuns(water).add(DrawnHouse.surface(Pose.NEUTRAL), 5, 0, 1);
        float above = -Float.MAX_VALUE;
        for (ShapeBatch film : water.films) {
            Marks marks = new Marks(WIDTH, HEIGHT);
            film.paint(marks, true, -1);
            assert marks.all.size() == 2 : "a track and a bead: " + marks.all;
            assert marks.all.get(0).top > above + 5 : "each reaches less far up";
            above = marks.all.get(0).top;
        }
    }

    static void nothingLandsOnceTheRainIsOver() {
        Wetness wet = Wetness.settled(Weather.RAIN, 30);
        int landing = 0, after = 0;
        for (float seconds = 30; seconds < 40; seconds += 0.1f) {
            landing += onRoof(frame(Weather.RAIN, seconds).wetness(wet).build());
            after += onRoof(frame(Weather.SUNNY, seconds).wetness(wet).build());
        }
        assert landing > 100 && after == 0 : landing + " drops land in the rain, and after it " + after;
    }

    /** How many drops are over the house's roof. */
    private static int onRoof(ShowFrame frame) {
        Marks marks = new Marks(WIDTH, HEIGHT);
        traces(frame).onHouse(marks, frame, DrawnHouse.surface(Pose.NEUTRAL));
        int over = 0;
        for (Marks.Mark mark : marks.all) if (mark.bottom < roofOver(mark.x) - 0.012f * HOUSE) over++;
        return over;
    }

    private static float roofOver(float x) {
        HouseSurface surface = DrawnHouse.surface(Pose.NEUTRAL);
        return surface.roofAt((x - FIT.centerX()) / HOUSE) ? surface.py(surface.edgeY()) : -1;
    }

    static void theGlassKeepsClearOfTheFace() {
        int seen = 0;
        for (Weather weather : RAINS) {
            for (float seconds = 0; seconds < 300; seconds += 1.7f) {
                for (Marks.Mark mark : glass(frame(weather, seconds).build())) {
                    seen++;
                    assert Math.abs(mark.x - FIT.centerX()) > 0.33f * HOUSE || Math.abs(mark.y - FIT.centerY() - 0.12f * HOUSE) > 0.25f * HOUSE : weather + " puts a drop on the face: " + mark;
                }
            }
        }
        assert seen > 5000 : "looked at " + seen;
    }

    /** Drops land at once, but none is ever gone from one frame to the next: it slips on, joins another, dries or runs off the glass. */
    static void noDropVanishesFromTheGlass() {
        for (Weather weather : RAINS) {
            List<Marks.Mark> before = glass(frame(weather, 20).build());
            for (int step = 1; step <= 6000; step++) {
                float seconds = 20 + step / 50f;
                List<Marks.Mark> after = glass(frame(weather, seconds).build());
                for (Marks.Mark mark : before) {
                    if (mark.alpha() < 0.25f || mark.wide() < 2 || mark.y > HEIGHT - 10) continue;
                    boolean there = false;
                    for (Marks.Mark other : after) there |= Math.hypot(other.x - mark.x, other.y - mark.y) < 0.04f * HEIGHT && other.alpha() > 0.15f;
                    assert there : weather + "'s glass loses, by " + seconds + " s, " + mark;
                }
                before = after;
            }
        }
    }

    static void heStaysDryUnderHisParachute() {
        int dry = 0, wet = 0;
        for (ShowFrame shown : new ActStage(Act.PIXELGUY_PARACHUTE, new Random(3), 100).actFrames()) {
            if (!shown.pixelguy().showing()) continue;
            boolean open = shown.parachute().sheltering();
            int drops = drops(new AllTraces(), shown, shown.seconds(), new PixelguyRenderer()).size();
            if (open) assert drops == 0 : "wet under it at " + shown.seconds();
            if (open) dry++;
            else if (drops > 0) wet++;
        }
        assert dry > 10 && wet > 10 : dry + " dry frames, " + wet + " wet ones";
    }

    /** What pouring rain leaves on him in {@code shown} at {@code seconds} on the clock, him drawn by {@code guy}; what has let go of him falls on only if {@code traces} have drawn the frames before. */
    private static List<Marks.Mark> drops(AllTraces traces, ShowFrame shown, float seconds, PixelguyRenderer guy) {
        ShowFrame frame = new ShowFrame.Builder().pose(shown.pose()).pixelguy(shown.pixelguy()).parachute(shown.parachute()).weather(Weather.POURING).seconds(seconds).build();
        guy.draw(new CasitaRendererTest.Recorder(), frame.pixelguy(), frame.pose(), FIT, PropLight.of(ShowSceneTest.STYLE, HouseLight.TOP_RIGHT));
        Marks marks = new Marks(WIDTH, HEIGHT);
        traces.prepare(frame, DrawnSprite.sky(frame));
        traces.onSprite(marks, frame, guy.surface());
        return marks.all;
    }

    /** Whatever he does, no drop hangs or falls before the upper half of him on the side he looks to, but for what bursts on his head. At a single clock none would come near his face as it falls. */
    static void noDropRunsOverHisFace() {
        int seen = 0, fell = 0;
        for (Act act : ActsShowing.pixelguyOnFoot()) {
            List<ShowFrame> frames = new ActStage(act, new Random(3), 90).actFrames();
            for (int clock = 0; clock < 10; clock++) {
                AllTraces traces = new AllTraces();
                PixelguyRenderer guy = new PixelguyRenderer();
                for (ShowFrame frame : frames) {
                    if (!frame.pixelguy().showing()) continue;
                    float seconds = frame.seconds() + 1.37f * clock;
                    List<Marks.Mark> drops = drops(traces, frame, seconds, guy);
                    SpriteSurface him = guy.surface();
                    if (!him.showing()) continue;
                    float cell = him.cell();
                    for (Marks.Mark drop : drops) {
                        seen++;
                        int column = (int) Math.floor((drop.x - him.x(0)) / cell), row = (int) Math.floor((drop.y - him.y(0)) / cell);
                        if (him.topAt(column) < 0 || row <= him.topAt(column) + 1) continue;
                        if (row > him.underAt(column) + 3) fell++;
                        assert !him.beforeFace(column, row) : act + " at " + seconds + ", clock " + clock + ": a drop on his face at " + column + ", " + row;
                    }
                }
            }
        }
        assert seen > 20_000 && fell > 1000 : "looked at " + seen + ", of which " + fell + " had let go of him";
    }

    static void noTwoRunnersShareALane() {
        for (double time = 0; time < 60; time += 0.01) {
            for (int i = 0; i < 5; i++) {
                int round = (int) Math.floor(time + GlassDrops.ahead(i)), lane = GlassDrops.lane(i, round);
                assert lane != GlassDrops.lane(i, round + 1) : "runner " + i + " comes down the same place again";
                for (int j = 0; j < i; j++) assert lane != GlassDrops.lane(j, (int) Math.floor(time + GlassDrops.ahead(j))) : i + " and " + j + " in lane " + lane + " after " + time + " rounds";
            }
        }
    }

    /** What drips from the sprite of {@code act} called {@code kind} in each frame, played through on a screen {@code width} by {@code height} after a sleet, which leaves one drop at a time. */
    private static List<List<Marks.Mark>> drips(Act act, SpriteSurface.Kind kind, float width, float height) {
        FigureFit fit = ShowLayout.of(width, height).houseAt(0);
        PixelguyRenderer guy = new PixelguyRenderer();
        ParachuteRenderer parachute = new ParachuteRenderer();
        RainTraces traces = new RainTraces();
        PropLight light = PropLight.of(ShowSceneTest.STYLE, HouseLight.TOP_RIGHT);
        List<List<Marks.Mark>> all = new ArrayList<>();
        for (ShowFrame shown : new ActStage(act, new Random(3), 20).actFrames()) {
            ShowFrame frame = new ShowFrame.Builder().pose(shown.pose()).pixelguy(shown.pixelguy()).parachute(shown.parachute()).weather(Weather.SUNNY)
                    .seconds(shown.seconds()).wetness(Wetness.settled(Weather.SLEET, shown.seconds())).build();
            boolean his = kind == SpriteSurface.Kind.PIXELGUY;
            Marks marks = new Marks(width, height);
            if (his ? frame.pixelguy().showing() : frame.parachute().showing() && frame.parachute().state() == Parachute.State.OPEN) {
                SteppedSky sky = new SteppedSky();
                sky.update(frame.sun(), frame.weather(), frame.timeOfYear(), ShowLayout.of(width, height), 0);
                traces.prepare(frame, sky);
                if (his) guy.draw(new CasitaRendererTest.Recorder(), frame.pixelguy(), frame.pose(), fit, light);
                else parachute.draw(new CasitaRendererTest.Recorder(), frame.parachute(), fit, light);
                SpriteSurface sprite = his ? guy.surface() : parachute.surface();
                if (sprite.showing()) traces.onSprite(marks, frame, sprite);
                all.add(marks.all);
            } else {
                all.add(null);
            }
        }
        return all;
    }

    /** Whatever he does meanwhile, a drop that has let go, drawn two high, goes on down where it fell. */
    static void aLooseDropFallsStraightFromHim() {
        int seen = 0;
        for (Act act : ActsShowing.pixelguyOnFoot()) {
            List<Marks.Mark> before = null;
            for (List<Marks.Mark> now : drips(act, SpriteSurface.Kind.PIXELGUY, WIDTH, HEIGHT)) {
                if (before != null && now != null && before.size() == 2 && now.size() == 2 && before.get(0).x == before.get(1).x && now.get(0).x == now.get(1).x) {
                    seen++;
                    assert Math.abs(now.get(0).x - before.get(0).x) < 0.1 && now.get(0).y > before.get(0).y - 0.1 : act + ": from " + before.get(0) + " to " + now.get(0);
                }
                before = now;
            }
        }
        assert seen > 100 : "looked at " + seen;
    }

    /** A drop of him or of his parachute falls only if it was seen to hang there first, and one that is out of sight does not turn up again further down. */
    static void noDropBeginsInMidAir() {
        int clocks = 20, seen = 0;
        PropLight light = PropLight.of(ShowSceneTest.STYLE, HouseLight.TOP_RIGHT);
        for (Act act : ActsShowing.pixelguyOnFoot()) {
            PixelguyRenderer guy = new PixelguyRenderer();
            ParachuteRenderer parachute = new ParachuteRenderer();
            List<AllTraces> traces = new ArrayList<>();
            List<List<Marks.Mark>> before = new ArrayList<>();
            for (int clock = 0; clock < clocks; clock++) {
                traces.add(new AllTraces());
                before.add(new ArrayList<>());
            }
            for (ShowFrame shown : new ActStage(act, new Random(3), 20).actFrames()) {
                List<SpriteSurface> sprites = new ArrayList<>();
                if (shown.parachute().sheltering()) {
                    parachute.draw(new CasitaRendererTest.Recorder(), shown.parachute(), FIT, light);
                    sprites.add(parachute.surface());
                }
                if (shown.pixelguy().showing()) {
                    guy.draw(new CasitaRendererTest.Recorder(), shown.pixelguy(), shown.pose(), FIT, light);
                    sprites.add(guy.surface());
                }
                for (int clock = 0; clock < clocks; clock++) {
                    // After the rain it still drips, but nothing bursts on him any more.
                    float seconds = shown.seconds() + 1.37f * clock;
                    ShowFrame frame = new ShowFrame.Builder().pose(shown.pose()).pixelguy(shown.pixelguy()).parachute(shown.parachute()).weather(Weather.SUNNY)
                            .sun(SunPosition.TYPICAL_DAY).seconds(seconds).wetness(Wetness.settled(Weather.POURING, seconds)).build();
                    traces.get(clock).prepare(frame, DrawnSprite.sky(frame));
                    List<Marks.Mark> now = new ArrayList<>();
                    for (SpriteSurface sprite : sprites) {
                        Marks marks = new Marks(WIDTH, HEIGHT);
                        traces.get(clock).onSprite(marks, frame, sprite);
                        now.addAll(marks.all);
                        for (Marks.Mark drop : marks.all) {
                            seen++;
                            assert hangs(sprite, drop) || cameDown(before.get(clock), drop, sprite.cell()) : act + " at " + seconds + ", clock " + clock + ": in mid-air below the " + sprite.kind() + " begins " + drop;
                        }
                    }
                    before.set(clock, now);
                }
            }
        }
        assert seen > 50_000 : "looked at " + seen;
    }

    /** Whether {@code drop} is at the edge under which it hangs. */
    private static boolean hangs(SpriteSurface sprite, Marks.Mark drop) {
        int column = sprite.columnAt(drop.left);
        return sprite.topAt(column) >= 0 && Math.abs(drop.top - sprite.y(sprite.underAt(column))) < 2.5f * sprite.cell();
    }

    /** Whether one was a little above it in the frame {@code before}; a drop falls up to 16 cells a frame and bursts to both sides. */
    private static boolean cameDown(List<Marks.Mark> before, Marks.Mark drop, float cell) {
        for (Marks.Mark other : before) if (Math.abs(other.x - drop.x) < 3.6f * cell && drop.y - other.y < 18 * cell && drop.y - other.y > -3.6f * cell) return true;
        return false;
    }

    /** The traces' water on the rope in {@code shown} at {@code seconds} on the clock, by {@code wet}; it reads as after the rain, which changes nothing on a rope. */
    private static List<Marks.Mark> onRope(AllTraces traces, ShowFrame shown, float seconds, Wetness wet) {
        if (!shown.rope().showing()) return new ArrayList<>();
        ShowFrame frame = new ShowFrame.Builder().pose(shown.pose()).rope(shown.rope()).weather(Weather.SUNNY).sun(SunPosition.TYPICAL_DAY).seconds(seconds).wetness(wet).build();
        Marks marks = new Marks(WIDTH, HEIGHT);
        if (traces.prepare(frame, DrawnSprite.sky(frame))) traces.onRope(marks, frame, FIT);
        return marks.all;
    }

    /** Whether the rope swings or is pulled up again: a drop that has let go of its knot falls on where it was. */
    static void aDropFromTheRopeFallsStraight() {
        List<ShowFrame> frames = new ActStage(Act.PIXELGUY_DROP_IN, new Random(3), 20).actFrames();
        float cell = PixelguyGrid.cell(FIT);
        int seen = 0;
        for (int clock = 0; clock < 40; clock++) {
            AllTraces traces = new AllTraces();
            List<Marks.Mark> before = new ArrayList<>();
            for (ShowFrame shown : frames) {
                float seconds = shown.seconds() + 1.37f * clock, end = PixelguyGrid.floor(FIT) - PixelguyGrid.cells(shown.rope().end()) * cell;
                List<Marks.Mark> now = onRope(traces, shown, seconds, Wetness.settled(Weather.POURING, seconds));
                for (Marks.Mark drop : now) {
                    if (drop.bottom < 0 || drop.top < end + 0.5f * cell) continue;
                    seen++;
                    boolean fell = false;
                    for (Marks.Mark other : before) fell |= Math.abs(other.x - drop.x) < 0.1 && other.top < drop.top + 0.1;
                    assert fell : "at " + seconds + ", clock " + clock + ": it was not straight above just before: " + drop + ", but " + before;
                }
                before = now;
            }
        }
        assert seen > 1000 : "looked at " + seen;
    }

    /** The rope rushes in and bounces faster than a drop that has let go of its knot falls: it may touch the knot, but once that has passed it, it is gone for good, not left behind up on the rope. */
    static void noDropStaysBehindUpOnTheRope() {
        List<ShowFrame> frames = new ActStage(Act.PIXELGUY_DROP_IN, new Random(3), 20).actFrames();
        float cell = PixelguyGrid.cell(FIT);
        int seen = 0;
        float highest = 0;
        for (int clock = 0; clock < 200; clock++) {
            AllTraces traces = new AllTraces();
            // Rain has one drop at a time on the rope. It gathers at the knot as a single cell, and from then on it no longer slips down.
            boolean there = false, hung = false;
            for (ShowFrame shown : frames) {
                float seconds = shown.seconds() + 1.37f * clock, end = PixelguyGrid.floor(FIT) - PixelguyGrid.cells(shown.rope().end()) * cell;
                List<Marks.Mark> now = onRope(traces, shown, seconds, Wetness.settled(Weather.RAIN, seconds));
                assert now.size() <= 1 : now;
                for (Marks.Mark drop : now) {
                    String at = "at " + shown.seconds() + ", clock " + clock + ": ";
                    assert there || drop.top < 6 * cell : at + "it begins " + drop.top / cell + " cells down the screen: " + drop;
                    hung = there && hung || drop.tall() < 1.5f * cell;
                    if (!hung || drop.bottom < 0) continue;
                    seen++;
                    float up = (end - drop.top) / cell;
                    assert up < RopeRenderer.KNOT + 0.1f : at + up + " cells up on the rope: " + drop;
                    highest = Math.max(highest, up);
                }
                there = !now.isEmpty();
            }
        }
        assert highest > RopeRenderer.KNOT - 0.1f : "none touches the knot higher than " + highest + " cells up";
        assert seen > 1000 : "looked at " + seen;
    }

    /** Every 20 ms of a show in which the weather {@code from} turns to pouring rain after {@code ms}, until all is as wet as it gets and every round has begun anew. */
    private static List<ShowFrame> turningToPouring(Weather from, long ms) {
        ShowAnimator animator = new ShowAnimator(new Random(3));
        animator.setProgram(new ShowProgram(EnumSet.noneOf(Act.class), 60_000));
        animator.setWeather(from);
        List<ShowFrame> frames = new ArrayList<>();
        for (long at = 0; at < ms + 11_000; at += 20) {
            if (at >= ms) animator.setWeather(Weather.POURING);
            frames.add(animator.frameAt(at));
        }
        return frames;
    }

    /** How far a {@code drop} is on its way over {@code car}, 0 at its roof and 1 at its nose; a run begins in the first 0.35 of it. */
    static float alongItsRun(SpriteSurface car, Marks.Mark drop) {
        int ahead = car.mirrored() ? -1 : 1, roof = ahead > 0 ? car.first() : car.last(), nose = (ahead > 0 ? car.last() : car.first()) - 3 * ahead;
        while (car.topAt(roof) != car.highest()) roof += ahead;
        return (car.columnAt(drop.left) - roof) / (float) (nose - roof);
    }

    /** As it begins to pour or the rain grows, the water that is added to a car runs from its roof, and none turns up further along it or below its nose. */
    static void noRunBeginsHalfwayAsTheRainGrows() {
        SportsCar[] cars = {CrashedCars.whole(-0.3f), CrashedCars.orange(-0.3f)};
        SpriteSurface.Kind[] kinds = {SpriteSurface.Kind.SPORTS_CAR, SpriteSurface.Kind.OTHER_CAR};
        for (int k = 0; k < cars.length; k++) {
            SportsCarRenderer renderer = new SportsCarRenderer(kinds[k]);
            renderer.draw(new CasitaRendererTest.Recorder(), cars[k], FIT, PropLight.of(ShowSceneTest.STYLE, HouseLight.TOP_RIGHT), Edges.NONE);
            SpriteSurface car = renderer.surface();
            assert car.showing() && car.mirrored() == (k == 1) : kinds[k];
            for (Weather from : new Weather[] {Weather.SUNNY, Weather.RAIN}) {
                int seen = 0;
                for (int go = 0; go < 20; go++) {
                    AllTraces traces = new AllTraces();
                    List<Marks.Mark> before = null;
                    for (ShowFrame shown : turningToPouring(from, 3000 + 140 * go)) {
                        // Under the sun nothing bursts on the car, so all that is seen on it runs.
                        ShowFrame frame = new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(Weather.SUNNY).sun(SunPosition.TYPICAL_DAY).seconds(shown.seconds()).wetness(shown.wetness()).build();
                        Marks marks = new Marks(WIDTH, HEIGHT);
                        if (traces.prepare(frame, DrawnSprite.sky(frame))) traces.onSprite(marks, frame, car);
                        if (before != null) {
                            for (Marks.Mark drop : marks.all) {
                                seen++;
                                float way = alongItsRun(car, drop);
                                assert way <= 0.37f || cameDown(before, drop, car.cell()) : "from " + from + " to pouring, go " + go + ": at " + shown.seconds() + " a run on the " + kinds[k] + " begins at " + way + " of its way: " + drop;
                            }
                        }
                        before = marks.all;
                    }
                }
                assert seen > 10_000 : from + ": looked at " + seen;
            }
        }
    }

    /** As it begins to pour or the rain grows, a drop that is added to the rope comes down from the top of the screen. */
    static void noDropBeginsHalfwayDownTheRope() {
        float cell = PixelguyGrid.cell(FIT);
        ShowFrame hanging = new ShowFrame.Builder().pose(Pose.NEUTRAL).rope(Rope.of(0.8f, 0.8f, 0, 0)).build();
        for (Weather from : new Weather[] {Weather.SUNNY, Weather.RAIN}) {
            int seen = 0;
            for (int go = 0; go < 20; go++) {
                AllTraces traces = new AllTraces();
                List<Marks.Mark> before = null;
                for (ShowFrame shown : turningToPouring(from, 3000 + 130 * go)) {
                    List<Marks.Mark> now = onRope(traces, hanging, shown.seconds(), shown.wetness());
                    if (before != null) {
                        for (Marks.Mark drop : now) {
                            seen++;
                            assert drop.top < 6 * cell || cameDown(before, drop, cell) : "from " + from + " to pouring, go " + go + ": at " + shown.seconds() + " a drop begins " + drop.top / cell + " cells down the rope: " + drop;
                        }
                    }
                    before = now;
                }
            }
            assert seen > 5000 : from + ": looked at " + seen;
        }
    }

    static void dropsFromTheParachuteReachTheFloor() {
        FigureFit fit = ShowLayout.of(800, 1280).houseAt(0);
        float floor = PixelguyGrid.floor(fit);
        int fell = 0;
        List<Marks.Mark> before = null;
        for (List<Marks.Mark> now : drips(Act.PIXELGUY_PARACHUTE, SpriteSurface.Kind.PARACHUTE, 800, 1280)) {
            if (before != null && now != null && before.size() == 2 && before.get(0).x == before.get(1).x && now.size() != 2) {
                fell++;
                assert before.get(1).bottom > floor - 0.15f * fit.houseWidth() : "gone in the air, " + (floor - before.get(1).bottom) + " px over the floor";
            }
            before = now;
        }
        assert fell > 0 : "none fell";
    }

    /** All light drops on the house in {@code pose} after a rain, {@code clock} seconds on. */
    private static List<Marks.Mark> onHouse(Pose pose, Weather weather, float clock) {
        Marks marks = new Marks(WIDTH, HEIGHT);
        ShowFrame frame = new ShowFrame.Builder().pose(pose).weather(weather).seconds(clock).wetness(Wetness.settled(Weather.RAIN, clock)).build();
        traces(frame).onHouse(marks, frame, DrawnHouse.surface(pose));
        return marks.all;
    }

    /** A hop lifts what hangs from the eaves, but nothing that has let go. */
    static void aLooseDropLeavesTheHouse() {
        int seen = 0;
        for (float clock = 0; clock < 60; clock += 0.05f) {
            List<Marks.Mark> lifted = onHouse(Pose.NEUTRAL.toBuilder().offset(0, -0.3f).build(), Weather.SUNNY, clock);
            for (Marks.Mark drop : onHouse(Pose.NEUTRAL, Weather.SUNNY, clock)) {
                if (Math.abs(drop.x - FIT.centerX()) < 0.5f * HOUSE || drop.y < FIT.centerY() + 0.2f * HOUSE) continue;
                seen++;
                boolean there = false;
                for (Marks.Mark other : lifted) there |= Math.hypot(other.x - drop.x, other.y - drop.y) < 1;
                assert there : "after " + clock + " s the hop moves " + drop;
            }
        }
        assert seen > 50 : "looked at " + seen;
    }

    static void theDeckCatchesWhatFallsOnIt() {
        int seen = 0;
        for (ShowFrame frame : new ActStage(Act.KICKFLIP, new Random(3), 40).actFrames()) {
            HouseSurface surface = DrawnHouse.surface(frame.pose());
            if (!surface.onDeck()) continue;
            float deck = surface.py(CasitaGeometry.FLOOR_Y - frame.pose().skateboard().deckHeight());
            for (Marks.Mark drop : onHouse(frame.pose(), Weather.RAIN, frame.seconds())) {
                seen++;
                assert drop.bottom < deck + 2 : "at " + frame.seconds() + " a drop falls through the deck: " + drop;
            }
        }
        assert seen > 1000 : "looked at " + seen;
    }

    /** As the disguise grows the runs change their lanes, but only while nothing of them shows. */
    static void theRunsFadeWhereTheDisguiseGrows() {
        int seen = 0;
        for (double clock = 0; clock < 40; clock += 1.7) {
            List<Marks.Mark> before = null;
            for (float size = 0; size <= 1; size += 0.01f) {
                WaterShapes water = new WaterShapes();
                WallRuns runs = new WallRuns(water);
                HouseSurface surface = DrawnHouse.surface(Pose.NEUTRAL.toBuilder().disguise(Disguise.of(size, 0)).build());
                for (int i = 0; i < 3; i++) runs.add(surface, clock, i, 1);
                Marks beads = new Marks(WIDTH, HEIGHT);
                water.light.paint(beads, false, -1);
                if (before != null) {
                    for (Marks.Mark bead : before) {
                        if (bead.wide() < 0.0004f * HOUSE) continue;
                        seen++;
                        boolean there = false;
                        for (Marks.Mark other : beads.all) there |= Math.hypot(other.x - bead.x, other.y - bead.y) < 0.01f * HOUSE;
                        assert there : "at size " + size + ", clock " + clock + ", gone or elsewhere: " + bead;
                    }
                }
                before = beads.all;
            }
        }
        assert seen > 1000 : "looked at " + seen;
    }
}
