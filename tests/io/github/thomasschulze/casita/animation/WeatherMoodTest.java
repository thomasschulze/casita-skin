// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;

public final class WeatherMoodTest {
    static final long STEP_MS = 16;

    public static void main(String[] args) {
        rainMakesItSadWithTears();
        sunAndSnowMakeItHappyWithHops();
        snowMakesItLookUp();
        otherWeatherLeavesItAsItWas();
        moodsComeAndGoSmoothly();
        theMouthTurnsOnlyHalfWayIn();
        moodsKeepTheArea();
        stormFlinchesWithTheLightning();
        lightningStrikesNowAndThen();
        onlyStormsHaveLightning();
        actsPlayOnInAnyWeather();
        asleepItShowsTheMoodOnlyALittle();
        dozingIntoAnActItCriesNoTears();
        refusesNoWeather();
        System.out.println("WeatherMoodTest passed");
    }

    /** An animator that only rests, in {@code weather}. */
    static ShowAnimator resting(Weather weather, long seed) {
        ShowAnimator animator = new ShowAnimator(new Random(seed));
        animator.setProgram(new ShowProgram(EnumSet.noneOf(Trick.class), 15_000));
        animator.setWeather(weather);
        return animator;
    }

    static void rainMakesItSadWithTears() {
        for (Weather weather : new Weather[] {Weather.RAIN, Weather.POURING, Weather.STORM, Weather.HAIL, Weather.SLEET}) {
            ShowAnimator animator = resting(weather, 1);
            List<Float> tears = new ArrayList<>();
            boolean crying = false;
            for (long ms = 0; ms < 90_000; ms += STEP_MS) {
                ShowFrame frame = animator.frameAt(ms);
                Pose pose = frame.pose();
                if (ms < 5000) continue;
                assert frame.weather() == weather;
                assert pose.mouth() == MouthShape.FROWN : weather + " frowns: " + pose.mouth();
                assert pose.eyeSize() < 0.9f || weather == Weather.STORM : "smaller eyes: " + pose.eyeSize();
                assert pose.lookY() > 0.4f : "looks down: " + pose.lookY();
                assert pose.eyeSmile() == 0;
                boolean now = pose.tear().visibility() > 0.5f;
                if (now && !crying) tears.add(ms / 1000f);
                crying = now;
            }
            assert tears.size() >= 5 : weather + " cries now and then: " + tears;
            for (int i = 1; i < tears.size(); i++) {
                float gap = tears.get(i) - tears.get(i - 1);
                assert gap > 7.9f && gap < 15.2f : "a tear every 8 to 15 seconds: " + tears;
            }
        }
    }

    static void sunAndSnowMakeItHappyWithHops() {
        for (Weather weather : new Weather[] {Weather.SUNNY, Weather.SNOW}) {
            ShowAnimator animator = resting(weather, 2);
            int hops = 0;
            boolean up = false;
            for (long ms = 0; ms < 60_000; ms += STEP_MS) {
                Pose pose = animator.frameAt(ms).pose();
                if (ms < 5000) continue;
                assert pose.mouth() == MouthShape.OPEN && pose.mouthOpenness() > 0.3f : weather + " grins: " + pose.mouth();
                assert pose.eyeSmile() > 0.95f : "happy eyes";
                assert pose.tear().visibility() == 0;
                boolean now = pose.offsetY() < -0.08f;
                if (now && !up) hops++;
                up = now;
            }
            assert hops >= 12 && hops <= 25 : weather + " hops for joy every few seconds: " + hops;
        }
    }

    static void snowMakesItLookUp() {
        ShowAnimator animator = resting(Weather.SNOW, 3);
        float leftmost = 1, rightmost = -1;
        for (long ms = 0; ms < 30_000; ms += STEP_MS) {
            Pose pose = animator.frameAt(ms).pose();
            if (ms < 5000) continue;
            assert pose.lookY() < -0.5f : "looks up at the flakes: " + pose.lookY();
            leftmost = Math.min(leftmost, pose.lookX());
            rightmost = Math.max(rightmost, pose.lookX());
        }
        assert rightmost - leftmost > 0.6f : "following them from side to side";
        Pose sunny = resting(Weather.SUNNY, 3).frameAt(0).pose();
        assert sunny.lookY() > -0.5f : "the sun does not make it look up";
    }

