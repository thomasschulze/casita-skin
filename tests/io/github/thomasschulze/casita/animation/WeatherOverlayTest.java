// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Random;

public final class WeatherOverlayTest {
    static final long STEP_MS = 16;

    public static void main(String[] args) {
        onlyAStormTouchesAPause();
        stormFlinchesWithTheLightning();
        asleepItOnlyStirsAtTheLightning();
        flinchesKeepTheArea();
        flinchesComeAndGoWithTheStorm();
        theGazeFollowsTheFlakesAsFarAsTheActLetsIt();
        theGazeNeverJumps();
        lightningStrikesNowAndThen();
        actsPlayOnInAnyWeather();
        refusesNoWeather();
        System.out.println("WeatherOverlayTest passed");
    }

    /** An animator that only rests, in {@code weather}. */
    static ShowAnimator resting(Weather weather, long seed) {
        ShowAnimator animator = new ShowAnimator(new Random(seed));
        animator.setProgram(new ShowProgram(EnumSet.noneOf(Trick.class), 15_000));
        animator.setWeather(weather);
        return animator;
    }

    /** Awake or asleep, the house pauses in any weather but a storm just as it does without weather. */
    static void onlyAStormTouchesAPause() {
        for (boolean night : new boolean[] {false, true}) {
            for (Weather weather : Weather.values()) {
                if (weather == Weather.STORM) continue;
                ShowAnimator plain = resting(Weather.UNKNOWN, 4), animator = resting(weather, 4);
                plain.setNightRest(night);
                animator.setNightRest(night);
                for (long ms = 0; ms < 90_000; ms += STEP_MS) {
                    ShowFrame expected = plain.frameAt(ms), frame = animator.frameAt(ms);
                    PoseTest.assertSamePose(expected.pose(), frame.pose(), weather + (night ? " asleep" : " awake") + " at " + ms);
                    assert frame.weather() == weather && frame.lightningFlash() == 0 : "the sky still shows it, without lightning";
                }
            }
        }
    }

    static void stormFlinchesWithTheLightning() {
        ShowAnimator storm = resting(Weather.STORM, 5), plain = resting(Weather.UNKNOWN, 5);
        int flinches = 0;
        for (long ms = 0; ms < 60_000; ms += STEP_MS) {
            ShowFrame frame = storm.frameAt(ms);
            Pose calm = plain.frameAt(ms).pose();
            float seconds = frame.seconds(), since = Lightning.sinceStrikeAt(seconds);
            assert frame.lightningFlash() == Lightning.flashAt(seconds) && frame.lightningStrike() == Lightning.strikeAt(seconds)
                    : "the sky and the house share the lightning";
            assert frame.pose().mouth() == MouthShape.SMILE : "it flinches out of its smile";
            if (ms < 5000) continue;
            if (since >= 0.1f && since < 0.25f) {
                assert frame.pose().eyeSize() > 1.3f : "wide eyes at the flash: " + frame.pose().eyeSize();
                assert frame.pose().scaleY() < 0.96f * calm.scaleY() : "squashed: " + frame.pose().scaleY();
                flinches++;
            } else if (since >= WeatherOverlay.FLINCH_SECONDS || since < 0) {
                assert frame.pose().eyeSize() == calm.eyeSize() && frame.pose().lookY() == calm.lookY() : "at ease between strikes, at " + ms;
            }
        }
        assert flinches > 0;
    }

    static void asleepItOnlyStirsAtTheLightning() {
        ShowAnimator storm = resting(Weather.STORM, 2), plain = resting(Weather.UNKNOWN, 2);
        storm.setNightRest(true);
        plain.setNightRest(true);
        float mostStir = 0;
        for (long ms = 0; ms < 120_000; ms += STEP_MS) {
            Pose pose = storm.frameAt(ms).pose(), calm = plain.frameAt(ms).pose();
            assert pose.eyeSize() == calm.eyeSize() && pose.eyeOpenness() == calm.eyeOpenness() && pose.mouth() == calm.mouth()
                    : "its face sleeps on, at " + ms;
            mostStir = Math.max(mostStir, Math.abs(pose.tilt() - calm.tilt()));
        }
        assert mostStir > 1 && mostStir < 2 : "a small stir: " + mostStir;
    }

    /** Flinching at lightning, awake or asleep, the house keeps its area. */
    static void flinchesKeepTheArea() {
        WeatherOverlay overlay = new WeatherOverlay();
        overlay.follow(Weather.STORM, 60);
        for (boolean asleep : new boolean[] {false, true}) {
            float flattest = 1;
            for (float seconds = 0; seconds < 60; seconds += 0.01f) {
                Pose.Builder pose = new Pose.Builder();
                overlay.shape(pose, seconds, 0, asleep);
                float area = pose.scaleX() * pose.scaleY();
                assert Math.abs(area - 1) < 1e-3f : (asleep ? "asleep" : "awake") + " area at " + seconds + " s: " + area;
                flattest = Math.min(flattest, pose.scaleY());
            }
            assert flattest < 0.98f : "it squashes: " + flattest;
        }
    }

