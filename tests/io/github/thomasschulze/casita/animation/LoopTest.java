// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.ArrayList;
import java.util.List;

/** The loops of a house at rest: as steady as a breath, never the same twice. */
public final class LoopTest {
    private static final float TEN_MINUTES = 600, FRAME = 0.016f;
    private static final Loop[] LOOPS = {
        IdleGesture.BREATH, IdleGesture.SWAY, ListeningGesture.SWAY, ThinkingGesture.SWAY, SpeakingGesture.SWAY,
        SleepingGesture.BREATH, DozingGesture.BREATH, DozingGesture.SWAY};

    public static void main(String[] args) {
        theIdleBreathIsUnevenButNeverHurried();
        everyLoopKeepsNearItsPeriod();
        everyLoopGoesAFifthLessFarAtMost();
        noTwoLoopsKeepStep();
        theSameSecondGivesTheSameValue();
        neverJumpsEvenLateInTheClock();
        System.out.println("LoopTest passed");
    }

    static void theIdleBreathIsUnevenButNeverHurried() {
        List<Float> periods = periods(IdleGesture.BREATH, TEN_MINUTES);
        float sum = 0, squares = 0;
        for (float period : periods) {
            assert period >= 3 && period <= 4 : "a breath of " + period + " s";
            sum += period;
        }
        float mean = sum / periods.size();
        for (float period : periods) squares += (period - mean) * (period - mean);
        float deviation = (float) Math.sqrt(squares / periods.size());
        assert deviation >= 0.05f * mean : "breaths differ by " + deviation + " s around " + mean;
    }

    static void everyLoopKeepsNearItsPeriod() {
        for (Loop loop : LOOPS) {
            for (float period : periods(loop, 60 * loop.periodSeconds)) {
                float share = period / loop.periodSeconds;
                assert share > 0.85f && share < 1.15f : "a round of " + period + " s in a loop of " + loop.periodSeconds;
            }
        }
    }

    /** So whatever a gesture states as its reach stays the most it does. */
    static void everyLoopGoesAFifthLessFarAtMost() {
        for (Loop loop : LOOPS) {
            float farthest = 0, least = 1, most = 0;
            boolean up = true;
            for (float s = 0; s < 60 * loop.periodSeconds; s += FRAME) {
                float value = loop.at(s);
                assert Math.abs(value) <= 1 : value;
                if (value > 0 != up) {
                    if (s > loop.periodSeconds) { least = Math.min(least, farthest); most = Math.max(most, farthest); }
                    farthest = 0;
                    up = !up;
                }
                farthest = Math.max(farthest, Math.abs(value));
            }
            assert least > 0.79f && most > 0.95f && least < 0.9f : "reaches " + least + " to " + most + " in a loop of " + loop.periodSeconds;
        }
    }

    /** Each loop has a pattern of its own, or two on one salt would hurry and dawdle together. */
    static void noTwoLoopsKeepStep() {
        for (int a = 0; a < LOOPS.length; a++) {
            for (int b = a + 1; b < LOOPS.length; b++) {
                boolean apart = false;
                for (int round = 1; round < 10; round++) {
                    apart |= Math.abs(LOOPS[a].at(round * LOOPS[a].periodSeconds) - LOOPS[b].at(round * LOOPS[b].periodSeconds)) > 0.05f;
                }
                assert apart : "loops " + a + " and " + b + " keep step";
            }
        }
    }

    static void theSameSecondGivesTheSameValue() {
        Loop again = new Loop(IdleGesture.BREATH.periodSeconds, Salt.IDLE_BREATH);
        for (float s = 0; s < 60; s += 0.37f) assert again.at(s) == IdleGesture.BREATH.at(s) : "at " + s;
    }

    static void neverJumpsEvenLateInTheClock() {
        long late = Clock.WRAP_MILLIS - 60_000;
        for (Loop loop : LOOPS) {
            for (long from : new long[] {0, late}) {
                float previous = loop.at(Clock.seconds(from));
                for (long ms = from + 16; ms < from + 60_000; ms += 16) {
                    float value = loop.at(Clock.seconds(ms));
                    // The steepest a wave of this period gets, a quarter faster for its unevenness, and a clock step of 8 ms more.
                    float most = (float) (2 * Math.PI) * 1.25f * 0.024f / loop.periodSeconds;
                    assert Math.abs(value - previous) <= most : "a step of " + (value - previous) + " at " + ms + " in a loop of " + loop.periodSeconds;
                    previous = value;
                }
            }
        }
    }

    /** How long each round of {@code loop} lasts over {@code seconds}, from one rise through the middle to the next. */
    private static List<Float> periods(Loop loop, float seconds) {
        List<Float> periods = new ArrayList<>();
        float before = loop.at(0), roseAt = -1;
        for (int i = 1; i * FRAME < seconds; i++) {
            float s = i * FRAME, value = loop.at(s);
            if (before < 0 && value >= 0) {
                float rise = s - FRAME * value / (value - before);
                if (roseAt >= 0) periods.add(rise - roseAt);
                roseAt = rise;
            }
            before = value;
        }
        return periods;
    }
}