    static void otherWeatherLeavesItAsItWas() {
        for (Weather weather : new Weather[] {Weather.CLEAR_NIGHT, Weather.PARTLY_CLOUDY, Weather.CLOUDY, Weather.FOG, Weather.WINDY}) {
            ShowAnimator plain = resting(Weather.UNKNOWN, 4), animator = resting(weather, 4);
            for (long ms = 0; ms < 40_000; ms += STEP_MS) {
                ShowFrame expected = plain.frameAt(ms), frame = animator.frameAt(ms);
                Pose a = expected.pose(), b = frame.pose();
                assert a.mouth() == b.mouth() && a.eyeSize() == b.eyeSize() && a.lookY() == b.lookY() && a.offsetY() == b.offsetY()
                        && b.eyeSmile() == 0 && b.tear().visibility() == 0 : weather + " leaves the house as it was";
                assert frame.weather() == weather && frame.lightningFlash() == 0;
            }
        }
    }

    static void moodsComeAndGoSmoothly() {
        MoodOverlay mood = new MoodOverlay();
        mood.follow(Weather.SUNNY, 60);
        assert mood.joy() > 0.999f && mood.sadness() == 0;
        float sadness = 0, joy = mood.joy(), seconds = 0;
        float sadAfterOne = -1;
        while (mood.sadness() < 0.95f) {
            mood.follow(Weather.RAIN, 1 / 60f);
            seconds += 1 / 60f;
            assert mood.sadness() > sadness && mood.sadness() - sadness < 0.04f : "fades in, never jumps";
            assert mood.joy() < joy && joy - mood.joy() < 0.04f : "fades out, never jumps";
            sadness = mood.sadness();
            joy = mood.joy();
            if (sadAfterOne < 0 && seconds >= 1) sadAfterOne = sadness;
        }
        assert seconds > 1 && seconds < 3.5f : "over a second or two: " + seconds;
        MoodOverlay slow = new MoodOverlay();
        for (int frame = 0; frame < 30; frame++) slow.follow(Weather.RAIN, 1 / 30f);
        assert Math.abs(slow.sadness() - sadAfterOne) < 0.02f : "the same at 30 frames a second";
        mood.follow(Weather.CLOUDY, -5);
        assert mood.sadness() == sadness : "time running backward changes nothing";
    }

    static void theMouthTurnsOnlyHalfWayIn() {
        MoodOverlay mood = new MoodOverlay();
        mood.follow(Weather.RAIN, 0.2f);
        assert mood.sadness() > 0.1f && mood.sadness() < MoodOverlay.MOUTH_TURNS_AT;
        Pose.Builder pose = new Pose.Builder();
        mood.shape(pose, 0, 1, false);
        assert pose.mouth() == MouthShape.SMILE && pose.eyeSize() < 1 : "a little sad already, still smiling";
        Pose.Builder speaking = new Pose.Builder().mouth(MouthShape.OPEN).mouthOpenness(0.8f);
        mood.follow(Weather.RAIN, 60);
        mood.shape(speaking, 0, 1, false);
        assert speaking.mouth() == MouthShape.OPEN && speaking.mouthOpenness() == 0.8f : "an act's own mouth stays";
    }

    /** Sagging with sadness, flinching at lightning or hopping for joy, awake or asleep, the house keeps its area. */
    static void moodsKeepTheArea() {
        for (Weather weather : new Weather[] {Weather.STORM, Weather.SUNNY}) {
            MoodOverlay mood = new MoodOverlay();
            mood.follow(weather, 60);
            for (boolean asleep : new boolean[] {false, true}) {
                for (float seconds = 0; seconds < 60; seconds += 0.01f) {
                    Pose.Builder pose = new Pose.Builder();
                    mood.shape(pose, seconds, 1, asleep);
                    float area = pose.scaleX() * pose.scaleY();
                    assert Math.abs(area - 1) < 1e-3f : weather + (asleep ? " asleep" : "") + " area at " + seconds + " s: " + area;
                }
            }
        }
    }

    static void stormFlinchesWithTheLightning() {
        ShowAnimator storm = resting(Weather.STORM, 5);
        int flinches = 0;
        for (long ms = 0; ms < 60_000; ms += STEP_MS) {
            ShowFrame frame = storm.frameAt(ms);
            float seconds = frame.seconds(), since = Lightning.sinceStrikeAt(seconds);
            assert frame.lightningFlash() == Lightning.flashAt(seconds) && frame.lightningStrike() == Lightning.strikeAt(seconds)
                    : "the sky and the house share the lightning";
            if (ms < 5000) continue;
            if (since >= 0.1f && since < 0.25f) {
                assert frame.pose().eyeSize() > 1.1f : "wide eyes at the flash: " + frame.pose().eyeSize();
                flinches++;
            } else if (since >= MoodOverlay.FLINCH_SECONDS || since < 0) {
                assert frame.pose().eyeSize() < 0.95f : "sad, small eyes between strikes";
            }
        }
        assert flinches > 0;
    }

