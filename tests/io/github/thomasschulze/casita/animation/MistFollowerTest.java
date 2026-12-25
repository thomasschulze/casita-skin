// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.EnumSet;
import java.util.Random;

public final class MistFollowerTest {
    public static void main(String[] args) {
        aShowStartsInMist();
        itComesAndGoesWithoutAJump();
        theShowCarriesIt();
        System.out.println("MistFollowerTest passed");
    }

    static void aShowStartsInMist() {
        for (Weather weather : Weather.values()) {
            float mist = weather == Weather.FOG ? 1 : 0;
            assert new MistFollower().follow(weather, 0, 0) == mist : weather;
            assert new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(weather).build().mist() == mist : weather + ": a frame built alone";
        }
        MistFollower follower = new MistFollower();
        follower.follow(Weather.SUNNY, 0, 0);
        assert follower.follow(Weather.FOG, 0, 0) == 1 : "and so when it starts over";
    }

    static void itComesAndGoesWithoutAJump() {
        MistFollower follower = new MistFollower();
        float before = follower.follow(Weather.CLOUDY, 0, 0);
        for (int i = 1; i <= 1500; i++) {
            float now = follower.follow(i <= 500 ? Weather.FOG : Weather.RAIN, 0.02f * i, 0.02f);
            assert Math.abs(now - before) < 0.003 : "jumps after " + i;
            if (i == 200) assert Math.abs(now - 0.5) < 0.01 : now;
            if (i == 410) assert now == 1 : now;
            if (i == 800) assert Math.abs(now - 0.5) < 0.01 : now;
            if (i == 1110) assert now == 0 : now;
            before = now;
        }
        assert follower.follow(Weather.FOG, 0.01f, -67_000) == 0 : "a clock that comes round changes nothing";
    }

    static void theShowCarriesIt() {
        ShowAnimator animator = new ShowAnimator(new Random(5));
        animator.setProgram(new ShowProgram(EnumSet.noneOf(Act.class), 15_000));
        animator.setWeather(Weather.FOG);
        assert animator.frameAt(0).mist() == 1;
        animator.setWeather(Weather.SUNNY);
        for (int ms = 20; ms <= 6000; ms += 20) animator.frameAt(ms);
        float mist = animator.frameAt(6020).mist();
        assert Math.abs(mist - 0.5) < 0.01 : mist;
    }
}
