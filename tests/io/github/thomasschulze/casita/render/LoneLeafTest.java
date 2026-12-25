// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowAnimator;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** The single petal, leaf or dandelion seed of a calm, dry day or night. */
public final class LoneLeafTest {
    private static final TimeOfYear[] CARRYING = {WindTest.SPRING, WindTest.SUMMER, WindTest.AUTUMN};
    /** The weathers it flies in. */
    static final Set<Weather> CALM_AND_DRY = EnumSet.of(Weather.UNKNOWN, Weather.CLEAR_NIGHT, Weather.SUNNY, Weather.PARTLY_CLOUDY, Weather.CLOUDY);

    public static void main(String[] args) {
        oneGoesByEveryFortySeconds();
        itComesAndGoesBeyondTheEdges();
        aSeedFloatsAcrossAndALeafRocksDown();
        noneInWinterNorWithoutADate();
        onlyInCalmDryWeatherAndBehindTheHouse();
        itFliesOnThroughTwilightWithoutAJump();
        sunnyTurningToClearNightKeepsIt();
        itFliesDuringNightRest();
        theNightStaysDimWithIt();
        System.out.println("LoneLeafTest passed");
    }

    private static Marks at(float seconds, TimeOfYear year, float width, float height) {
        return Marks.of((painter, s) -> new LoneLeaf().draw(painter, Screen.of(width, height), s, year, 0xFFFFFFFF), seconds, width, height);
    }

    static void oneGoesByEveryFortySeconds() {
        for (TimeOfYear year : CARRYING) {
            for (int round = 0; round < 50; round++) {
                float way = year == WindTest.SUMMER ? 20 : 13;
                for (float into = 0.1f; into < 40; into += 0.5f) {
                    Marks marks = at(40 * round + into, year, 1280, 800);
                    assert marks.of("shaded").size() == (into < way ? 1 : 0) : marks.all + " after " + into + " s of round " + round + " in " + year;
                    assert marks.cost.calls <= 7 : marks.cost.calls + " calls";
                }
                assert !at(40 * round + way / 2, year, 1280, 800).visible().isEmpty() : "on the screen half way, in round " + round + " in " + year;
            }
        }
    }

    static void itComesAndGoesBeyondTheEdges() {
        for (float[] screen : new float[][] {{1280, 800}, {800, 1280}, {480, 480}}) {
            for (TimeOfYear year : CARRYING) {
                LoneLeaf leaf = new LoneLeaf();
                Marks.assertNothingJumps("the lone leaf in " + year, (painter, s) -> leaf.draw(painter, Screen.of(screen[0], screen[1]), s, year, 0xFFFFFFFF), 0, 240, 5, screen[0], screen[1]);
            }
        }
    }

    static void aSeedFloatsAcrossAndALeafRocksDown() {
        Marks.Mark early = at(82, WindTest.SUMMER, 1280, 800).of("shaded").get(0), late = at(96, WindTest.SUMMER, 1280, 800).of("shaded").get(0);
        assert late.x - early.x > 700 && Math.abs(late.y - early.y) < 200 : "a seed floats across: " + early + ", " + late;
        early = at(82, WindTest.AUTUMN, 1280, 800).of("shaded").get(0);
        late = at(91, WindTest.AUTUMN, 1280, 800).of("shaded").get(0);
        assert late.y - early.y > 500 && Math.abs(late.x - early.x) < 400 : "a leaf comes down: " + early + ", " + late;
        int turns = 0;
        for (float s = 82; s < 91; s += 0.1f) {
            if (x(s) < x(s - 0.1f) != x(s + 0.1f) < x(s)) turns++;
        }
        assert turns >= 3 : "rocking from side to side: " + turns;
    }

    private static float x(float seconds) { return at(seconds, WindTest.AUTUMN, 1280, 800).of("shaded").get(0).x; }

    static void noneInWinterNorWithoutADate() {
        for (float s = 0; s < 400; s += 1) {
            assert at(s, WindTest.WINTER, 1280, 800).all.isEmpty() && at(s, TimeOfYear.NONE, 1280, 800).all.isEmpty() : "after " + s + " s";
        }
    }

    static void onlyInCalmDryWeatherAndBehindTheHouse() {
        for (SunPosition sun : new SunPosition[] {SunPosition.TYPICAL_DAY, SunPosition.TYPICAL_NIGHT}) {
            for (Weather weather : Weather.values()) {
                boolean seen = false;
                for (float s = 0; s < 120; s += 2) {
                    assert shaded(weather, sun, s, Layer.IN_FRONT, WindTest.SPRING) == shaded(weather, sun, s, Layer.IN_FRONT, TimeOfYear.NONE) : "none before the house in " + weather;
                    seen |= weather != Weather.WINDY && shaded(weather, sun, s, Layer.BEHIND_HOUSE, WindTest.SPRING) > shaded(weather, sun, s, Layer.BEHIND_HOUSE, TimeOfYear.NONE);
                }
                assert seen == CALM_AND_DRY.contains(weather) : weather + " with the sun at " + sun;
                // In windy weather what the wind carries hides a lone leaf among its own, so the look is asked as well.
                assert WeatherLook.of(weather, sun).calmAndDry() == CALM_AND_DRY.contains(weather) : "calm and dry in " + weather;
            }
        }
    }

