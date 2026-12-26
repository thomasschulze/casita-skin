// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.CrashedCars;
import io.github.thomasschulze.casita.animation.Pixelguy;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowAnimator;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.ShowProgram;
import io.github.thomasschulze.casita.animation.SnowCover;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;

public final class SnowTracesTest {
    private static final float WIDTH = 1280, HEIGHT = 800;
    private static final Screen SCREEN = Screen.of(WIDTH, HEIGHT);
    private static final FigureFit FIT = DrawnHouse.FIT;
    private static final float HOUSE = FIT.houseWidth();

    public static void main(String[] args) {
        onlySnowLeavesIt();
        theCapFollowsTheRoofInEveryAct();
        theCapReachesBothEavesOfABentHouse();
        theCapStaysOverTheEyes();
        aSlabSlidesOffWithoutAJump();
        whatFallsLeavesTheHouseAlone();
        pixelCasitaIsSnowedOnInCells();
        theGlassKeepsClearOfTheFace();
        noneLiesOnHisFaceOrHands();
        heIsBareUnderHisParachute();
        heLeavesHisCarAsBareAsHeSatInIt();
        itLiesOnHisCarAndHisParachute();
        itLiesAlikeOnBothCars();
        aFewCallsAreEnough();
        System.out.println("SnowTracesTest passed");
    }

    private static ShowFrame.Builder frame(Weather weather, float seconds) { return new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(weather).sun(SunPosition.TYPICAL_DAY).seconds(seconds); }

    /** The traces of the snow in {@code frame}, or null if it leaves none. */
    private static SnowTraces traces(ShowFrame frame) {
        SteppedSky sky = new SteppedSky();
        sky.update(frame.sun(), frame.weather(), frame.timeOfYear(), ShowLayout.of(WIDTH, HEIGHT), 0);
        SnowTraces traces = new SnowTraces();
        return traces.prepare(frame, sky) ? traces : null;
    }

    /** Keeps the corners of the cap's fills. */
    private static final class Caps extends CasitaRendererTest.Recorder {
        final List<float[]> all = new ArrayList<>();
        @Override public void fillRoundedPolygon(float[] points, float[] cuts, int argb) { all.add(points.clone()); }
    }

    static void onlySnowLeavesIt() {
        for (Weather weather : Weather.values()) assert (traces(frame(weather, 5).build()) != null) == (weather == Weather.SNOW || weather == Weather.SLEET) : weather;
        assert traces(frame(Weather.SUNNY, 5).snowCover(SnowCover.settled(Weather.SNOW)).build()) != null : "it lies on after the snowfall";
    }

    /** Bent, leaning, squashed or turned: the cap's lower edge lies on the house and its upper one rises from the roof's edge. */
    static void theCapFollowsTheRoofInEveryAct() {
        int[] seen = {0};
        DrawnHouse.inEveryAct((pose, surface, house, at) -> {
            ShowFrame frame = frame(Weather.SNOW, 5).pose(pose).build();
            Caps caps = new Caps();
            traces(frame).onHouse(caps, frame, surface);
            if (caps.all.isEmpty()) {
                assert !surface.upright() : at + ": no cap";
                return;
            }
            assert caps.all.size() == 3 : at + ": " + caps.all.size() + " fills";
            float[] cap = caps.all.get(2);
            int across = cap.length / 4;
            for (int i = 0; i < across; i++) {
                int back = 2 * across - 1 - i;
                float topX = cap[2 * i], topY = cap[2 * i + 1], lowX = cap[2 * back], lowY = cap[2 * back + 1];
                double high = Math.hypot(topX - lowX, topY - lowY);
                assert high < 0.08 * HOUSE : at + ": " + high + " high at " + topX;
                if (high < 0.01 * HOUSE) continue;
                seen[0]++;
                assert house.filled.intersects(new Rectangle2D.Float(lowX - 1.5f, lowY - 1.5f, 3, 3))
                        : at + ": it hangs in the air at " + lowX + ", " + lowY;
                assert !house.filled.contains(topX, topY) : at + ": its top lies in the house at " + topX + ", " + topY;
            }
        });
        assert seen[0] > 5000 : "looked at " + seen[0];
    }

