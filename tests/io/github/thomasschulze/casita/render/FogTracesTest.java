// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.Random;

public final class FogTracesTest {
    private static final FigureFit FIT = DrawnHouse.FIT;
    private static final float HOUSE = FIT.houseWidth();
    private static final float[][] SCREENS = {{1280, 800}, {800, 1280}, {1920, 1080}};

    public static void main(String[] args) {
        onlyFogLeavesIt();
        theDewLiesUnderTheRoofsEdge();
        aDropRunsDownAndFallsBesideTheHouse();
        pixelCasitaHasDewInCells();
        theMistLeavesTheFaceClear();
        theWayIsWipedInTheMist();
        nothingJumpsAsItComes();
        noneGlintsOnHisFace();
        aFewCallsAreEnough();
        System.out.println("FogTracesTest passed");
    }

    private static ShowFrame.Builder frame(Weather weather, float seconds) { return new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(weather).sun(SunPosition.TYPICAL_DAY).seconds(seconds); }

    private static boolean prepare(FogTraces traces, ShowFrame frame) {
        SteppedSky sky = new SteppedSky();
        sky.update(frame.sun(), frame.weather(), ShowLayout.of(1280, 800), 0);
        return traces.prepare(frame, sky);
    }

    private static Marks onHouse(FogTraces traces, ShowFrame frame, HouseSurface house) {
        Marks marks = new Marks(1280, 800);
        prepare(traces, frame);
        traces.onHouse(marks, frame, house);
        return marks;
    }

    private static Marks onGlass(FogTraces traces, ShowFrame frame, float[] screen) {
        Marks marks = new Marks(screen[0], screen[1]);
        prepare(traces, frame);
        traces.onGlass(marks, frame, Screen.of(screen[0], screen[1]), ShowLayout.of(screen[0], screen[1]).houseAt(0));
        return marks;
    }

    static void onlyFogLeavesIt() {
        for (Weather weather : Weather.values()) assert prepare(new FogTraces(), frame(weather, 5).build()) == (weather == Weather.FOG) : weather;
        assert prepare(new FogTraces(), frame(Weather.SUNNY, 5).mist(0.3f).build()) : "it goes slowly after the fog";
    }

    /** Whatever the house does, each bead is on it, near its roof's edge; before the drop hangs, which is off it. */
    static void theDewLiesUnderTheRoofsEdge() {
        int[] at = {0};
        DrawnHouse.inEveryAct((pose, surface, house, name) -> {
            // Neither drop is off the roof then.
            ShowFrame frame = frame(Weather.FOG, 13 * at[0] + 1.5f + 0.02f * (at[0]++ % 100)).pose(pose).build();
            Marks marks = onHouse(new FogTraces(), frame, surface);
            assert marks.all.size() > 40 : name + ": " + marks.all.size();
            for (Marks.Mark bead : marks.all) assert house.filled.contains(bead.x, bead.y) : name + ": " + bead;
        });
        assert at[0] > 300 : "looked at " + at[0];
    }

    static void aDropRunsDownAndFallsBesideTheHouse() {
        FogTraces traces = new FogTraces();
        HouseSurface house = DrawnHouse.surface(Pose.NEUTRAL);
        int beside = 0, most = 0, least = 1000;
        for (int i = 0; i < 13 * 50; i++) {
            Marks marks = onHouse(traces, frame(Weather.FOG, 26 + 0.02f * i).build(), house);
            int beads = 0;
            for (Marks.Mark mark : marks.all) {
                float x = (mark.x - FIT.centerX()) / HOUSE, y = (mark.y - FIT.centerY()) / HOUSE;
                if (y > CasitaGeometry.EAVE_Y + 0.12f) {
                    beside++;
                    assert Math.abs(x) > 0.5f : "one falls before the wall: " + mark;
                } else if (x > 0 && Math.abs(x) < 0.48f) {
                    beads++;
                }
            }
            most = Math.max(most, beads);
            least = Math.min(least, beads);
        }
        assert beside > 40 : beside + " beside the walls";
        assert least < 0.4 * most : "the drop wipes its slope: from " + most + " to " + least;
    }

    static void pixelCasitaHasDewInCells() {
        HouseSurface house = DrawnHouse.surface(Pose.NEUTRAL.toBuilder().pixelation(1).build());
        float cell = house.cell() * HOUSE;
        int seen = 0;
        FogTraces traces = new FogTraces();
        for (int i = 0; i < 26 * 20; i++) {
            for (Marks.Mark mark : onHouse(traces, frame(Weather.FOG, 0.05f * i).pose(house.pose()).build(), house).all) {
                seen++;
                assert Math.abs(mark.wide() - cell) < 0.01 && Math.abs(mark.tall() - cell) < 0.01 : mark;
            }
        }
        assert seen > 2000 : "looked at " + seen;
    }

