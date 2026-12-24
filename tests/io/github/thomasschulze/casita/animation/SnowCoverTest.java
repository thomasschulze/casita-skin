// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.EnumSet;
import java.util.Random;

public final class SnowCoverTest {
    private static final float STEP = 0.02f;

    public static void main(String[] args) {
        aShowStartsUnderSnow();
        itComesAndGoesWithoutAJump();
        neverMoreThanOneWeatherLeaves();
        aHopShakesItOffBothSlopes();
        aLeanLetsGoOfTheLowerSlope();
        itGrowsAgain();
        leftAloneItSlipsNowAndThen();
        theFirstSnowLiesAsLongAsAnyOther();
        aTumbleShakesItOffPixelguy();
        theSameTimesGiveTheSameSnow();
        theFrameRateHardlyMatters();
        theShowCarriesIt();
        aFrameBuiltAloneIsSnowedIn();
        System.out.println("SnowCoverTest passed");
    }

    private static SnowCover rest(SnowFollower follower, Weather weather, float seconds) {
        SnowCover snow = null;
        for (int i = 0; i < Math.round(seconds / STEP); i++) snow = follower.follow(weather, 1, STEP, Pose.NEUTRAL, Pixelguy.NONE, false);
        return snow;
    }

    private static SnowFollower in(Weather weather) {
        SnowFollower follower = new SnowFollower();
        follower.follow(weather, 0, 0, Pose.NEUTRAL, Pixelguy.NONE, false);
        return follower;
    }

    static void aShowStartsUnderSnow() {
        for (Weather weather : Weather.values()) {
            SnowCover snow = new SnowFollower().follow(weather, 0, 0, Pose.NEUTRAL, Pixelguy.NONE, false);
            float lies = weather == Weather.SNOW ? 0.8f : weather == Weather.SLEET ? 0.4f : 0;
            assert snow.load(0) == lies && snow.load(1) == lies && snow.showing() == lies > 0 : weather + ": " + snow.load(0) + ", " + snow.load(1);
        }
        assert SnowCover.settled(Weather.SNOW).slushShare() == 0 && SnowCover.settled(Weather.SLEET).slushShare() == 1 : "each leaves its own";
        SnowFollower again = in(Weather.SUNNY);
        rest(again, Weather.SUNNY, 1);
        assert again.follow(Weather.SNOW, 0, 0, Pose.NEUTRAL, Pixelguy.NONE, false).load(0) == 0.8f : "and so when it starts over";
    }

    static void itComesAndGoesWithoutAJump() {
        SnowFollower follower = in(Weather.CLOUDY);
        SnowCover before = SnowCover.NONE;
        for (int i = 1; i <= 3000; i++) {
            SnowCover now = follower.follow(i <= 1500 ? Weather.SNOW : Weather.SUNNY, 1, STEP, Pose.NEUTRAL, Pixelguy.NONE, false);
            assert Math.abs(now.amount() - before.amount()) < 0.003 && Math.abs(now.load(0) - before.load(0)) < 0.003 && Math.abs(now.load(1) - before.load(1)) < 0.003 : "jumps after " + i * STEP + " s";
            if (i == 200) assert Math.abs(now.amount() - 0.5) < 0.01 && now.load(0) < 0.15 : "half of it falls after four seconds, little lies: " + now.amount() + ", " + now.load(0);
            if (i == 1500) assert now.amount() == 1 && now.load(0) > 0.8 : "after half a minute it lies: " + now.load(0);
            before = now;
        }
        assert !before.showing() && before == SnowCover.NONE : "all melted";
    }

    static void neverMoreThanOneWeatherLeaves() {
        SnowFollower follower = in(Weather.SNOW);
        for (int i = 0; i < 1000; i++) {
            SnowCover snow = follower.follow(i / 130 % 2 == 0 ? Weather.SLEET : Weather.SNOW, 1, STEP, Pose.NEUTRAL, Pixelguy.NONE, false);
            assert snow.amount() <= 1 + 1e-5 : snow.amount();
        }
    }