    /** Bent, its eaves are elsewhere: the cap ends at each of them, neither short of it nor down the wall. */
    static void theCapReachesBothEavesOfABentHouse() {
        for (int bend = -14; bend <= 14; bend += 7) {
            Pose pose = Pose.NEUTRAL.toBuilder().bend(bend).build();
            HouseSurface surface = DrawnHouse.surface(pose);
            ShowFrame frame = frame(Weather.SNOW, 5).pose(pose).build();
            Caps caps = new Caps();
            traces(frame).onHouse(caps, frame, surface);
            float[] cap = caps.all.get(2);
            for (int side = -1; side <= 1; side += 2) {
                float eaveX = surface.px(surface.bodyX(0.5f * side, CasitaGeometry.EAVE_Y)), eaveY = surface.py(surface.bodyY(0.5f * side, CasitaGeometry.EAVE_Y));
                double nearest = Double.MAX_VALUE;
                for (int i = 0; i < cap.length / 4; i++) {
                    int back = cap.length / 2 - 1 - i;
                    if (Math.hypot(cap[2 * i] - cap[2 * back], cap[2 * i + 1] - cap[2 * back + 1]) < 0.01 * HOUSE) continue;
                    nearest = Math.min(nearest, Math.hypot(cap[2 * back] - eaveX, cap[2 * back + 1] - eaveY));
                    boolean its = side < 0 ? cap[2 * back] < FIT.centerX() : cap[2 * back] > FIT.centerX();
                    assert !its || cap[2 * back + 1] < eaveY + 0.02f * HOUSE : "bent " + bend + ": down the wall by " + (cap[2 * back + 1] - eaveY) / HOUSE + " on side " + side;
                }
                assert nearest < 0.07 * HOUSE : "bent " + bend + ": it ends " + nearest / HOUSE + " from the eave of side " + side;
            }
        }
    }

    static void theCapStaysOverTheEyes() {
        Marks drawn = new Marks(WIDTH, HEIGHT);
        new CasitaRenderer().draw(drawn, Pose.NEUTRAL, ShowSceneTest.STYLE, FIT, HouseLight.TOP_RIGHT);
        ShowFrame frame = frame(Weather.SNOW, 5).build();
        Caps caps = new Caps();
        traces(frame).onHouse(caps, frame, DrawnHouse.surface(Pose.NEUTRAL));
        int parts = 0;
        for (Marks.Mark part : drawn.all) {
            if ((part.argb & 0xFFFFFF) != (ShowSceneTest.STYLE.featureColor() & 0xFFFFFF)) continue;
            parts++;
            for (float[] cap : caps.all) {
                for (int i = 0; i < cap.length; i += 2) assert Math.abs(cap[i] - part.x) > part.wide() / 2 || cap[i + 1] < part.top - 0.05f * HOUSE : "over " + part;
            }
        }
        assert parts >= 3 : parts;
    }

    /** From frame to frame the snow over the roof changes by no more than a slab at its fastest takes over the eave, 0.027 house widths of one 0.07 high, and what grows. */
    static void aSlabSlidesOffWithoutAJump() {
        for (Weather weather : new Weather[] {Weather.SNOW, Weather.SLEET}) {
            ShowAnimator animator = new ShowAnimator(new Random(3));
            animator.setProgram(new ShowProgram(EnumSet.noneOf(Act.class), 60_000));
            animator.setWeather(weather);
            double before = -1, least = Double.MAX_VALUE, most = 0;
            int slides = 0;
            for (long ms = 0; ms < 100_000; ms += 20) {
                ShowFrame frame = animator.frameAt(ms);
                Caps caps = new Caps();
                traces(frame).onHouse(caps, frame, DrawnHouse.surface(frame.pose()));
                double area = caps.all.isEmpty() ? 0 : Math.abs(CasitaRendererTest.area(caps.all.get(2))) / HOUSE / HOUSE;
                assert before < 0 || Math.abs(area - before) < 0.0028 : weather + " after " + ms + " ms from " + before + " to " + area;
                if (frame.snowCover().since(0) == 0) slides++;
                before = area;
                least = Math.min(least, area);
                most = Math.max(most, area);
            }
            assert slides > 0 && least < 0.75 * most : weather + ": " + slides + " slides, from " + least + " to " + most;
        }
    }