    static void flinchesComeAndGoWithTheStorm() {
        float strike = 0;
        while (Lightning.sinceStrikeAt(strike) < 0.1f || Lightning.sinceStrikeAt(strike) > 0.15f) strike += 0.01f;
        WeatherOverlay overlay = new WeatherOverlay();
        assert eyesAt(overlay, strike) == 1 : "no storm, no flinch";
        overlay.follow(Weather.STORM, 0.2f);
        float early = eyesAt(overlay, strike);
        assert early > 1 && early < 1.3f : "a storm only just here makes it flinch less: " + early;
        overlay.follow(Weather.STORM, 60);
        assert eyesAt(overlay, strike) > 1.4f;
        overlay.follow(Weather.CLOUDY, -5);
        assert eyesAt(overlay, strike) > 1.4f : "time running backward changes nothing";
        overlay.follow(Weather.CLOUDY, 60);
        assert Math.abs(eyesAt(overlay, strike) - 1) < 1e-3f : "gone with the storm";
    }

    private static float eyesAt(WeatherOverlay overlay, float seconds) {
        Pose.Builder pose = new Pose.Builder();
        overlay.shape(pose, seconds, 0, false);
        return pose.eyeSize();
    }

    static void theGazeFollowsTheFlakesAsFarAsTheActLetsIt() {
        WeatherOverlay snow = new WeatherOverlay(), sun = new WeatherOverlay();
        snow.follow(Weather.SNOW, 60);
        sun.follow(Weather.SUNNY, 60);
        float leftmost = 1, rightmost = -1;
        for (float seconds = 0; seconds < 14; seconds += 0.05f) {
            Pose.Builder watching = new Pose.Builder().look(0.2f, 0.1f), half = new Pose.Builder().look(0.2f, 0.1f);
            Pose.Builder busy = new Pose.Builder().look(0.2f, 0.1f), sunny = new Pose.Builder().look(0.2f, 0.1f);
            snow.shape(watching, seconds, 1, false);
            snow.shape(half, seconds, 0.5f, false);
            snow.shape(busy, seconds, 0, false);
            sun.shape(sunny, seconds, 1, false);
            assert watching.lookY() < -0.75f : "up at the flakes: " + watching.lookY();
            assert half.lookY() < 0 && half.lookY() > watching.lookY() : "half way there: " + half.lookY();
            assert busy.lookX() == 0.2f && busy.lookY() == 0.1f : "an act that asks for no gaze keeps its eyes";
            assert sunny.lookX() == 0.2f && sunny.lookY() == 0.1f : "no flakes in the sun";
            leftmost = Math.min(leftmost, watching.lookX());
            rightmost = Math.max(rightmost, watching.lookX());
        }
        assert leftmost < -0.5f && rightmost > 0.5f : "following them from side to side: " + leftmost + ", " + rightmost;
    }

    /** Snow starting or ending in the middle of an act moves the eyes there and back smoothly, at any frame rate. */
    static void theGazeNeverJumps() {
        WeatherOverlay overlay = new WeatherOverlay();
        overlay.follow(Weather.SUNNY, 60);
        float previous = 0, seconds = 0;
        for (int frame = 0; frame < 600; frame++, seconds += 1 / 60f) {
            overlay.follow(frame < 300 ? Weather.SNOW : Weather.SUNNY, 1 / 60f);
            Pose.Builder pose = new Pose.Builder();
            overlay.shape(pose, seconds, 1, false);
            assert Math.abs(pose.lookY() - previous) < 0.04f : "a jump at frame " + frame + ": " + previous + " to " + pose.lookY();
            previous = pose.lookY();
            if (frame == 299) assert previous < -0.75f : "up at the flakes after five seconds: " + previous;
        }
        assert previous > -0.02f : "and back: " + previous;
        WeatherOverlay fast = new WeatherOverlay(), slow = new WeatherOverlay();
        for (int frame = 0; frame < 60; frame++) fast.follow(Weather.SNOW, 1 / 60f);
        for (int frame = 0; frame < 30; frame++) slow.follow(Weather.SNOW, 1 / 30f);
        Pose.Builder at60 = new Pose.Builder(), at30 = new Pose.Builder();
        fast.shape(at60, 0, 1, false);
        slow.shape(at30, 0, 1, false);
        assert Math.abs(at60.lookY() - at30.lookY()) < 0.01f : "the same at 30 frames a second";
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

    /** An act without a mood of its own plays in the rain just as it does without weather. */
    static void actsPlayOnInAnyWeather() {
        ActStage rain = new ActStage(Trick.DANCE, new Random(6), STEP_MS), plain = new ActStage(Trick.DANCE, new Random(6), STEP_MS);
        rain.animator().setWeather(Weather.RAIN);
        for (long ms = 0; ms < Trick.DANCE.durationMillis() - STEP_MS; ms += STEP_MS) {
            PoseTest.assertSamePose(plain.frameInto(ms).pose(), rain.frameInto(ms).pose(), "dancing in the rain at " + ms);
        }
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
}
