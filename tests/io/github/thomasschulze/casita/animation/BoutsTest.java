// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.EnumSet;
import java.util.Random;

public final class BoutsTest {
    public static void main(String[] args) {
        settledOnesHeldForeverOrNever();
        theyKnowWhenItHeld();
        theyRememberTheOneBefore();
        aNewShowForgets();
        theClockComesRound();
        theShowCarriesThem();
        System.out.println("BoutsTest passed");
    }

    static void settledOnesHeldForeverOrNever() {
        Bouts always = Bouts.settled(true), never = Bouts.settled(false);
        assert always.during(-5) && always.during(1e6f) && always.leaves(1e6f, 0);
        assert !never.during(-5) && !never.during(1e6f) && !never.leaves(0, 100);
    }

    static void theyKnowWhenItHeld() {
        Bouts bouts = Bouts.settled(false).then(true, 10, 0.02f);
        assert bouts == bouts.then(true, 10.02f, 0.02f) : "nothing new, no new object";
        bouts = bouts.then(false, 30, 0.02f);
        assert !bouts.during(9.9f) && bouts.during(10) && bouts.during(29.9f) && !bouts.during(30);
        assert bouts.leaves(32, 2.5f) && !bouts.leaves(33, 2.5f);
    }

    static void theyRememberTheOneBefore() {
        Bouts bouts = Bouts.settled(true).then(false, 30, 0.02f).then(true, 31, 0.02f);
        assert bouts.during(29) && !bouts.during(30.5f) && bouts.during(31) : "what began before the gap goes on";
    }

    static void aNewShowForgets() {
        assert !Bouts.settled(true).then(false, 0, 0).during(-1) && Bouts.settled(false).then(true, 0, 0).during(-1);
    }

    static void theClockComesRound() {
        assert !Bouts.settled(true).then(false, 3600, 0.02f).then(false, 0.01f, 0.02f).during(5) : "it does not hail again";
        assert Bouts.settled(false).then(true, 67_000, 0.02f).then(true, 0.01f, 0.02f).during(5) : "it still hails";
    }

    static void theShowCarriesThem() {
        ShowAnimator animator = new ShowAnimator(new Random(5));
        animator.setProgram(new ShowProgram(EnumSet.noneOf(Act.class), 15_000));
        animator.setWeather(Weather.HAIL);
        assert animator.frameAt(0).hailing().during(-1) : "a show starts in the midst of it";
        for (int ms = 20; ms <= 5000; ms += 20) animator.frameAt(ms);
        animator.setWeather(Weather.WINDY);
        ShowFrame frame = animator.frameAt(5020);
        assert !frame.blowing().during(5) && frame.blowing().during(5.1f);
        assert frame.hailing().during(4) && !frame.hailing().during(5.1f);
        for (Weather weather : Weather.values()) {
            ShowFrame alone = new ShowFrame.Builder().pose(Pose.NEUTRAL).weather(weather).build();
            assert alone.hailing().during(0) == (weather == Weather.HAIL) && alone.blowing().during(0) == (weather == Weather.WINDY) : weather + ": a frame built alone";
        }
    }
}