    /** However the house jumps about, the lumps and crumbs that have left it fall on as they would have. */
    static void whatFallsLeavesTheHouseAlone() {
        int seen = 0;
        SteppedSky sky = new SteppedSky();
        SnowTraces still = new SnowTraces(), moved = new SnowTraces();
        Pose away = Pose.NEUTRAL.toBuilder().offset(0.3f, 0.1f).tilt(25).turn(60).build();
        ActStage stage = new ActStage(Act.HAPPY, new Random(3), 20);
        stage.animator().setWeather(Weather.SNOW);
        for (ShowFrame shown : stage.actFrames()) {
            SnowCover snow = shown.snowCover();
            if (snow.since(0) > 2) continue;
            ShowFrame here = frame(Weather.SNOW, shown.seconds()).snowCover(snow).build(), there = frame(Weather.SNOW, shown.seconds()).snowCover(snow).pose(snow.since(0) > 0.62f ? away : Pose.NEUTRAL).build();
            sky.update(here.sun(), here.weather(), here.timeOfYear(), ShowLayout.of(WIDTH, HEIGHT), 0);
            still.prepare(here, sky);
            moved.prepare(there, sky);
            Marks a = new Marks(WIDTH, HEIGHT), b = new Marks(WIDTH, HEIGHT);
            still.onHouse(a, here, DrawnHouse.surface(here.pose()));
            DrawnHouse.check(there.pose(), "", (pose, surface, house, at) -> moved.onHouse(b, there, surface));
            if (there.pose() != away) continue;
            for (Marks.Mark lump : a.all) {
                // Those that had left by the time the house jumped are by now this far down.
                float fallen = lump.y - FIT.centerY() - CasitaGeometry.EAVE_Y * HOUSE;
                float since = snow.since(0) - 0.62f;
                if (fallen < (0.1f + since + 1.3f * since * since) * HOUSE) continue;
                seen++;
                double nearest = Double.MAX_VALUE;
                for (Marks.Mark other : b.all) nearest = Math.min(nearest, Math.hypot(other.x - lump.x, other.y - lump.y));
                assert nearest < 0.002 * HOUSE : snow.since(0) + " s after it let go, " + nearest / HOUSE + " from where it would be: " + lump;
            }
        }
        assert seen > 50 : "looked at " + seen;
    }

    static void pixelCasitaIsSnowedOnInCells() {
        Pose pose = Pose.NEUTRAL.toBuilder().pixelation(1).build();
        ShowFrame frame = frame(Weather.SNOW, 5).pose(pose).build();
        int[] shapes = {0};
        traces(frame).onHouse(new CasitaRendererTest.Recorder() {
            @Override public void fillShapes(float[] points, int corners, int count, boolean soft, int argb) {
                assert !soft : "cells have sharp corners";
                shapes[0] += count;
            }
            @Override public void fillRoundedPolygon(float[] points, float[] cuts, int argb) { throw new AssertionError("no smooth cap"); }
        }, frame, DrawnHouse.surface(pose));
        assert shapes[0] > 30 : shapes[0];
    }

    static void theGlassKeepsClearOfTheFace() {
        int seen = 0;
        for (Weather weather : new Weather[] {Weather.SNOW, Weather.SLEET}) {
            for (float seconds = 0; seconds < 600; seconds += 0.7f) {
                ShowFrame frame = frame(weather, seconds).build();
                Marks marks = new Marks(WIDTH, HEIGHT);
                traces(frame).onGlass(marks, frame, SCREEN, FIT);
                for (Marks.Mark mark : marks.all) {
                    seen++;
                    assert Math.abs(mark.x - FIT.centerX()) > 0.32f * HOUSE || Math.abs(mark.y - FIT.centerY() - 0.12f * HOUSE) > 0.24f * HOUSE : weather + " puts a flake on the face: " + mark;
                }
            }
        }
        assert seen > 5000 : "looked at " + seen;
    }

