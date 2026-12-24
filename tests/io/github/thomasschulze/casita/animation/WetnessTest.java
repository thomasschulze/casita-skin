// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;

public final class WetnessTest {
    private static final Set<Weather> RAINS = EnumSet.of(Weather.SLEET, Weather.RAIN, Weather.POURING, Weather.STORM);
    private static final float STEP = 0.02f;

    public static void main(String[] args) {
        aShowStartsAsWetAsItsWeather();
        itComesAndDriesWithoutAJump();
        oneRainGivesWayToAnother();
        theClocksNeverRunBack();
        aHopShakesTheWaterOff();
        theShowCarriesIt();
        aFrameBuiltAloneIsWetThrough();
        System.out.println("WetnessTest passed");
    }

    /** Runs {@code weather} for {@code seconds} from {@code from} on, the house at rest. */
    private static Wetness run(WetnessFollower follower, Weather weather, float from, float seconds) {
        Wetness wet = null;
        for (int i = 1; i <= Math.round(seconds / STEP); i++) wet = follower.follow(weather, from + i * STEP, STEP, Pose.NEUTRAL);
        return wet;
    }

    static void aShowStartsAsWetAsItsWeather() {
        for (Weather weather : Weather.values()) {
            Wetness wet = new WetnessFollower().follow(weather, 0, 0, Pose.NEUTRAL);
            assert wet.amount() == (RAINS.contains(weather) ? 1 : 0) && wet.showing() == RAINS.contains(weather) : weather + ": " + wet.amount();
        }
        assert Wetness.of(Weather.SLEET).mix(1, 2, 3, 4) == 1 && Wetness.of(Weather.RAIN).mix(1, 2, 3, 4) == 2 && Wetness.of(Weather.POURING).mix(1, 2, 3, 4) == 3
                && Wetness.of(Weather.STORM).mix(1, 2, 3, 4) == 4 : "each rain leaves its own";
        WetnessFollower again = new WetnessFollower();
        again.follow(Weather.SUNNY, 0, 0, Pose.NEUTRAL);
        run(again, Weather.SUNNY, 0, 1);
        assert again.follow(Weather.RAIN, 0, 0, Pose.NEUTRAL).amount() == 1 : "and so when it starts over";
    }

    static void itComesAndDriesWithoutAJump() {
        WetnessFollower follower = new WetnessFollower();
        assert !follower.follow(Weather.CLOUDY, 0, 0, Pose.NEUTRAL).showing();
        float before = 0;
        for (int i = 1; i <= 2000; i++) {
            float now = follower.follow(i <= 1000 ? Weather.POURING : Weather.SUNNY, i * STEP, STEP, Pose.NEUTRAL).amount();
            assert Math.abs(now - before) < 0.003 : "from " + before + " to " + now;
            if (i == 200) assert Math.abs(now - 0.5) < 0.01 : "half wet after four seconds: " + now;
            if (i == 401) assert now == 1 : "wet through after eight: " + now;
            if (i == 1300) assert Math.abs(now - 0.5) < 0.01 : "half dry after six: " + now;
            if (i > 1601) assert now == 0 : "dry after twelve: " + now;
            before = now;
        }
    }

    /** Never wetter than wet through, so what is left on the glass stays within what one rain leaves. */
    static void oneRainGivesWayToAnother() {
        for (Weather from : RAINS) {
            for (Weather to : RAINS) {
                WetnessFollower follower = new WetnessFollower();
                Wetness before = follower.follow(from, 0, 0, Pose.NEUTRAL);
                for (int i = 1; i <= 450; i++) {
                    Wetness now = follower.follow(to, i * STEP, STEP, Pose.NEUTRAL);
                    assert Math.abs(now.amount() - 1) < 1e-4 : from + " to " + to + " stays wet: " + now.amount();
                    assert Math.abs(now.mix(1, 2, 3, 4) - before.mix(1, 2, 3, 4)) < 0.01 : from + " to " + to + " jumps";
                    before = now;
                }
                assert Math.abs(before.mix(1, 2, 3, 4) - Wetness.of(to).mix(1, 2, 3, 4)) < 1e-3 : from + " to " + to + " gets there";
            }
        }
    }

