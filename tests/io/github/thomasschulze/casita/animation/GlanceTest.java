// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.ArrayList;
import java.util.List;

public final class GlanceTest {
    private static final float STEP = 0.005f;

    public static void main(String[] args) {
        restsThenDarts();
        staysWithinItsReachAndLooksAhead();
        isTheSameEveryTime();
        System.out.println("GlanceTest passed");
    }

    /** The eyes hold still for 0.6 to 3 seconds at a time, and each dart is over within its 60 ms. */
    static void restsThenDarts() {
        Glance glance = new Glance(0.2f, 0.1f, 7);
        List<Float> rests = new ArrayList<>();
        float restStart = -1, previous = glance.x(0);
        boolean moving = false;
        for (float s = STEP; s < 600; s += STEP) {
            float x = glance.x(s);
            boolean moves = Math.abs(x - previous) > 1e-6f;
            if (moves && !moving && restStart >= 0) rests.add(s - restStart);
            if (!moves && moving) restStart = s;
            if (restStart < 0 && !moves) restStart = s;
            moving = moves;
            previous = x;
        }
        assert rests.size() > 100 : "it darts often: " + rests.size();
        float shortest = Float.MAX_VALUE, longest = 0, total = 0;
        for (float rest : rests) {
            shortest = Math.min(shortest, rest);
            longest = Math.max(longest, rest);
            total += rest;
        }
        float slot = Glance.SLOT_SECONDS, dart = Glance.DART_SECONDS;
        assert shortest > slot - dart - 2 * STEP : "a rest of at least a slot: " + shortest;
        assert longest < Glance.MAX_SLOTS * slot + 2 * STEP : "no rest outlasts five slots: " + longest;
        float mean = total / rests.size();
        assert mean > 1 && mean < 2 : "about a second and a half on average: " + mean;
    }

    static void staysWithinItsReachAndLooksAhead() {
        Glance glance = new Glance(0.2f, 0.1f, 7);
        boolean left = false, right = false, ahead = false;
        for (float s = 0; s < 600; s += Glance.SLOT_SECONDS) {
            float x = glance.x(s + 0.3f), y = glance.y(s + 0.3f);
            assert Math.abs(x) <= 0.2f && Math.abs(y) <= 0.1f : x + ", " + y;
            left |= x < -0.1f;
            right |= x > 0.1f;
            ahead |= Math.abs(x) <= Glance.AHEAD_SPREAD * 0.2f && Math.abs(y) <= Glance.AHEAD_SPREAD * 0.1f;
        }
        assert left && right && ahead;
    }

    static void isTheSameEveryTime() {
        Glance one = new Glance(0.2f, 0.1f, 7), other = new Glance(0.2f, 0.1f, 7), salted = new Glance(0.2f, 0.1f, 8);
        boolean differs = false;
        for (float s = 0; s < 60; s += 0.37f) {
            assert one.x(s) == other.x(s) && one.y(s) == other.y(s);
            differs |= one.x(s) != salted.x(s);
        }
        assert differs : "another salt, another pattern";
    }
}