    static void lightningStrikesNowAndThen() {
        int strikes = 0;
        float brightest = 0;
        boolean lit = false;
        for (int ms = 0; ms < 240_000; ms += 10) {
            float flash = Lightning.flashAt(ms / 1000f);
            assert flash >= 0 && flash <= 1;
            brightest = Math.max(brightest, flash);
            if (Lightning.sinceStrikeAt(ms / 1000f) >= 0 && !lit) strikes++;
            lit = Lightning.sinceStrikeAt(ms / 1000f) >= 0;
        }
        assert strikes >= 20 && strikes <= 60 : "every 4 to 12 seconds: " + strikes;
        assert brightest > 0.95f;
    }

    static void onlyStormsHaveLightning() {
        for (Weather weather : Weather.values()) {
            if (weather == Weather.STORM) continue;
            ShowAnimator animator = resting(weather, 9);
            for (long ms = 0; ms < 30_000; ms += STEP_MS) {
                assert animator.frameAt(ms).lightningFlash() == 0 : weather + " has no lightning";
            }
        }
    }

    static void actsPlayOnInAnyWeather() {
        ShowAnimator animator = new ShowAnimator(new Random(6));
        animator.setProgram(new ShowProgram(EnumSet.of(Trick.DANCE), 5000));
        animator.setWeather(Weather.RAIN);
        boolean danced = false;
        for (long ms = 0; ms < 40_000; ms += STEP_MS) {
            ShowFrame frame = animator.frameAt(ms);
            if (!frame.trick().isPresent()) continue;
            danced = true;
            // In full swing: the notes ease in over 600 ms, the calm that lets tears run eases out over 500 ms.
            if (frame.pose().notes().visibility() > 0.99f) {
                assert frame.pose().tear().visibility() == 0 : "no tears in the thick of a dance";
            }
        }
        assert danced : "the dance plays in the rain";
    }

    static void refusesNoWeather() {
        for (Runnable bad : Arrays.<Runnable>asList(
                () -> new ShowAnimator(new Random(1)).setWeather(null),
                () -> new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(null).build(),
                () -> new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(Weather.STORM).lightning(1.5f, 0).build(),
                () -> new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(Weather.STORM).lightning(-0.1f, 0).build())) {
            try {
                bad.run();
                assert false : "refused";
            } catch (IllegalArgumentException expected) {
                // fine
            }
        }
    }

    static void asleepItShowsTheMoodOnlyALittle() {
        ShowAnimator rain = resting(Weather.RAIN, 2);
        rain.setNightRest(true);
        boolean frowned = false;
        for (long ms = 0; ms < 120_000; ms += STEP_MS) {
            Pose pose = rain.frameAt(ms).pose();
            assert pose.tear().visibility() == 0 : "no tears asleep";
            if (pose.sleepiness() > 0.9f) frowned |= pose.mouth() == MouthShape.FROWN;
        }
        assert frowned : "a frown in its sleep";

        ShowAnimator storm = resting(Weather.STORM, 2), sunny = resting(Weather.SUNNY, 2);
        storm.setNightRest(true);
        sunny.setNightRest(true);
        for (long ms = 0; ms < 120_000; ms += STEP_MS) {
            Pose pose = storm.frameAt(ms).pose();
            assert pose.eyeSize() < 1.01f : "asleep it only stirs at the lightning: " + pose.eyeSize();
            Pose happy = sunny.frameAt(ms).pose();
            assert happy.offsetY() > -0.02f && happy.eyeSmile() == 0 : "no hops of joy asleep";
        }
    }

    /** Waking for an act and dozing off after it, the house is half asleep, so the rain brings no tears then either. */
    static void dozingIntoAnActItCriesNoTears() {
        ShowAnimator animator = new ShowAnimator(new Random(4));
        animator.setProgram(new ShowProgram(EnumSet.of(Trick.YAWN), 5000));
        animator.setWeather(Weather.RAIN);
        animator.setNightRest(true);
        int yawning = 0;
        for (long ms = 0; ms < 20 * 60_000L; ms += STEP_MS) {
            ShowFrame frame = animator.frameAt(ms);
            Pose pose = frame.pose();
            if (frame.trick().isPresent()) yawning++;
            assert !(pose.sleepiness() > 0.5f && pose.tear().showing()) : "a tear on a sleepy house at " + ms;
        }
        assert yawning > 0 : "it woke for a yawn";
        ShowAnimator day = new ShowAnimator(new Random(4));
        day.setProgram(new ShowProgram(EnumSet.of(Trick.NAP), 5000));
        day.setWeather(Weather.RAIN);
        for (long ms = 0; ms < 5 * 60_000L; ms += STEP_MS) {
            Pose pose = day.frameAt(ms).pose();
            assert !(pose.sleepiness() > 0.5f && pose.tear().showing()) : "no tears napping either, at " + ms;
        }
    }
}
