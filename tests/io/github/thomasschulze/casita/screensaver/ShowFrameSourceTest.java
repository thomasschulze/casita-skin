// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.Daylight;
import io.github.thomasschulze.casita.animation.MoonPhase;
import io.github.thomasschulze.casita.animation.Season;
import io.github.thomasschulze.casita.animation.ShowAnimator;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.Weather;
import io.github.thomasschulze.casita.screensaver.SurroundingsTest.Told;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public final class ShowFrameSourceTest {
    static final int NOON = 12 * 60;

    public static void main(String[] args) {
        appliesChangedSettingsAtOnce();
        oneSwitchTurnsAllOfPixelguysActsOnOrOff();
        showsTheWeatherAsItChanges();
        showsTheDaysOrTheNightsSky();
        showsTonightsMoon();
        turnsTheMoonForTheSouth();
        showsTheSeasonOfNorthOrSouth();
        dancesWhileTheMusicPlays();
        sleepsInTheNightHours();
        readsTheDevicesTimeOfDay();
        System.out.println("ShowFrameSourceTest passed");
    }

    /** The frames of a show in the surroundings {@code told}, at noon and with the default settings. */
    static ShowFrameSource noonFrames(Told told, int seed) {
        return new ShowFrameSource(() -> ShowSettings.DEFAULT, told.surroundings, () -> NOON, new ShowAnimator(new Random(seed)));
    }

    /** Surroundings in which the sun entity says {@code sun}, such as above_horizon, and the others say nothing yet. */
    static Told told(String sun) {
        Told told = new Told();
        told.sun(sun);
        return told;
    }

    static void appliesChangedSettingsAtOnce() {
        Map<String, Object> onlyFlips = new HashMap<>();
        for (Act act : Act.values()) onlyFlips.put(act.settingsKey(), false);
        onlyFlips.put(Act.FLIP.settingsKey(), true);
        onlyFlips.put(ShowSettings.PAUSE_KEY, 5);
        Map<String, Object> none = new HashMap<>(onlyFlips);
        none.put(Act.FLIP.settingsKey(), false);

        ShowSettings[] settings = {ShowSettings.from(onlyFlips)};
        ShowFrameSource frames = new ShowFrameSource(() -> settings[0], told("above_horizon").surroundings, () -> NOON, new ShowAnimator(new Random(3)));
        int flips = 0;
        long ms = 0;
        for (; ms < 60_000; ms += 16) {
            ShowFrame frame = frames.frameAt(ms);
            assert !frame.act().isPresent() || frame.act().get() == Act.FLIP : frame.act();
            if (frame.act().isPresent()) flips++;
        }
        assert flips > 0 : "flips with a short pause";
        settings[0] = ShowSettings.from(none);
        // A flip under way ends; after it the house only pauses.
        for (long end = ms + Act.FLIP.durationMillis(); ms < end; ms += 16) frames.frameAt(ms);
        for (long end = ms + 60_000; ms < end; ms += 16) assert !frames.frameAt(ms).act().isPresent();
    }

    /** Whoever turns Pixelguy off never sees him, whatever he comes to do; with him on, every act of his has its turn. */
    static void oneSwitchTurnsAllOfPixelguysActsOnOrOff() {
        Set<Act> his = EnumSet.noneOf(Act.class);
        for (Act act : Act.values()) if (act.settingsKey().equals("actPixelguy")) his.add(act);
        Set<Act> shown = actsThatShowPixelguy(true);
        assert shown.equals(his) : "his switch is that of every act he comes in: " + shown + ", not " + his;
        assert actsThatShowPixelguy(false).isEmpty() : "off, he stays away";
    }

    /** The acts in which Pixelguy came, on foot or at the wheel, in 90 minutes with every other act on and his switch {@code on}. */
    private static Set<Act> actsThatShowPixelguy(boolean on) {
        Map<String, Object> settings = new HashMap<>();
        settings.put("actPixelguy", on);
        settings.put(ShowSettings.PAUSE_KEY, 5);
        ShowSettings read = ShowSettings.from(settings);
        ShowFrameSource frames = new ShowFrameSource(() -> read, told("above_horizon").surroundings, () -> NOON, new ShowAnimator(new Random(5)));
        Set<Act> shown = EnumSet.noneOf(Act.class);
        for (long ms = 0; ms < 90 * 60_000L; ms += 100) {
            ShowFrame frame = frames.frameAt(ms);
            if (frame.pixelguy().showing() || frame.sportsCar().showing()) shown.add(frame.act().get());
        }
        return shown;
    }

    static void showsTheWeatherAsItChanges() {
        Told told = told("below_horizon");
        ShowFrameSource frames = noonFrames(told, 4);
        assert frames.frameAt(0).weather() == Weather.UNKNOWN;
        told.weather("snowy");
        assert frames.frameAt(16).weather() == Weather.SNOW : "the next frame shows it";
    }

    static void showsTheDaysOrTheNightsSky() {
        Told told = told("above_horizon");
        told.weather("cloudy");
        ShowFrameSource frames = noonFrames(told, 4);
        assert frames.frameAt(0).daylight() == Daylight.DAY : "a cloudy morning is still day";
        told.sun("below_horizon");
        assert frames.frameAt(16).sun().elevation() < SunPosition.TYPICAL_DAY.elevation() : "from the next frame on the sun sets";
        ShowFrame frame = null;
        for (long ms = 32; ms <= 8000; ms += 16) frame = frames.frameAt(ms);
        assert frame.daylight() == Daylight.NIGHT && Math.abs(frame.sun().elevation() - SunPosition.TYPICAL_NIGHT.elevation()) < 0.1f
                : "and within seconds it is night: " + frame.sun();
    }

    static void showsTonightsMoon() {
        Told told = told("below_horizon");
        told.wallMillis = SunReadingTest.at("2026-12-21T00:00:00Z");
        ShowFrameSource frames = noonFrames(told, 4);
        MoonPhase tonight = LunarCurve.phaseAt(told.wallMillis);
        assert frames.frameAt(0).moon().equals(tonight) : "from the first frame on: " + frames.frameAt(0).moon();
        told.wallMillis += 14 * SolarCurve.DAY_MS;
        assert frames.frameAt(16).moon().equals(LunarCurve.phaseAt(told.wallMillis)) && !frames.frameAt(16).moon().equals(tonight) : "the next frame follows the clock";
    }

    static void turnsTheMoonForTheSouth() {
        Map<String, Object> settings = new HashMap<>();
        Told told = told("below_horizon");
        told.wallMillis = SunReadingTest.at("2026-12-21T00:00:00Z");
        ShowFrameSource frames = new ShowFrameSource(() -> ShowSettings.from(settings), told.surroundings, () -> NOON, new ShowAnimator(new Random(4)));
        MoonPhase north = LunarCurve.phaseAt(told.wallMillis);
        assert frames.frameAt(0).moon().equals(north) : "as the north sees it, unless switched";
        settings.put(ShowSettings.SOUTHERN_HEMISPHERE_KEY, true);
        assert frames.frameAt(16).moon().equals(north.fromSouth()) : "the next frame shows it from the south: " + frames.frameAt(16).moon();
        settings.put(ShowSettings.SOUTHERN_HEMISPHERE_KEY, false);
        assert frames.frameAt(32).moon().equals(north) : "and back";
    }

    /** The same date is the middle of summer in the north and of winter in the south; the date is the device's alone. */
    static void showsTheSeasonOfNorthOrSouth() {
        Map<String, Object> settings = new HashMap<>();
        Told told = new Told();
        told.wallMillis = SunReadingTest.at("2026-07-19T12:00:00Z");
        ShowFrameSource frames = new ShowFrameSource(() -> ShowSettings.from(settings), told.surroundings, () -> NOON, new ShowAnimator(new Random(4)));
        assert frames.frameAt(0).timeOfYear().share(Season.SUMMER) == 1 : "the north's from the first frame on, unless switched";
        settings.put(ShowSettings.SOUTHERN_HEMISPHERE_KEY, true);
        assert frames.frameAt(16).timeOfYear().share(Season.WINTER) == 1 : "the south's on the next frame";
        told.wallMillis = SunReadingTest.at("2027-01-20T12:00:00Z");
        assert frames.frameAt(32).timeOfYear().share(Season.SUMMER) == 1 : "and it follows the date";
    }

    static void dancesWhileTheMusicPlays() {
        Told told = told("above_horizon");
        ShowFrameSource frames = noonFrames(told, 6);
        java.util.Set<Act> played = java.util.EnumSet.noneOf(Act.class);
        long ms = 0;
        for (; ms < 20 * 60_000L; ms += 50) frames.frameAt(ms).act().ifPresent(played::add);
        assert !played.contains(Act.DANCE_PARTY) && played.size() > 5 : "no dance party without music: " + played;
        told.music("playing");
        // Whatever act was under way ends first.
        for (long end = ms + 20_000; ms < end; ms += 50) frames.frameAt(ms);
        played.clear();
        for (long end = ms + 5 * 60_000L; ms < end; ms += 50) frames.frameAt(ms).act().ifPresent(played::add);
        java.util.Set<Act> dances = java.util.EnumSet.noneOf(Act.class);
        for (Act act : Act.values()) if (act.musicRole().dances()) dances.add(act);
        assert played.equals(dances) : "with music only the dances: " + played;
    }

    /** The share of frames in which the house sleeps, over {@code minutes} from {@code fromMs}, and the acts played. */
    static float sleeping(ShowFrameSource frames, long fromMs, int minutes, java.util.Set<Act> played) {
        int asleep = 0, all = 0;
        for (long ms = fromMs; ms < fromMs + minutes * 60_000L; ms += 50, all++) {
            ShowFrame frame = frames.frameAt(ms);
            frame.act().ifPresent(played::add);
            if (frame.pose().sleepiness() > 0.9f && frame.pose().eyeOpenness() < 0.05f) asleep++;
        }
        return asleep / (float) all;
    }

    static void sleepsInTheNightHours() {
        int[] minute = {23 * 60};
        Map<String, Object> settings = new HashMap<>();
        Told told = told("below_horizon");
        told.weather("clear-night");
        ShowFrameSource frames = new ShowFrameSource(() -> ShowSettings.from(settings), told.surroundings, () -> minute[0], new ShowAnimator(new Random(5)));
        java.util.Set<Act> played = java.util.EnumSet.noneOf(Act.class);
        float night = sleeping(frames, 0, 30, played);
        assert night > 0.8f : "at 23 o'clock it mostly sleeps: " + night;
        for (Act act : played) assert act.playsDuringNightRest() : "only quiet acts at night: " + played;
        assert !played.isEmpty() : "but it wakes for one now and then";

        minute[0] = 3 * 60;
        assert sleeping(frames, 30 * 60_000L, 5, played) > 0.8f : "past midnight too";
        minute[0] = 9 * 60;
        played.clear();
        // Only the nap act sleeps by day, a few seconds now and then.
        float day = sleeping(frames, 35 * 60_000L, 30, played);
        assert day < 0.1f : "awake by day: " + day;
        assert played.size() > 5 : "and every act may come: " + played;

        settings.put(ShowSettings.NIGHT_REST_KEY, false);
        minute[0] = 23 * 60;
        // Without the night rest the night is as the day: only the nap act sleeps, a few seconds now and then.
        float rested = sleeping(frames, 65 * 60_000L, 10, played);
        assert rested < 0.1f : "no night rest when it is off: asleep " + rested;
    }

    static void readsTheDevicesTimeOfDay() {
        java.util.TimeZone saved = java.util.TimeZone.getDefault();
        try {
            java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("UTC"));
            long[] now = {(3 * 60 + 25) * 60_000L};
            DeviceClock clock = new DeviceClock(() -> now[0]);
            assert clock.getAsInt() == 3 * 60 + 25 : clock.getAsInt();
            now[0] += 5_000;
            assert clock.getAsInt() == 3 * 60 + 25;
            now[0] = 2 * 86_400_000L + 23 * 3_600_000L + 59 * 60_000L;
            assert clock.getAsInt() == 23 * 60 + 59 : "after a while it reads the clock again";
            java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("GMT+02:00"));
            now[0] += DeviceClock.REFRESH_MS;
            assert clock.getAsInt() == 60 + 59 : "it follows a new time zone: " + clock.getAsInt();
        } finally {
            java.util.TimeZone.setDefault(saved);
        }
    }
}
