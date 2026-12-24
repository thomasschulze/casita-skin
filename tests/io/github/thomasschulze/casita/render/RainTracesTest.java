// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.Parachute;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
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
        System.out.println("RainTracesTest passed");
    }

    private static ShowFrame.Builder frame(Weather weather, float seconds) { return new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(weather).sun(SunPosition.TYPICAL_DAY).seconds(seconds); }

    /** The traces of the rain in {@code frame}, or null if it leaves none. */
    private static RainTraces traces(ShowFrame frame) {
        SteppedSky sky = new SteppedSky();
        sky.update(frame.sun(), frame.weather(), ShowLayout.of(WIDTH, HEIGHT), 0);
        RainTraces traces = new RainTraces();
        return traces.prepare(frame, sky) ? traces : null;
    }

    private static List<Marks.Mark> glass(ShowFrame frame) {
        Marks marks = new Marks(WIDTH, HEIGHT);
        RainTraces traces = traces(frame);
        if (traces != null) traces.onGlass(marks, frame, SCREEN, FIT);
        return marks.all;
    }

    private static HouseSurface surface(Pose pose) {
        HouseSurface surface = new HouseSurface(new SolidHouse(new Shading()));
        DrawnHouse.place(surface, pose);
        return surface;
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
        HouseSurface surface = surface(Pose.NEUTRAL);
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
        new WallRuns(water).add(surface(Pose.NEUTRAL), 5, 0, 1);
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
        traces(frame).onHouse(marks, frame, surface(Pose.NEUTRAL));
        int over = 0;
        for (Marks.Mark mark : marks.all) if (mark.bottom < roofOver(mark.x) - 0.012f * HOUSE) over++;
        return over;
    }

    private static float roofOver(float x) {
        HouseSurface surface = surface(Pose.NEUTRAL);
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
            boolean open = shown.parachute().showing() && shown.parachute().state() == Parachute.State.OPEN;
            int drops = onHim(shown);
            if (open) assert drops == 0 : "wet under it at " + shown.seconds();
            if (open) dry++;
            else if (drops > 0) wet++;
        }
        assert dry > 10 && wet > 10 : dry + " dry frames, " + wet + " wet ones";
    }

    private static int onHim(ShowFrame shown) { return drops(shown).size(); }

    private static List<Marks.Mark> drops(ShowFrame shown) {
        ShowFrame frame = new ShowFrame.Builder().pose(shown.pose()).pixelguy(shown.pixelguy()).parachute(shown.parachute()).weather(Weather.POURING).seconds(shown.seconds()).build();
        PixelguyRenderer guy = new PixelguyRenderer();
        guy.draw(new CasitaRendererTest.Recorder(), frame.pixelguy(), frame.pose(), FIT, PropLight.of(ShowSceneTest.STYLE, HouseLight.TOP_RIGHT));
        Marks marks = new Marks(WIDTH, HEIGHT);
        if (guy.surface().showing()) traces(frame).onSprite(marks, frame, guy.surface());
        return marks.all;
    }

    /** Whatever he does, no drop hangs or falls before the upper half of him on the side he looks to, but for what bursts on his head. */
    static void noDropRunsOverHisFace() {
        int seen = 0;
        for (Act act : Act.values()) {
            for (ShowFrame frame : new ActStage(act, new Random(3), 90).actFrames()) {
                if (!frame.pixelguy().showing()) continue;
                PixelguyRenderer guy = new PixelguyRenderer();
                guy.draw(new CasitaRendererTest.Recorder(), frame.pixelguy(), frame.pose(), FIT, PropLight.of(ShowSceneTest.STYLE, HouseLight.TOP_RIGHT));
                SpriteSurface him = guy.surface();
                if (!him.showing()) continue;
                ShapeBatch corner = new ShapeBatch();
                him.addCells(corner, 0, 0, 1);
                Marks first = new Marks(WIDTH, HEIGHT);
                corner.paint(first, false, -1);
                float left = first.all.get(0).left, top = first.all.get(0).top, cell = PixelguyGrid.cell(FIT);
                for (Marks.Mark drop : drops(frame)) {
                    seen++;
                    int column = (int) Math.floor((drop.x - left) / cell), row = (int) Math.floor((drop.y - top) / cell);
                    if (him.topAt(column) < 0 || row <= him.topAt(column) + 1) continue;
                    assert !him.beforeFace(column, row) : act + " at " + frame.seconds() + ": a drop on his face at " + column + ", " + row;
                }
            }
        }
        assert seen > 500 : "looked at " + seen;
    }
}
