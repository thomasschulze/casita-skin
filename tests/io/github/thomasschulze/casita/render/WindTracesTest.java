// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.CrashedCars;
import io.github.thomasschulze.casita.animation.Parachute;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowAnimator;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.ShowProgram;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public final class WindTracesTest {
    private static final FigureFit FIT = DrawnHouse.FIT;
    private static final float HOUSE = FIT.houseWidth(), STEP = 0.02f;
    private static final float[][] SCREENS = {{1280, 800}, {800, 1280}, {1920, 1080}};

    public static void main(String[] args) {
        onlyWindLeavesThem();
        noneJumps();
        theyComeFromOffTheScreenAndGoOffIt();
        theyKeepOffTheFace();
        oneSticksToTheRoofWhereItIs();
        oneTornOffLeavesTheHouseAlone();
        aHouseUpsideDownCatchesNone();
        nothingSwitchesWithTheWeather();
        theYearChangesNoneThatSticks();
        winterHasFew();
        noneLiesOnHisFace();
        heShakesItOff();
        noneSticksToACar();
        thoseOnSpritesComeAndGoGently();
        oneShakenOffStaysOff();
        oneTheRoofLetGoStaysOff();
        aFewCallsAreEnough();
        System.out.println("WindTracesTest passed");
    }

    private static ShowFrame.Builder frame(Weather weather, float seconds) { return new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(weather).sun(SunPosition.TYPICAL_DAY).seconds(seconds); }

    private static ShowFrame windy(int step) { return frame(Weather.WINDY, STEP * step).build(); }

    private static boolean prepare(WindTraces traces, ShowFrame frame) {
        return traces.prepare(frame, DrawnSprite.sky(frame));
    }

    private static Marks onHouse(WindTraces traces, ShowFrame frame, HouseSurface house) {
        Marks marks = new Marks(1280, 800);
        if (prepare(traces, frame)) traces.onHouse(marks, frame, house);
        return marks;
    }

    private static Marks onGlass(WindTraces traces, ShowFrame frame, float[] screen) {
        Marks marks = new Marks(screen[0], screen[1]);
        if (prepare(traces, frame)) traces.onGlass(marks, frame, Screen.of(screen[0], screen[1]), ShowLayout.of(screen[0], screen[1]).houseAt(0));
        return marks;
    }

    /** The one leaf there, or null. */
    private static Marks.Mark leaf(Marks marks) {
        assert marks.of("shaded").size() <= 1 : marks.all;
        return marks.of("shaded").isEmpty() ? null : marks.of("shaded").get(0);
    }

    static void onlyWindLeavesThem() {
        for (Weather weather : Weather.values()) assert prepare(new WindTraces(), frame(weather, 5).build()) == (weather == Weather.WINDY) : weather;
    }

    /** From off the screen to where it goes, neither its place nor its size changes all at once. */
    static void noneJumps() {
        WindTraces traces = new WindTraces();
        HouseSurface house = DrawnHouse.surface(Pose.NEUTRAL);
        Marks.Mark roof = null, glass = null;
        int roofs = 0, glasses = 0;
        for (int i = 0; i < 10_000; i++) {
            Marks.Mark nextRoof = leaf(onHouse(traces, windy(i), house)), nextGlass = leaf(onGlass(traces, windy(i), SCREENS[0]));
            if (roof != null && nextRoof != null) {
                roofs++;
                close(roof, nextRoof, i);
            }
            if (glass != null && nextGlass != null) {
                glasses++;
                close(glass, nextGlass, i);
            }
            roof = nextRoof;
            glass = nextGlass;
        }
        assert roofs > 3000 && glasses > 3000 : roofs + ", " + glasses;
    }

    private static void close(Marks.Mark a, Marks.Mark b, int step) {
        // One is gone, the next sets out on the far side.
        if (a.x - b.x > 300) return;
        assert Math.hypot(a.x - b.x, a.y - b.y) < 55 && Math.abs(a.wide() - b.wide()) < 32 && Math.abs(a.tall() - b.tall()) < 32 : "at step " + step + " from " + a + " to " + b;
    }

    /** Where one first shows and where it last does, it is beyond the screen's edge. */
    static void theyComeFromOffTheScreenAndGoOffIt() {
        for (float[] screen : SCREENS) {
            HouseSurface house = DrawnHouse.surface(Pose.NEUTRAL, ShowLayout.of(screen[0], screen[1]).houseAt(0));
            for (boolean roof : new boolean[] {true, false}) {
                WindTraces traces = new WindTraces();
                Marks.Mark last = null;
                int came = 0;
                for (int i = 0; i < 20_000; i++) {
                    Marks.Mark leaf = leaf(roof ? onHouse(traces, windy(i), house) : onGlass(traces, windy(i), screen));
                    boolean sets = leaf != null && (last == null || last.x - leaf.x > 300);
                    String at = screen[0] + " wide, " + (roof ? "roof" : "glass") + ", at step " + i + ": ";
                    if (sets && i > 0) {
                        came++;
                        assert leaf.right < 0.06f * screen[0] : at + "it pops up at " + leaf;
                    }
                    if (last != null && (leaf == null || sets)) assert last.left > screen[0] : at + "it vanishes at " + last;
                    last = leaf;
                }
                assert came > 30 : screen[0] + " wide: " + came;
            }
        }
    }

    static void theyKeepOffTheFace() {
        for (float[] screen : SCREENS) {
            WindTraces traces = new WindTraces();
            FigureFit fit = ShowLayout.of(screen[0], screen[1]).houseAt(0);
            for (int i = 0; i < 20_000; i++) {
                Marks.Mark leaf = leaf(onGlass(traces, windy(i), screen));
                if (leaf != null) assert !FaceClearance.near(fit, leaf.x, leaf.y) : screen[0] + " wide, at step " + i + " before the face: " + leaf;
            }
        }
    }

    /** Whatever the house does, one that sticks is at its roof's edge. */
    static void oneSticksToTheRoofWhereItIs() {
        int[] seen = {0, 0};
        DrawnHouse.inEveryAct((pose, surface, house, name) -> {
            // It sticks from 0.95 seconds into its round on, for 2.1 at least.
            ShowFrame frame = frame(Weather.WINDY, 9.5f * (++seen[0] - 0.55f) + 1.2f).pose(pose).build();
            Marks.Mark leaf = leaf(onHouse(new WindTraces(), frame, surface));
            if (leaf == null) return;
            seen[1]++;
            assert house.filled.intersects(leaf.x - 0.05 * HOUSE, leaf.y - 0.05 * HOUSE, 0.1 * HOUSE, 0.1 * HOUSE) : name + ": it hangs in the air: " + leaf;
        });
        assert seen[1] > 0.7 * seen[0] : seen[1] + " of " + seen[0];
    }

    /** Once off, it flies the same way whether the house stands still or hops away under it. */
    static void oneTornOffLeavesTheHouseAlone() {
        WindTraces still = new WindTraces(), moved = new WindTraces();
        HouseSurface rest = DrawnHouse.surface(Pose.NEUTRAL), away = DrawnHouse.surface(Pose.NEUTRAL.toBuilder().offset(0.1f, -0.1f).build());
        int torn = 0;
        for (int i = 0; i < 3000; i++) {
            float into = (STEP * i / 9.5f + 0.55f) % 1 * 9.5f;
            Marks.Mark a = leaf(onHouse(still, windy(i), rest)), b = leaf(onHouse(moved, windy(i), into > 4.6f ? away : rest));
            if (into < 4.7f || a == null) continue;
            torn++;
            assert b != null && a.x == b.x && a.y == b.y : "at step " + i + ": " + a + ", " + b;
        }
        assert torn > 30 : torn;
    }

    /** One on its way finds no roof and none shows; one that sticks lets go as the house turns over. */
    static void aHouseUpsideDownCatchesNone() {
        HouseSurface rest = DrawnHouse.surface(Pose.NEUTRAL), over = DrawnHouse.surface(Pose.NEUTRAL.toBuilder().tilt(180).build());
        WindTraces never = new WindTraces(), then = new WindTraces();
        int flown = 0;
        for (int i = 0; i < 2000; i++) {
            float into = (STEP * i / 9.5f + 0.55f) % 1 * 9.5f;
            assert leaf(onHouse(never, windy(i), over)) == null : "at step " + i;
            Marks.Mark leaf = leaf(onHouse(then, windy(i), into < 1.6f ? rest : over));
            if (into > 1.7f && into < 3 && i > 500) {
                flown++;
                assert leaf != null && leaf.x > rest.px(-0.42f) : "torn off at once, " + into + " s in";
            }
            if (into > 3.3f) assert leaf == null : "and gone, " + into + " s in";
        }
        assert flown > 100 : flown;
    }

    static void nothingSwitchesWithTheWeather() {
        ShowAnimator animator = new ShowAnimator(new Random(5));
        animator.setProgram(new ShowProgram(EnumSet.noneOf(Act.class), 60_000));
        animator.setWeather(Weather.CLOUDY);
        WindTraces traces = new WindTraces(), always = new WindTraces();
        int late = 0;
        for (int ms = 0; ms <= 60_000; ms += 20) {
            if (ms == 7000) animator.setWeather(Weather.WINDY);
            if (ms == 34_500) animator.setWeather(Weather.RAIN);
            ShowFrame shown = animator.frameAt(ms);
            Marks.Mark now = leaf(onGlass(traces, shown, SCREENS[0])), all = leaf(onGlass(always, frame(Weather.WINDY, shown.seconds()).build(), SCREENS[0]));
            if (now != null) assert ms >= 7000 && all != null && Math.abs(now.x - all.x) < 0.1 && Math.abs(now.y - all.y) < 0.1 : "at " + ms + " ms one that is nowhere else";
            if (ms > 34_500 && now != null) late++;
            if (ms > 34_500 + 1000 * WindTraces.LASTS_S) assert now == null : "at " + ms + " ms one still flies";
            if (ms > 20_000 && ms < 34_500) assert (now == null) == (all == null) : "at " + ms + " ms";
        }
        assert late > 50 : "the last flies off: " + late;
    }

    /** The colors of the leaf on the glass, one every step. */
    private static Set<Integer> colors(TimeOfYear first, TimeOfYear then, int from, int to) {
        WindTraces traces = new WindTraces();
        Set<Integer> colors = new HashSet<>();
        for (int i = from; i < to; i++) {
            Marks.Mark leaf = leaf(onGlass(traces, frame(Weather.WINDY, STEP * i).timeOfYear(i < from + 100 ? first : then).build(), SCREENS[0]));
            if (leaf != null) colors.add(leaf.argb);
        }
        return colors;
    }

    static void theYearChangesNoneThatSticks() {
        // The leaf on the glass sets out at 0.9 of a round of 10.7 seconds, for the first time, and is gone 6.5 later at the most.
        int from = Math.round(0.9f * 10.7f / STEP) + 2;
        assert colors(WindTest.SPRING, WindTest.AUTUMN, from, from + 300).equals(colors(WindTest.SPRING, WindTest.SPRING, from, from + 300)) : "it stays what it was";
        assert !colors(WindTest.AUTUMN, WindTest.AUTUMN, from, from + 300).equals(colors(WindTest.SPRING, WindTest.SPRING, from, from + 300)) : "each season has its own";
    }

    static void winterHasFew() {
        int[] leaves = new int[2];
        for (int season = 0; season < 2; season++) {
            for (int round = 0; round < 200; round++) {
                ShowFrame frame = frame(Weather.WINDY, 10.7f * (round - 0.1f) + 1.5f).timeOfYear(season == 0 ? WindTest.WINTER : WindTest.AUTUMN).build();
                if (frame.seconds() > 0 && leaf(onGlass(new WindTraces(), frame, SCREENS[0])) != null) leaves[season]++;
            }
        }
        assert leaves[1] > 190 && leaves[0] > 40 && leaves[0] < 110 : leaves[0] + " in winter, " + leaves[1] + " in autumn";
    }

    static void noneLiesOnHisFace() {
        int[] seen = {0};
        DrawnSprite.inEveryAct(Weather.WINDY, SpriteSurface.Kind.PIXELGUY, 20, WindTraces::new, (frame, him, leaf, at) -> {
            for (Marks.Mark cell : leaf.all) {
                seen[0]++;
                int column = (int) Math.floor((cell.x - him.x(0)) / him.cell()), row = (int) Math.floor((cell.y - him.y(0)) / him.cell());
                if (him.topAt(column) >= 0 && row > him.topAt(column) + 4) assert !him.beforeFace(column, row) : at + ": over his face";
            }
        });
        assert seen[0] > 5000 : "looked at " + seen[0];
    }

    /** One that sticks as he starts to tumble is well on its way 0.3 seconds later. */
    static void heShakesItOff() {
        int[] seen = {0};
        float[] tumbles = {0}, stuckAt = {Float.NaN};
        DrawnSprite.inEveryAct(Weather.WINDY, SpriteSurface.Kind.PIXELGUY, 20, WindTraces::new, (frame, him, leaf, at) -> {
            float x = leaf.all.isEmpty() ? Float.NaN : leaf.all.get(0).x;
            if (!frame.pixelguy().move().shakesOff()) {
                double age = (frame.seconds() / 3.9 + 0.45 * SpriteSurface.Kind.PIXELGUY.ordinal()) % 1 * 3.9;
                tumbles[0] = 0;
                stuckAt[0] = age > 0.65 && age < 2.1 ? x : Float.NaN;
                return;
            }
            tumbles[0] += STEP;
            if (tumbles[0] < 0.3f || Float.isNaN(stuckAt[0]) || leaf.all.isEmpty()) return;
            seen[0]++;
            assert x > stuckAt[0] + 15 * him.cell() : at + ": still on him after " + tumbles[0] + " s of tumbling";
        });
        assert seen[0] >= 3 : "looked at " + seen[0];
    }

    /** Neither car catches one, not even under an open parachute, which catches one in every round. */
    static void noneSticksToACar() {
        PropLight light = PropLight.of(ShowSceneTest.STYLE, HouseLight.TOP_RIGHT);
        Parachute open = Parachute.of(0, 0.3f, Parachute.State.OPEN, 0);
        SportsCarRenderer yellow = new SportsCarRenderer(SpriteSurface.Kind.SPORTS_CAR), orange = new SportsCarRenderer(SpriteSurface.Kind.OTHER_CAR);
        ParachuteRenderer parachute = new ParachuteRenderer();
        yellow.draw(new CasitaRendererTest.Recorder(), CrashedCars.whole(0), FIT, light, Edges.NONE);
        orange.draw(new CasitaRendererTest.Recorder(), CrashedCars.orange(0), FIT, light, Edges.NONE);
        parachute.draw(new CasitaRendererTest.Recorder(), open, FIT, light);
        SpriteSurface[] sprites = {yellow.surface(), orange.surface(), parachute.surface()};
        for (SpriteSurface sprite : sprites) assert sprite.showing() : sprite.kind();
        int[] seen = new int[3];
        WindTraces traces = new WindTraces();
        for (int i = 0; i < 600; i++) {
            ShowFrame frame = frame(Weather.WINDY, STEP * i).parachute(open).build();
            if (!prepare(traces, frame)) continue;
            for (int k = 0; k < 3; k++) {
                Marks marks = new Marks(1280, 800);
                traces.onSprite(marks, frame, sprites[k]);
                if (!marks.all.isEmpty()) seen[k]++;
            }
        }
        assert seen[0] == 0 && seen[1] == 0 && seen[2] > 100 : "on the yellow car, the orange one and the parachute in " + Arrays.toString(seen) + " frames";
    }

    /** How strongly a leaf on a sprite shows, 0 for none. */
    private static float strength(Marks leaf) { return leaf.all.isEmpty() ? 0 : leaf.all.get(0).alpha(); }

    /** In the middle of the scene one neither pops up nor vanishes: it fades in as it comes and out as it flies off. */
    static void thoseOnSpritesComeAndGoGently() {
        for (SpriteSurface.Kind kind : new SpriteSurface.Kind[] {SpriteSurface.Kind.PIXELGUY, SpriteSurface.Kind.PARACHUTE}) {
            float[] last = {0, Float.NaN};
            Marks.Mark[] cells = {null};
            int[] seen = {0};
            DrawnSprite.inEveryAct(Weather.WINDY, kind, 20, WindTraces::new, (frame, sprite, leaf, at) -> {
                float now = strength(leaf);
                // After a gap, as when an act begins or his parachute has closed, there is none yet.
                float before = Math.abs(frame.seconds() - last[1] - STEP) < 0.005f ? last[0] : 0;
                Marks.Mark cell = leaf.all.isEmpty() ? cells[0] : leaf.all.get(0);
                assert Math.abs(now - before) < 0.2f || cell != null && passesBehindHisFace(sprite, cell) : at + ": from " + before + " to " + now;
                if (now == 1) seen[0]++;
                cells[0] = cell;
                last[0] = now;
                last[1] = frame.seconds();
            });
            assert seen[0] > 40 : kind + " looked at " + seen[0];
        }
    }

    /** Whether a leaf with a cell there is hidden by his face, in part at least. */
    private static boolean passesBehindHisFace(SpriteSurface him, Marks.Mark cell) {
        int column = him.columnAt(cell.x), row = him.rowAt(cell.y);
        for (int near = column - 7; near <= column + 7; near++) if (him.topAt(near) >= 0 && row > him.topAt(near) + 2 && him.beforeFace(near, row)) return true;
        return false;
    }

    /** One that he let go on its way in does not go back to his hair when he stands still again before it is there. */
    static void oneShakenOffStaysOff() {
        LeavesOnSprites leaves = new LeavesOnSprites();
        SpriteSurface canopy = new SpriteSurface(SpriteSurface.Kind.PARACHUTE);
        int[] cells = new int[40 * 20];
        Arrays.fill(cells, 1);
        float begins = 3.9f * (10 - 0.45f * SpriteSurface.Kind.PARACHUTE.ordinal());
        float lastX = Float.NaN;
        int seen = 0;
        for (float t = 0.02f; t < 1.4f; t += STEP) {
            // It cannot hold one for a moment, and is 60 cells further on when it could again.
            boolean open = t < 0.1f || t > 0.3f;
            canopy.place(cells, 40, 20, t > 0.3f ? 520 : 400, 300, 2);
            ShowFrame frame = frame(Weather.WINDY, begins + t).timeOfYear(WindTest.AUTUMN).parachute(Parachute.of(0, 0.5f, open ? Parachute.State.OPEN : Parachute.State.FALLING, 0.5f)).build();
            Marks marks = new Marks(1280, 800);
            if (canopy.showing()) leaves.draw(marks, canopy, frame, 0xFFFFFFFF);
            if (marks.all.isEmpty()) continue;
            float x = marks.all.get(0).x;
            if (!Float.isNaN(lastX)) {
                seen++;
                assert Math.abs(x - lastX) < 40 : t + " s in it jumps from " + lastX + " to " + x;
            }
            lastX = x;
        }
        assert seen > 40 : seen;
    }

    /** As the house turns over for a moment while one is on its way, that one flies on and never lands. */
    static void oneTheRoofLetGoStaysOff() {
        WindTraces traces = new WindTraces();
        HouseSurface rest = DrawnHouse.surface(Pose.NEUTRAL), over = DrawnHouse.surface(Pose.NEUTRAL.toBuilder().tilt(180).build());
        HouseSurface away = DrawnHouse.surface(Pose.NEUTRAL.toBuilder().offset(0.3f, 0).build());
        Marks.Mark last = null;
        int seen = 0;
        for (int i = 0; i < 140; i++) {
            float into = STEP * i;
            ShowFrame frame = frame(Weather.WINDY, 9.5f * 4.45f + into + 0.01f).build();
            Marks.Mark leaf = leaf(onHouse(traces, frame, into < 0.2f ? rest : into < 0.5f ? over : away));
            if (leaf != null && last != null) {
                seen++;
                assert Math.hypot(leaf.x - last.x, leaf.y - last.y) < 55 : into + " s in it jumps from " + last + " to " + leaf;
            }
            if (into > 1.8f && leaf != null) assert leaf.x > rest.px(0) : into + " s in it still sticks: " + leaf;
            last = leaf;
        }
        assert seen > 60 : seen;
    }

    static void aFewCallsAreEnough() {
        WindTraces traces = new WindTraces();
        for (int i = 0; i < 2000; i++) {
            ShowFrame frame = frame(Weather.WINDY, STEP * i).timeOfYear(WindTest.SUMMER).build();
            assert onHouse(traces, frame, DrawnHouse.surface(Pose.NEUTRAL)).cost.calls <= 7 && onGlass(traces, frame, SCREENS[0]).cost.calls <= 7 : "at " + frame.seconds();
        }
    }
}