    static void aHopShakesItOffBothSlopes() {
        SnowFollower follower = in(Weather.SNOW);
        SnowCover snow = null;
        for (int ms = 20; ms <= Hop.DURATION_MS; ms += 20) {
            Pose.Builder pose = new Pose.Builder();
            Hop.shape(ms, pose);
            snow = follower.follow(Weather.SNOW, ms / 1000f, STEP, pose.build(), Pixelguy.NONE, false);
        }
        for (int side = 0; side < 2; side++) {
            assert snow.load(side) == 0 && snow.gone(side) == 1 && Math.abs(snow.slab(side) - 0.8) < 0.01 && snow.since(side) < 0.5 : "it slides off side " + side;
            assert !snow.slushy(side);
        }
        SnowFollower turned = new SnowFollower();
        turned.follow(Weather.SNOW, 0, 0, Pose.NEUTRAL.toBuilder().turn(359.9f).build(), Pixelguy.NONE, false);
        assert turned.follow(Weather.SNOW, 1, STEP, Pose.NEUTRAL.toBuilder().turn(0.1f).build(), Pixelguy.NONE, false).gone(0) == 0 : "a full turn is no turn";
    }

    static void aLeanLetsGoOfTheLowerSlope() {
        for (int side = 0; side < 2; side++) {
            SnowFollower follower = in(Weather.SNOW);
            SnowCover snow = null;
            for (int i = 0; i < 100; i++) snow = follower.follow(Weather.SNOW, 1, STEP, Pose.NEUTRAL.toBuilder().tilt((side == 0 ? -0.1f : 0.1f) * i).build(), Pixelguy.NONE, false);
            assert snow.gone(side) == 1 && snow.gone(1 - side) == 0 && snow.load(side) == 0 && snow.load(1 - side) >= 0.8f : "leaning to side " + side;
        }
    }

    static void itGrowsAgain() {
        SnowFollower follower = in(Weather.SNOW);
        follower.follow(Weather.SNOW, 1, STEP, Pose.NEUTRAL.toBuilder().offset(0, -0.1f).build(), Pixelguy.NONE, false);
        SnowCover soon = rest(follower, Weather.SNOW, 0.7f);
        assert soon.gone(0) == 1 && soon.load(0) == 0 : "bare at first: " + soon.load(0);
        float later = rest(follower, Weather.SNOW, 13).load(0);
        assert later > 0.55 && later < 0.7 : "most of it is back after 13 seconds: " + later;
    }

    static void leftAloneItSlipsNowAndThen() {
        for (Weather weather : new Weather[] {Weather.SNOW, Weather.SLEET}) {
            SnowFollower follower = in(weather);
            float least = weather == Weather.SNOW ? 50 : 7, most = weather == Weather.SNOW ? 90 : 14, last = Float.NaN;
            int gone = 0;
            for (int i = 1; i < 30_000; i++) {
                SnowCover snow = follower.follow(weather, 1, STEP, Pose.NEUTRAL, Pixelguy.NONE, false);
                if (snow.gone(0) == gone) continue;
                assert snow.slushy(0) == (weather == Weather.SLEET);
                float at = i * STEP;
                if (gone > 0) assert at - last > least - 0.1 && at - last < most + 0.1 : weather + " slips after " + (at - last) + " s";
                gone = snow.gone(0);
                last = at;
            }
            assert gone >= 6 : weather + " slipped " + gone + " times in ten minutes";
        }
    }

    static void theFirstSnowLiesAsLongAsAnyOther() {
        SnowFollower follower = in(Weather.SUNNY);
        rest(follower, Weather.SUNNY, 300);
        SnowCover snow = rest(follower, Weather.SNOW, 45);
        assert snow.gone(0) == 0 && snow.gone(1) == 0 && snow.load(0) > 0.9 : "a bare roof counted as snowed on: " + snow.gone(0) + ", " + snow.gone(1) + ", " + snow.load(0);
    }