    private interface OnHim { void check(ShowFrame frame, SpriteSurface him, List<Marks.Mark> snow); }

    private static void inEveryAct(OnHim check) {
        for (Act act : Act.values()) {
            for (ShowFrame shown : new ActStage(act, new Random(3), 90).actFrames()) {
                if (!shown.pixelguy().showing()) continue;
                ShowFrame frame = frame(Weather.SNOW, shown.seconds()).act(act).pose(shown.pose()).pixelguy(shown.pixelguy()).parachute(shown.parachute())
                        .build();
                PixelguyRenderer guy = new PixelguyRenderer();
                guy.draw(new CasitaRendererTest.Recorder(), frame.pixelguy(), frame.pose(), FIT, PropLight.of(ShowSceneTest.STYLE, HouseLight.TOP_RIGHT));
                if (!guy.surface().showing()) continue;
                Marks marks = new Marks(WIDTH, HEIGHT);
                traces(frame).onSprite(marks, frame, guy.surface());
                check.check(frame, guy.surface(), marks.all);
            }
        }
    }

    /** Snow on a sprite lies in or right on the topmost cell of each column it covers and rises up to 2 cells over it: none of it is in the air. */
    private static void assertLies(SpriteSurface sprite, Marks.Mark mark, String at) {
        int row = sprite.rowAt(mark.bottom) - 1, highest = sprite.rowAt(mark.top);
        for (int column = sprite.columnAt(mark.left); column < sprite.columnAt(mark.right); column++) {
            int over = sprite.topAt(column) - row;
            assert sprite.topAt(column) >= 0 && over >= 0 && over <= 1 : at + ": not on the " + sprite.kind() + " in column " + column + ", row " + row + ", its top at " + sprite.topAt(column);
            assert sprite.topAt(column) - highest <= 2 : at + ": " + (sprite.topAt(column) - highest) + " cells high on the " + sprite.kind() + " in column " + column;
        }
    }

    /** Whatever he does, what lies on him lies on the top of a column, and never on his skin. */
    static void noneLiesOnHisFaceOrHands() {
        int[] seen = {0};
        inEveryAct((frame, him, snow) -> {
            for (Marks.Mark mark : snow) {
                seen[0]++;
                String at = frame.act() + " at " + frame.seconds() + ", " + frame.pixelguy();
                assertLies(him, mark, at);
                for (int column = him.columnAt(mark.left); column < him.columnAt(mark.right); column++) assert !him.skinAtTop(column) : at + ": on his skin in column " + column;
            }
        });
        assert seen[0] > 500 : "looked at " + seen[0];
    }

    static void heIsBareUnderHisParachute() {
        int bare = 0;
        ActStage stage = new ActStage(Act.PIXELGUY_PARACHUTE, new Random(3), 100);
        stage.animator().setWeather(Weather.SNOW);
        for (ShowFrame shown : stage.actFrames()) {
            if (!shown.pixelguy().showing() || !shown.parachute().sheltering()) continue;
            bare++;
            assert shown.snowCover().onPixelguy() == 0 : "at " + shown.seconds();
        }
        assert bare > 10 : bare;
    }

    /** The crash test dummy has a roof over him until he flies out, so he leaves the car without snow; it gathers on him once he gets up. */
    static void heLeavesHisCarAsBareAsHeSatInIt() {
        ActStage stage = new ActStage(Act.PIXELGUY_CRASH_TEST, new Random(3), 20);
        stage.animator().setWeather(Weather.SNOW);
        int flew = 0;
        float most = 0;
        for (ShowFrame shown : stage.actFrames()) {
            if (!shown.pixelguy().showing()) continue;
            if (shown.pixelguy().move() == Pixelguy.Move.DUMMY_FLY) {
                flew++;
                assert shown.snowCover().onPixelguy() == 0 : shown.snowCover().onPixelguy() + " of it on him as he flies, at " + shown.seconds();
            }
            most = Math.max(most, shown.snowCover().onPixelguy());
        }
        assert flew > 60 && most > 0.5f : "looked at " + flew + ", later up to " + most;
    }