    /** Neither the mist nor its drops come before the face, whatever the screen. */
    static void theMistLeavesTheFaceClear() {
        for (float[] screen : SCREENS) {
            FigureFit fit = ShowLayout.of(screen[0], screen[1]).houseAt(0);
            for (float seconds = 0; seconds < 300; seconds += 0.9f) {
                for (Marks.Mark mark : onGlass(new FogTraces(), frame(Weather.FOG, seconds).build(), screen).all) {
                    float x = Math.max(mark.left, Math.min(mark.right, fit.centerX())), y = Math.max(mark.top, Math.min(mark.bottom, fit.centerY() + FaceClearance.MIDDLE_Y * fit.houseWidth()));
                    float off = Math.max(Math.abs(x - fit.centerX()) / 0.3f, Math.abs(y - fit.centerY() - FaceClearance.MIDDLE_Y * fit.houseWidth()) / 0.22f) / fit.houseWidth();
                    assert off > 1 : screen[0] + " wide, at " + seconds + " before the face: " + mark;
                }
            }
        }
    }

    static void theWayIsWipedInTheMist() {
        int seen = 0;
        for (float[] screen : SCREENS) {
            float side = Math.min(screen[0], screen[1]);
            for (float seconds = 0; seconds < 200; seconds += 0.5f) {
                for (Marks.Mark mark : onGlass(new FogTraces(), frame(Weather.FOG, seconds).build(), screen).of("shaded")) {
                    if (mark.wide() > 0.1f * side || mark.tall() < 0.1f * side) continue;
                    seen++;
                    float in = Math.min(mark.x, screen[0] - mark.x);
                    assert in < 0.2f * side : "a way of " + mark + " on " + screen[0];
                }
            }
        }
        assert seen > 100 : "looked at " + seen;
    }

    static void nothingJumpsAsItComes() {
        FogTraces traces = new FogTraces();
        Marks before = null;
        for (int i = 1; i <= 400; i++) {
            Marks now = onGlass(traces, frame(Weather.FOG, 0.02f * i).mist(i / 400f).build(), SCREENS[0]);
            if (i > 1) {
                assert Math.abs(strongest(now, "glow") - strongest(before, "glow")) < 0.012 : "at " + i;
                assert Math.abs(strongest(now, "shaded") - strongest(before, "shaded")) < 0.07 : "at " + i;
            }
            before = now;
        }
    }

    private static float strongest(Marks marks, String kind) {
        float most = 0;
        for (Marks.Mark mark : marks.of(kind)) most = Math.max(most, mark.alpha());
        return most;
    }

    static void noneGlintsOnHisFace() {
        int seen = 0;
        for (Act act : Act.values()) {
            for (ShowFrame shown : new ActStage(act, new Random(3), 90).actFrames()) {
                if (!shown.pixelguy().showing()) continue;
                ShowFrame frame = frame(Weather.FOG, shown.seconds()).pose(shown.pose()).pixelguy(shown.pixelguy()).build();
                PixelguyRenderer guy = new PixelguyRenderer();
                guy.draw(new CasitaRendererTest.Recorder(), frame.pixelguy(), frame.pose(), FIT, PropLight.of(ShowSceneTest.STYLE, HouseLight.TOP_RIGHT));
                SpriteSurface him = guy.surface();
                if (!him.showing()) continue;
                FogTraces traces = new FogTraces();
                prepare(traces, frame);
                Marks marks = new Marks(1280, 800);
                traces.onSprite(marks, frame, him);
                assert marks.cost.calls <= 1;
                for (Marks.Mark glint : marks.all) {
                    seen++;
                    assert !him.beforeFace((int) Math.floor((glint.x - him.x(0)) / him.cell()), (int) Math.floor((glint.y - him.y(0)) / him.cell())) : act + ": on his face";
                }
            }
        }
        assert seen > 500 : "looked at " + seen;
    }

    static void aFewCallsAreEnough() {
        FogTraces traces = new FogTraces();
        int most = 0;
        for (float seconds = 0; seconds < 200; seconds += 0.3f) {
            assert onHouse(traces, frame(Weather.FOG, seconds).build(), DrawnHouse.surface(Pose.NEUTRAL)).cost.calls <= 2;
            most = Math.max(most, onGlass(traces, frame(Weather.FOG, seconds).build(), SCREENS[0]).cost.calls);
        }
        assert most <= 40 : most + " on the glass";
    }
}
