// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowAnimator;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.ShowProgram;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class HailTracesTest {
    private static final float WIDTH = 1280, HEIGHT = 800;
    private static final Screen SCREEN = Screen.of(WIDTH, HEIGHT);
    private static final FigureFit FIT = DrawnHouse.FIT;
    private static final float HOUSE = FIT.houseWidth();
    private static final HailTraces TRACES = new HailTraces();

    public static void main(String[] args) {
        onlyHailLeavesIt();
        noStoneIsInTheHouse();
        theyHopAndFallOverTheEave();
        noneJumpsOnItsWay();
        nothingSwitchesWithTheWeather();
        pixelCasitaIsHitInCells();
        theGlassKeepsClearOfTheFace();
        nonePassesHisFace();
        noneFallsBeforeHisThings();
        eachIsThrownBeforeItHops();
        aStoneTheRoofMissedNeverFalls();
        aFewCallsAreEnough();
        System.out.println("HailTracesTest passed");
    }

    private static ShowFrame.Builder frame(Weather weather, float seconds) { return new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(weather).sun(SunPosition.TYPICAL_DAY).seconds(seconds); }

    /** The traces of the hail in {@code frame}, or null if it leaves none. */
    private static HailTraces traces(ShowFrame frame) {
        HailTraces traces = new HailTraces();
        return traces.prepare(frame, DrawnSprite.sky(frame)) ? traces : null;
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

    /** Also one that goes over the eave in the midst of a hop is still there a moment later, close by. */
    static void noneJumpsOnItsWay() {
        HouseSurface house = DrawnHouse.surface(Pose.NEUTRAL);
        Marks before = new Marks(WIDTH, HEIGHT);
        for (int i = 0; i < 24_000; i++) {
            ShowFrame frame = frame(Weather.HAIL, 0.005f * i).build();
            if (i == 0) TRACES.prepare(frame, DrawnSprite.sky(frame));
            Marks now = new Marks(WIDTH, HEIGHT);
            TRACES.onHouse(now, frame, house);
            for (Marks.Mark stone : before.all) {
                if (stone.wide() < 0.0176f * HOUSE || stone.y > HEIGHT) continue;
                float nearest = nearest(now, stone.x, stone.y);
                assert nearest < 0.016f * HOUSE : "at " + frame.seconds() + " one is off by " + nearest / HOUSE + " house widths: " + stone;
            }
            before = now;
        }
    }

    /** Thrown at a house on its roof, none falls from its eave when it stands again. */
    static void aStoneTheRoofMissedNeverFalls() {
        HouseSurface over = DrawnHouse.surface(Pose.NEUTRAL.toBuilder().tilt(180).build()), upright = DrawnHouse.surface(Pose.NEUTRAL);
        HailTraces traces = new HailTraces();
        for (int i = 0; i < 160; i++) {
            ShowFrame frame = frame(Weather.HAIL, 0.02f * i).build();
            if (i == 0) traces.prepare(frame, DrawnSprite.sky(frame));
            Marks marks = new Marks(WIDTH, HEIGHT);
            traces.onHouse(marks, frame, i < 135 ? over : upright);
            if (i < 135) assert i < 100 || marks.all.isEmpty() : "at " + frame.seconds() + ": " + marks.all;
            else if (i < 138) for (Marks.Mark stone : marks.all) assert stone.y < FIT.centerY() : "one falls that never lay on the roof: " + stone;
        }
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
        int[] seen = {0};
        DrawnSprite.inEveryAct(Weather.HAIL, SpriteSurface.Kind.PIXELGUY, 20, HailTraces::new, (frame, him, marks, at) -> {
            seen[0] += marks.all.size();
            for (Marks.Mark stone : marks.all) {
                int column = him.columnAt(stone.x), row = him.rowAt(stone.y);
                if (him.topAt(column) >= 0 && row > him.topAt(column) + 1) assert !him.beforeFace(column, row) : at + ": a stone before his face";
            }
        });
        assert seen[0] > 500 : "looked at " + seen[0];
    }

    /** Off the car and the canopy they fall behind them, not over the window he looks out of. */
    static void noneFallsBeforeHisThings() {
        int[] seen = {0};
        for (SpriteSurface.Kind kind : new SpriteSurface.Kind[] {SpriteSurface.Kind.SPORTS_CAR, SpriteSurface.Kind.PARACHUTE}) {
            DrawnSprite.inEveryAct(Weather.HAIL, kind, 20, HailTraces::new, (frame, thing, marks, at) -> {
                for (Marks.Mark stone : marks.all) {
                    int column = thing.columnAt(stone.x), top = thing.topAt(column);
                    seen[0]++;
                    // Where it hits a slope it may dip in a little.
                    assert top < 0 || thing.rowAt(stone.y) < top + 12 : at + ": " + (thing.rowAt(stone.y) - top) + " cells down before the " + kind;
                }
            });
        }
        assert seen[0] > 1000 : "looked at " + seen[0];
    }

    /** A stone that was not there a frame before is on its way down to the sprite, faster than any falls that has hopped. */
    static void eachIsThrownBeforeItHops() {
        int[] thrown = {0};
        for (SpriteSurface.Kind kind : SpriteSurface.Kind.values()) {
            float[] last = {-1};
            List<float[]> before = new ArrayList<>(), fresh = new ArrayList<>();
            DrawnSprite.inEveryAct(Weather.HAIL, kind, 20, HailTraces::new, (frame, sprite, marks, at) -> {
                boolean next = Math.abs(frame.seconds() - last[0] - 0.02f) < 0.005f;
                float cell = sprite.cell();
                List<float[]> stones = places(sprite, marks);
                for (float[] stone : fresh) {
                    if (!next || !among(stones, stone, 20 * cell)) continue;
                    thrown[0]++;
                    // It goes along with what it is about to hit.
                    boolean falls = false;
                    for (float[] now : stones) falls |= now[1] > stone[1] + 3 * cell && now[1] < stone[1] + 24 * cell && Math.abs(now[0] - stone[0]) < 40 * cell;
                    assert falls : at + ": one that has not been thrown on the " + kind + ": " + Arrays.toString(stone);
                }
                fresh.clear();
                if (next) for (float[] stone : stones) if (!among(before, stone, 20 * cell)) fresh.add(stone);
                before.clear();
                before.addAll(stones);
                last[0] = frame.seconds();
            });
        }
        assert thrown[0] > 100 : "looked at " + thrown[0];
    }

    /** Where each stone is, as x and y on the screen and from the corner of the sprite's canvas. */
    private static List<float[]> places(SpriteSurface sprite, Marks marks) {
        List<float[]> places = new ArrayList<>();
        for (Marks.Mark mark : marks.all) places.add(new float[] {mark.x, mark.y, mark.x - sprite.x(0), mark.y - sprite.y(0)});
        return places;
    }

    /** Whether one of the {@code stones} of the frame before or after may be this one: hardly further on, or gone along with the sprite, as Pixelguy may fall 13 cells from one frame to the next. */
    private static boolean among(List<float[]> stones, float[] stone, float reach) {
        for (float[] other : stones) if (Math.min(Math.hypot(other[0] - stone[0], other[1] - stone[1]), Math.hypot(other[2] - stone[2], other[3] - stone[3])) <= reach) return true;
        return false;
    }

    /** How far the nearest mark is from there. */
    private static float nearest(Marks marks, float x, float y) {
        float nearest = Float.MAX_VALUE;
        for (Marks.Mark mark : marks.all) nearest = Math.min(nearest, (float) Math.hypot(mark.x - x, mark.y - y));
        return nearest;
    }

    static void aFewCallsAreEnough() {
        for (float seconds = 0; seconds < 60; seconds += 0.3f) {
            int calls = marks(frame(Weather.HAIL, seconds).build()).cost.calls;
            assert calls <= 5 : "at " + seconds + ": " + calls;
        }
    }
}
