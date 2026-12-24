// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowAnimator;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.ShowProgram;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public final class HailTracesTest {
    private static final float WIDTH = 1280, HEIGHT = 800;
    private static final Screen SCREEN = Screen.of(WIDTH, HEIGHT);
    private static final FigureFit FIT = DrawnHouse.FIT;
    private static final float HOUSE = FIT.houseWidth();

    public static void main(String[] args) {
        onlyHailLeavesIt();
        noStoneIsInTheHouse();
        theyHopAndFallOverTheEave();
        nothingSwitchesWithTheWeather();
        pixelCasitaIsHitInCells();
        theGlassKeepsClearOfTheFace();
        nonePassesHisFace();
        aFewCallsAreEnough();
        System.out.println("HailTracesTest passed");
    }

    private static ShowFrame.Builder frame(Weather weather, float seconds) { return new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(weather).sun(SunPosition.TYPICAL_DAY).seconds(seconds); }

    /** The traces of the hail in {@code frame}, or null if it leaves none. */
    private static HailTraces traces(ShowFrame frame) {
        SteppedSky sky = new SteppedSky();
        sky.update(frame.sun(), frame.weather(), ShowLayout.of(WIDTH, HEIGHT), 0);
        HailTraces traces = new HailTraces();
        return traces.prepare(frame, sky) ? traces : null;
    }

    /** Where the stones are in {@code frame} on the house at rest and on the glass. */
    private static Marks marks(ShowFrame frame) {
        Marks marks = new Marks(WIDTH, HEIGHT);
        HailTraces traces = traces(frame);
        if (traces == null) return marks;
        traces.onHouse(marks, frame, DrawnHouse.surface(Pose.NEUTRAL));
        traces.onGlass(marks, frame, SCREEN, FIT);
        return marks;
    }

    static void onlyHailLeavesIt() {
        for (Weather weather : Weather.values()) assert (traces(frame(weather, 5).build()) != null) == (weather == Weather.HAIL) : weather;
    }

    /** In every pose the stones that touch the roof lie on it, those over the eave fall beside the house; both but for a hair. */
    static void noStoneIsInTheHouse() {
        int[] at = {0};
        DrawnHouse.inEveryAct((pose, surface, house, name) -> {
            ShowFrame frame = frame(Weather.HAIL, 0.37f * at[0]++).pose(pose).build();
            if (!surface.upright()) return;
            Marks marks = new Marks(WIDTH, HEIGHT);
            traces(frame).onHouse(marks, frame, surface);
            for (Marks.Mark stone : marks.all) assert !house.filled.contains(stone.x, stone.y + 0.001f * HOUSE) : name + ": " + stone;
        });
        assert at[0] > 300 : "looked at " + at[0];
    }

    static void theyHopAndFallOverTheEave() {
        int over = 0, beside = 0;
        HouseSurface house = DrawnHouse.surface(Pose.NEUTRAL);
        for (int i = 0; i < 1500; i++) {
            ShowFrame frame = frame(Weather.HAIL, 0.04f * i).build();
            Marks marks = new Marks(WIDTH, HEIGHT);
            traces(frame).onHouse(marks, frame, house);
            for (Marks.Mark stone : marks.all) {
                if (!house.roofAt((stone.x - FIT.centerX()) / HOUSE)) {
                    if (stone.y > FIT.centerY()) beside++;
                } else if (stone.y < house.py(house.edgeY()) - 0.03f * HOUSE) {
                    over++;
                }
            }
        }
        assert over > 200 && beside > 200 : over + " in the air over the roof, " + beside + " beside the walls";
    }

    /** The places of the marks, each with its size. */
    private static Set<String> places(ShowFrame frame) {
        Set<String> places = new HashSet<>();
        for (Marks.Mark mark : marks(frame).all) places.add(Math.round(mark.x) + " " + Math.round(mark.y) + " " + Math.round(mark.wide()));
        return places;
    }

    /** It hails from second 4 to second 12 of the show: then the stones are those of a hail that never stops, but each is there from its throw to its end or not at all. */
    static void nothingSwitchesWithTheWeather() {
        ShowAnimator animator = new ShowAnimator(new Random(5));
        animator.setProgram(new ShowProgram(EnumSet.noneOf(Act.class), 60_000));
        animator.setWeather(Weather.CLOUDY);
        int some = 0;
        for (int ms = 0; ms <= 16_000; ms += 20) {
            if (ms == 4000) animator.setWeather(Weather.HAIL);
            if (ms == 12_000) animator.setWeather(Weather.CLOUDY);
            ShowFrame shown = animator.frameAt(ms);
            Set<String> now = places(shown), all = places(frame(Weather.HAIL, shown.seconds()).build());
            assert all.containsAll(now) : "at " + ms + " ms one that is nowhere else";
            if (ms <= 4000 || ms > 12_000 + 1000 * HailTraces.LASTS_S + 100) assert now.isEmpty() : "at " + ms + " ms: " + now;
            if (ms > 4000 + 1000 * HailTraces.LASTS_S && ms < 12_000) assert now.equals(all) : "at " + ms + " ms not all of them";
            if (!now.isEmpty() && now.size() < all.size()) some++;
        }
        assert some > 50 : "they come and go one by one, in " + some + " frames";
    }

    static void pixelCasitaIsHitInCells() {
        HouseSurface house = DrawnHouse.surface(Pose.NEUTRAL.toBuilder().pixelation(1).build());
        float cell = house.cell() * HOUSE;
        int seen = 0;
        for (float seconds = 0; seconds < 20; seconds += 0.3f) {
            ShowFrame frame = frame(Weather.HAIL, seconds).pose(house.pose()).build();
            Marks marks = new Marks(WIDTH, HEIGHT);
            traces(frame).onHouse(marks, frame, house);
            for (Marks.Mark stone : marks.all) {
                seen++;
                assert Math.abs(stone.wide() - cell) < 0.01 && Math.abs(stone.tall() - cell) < 0.01 : stone;
            }
        }
        assert seen > 50 : "looked at " + seen;
    }

    static void theGlassKeepsClearOfTheFace() {
        int seen = 0;
        for (float seconds = 0; seconds < 400; seconds += 0.07f) {
            ShowFrame frame = frame(Weather.HAIL, seconds).build();
            Marks marks = new Marks(WIDTH, HEIGHT);
            traces(frame).onGlass(marks, frame, SCREEN, FIT);
            for (Marks.Mark mark : marks.all) {
                seen++;
                assert Math.abs(mark.x - FIT.centerX()) > 0.2f * HOUSE || Math.abs(mark.y - FIT.centerY() - FaceClearance.MIDDLE_Y * HOUSE) > 0.2f * HOUSE : "at " + seconds + " before the face: " + mark;
            }
        }
        assert seen > 1000 : "looked at " + seen;
    }

    static void nonePassesHisFace() {
        int seen = 0;
        for (Act act : Act.values()) {
            for (ShowFrame shown : new ActStage(act, new Random(3), 90).actFrames()) {
                if (!shown.pixelguy().showing()) continue;
                ShowFrame frame = frame(Weather.HAIL, shown.seconds()).pose(shown.pose()).pixelguy(shown.pixelguy()).build();
                PixelguyRenderer guy = new PixelguyRenderer();
                guy.draw(new CasitaRendererTest.Recorder(), frame.pixelguy(), frame.pose(), FIT, PropLight.of(ShowSceneTest.STYLE, HouseLight.TOP_RIGHT));
                SpriteSurface him = guy.surface();
                if (!him.showing()) continue;
                Marks marks = new Marks(WIDTH, HEIGHT);
                HailTraces traces = traces(frame);
                traces.onSprite(marks, frame, him);
                assert marks.cost.calls <= 2 : marks.cost.calls + " calls";
                seen += marks.all.size();
                for (Marks.Mark stone : marks.all) {
                    int column = him.columnAt(stone.x), row = him.rowAt(stone.y);
                    if (him.topAt(column) >= 0 && row > him.topAt(column) + 1) assert !him.beforeFace(column, row) : act + " at " + frame.seconds() + ": a stone before his face";
                }
            }
        }
        assert seen > 500 : "looked at " + seen;
    }

    static void aFewCallsAreEnough() {
        for (float seconds = 0; seconds < 60; seconds += 0.3f) {
            int calls = marks(frame(Weather.HAIL, seconds).build()).cost.calls;
            assert calls <= 5 : "at " + seconds + ": " + calls;
        }
    }
}