    static void itLiesOnHisCarAndHisParachute() {
        for (Act act : new Act[] {Act.PIXELGUY_DRIVE_IN, Act.PIXELGUY_PARACHUTE}) {
            int seen = 0, lying = 0;
            for (ShowFrame shown : new ActStage(act, new Random(3), 100).actFrames()) {
                PropLight light = PropLight.of(ShowSceneTest.STYLE, HouseLight.TOP_RIGHT);
                SportsCarRenderer car = new SportsCarRenderer(SpriteSurface.Kind.SPORTS_CAR);
                ParachuteRenderer parachute = new ParachuteRenderer();
                if (shown.sportsCar().showing()) car.draw(new CasitaRendererTest.Recorder(), shown.sportsCar(), FIT, light, Edges.NONE);
                if (shown.parachute().sheltering()) parachute.draw(new CasitaRendererTest.Recorder(), shown.parachute(), FIT, light);
                SpriteSurface thing = act == Act.PIXELGUY_DRIVE_IN ? car.surface() : parachute.surface();
                if (!thing.showing()) continue;
                ShowFrame frame = frame(Weather.SNOW, shown.seconds()).pose(shown.pose()).sportsCar(shown.sportsCar()).parachute(shown.parachute()).build();
                Marks marks = new Marks(WIDTH, HEIGHT);
                traces(frame).onSprite(marks, frame, thing);
                assert marks.cost.calls <= 2 : marks.cost.calls + " calls";
                for (Marks.Mark mark : marks.all) assertLies(thing, mark, act + " at " + shown.seconds());
                seen++;
                if (marks.all.size() >= 6) lying++;
            }
            assert seen > 10 && lying > 0.8 * seen : act + ": on " + lying + " of " + seen;
        }
    }

    /** The orange car carries as much as the yellow one over time. */
    static void itLiesAlikeOnBothCars() {
        double[] lies = new double[2];
        for (float seconds = 0; seconds < 400; seconds += 1.7f) {
            for (int i = 0; i < 2; i++) {
                SportsCarRenderer car = new SportsCarRenderer(i == 0 ? SpriteSurface.Kind.SPORTS_CAR : SpriteSurface.Kind.OTHER_CAR);
                car.draw(new CasitaRendererTest.Recorder(), i == 0 ? CrashedCars.whole(0) : CrashedCars.orange(0), FIT, PropLight.of(ShowSceneTest.STYLE, HouseLight.TOP_RIGHT), Edges.NONE);
                assert car.surface().showing();
                ShowFrame frame = frame(Weather.SNOW, seconds).build();
                Marks marks = new Marks(WIDTH, HEIGHT);
                traces(frame).onSprite(marks, frame, car.surface());
                for (Marks.Mark mark : marks.all) {
                    assertLies(car.surface(), mark, "standing, at " + seconds);
                    lies[i] += mark.wide() * mark.tall() / PixelguyGrid.cell(FIT) / PixelguyGrid.cell(FIT);
                }
            }
        }
        assert lies[0] > 10_000 && Math.abs(lies[1] / lies[0] - 1) < 0.1 : lies[0] + " cells on the yellow car and " + lies[1] + " on the orange one";
    }

    static void aFewCallsAreEnough() {
        int most = 0;
        for (float seconds = 0; seconds < 300; seconds += 0.9f) {
            for (Weather weather : new Weather[] {Weather.SNOW, Weather.SLEET}) {
                ShowFrame frame = frame(weather, seconds).build();
                Marks house = new Marks(WIDTH, HEIGHT), glass = new Marks(WIDTH, HEIGHT);
                traces(frame).onHouse(house, frame, DrawnHouse.surface(Pose.NEUTRAL));
                traces(frame).onGlass(glass, frame, SCREEN, FIT);
                assert house.cost.calls <= 5 && glass.cost.calls <= 8 : weather + ": " + house.cost.calls + " on the house, " + glass.cost.calls + " on the glass";
                most = Math.max(most, house.cost.calls + glass.cost.calls);
            }
        }
        assert most > 6 : most;
    }
}