    static void aTumbleShakesItOffPixelguy() {
        SnowFollower follower = in(Weather.SNOW);
        assert follower.follow(Weather.SNOW, 1, STEP, Pose.NEUTRAL, guy(Pixelguy.Move.RUN), false).onPixelguy() == 1 : "he comes snowed on";
        SnowCover snow = null;
        for (int i = 0; i < 12; i++) snow = follower.follow(Weather.SNOW, 1, STEP, Pose.NEUTRAL, guy(Pixelguy.Move.SOMERSAULT), false);
        assert snow.onPixelguy() == 0 : "within a quarter of a second: " + snow.onPixelguy();
        for (int i = 0; i < 125; i++) snow = follower.follow(Weather.SNOW, 1, STEP, Pose.NEUTRAL, guy(Pixelguy.Move.STAND), false);
        assert snow.onPixelguy() > 0.5 && snow.onPixelguy() < 0.75 : "and it comes back: " + snow.onPixelguy();
        assert snow.load(0) >= 0.8f : "the roof keeps its own";
        assert follower.follow(Weather.SNOW, 1, STEP, Pose.NEUTRAL, guy(Pixelguy.Move.PARACHUTE), true).onPixelguy() == 0 : "none reaches him under his parachute";
    }

    private static Pixelguy guy(Pixelguy.Move move) { return Pixelguy.of(0, 0, false, move, 0); }

    static void theSameTimesGiveTheSameSnow() {
        SnowFollower one = in(Weather.SNOW), other = in(Weather.SNOW);
        Random random = new Random(3);
        for (int i = 0; i < 4000; i++) {
            Pose pose = Pose.NEUTRAL.toBuilder().tilt(9 * random.nextFloat() - 4.5f).build();
            SnowCover a = one.follow(Weather.SNOW, 1, STEP, pose, Pixelguy.NONE, false), b = other.follow(Weather.SNOW, 1, STEP, pose, Pixelguy.NONE, false);
            assert a.load(0) == b.load(0) && a.since(1) == b.since(1) && a.gone(0) == b.gone(0) : i;
        }
    }

    /** A slow tablet shows the slab let go a frame later at the most, and as much snow. */
    static void theFrameRateHardlyMatters() {
        float[] load = new float[2], since = new float[2];
        for (int k = 0; k < 2; k++) {
            float step = k == 0 ? 0.02f : 0.05f;
            SnowFollower follower = in(Weather.SNOW);
            SnowCover snow = null;
            for (int i = 1; i <= Math.round(20 / step); i++) {
                float at = i * step;
                snow = follower.follow(Weather.SNOW, at, step, Pose.NEUTRAL.toBuilder().offset(0, at < 5 ? 0 : -0.2f * Math.min(1, (at - 5) / 0.2f)).build(), Pixelguy.NONE, false);
            }
            load[k] = snow.load(0);
            since[k] = snow.since(0);
        }
        assert Math.abs(load[0] - load[1]) < 0.01 && Math.abs(since[0] - since[1]) <= 0.051 : load[0] + ", " + load[1] + "; " + since[0] + ", " + since[1];
    }

    static void theShowCarriesIt() {
        ShowAnimator animator = new ShowAnimator(new Random(5));
        animator.setProgram(new ShowProgram(EnumSet.noneOf(Act.class), 60_000));
        animator.setWeather(Weather.SNOW);
        SnowCover snow = animator.frameAt(1000).snowCover();
        assert snow.load(0) == 0.8f && snow.amount() == 1;
        for (long ms = 1020; ms <= 21_000; ms += 20) snow = animator.frameAt(ms).snowCover();
        assert snow.gone(0) == 0 && snow.gone(1) == 0 && snow.load(0) > 0.9 : "at rest it stays up: " + snow.load(0);
        animator.setWeather(Weather.SUNNY);
        for (long ms = 21_020; ms <= 36_000; ms += 20) snow = animator.frameAt(ms).snowCover();
        assert !snow.showing() : "and melts after the snowfall";
    }

    static void aFrameBuiltAloneIsSnowedIn() {
        ShowFrame.Builder frame = new ShowFrame.Builder().pose(Pose.NEUTRAL).seconds(3);
        assert frame.weather(Weather.SNOW).build().snowCover().load(1) == 0.8f && !frame.weather(Weather.RAIN).build().snowCover().showing();
        assert frame.snowCover(SnowCover.settled(Weather.SNOW)).build().snowCover().showing() : "unless told otherwise";
    }
}
