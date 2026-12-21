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
        dartsTakeLongerTheFurtherTheyGo();
        blinksWithAboutHalfTheLargeDarts();
        onlyAFarLookCountsAsFar();
        System.out.println("GlanceTest passed");
    }

    /** The eyes hold still for 0.6 to 3 seconds at a time, and each dart is over within 80 ms. */
    static void restsThenDarts() {
        Glance glance = new Glance(0.2f, 0.1f, Salt.IDLE_GLANCE);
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
        float slot = Glance.SLOT_SECONDS, dart = Glance.MAX_DART_SECONDS;
        assert shortest > slot - dart - 2 * STEP : "a rest of at least a slot: " + shortest;
        assert longest < Glance.MAX_SLOTS * slot + 2 * STEP : "no rest outlasts five slots: " + longest;
        float mean = total / rests.size();
        assert mean > 1 && mean < 2 : "about a second and a half on average: " + mean;
    }

    static void staysWithinItsReachAndLooksAhead() {
        Glance glance = new Glance(0.2f, 0.1f, Salt.IDLE_GLANCE);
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

    /** Like living eyes, a short dart is quick and a long one takes a little longer: 30 ms up to 80 ms across the reach. */
    static void dartsTakeLongerTheFurtherTheyGo() {
        assert Math.abs(Glance.dartSeconds(0) - 0.03f) < 1e-6f && Math.abs(Glance.dartSeconds(2) - Glance.MAX_DART_SECONDS) < 1e-6f;
        assert Math.abs(Glance.MAX_DART_SECONDS - 0.08f) < 1e-6f;
        for (float span = 0; span < 2; span += 0.1f) assert Glance.dartSeconds(span + 0.1f) > Glance.dartSeconds(span);
        Glance glance = new Glance(0.2f, 0.1f, Salt.IDLE_GLANCE);
        float shortest = Float.MAX_VALUE, longest = 0, from = 0, start = -1;
        for (float s = STEP; s < 600; s += STEP) {
            boolean moves = Math.abs(glance.x(s) - glance.x(s - STEP)) > 1e-6f || Math.abs(glance.y(s) - glance.y(s - STEP)) > 1e-6f;
            if (moves && start < 0) { start = s - STEP; from = glance.x(start); }
            if (!moves && start >= 0) {
                float span = Math.abs(glance.x(s) - from) / 0.2f, took = s - STEP - start;
                if (span < 0.3f) shortest = Math.min(shortest, took);
                if (span > 1.5f) longest = Math.max(longest, took);
                assert took <= Glance.MAX_DART_SECONDS + 2 * STEP : "a dart over in 80 ms: " + took;
                start = -1;
            }
        }
        assert shortest < 0.05f && longest > 0.065f : "short darts " + shortest + " s, long ones " + longest + " s";
    }

    /** A large shift of gaze often comes with a blink: about half of them close the eyes as they start. */
    static void blinksWithAboutHalfTheLargeDarts() {
        Glance glance = new Glance(0.22f, 0.08f, Salt.IDLE_GLANCE);
        int large = 0, withBlink = 0, blinks = 0;
        boolean shut = false;
        for (float s = STEP; s < 600; s += STEP) {
            boolean nowShut = glance.openness(s) < 0.5f;
            if (nowShut && !shut) blinks++;
            shut = nowShut;
            boolean starts = glance.x(s) != glance.x(s - STEP) && glance.x(s - STEP) == glance.x(s - 2 * STEP);
            if (!starts) continue;
            float span = Math.max(Math.abs(glance.x(s + 0.1f) - glance.x(s - STEP)), Math.abs(glance.y(s + 0.1f) - glance.y(s - STEP))) / 0.22f;
            if (span <= Glance.LARGE_DART) continue;
            large++;
            for (float t = s - 0.1f; t < s + 0.1f; t += STEP) {
                if (glance.openness(t) < 0.5f) { withBlink++; break; }
            }
        }
        assert large > 20 : "large darts: " + large;
        float share = withBlink / (float) large;
        assert share > 0.35f && share < 0.65f : "share of large darts with a blink: " + share;
        float perMinute = blinks / 10f;
        assert perMinute > 1 && perMinute < 6 : "blinks a minute from darts alone: " + perMinute;
        for (float s = 0; s < 60; s += 0.37f) assert glance.openness(s) >= 0 && glance.openness(s) <= 1;
    }

    /** Near straight ahead there is nothing to follow; toward the ends of the reach it grows to 1, on the side looked at. */
    static void onlyAFarLookCountsAsFar() {
        Glance glance = new Glance(0.2f, 0.1f, Salt.IDLE_GLANCE);
        float farthest = 0;
        for (float s = 0; s < 600; s += STEP) {
            float share = glance.x(s) / 0.2f, far = glance.farX(s);
            assert Math.abs(far) <= 1 && Math.abs(far) <= Math.abs(share) * 1.2f : far + " for a look of " + share;
            if (Math.abs(share) <= Glance.FAR_FROM) assert far == 0 : "near ahead at " + s + ": " + share + " gives " + far;
            else assert far * share > 0 : "to the side it looks at " + s + ": " + share + " gives " + far;
            farthest = Math.max(farthest, Math.abs(far));
        }
        assert farthest > 0.95f : "the farthest look counts in full: " + farthest;
    }

    static void isTheSameEveryTime() {
        Glance one = new Glance(0.2f, 0.1f, Salt.IDLE_GLANCE), other = new Glance(0.2f, 0.1f, Salt.IDLE_GLANCE);
        for (float s = 0; s < 60; s += 0.37f) assert one.x(s) == other.x(s) && one.y(s) == other.y(s);
    }
}
