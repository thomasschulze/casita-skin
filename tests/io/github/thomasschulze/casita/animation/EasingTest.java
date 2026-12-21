// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

public final class EasingTest {
    public static void main(String[] args) {
        backOutOvershootsByATenthAndSettlesOnTheTarget();
        backOutStartsAndEndsAtRest();
        keyedEasesFromKeyToKey();
        smoothNoiseDriftsFromNumberToNumber();
        System.out.println("EasingTest passed");
    }

    static void backOutOvershootsByATenthAndSettlesOnTheTarget() {
        assert Easing.backOut(0) == 0 && Math.abs(Easing.backOut(1) - 1) < 1e-6f;
        float peak = 0, peakAt = 0;
        for (float t = 0; t <= 1; t += 0.001f) {
            float value = Easing.backOut(t);
            if (value > peak) { peak = value; peakAt = t; }
        }
        assert Math.abs(peak - 1.1f) < 0.001f : "peak " + peak;
        assert Math.abs(peakAt - 0.58f) < 0.02f : "peak at " + peakAt;
        assert Easing.backOut(-1) == 0 && Easing.backOut(2) == 1 : "held at both ends outside 0 to 1";
    }

    static void keyedEasesFromKeyToKey() {
        float[] at = {0, 0.5f, 1}, values = {0, 2, 1};
        assert Easing.keyed(at, values, 0) == 0 && Easing.keyed(at, values, 0.5f) == 2 && Easing.keyed(at, values, 1) == 1;
        assert Math.abs(Easing.keyed(at, values, 0.25f) - 1) < 1e-6f : "halfway between two keys, halfway between values";
        assert Easing.keyed(at, values, 0.1f) < 0.4f : "eases out of a key, not linearly";
        assert Easing.keyed(at, values, -1) == 0 && Easing.keyed(at, values, 2) == 1 : "held at the first and last key";
    }

    static void smoothNoiseDriftsFromNumberToNumber() {
        for (int n = -3; n < 20; n++) {
            float here = Easing.noise(n, Salt.IDLE_GLANCE, 1), next = Easing.noise(n + 1, Salt.IDLE_GLANCE, 1);
            assert Easing.smoothNoise(n, Salt.IDLE_GLANCE, 1) == here : "the noise itself at " + n;
            float halfway = Easing.smoothNoise(n + 0.5f, Salt.IDLE_GLANCE, 1);
            assert Math.abs(halfway - (here + next) / 2) < 1e-6f : "halfway between them at " + n;
            assert Math.abs(Easing.smoothNoise(n + 0.01f, Salt.IDLE_GLANCE, 1) - here) < 1e-3f : "leaves each at rest, at " + n;
            assert Math.abs(Easing.smoothNoise(n - 0.01f, Salt.IDLE_GLANCE, 1) - here) < 1e-3f : "and comes to it at rest, at " + n;
        }
    }

    static void backOutStartsAndEndsAtRest() {
        float step = 1e-3f;
        assert (Easing.backOut(1) - Easing.backOut(1 - step)) / step < 0.01f : "lands on the target with no speed";
        assert (Easing.backOut(step) - Easing.backOut(0)) / step > 2 : "leaves at once, the snap before the overshoot";
    }
}
