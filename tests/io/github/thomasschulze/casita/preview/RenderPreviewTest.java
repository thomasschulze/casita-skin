// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.preview;

import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/** The preview of a single act: which act a name means, and that its animation runs as long as the act does. */
public final class RenderPreviewTest {
    public static void main(String[] args) {
        anActIsNamedInAnyCase();
        aWrongNameListsEveryAct();
        aWeatherIsNamedInAnyCase();
        aWrongWeatherListsEveryWeather();
        everyActPlaysByDayAtItsOwnPace();
        everyActPlaysAtNightInEveryWeatherItSuits();
        aClearNightIsShownAtNight();
        anActWithAMoodNamesItsWeathers();
        aDateGivesTheTimeOfYearAsItsDayStarts();
        theLeapDayIsTheLastOfFebruary();
        aWrongDateIsRefused();
        everyFrameOfAnActHasItsDate();
        aTimeGivesTheFrameThatIsShownThen();
        System.out.println("RenderPreviewTest passed");
    }

    static void anActIsNamedInAnyCase() {
        for (String name : new String[] {"DANCE_PARTY", "dance_party", "Dance_Party"}) {
            assert RenderPreview.actNamed(name) == Act.DANCE_PARTY : name;
        }
    }

    static void aWrongNameListsEveryAct() {
        String message = refusal(() -> RenderPreview.actNamed("dance_part"));
        assert message.contains("dance_part") : message;
        List<String> named = wordsOf(message);
        for (Act act : Act.values()) assert named.contains(act.name()) : act + " is missing: " + message;
    }

    static void aWeatherIsNamedInAnyCase() {
        for (String name : new String[] {"CLEAR_NIGHT", "clear_night", "Clear_Night"}) {
            assert RenderPreview.weatherNamed(name) == Weather.CLEAR_NIGHT : name;
        }
    }

    static void aWrongWeatherListsEveryWeather() {
        String message = refusal(() -> RenderPreview.weatherNamed("rian"));
        assert message.startsWith("There is no weather rian. The weathers are UNKNOWN, CLEAR_NIGHT, ") : message;
        List<String> named = wordsOf(message);
        for (Weather weather : Weather.values()) assert named.contains(weather.name()) : weather + " is missing: " + message;
    }

    static void everyActPlaysByDayAtItsOwnPace() {
        for (Act act : Act.values()) {
            ActStage stage = RenderPreview.stageFor(act, null, false, TimeOfYear.NONE);
            List<ShowFrame> frames = RenderPreview.animationFrames(stage);
            for (ShowFrame frame : frames) assert frame.daylight().isDay() != act.needsNightSky() : act + " is shown in the wrong light";
            long shown = frames.size() * 40L, meant = act.durationMillis() + 600;
            assert Math.abs(shown - meant) <= 40 : act + " with its pause lasts " + meant + " ms, shown in " + shown;
        }
    }

    static void everyActPlaysAtNightInEveryWeatherItSuits() {
        for (Act act : Act.values()) {
            for (Weather weather : Weather.values()) {
                if (!act.suits(weather)) continue;
                for (ShowFrame frame : RenderPreview.animationFrames(RenderPreview.stageFor(act, weather, true, TimeOfYear.NONE))) {
                    assert frame.weather() == weather : act + " in " + weather + " is shown in " + frame.weather();
                    assert frame.sun().equals(SunPosition.TYPICAL_NIGHT) : act + " in " + weather + " is shown under " + frame.sun();
                }
            }
        }
    }

    static void aClearNightIsShownAtNight() {
        assert sunOver(Weather.CLEAR_NIGHT).equals(SunPosition.TYPICAL_NIGHT) : sunOver(Weather.CLEAR_NIGHT);
        for (Weather weather : new Weather[] {Weather.UNKNOWN, Weather.CLOUDY, Weather.RAIN}) {
            assert sunOver(weather).equals(SunPosition.TYPICAL_DAY) : weather + " is shown under " + sunOver(weather);
        }
    }

    /** The sun over an act that plays by day and at night, in {@code weather} and without a word about the night. */
    private static SunPosition sunOver(Weather weather) {
        return RenderPreview.animationFrames(RenderPreview.stageFor(Act.WINK, weather, false, TimeOfYear.NONE)).get(0).sun();
    }

    static void anActWithAMoodNamesItsWeathers() {
        String message = RenderPreview.notPlayingIn(Act.HAPPY, Weather.RAIN);
        assert message.equals("HAPPY does not play in RAIN. It plays in SUNNY, SNOW.") : message;
    }

    static void aDateGivesTheTimeOfYearAsItsDayStarts() {
        String[] dates = {"01-01", "04-25", "09-21", "12-31"};
        int[] days = {0, 114, 263, 364};
        for (int i = 0; i < dates.length; i++) {
            assert RenderPreview.timeOfYearOn(dates[i]).equals(TimeOfYear.at(days[i])) : dates[i] + " is " + RenderPreview.timeOfYearOn(dates[i]);
        }
    }

    static void theLeapDayIsTheLastOfFebruary() {
        assert RenderPreview.timeOfYearOn("02-29").equals(RenderPreview.timeOfYearOn("02-28")) : RenderPreview.timeOfYearOn("02-29");
    }

    static void aWrongDateIsRefused() {
        for (String date : new String[] {"02-30", "13-01", "1-5", "27-10", "2026-10-27", ""}) {
            String message = refusal(() -> RenderPreview.timeOfYearOn(date));
            assert message.equals("There is no date " + date + ". A date is MM-DD, from 01-01 to 12-31.") : message;
        }
    }

    static void everyFrameOfAnActHasItsDate() {
        for (TimeOfYear year : new TimeOfYear[] {RenderPreview.timeOfYearOn("10-27"), TimeOfYear.NONE}) {
            for (ShowFrame frame : RenderPreview.animationFrames(RenderPreview.stageFor(Act.WINK, null, false, year))) {
                assert frame.timeOfYear().equals(year) : "Shown in " + frame.timeOfYear() + " instead of " + year;
            }
        }
    }

    static void aTimeGivesTheFrameThatIsShownThen() {
        // 50 frames, 40 ms each, are 2000 ms.
        assert framesAt(0, 39).equals(Arrays.asList(0)) : framesAt(0, 39);
        assert framesAt(40).equals(Arrays.asList(1)) : framesAt(40);
        assert framesAt(1999, 79, 1200).equals(Arrays.asList(1, 30, 49)) : framesAt(1999, 79, 1200);
        for (long outside : new long[] {-1, 2000}) {
            String message = refusal(() -> framesAt(0, outside));
            assert message.equals("There is no frame at " + outside + " ms: WINK with its pause is 2000 ms long.") : message;
        }
    }

    /** The frames of a wink of 50 frames that are shown at {@code times}. */
    private static List<Integer> framesAt(long... times) {
        return new ArrayList<>(RenderPreview.frameIndices(Arrays.stream(times).boxed().collect(Collectors.toList()), 50, Act.WINK));
    }

    /** What {@code asked} is refused with. */
    private static String refusal(Runnable asked) {
        try {
            asked.run();
        } catch (IllegalArgumentException error) {
            return error.getMessage();
        }
        throw new AssertionError("Not refused");
    }

    private static List<String> wordsOf(String message) {
        return Arrays.asList(message.split("[ ,.]+"));
    }
}