    /** How many shaded shapes the weather draws on {@code layer}'s side of the house. */
    private static int shaded(Weather weather, SunPosition sun, float seconds, Layer layer, TimeOfYear year) { return around(weather, sun, seconds, layer, year).of("shaded").size(); }

    /** What the weather draws on {@code layer}'s side of the house. */
    private static Marks around(Weather weather, SunPosition sun, float seconds, Layer layer, TimeOfYear year) {
        return around(new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(weather).sun(sun).seconds(seconds).timeOfYear(year).build(), layer);
    }

    private static Marks around(ShowFrame frame, Layer layer) {
        SteppedSky sky = DrawnSprite.sky(frame);
        return Marks.of((painter, s) -> new WeatherLayers().drawAround(painter, Screen.of(1280, 800), frame, sky, layer), frame.seconds(), 1280, 800);
    }

    /** Through dusk its light turns too slowly to see, and it never pales. */
    static void itFliesOnThroughTwilightWithoutAJump() {
        for (TimeOfYear year : CARRYING) {
            int last = 0;
            for (int step = 0; step <= 400; step++) {
                float elevation = 7 - 0.05f * step;
                List<Marks.Mark> leaves = around(Weather.CLEAR_NIGHT, SunPosition.setting(elevation), 125, Layer.BEHIND_HOUSE, year).of("shaded");
                assert leaves.size() == 1 && leaves.get(0).alpha() == 1 : "in full with the sun at " + elevation + " in " + year + ": " + leaves;
                int argb = leaves.get(0).argb;
                int turned = step == 0 ? 0 : SkyGradientTest.step(last, argb);
                assert turned <= 2 : turned + " of 255 at " + elevation + " in " + year;
                last = argb;
            }
        }
    }

    /** Home Assistant turns {@code sunny} into {@code clear-night} as the sun sets, maybe while one is in the air. */
    static void sunnyTurningToClearNightKeepsIt() {
        for (TimeOfYear year : CARRYING) {
            String before = around(Weather.SUNNY, SunPosition.setting(-0.8f), 125, Layer.BEHIND_HOUSE, year).all.toString();
            String after = around(Weather.CLEAR_NIGHT, SunPosition.setting(-0.8f), 125, Layer.BEHIND_HOUSE, year).all.toString();
            assert before.contains("shaded") && after.equals(before) : before + " turned to " + after + " in " + year;
        }
    }

    /** While Casita sleeps it goes by in the same rhythm as ever. */
    static void itFliesDuringNightRest() {
        ShowAnimator animator = new ShowAnimator(new Random(5));
        animator.setNightRest(true);
        animator.setSun(SunPosition.TYPICAL_NIGHT);
        animator.setWeather(Weather.CLEAR_NIGHT);
        animator.setTimeOfYear(WindTest.AUTUMN);
        for (long ms = 0; ms < 80_000; ms += 100) {
            ShowFrame frame = animator.frameAt(ms);
            int leaves = around(frame, Layer.BEHIND_HOUSE).of("shaded").size();
            assert leaves == (frame.seconds() % 40 < 13 ? 1 : 0) : leaves + " leaves after " + frame.seconds() + " s";
        }
        assert animator.frameAt(80_000).pose().sleepiness() > 0 : "it is asleep";
    }

    /** With it a clear night's sky stays within the light one can sleep by, even if it filled the box around it. That bounds its size: how bright it is, {@code WindTest.leavesAreDimmerAtNight} holds. */
    static void theNightStaysDimWithIt() {
        for (TimeOfYear year : CARRYING) {
            float sky = SkyGradientTest.meanLuminance(SkyGradient.at(SunPosition.TYPICAL_NIGHT, 1, false, year));
            for (float into = 1; into < 13; into += 0.5f) {
                Marks.Mark leaf = around(Weather.CLEAR_NIGHT, SunPosition.TYPICAL_NIGHT, 120 + into, Layer.BEHIND_HOUSE, year).of("shaded").get(0);
                SkyGradientTest.assertDim(sky + leaf.wide() * leaf.tall() / (1280 * 800) * Colors.luminance(leaf.argb), into + " s into its way in " + year);
            }
        }
    }
}
