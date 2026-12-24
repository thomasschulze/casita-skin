// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.EnumSet;
import java.util.Set;

/** The single petal, leaf or dandelion seed of a calm, dry day. */
public final class LoneLeafTest {
    private static final TimeOfYear[] CARRYING = {WindTest.SPRING, WindTest.SUMMER, WindTest.AUTUMN};
    private static final Set<Weather> CALM_AND_DRY = EnumSet.of(Weather.UNKNOWN, Weather.CLEAR_NIGHT, Weather.SUNNY, Weather.PARTLY_CLOUDY, Weather.CLOUDY);

    public static void main(String[] args) {
        oneGoesByEveryFortySeconds();
        itComesAndGoesBeyondTheEdges();
        aSeedFloatsAcrossAndALeafRocksDown();
        noneInWinterNorWithoutADate();
        noneAtNight();
        onlyInCalmDryWeatherAndBehindTheHouse();
        System.out.println("LoneLeafTest passed");
    }

    private static Marks at(float seconds, TimeOfYear year, float dayness, float width, float height) {
        return Marks.of((painter, s) -> new LoneLeaf().draw(painter, Screen.of(width, height), s, year, dayness, 0xFFFFFFFF), seconds, width, height);
    }

    static void oneGoesByEveryFortySeconds() {
        for (TimeOfYear year : CARRYING) {
            for (int round = 0; round < 50; round++) {
                float way = year == WindTest.SUMMER ? 20 : 13;
                for (float into = 0.1f; into < 40; into += 0.5f) {
                    Marks marks = at(40 * round + into, year, 1, 1280, 800);
                    assert marks.of("shaded").size() == (into < way ? 1 : 0) : marks.all + " after " + into + " s of round " + round + " in " + year;
                    assert marks.cost.calls <= 7 : marks.cost.calls + " calls";
                }
                assert !at(40 * round + way / 2, year, 1, 1280, 800).visible().isEmpty() : "on the screen half way, in round " + round + " in " + year;
            }
        }
    }

    static void itComesAndGoesBeyondTheEdges() {
        for (float[] screen : new float[][] {{1280, 800}, {800, 1280}, {480, 480}}) {
            for (TimeOfYear year : CARRYING) {
                LoneLeaf leaf = new LoneLeaf();
                Marks.assertNothingJumps("the lone leaf in " + year, (painter, s) -> leaf.draw(painter, Screen.of(screen[0], screen[1]), s, year, 1, 0xFFFFFFFF), 0, 240, 5, screen[0], screen[1]);
            }
        }
    }

    static void aSeedFloatsAcrossAndALeafRocksDown() {
        Marks.Mark early = at(82, WindTest.SUMMER, 1, 1280, 800).of("shaded").get(0), late = at(96, WindTest.SUMMER, 1, 1280, 800).of("shaded").get(0);
        assert late.x - early.x > 700 && Math.abs(late.y - early.y) < 200 : "a seed floats across: " + early + ", " + late;
        early = at(82, WindTest.AUTUMN, 1, 1280, 800).of("shaded").get(0);
        late = at(91, WindTest.AUTUMN, 1, 1280, 800).of("shaded").get(0);
        assert late.y - early.y > 500 && Math.abs(late.x - early.x) < 400 : "a leaf comes down: " + early + ", " + late;
        int turns = 0;
        for (float s = 82; s < 91; s += 0.1f) {
            if (x(s) < x(s - 0.1f) != x(s + 0.1f) < x(s)) turns++;
        }
        assert turns >= 3 : "rocking from side to side: " + turns;
    }

    private static float x(float seconds) { return at(seconds, WindTest.AUTUMN, 1, 1280, 800).of("shaded").get(0).x; }

    static void noneInWinterNorWithoutADate() {
        for (float s = 0; s < 400; s += 1) {
            assert at(s, WindTest.WINTER, 1, 1280, 800).all.isEmpty() && at(s, TimeOfYear.NONE, 1, 1280, 800).all.isEmpty() : "after " + s + " s";
        }
    }

    static void noneAtNight() {
        for (float s = 0; s < 400; s += 1) assert at(s, WindTest.AUTUMN, 0, 1280, 800).all.isEmpty() : "after " + s + " s";
        float noon = at(5, WindTest.AUTUMN, 1, 1280, 800).of("shaded").get(0).alpha(), dusk = at(5, WindTest.AUTUMN, 0.3f, 1280, 800).of("shaded").get(0).alpha();
        assert noon == 1 && Math.abs(dusk - 0.3f) < 0.01f : "it fades with the daylight: " + dusk;
    }

    static void onlyInCalmDryWeatherAndBehindTheHouse() {
        for (Weather weather : Weather.values()) {
            boolean seen = false;
            for (float s = 0; s < 120; s += 2) {
                assert shaded(weather, s, Layer.IN_FRONT, WindTest.SPRING) == shaded(weather, s, Layer.IN_FRONT, TimeOfYear.NONE) : "none before the house in " + weather;
                seen |= weather != Weather.WINDY && shaded(weather, s, Layer.BEHIND_HOUSE, WindTest.SPRING) > shaded(weather, s, Layer.BEHIND_HOUSE, TimeOfYear.NONE);
            }
            assert seen == CALM_AND_DRY.contains(weather) : weather;
        }
    }

    /** How many shaded shapes the weather draws on {@code layer}'s side of the house. */
    private static int shaded(Weather weather, float seconds, Layer layer, TimeOfYear year) {
        ShowFrame frame = new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(weather).sun(SunPosition.TYPICAL_DAY).seconds(seconds).timeOfYear(year).build();
        SteppedSky sky = new SteppedSky();
        sky.update(frame.sun(), weather, frame.timeOfYear(), ShowLayout.of(1280, 800), 0);
        return Marks.of((painter, s) -> new WeatherLayers().drawAround(painter, Screen.of(1280, 800), frame, sky, layer), seconds, 1280, 800).of("shaded").size();
    }
}