    static void theClocksNeverRunBack() {
        WetnessFollower follower = new WetnessFollower();
        Random random = new Random(7);
        Wetness before = follower.follow(Weather.RAIN, 0, 0, Pose.NEUTRAL);
        Weather[] weathers = Weather.values();
        for (int i = 1; i < 20_000; i++) {
            Pose pose = Pose.NEUTRAL.toBuilder().offset(0, -0.3f * random.nextFloat()).turn(360 * random.nextFloat()).build();
            // The show's seconds come round to 0 again, and now and then no frame is drawn for a while.
            float step = i % 997 == 0 ? 40 : STEP;
            Wetness now = follower.follow(weathers[i / 500 % weathers.length], (i * STEP) % 111, step, pose);
            assert now.glassSeconds() > before.glassSeconds() && now.houseSeconds() > before.houseSeconds() : "at " + i;
            assert now.houseSeconds() - before.houseSeconds() <= WetnessFollower.SHAKEN * 1.6 * STEP + 1e-6 || step > STEP : "at most seven times as fast";
            before = now;
        }
        WetnessFollower heavy = new WetnessFollower();
        heavy.follow(Weather.POURING, 0, 0, Pose.NEUTRAL);
        Wetness poured = run(heavy, Weather.POURING, 0, 10);
        assert Math.abs(poured.glassSeconds() - 15) < 0.01 && Math.abs(poured.houseSeconds() - 16) < 0.01 : "faster when it pours: " + poured.glassSeconds() + ", " + poured.houseSeconds();
        assert Math.abs(Wetness.settled(Weather.POURING, 10).glassSeconds() - 15) < 1e-6 : "as in a frame built alone";
    }

    static void aHopShakesTheWaterOff() {
        WetnessFollower follower = new WetnessFollower();
        double before = follower.follow(Weather.RAIN, 0, 0, Pose.NEUTRAL).houseSeconds(), glass = 0;
        for (int ms = 20; ms <= Hop.DURATION_MS; ms += 20) {
            Pose.Builder pose = new Pose.Builder();
            Hop.shape(ms, pose);
            Wetness wet = follower.follow(Weather.RAIN, ms / 1000f, STEP, pose.build());
            before = wet.houseSeconds();
            glass = wet.glassSeconds();
        }
        assert before > 1.2 : "a hop of 0.45 s runs the water as if for more than a second: " + before;
        assert Math.abs(glass - 0.44) < 0.001 : "but not on the glass: " + glass;
        WetnessFollower turned = new WetnessFollower();
        turned.follow(Weather.RAIN, 0, 0, Pose.NEUTRAL.toBuilder().turn(359.9f).build());
        double still = turned.follow(Weather.RAIN, STEP, STEP, Pose.NEUTRAL.toBuilder().turn(0.1f).build()).houseSeconds();
        assert Math.abs(still - STEP) < 1e-6 : "a full turn is no turn: " + still;
    }

    static void theShowCarriesIt() {
        ShowAnimator animator = new ShowAnimator(new Random(5));
        animator.setWeather(Weather.RAIN);
        assert animator.frameAt(1000).wetness().amount() == 1;
        animator.setWeather(Weather.SUNNY);
        float last = 1;
        for (long ms = 1020; ms <= 14_000; ms += 20) {
            float now = animator.frameAt(ms).wetness().amount();
            assert now <= last && last - now < 0.003 : "it dries after the rain: " + now;
            last = now;
        }
        assert last == 0 : last;
    }

    static void aFrameBuiltAloneIsWetThrough() {
        ShowFrame.Builder frame = new ShowFrame.Builder().pose(Pose.NEUTRAL).seconds(3);
        assert frame.weather(Weather.STORM).build().wetness().amount() == 1 && !frame.weather(Weather.SNOW).build().wetness().showing();
        assert frame.wetness(Wetness.of(Weather.RAIN)).build().wetness().amount() == 1 : "unless told otherwise";
    }
}
