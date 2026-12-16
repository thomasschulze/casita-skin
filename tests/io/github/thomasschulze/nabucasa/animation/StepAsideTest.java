// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

public final class StepAsideTest {
    public static void main(String[] args) {
        glidesAsideAndBack();
        turnsBackFromWhereItIs();
        System.out.println("StepAsideTest passed");
    }

    static void glidesAsideAndBack() {
        StepAside step = new StepAside();
        assert step.amountAt(1000, false) == 0 : "it starts in place";
        assert step.amountAt(1000, true) == 0 : "the first frame only takes the time";
        float previous = 0;
        for (long t = 1050; t < 1000 + StepAside.DURATION_MS; t += 50) {
            float amount = step.amountAt(t, true);
            assert amount > previous && amount < 1 : amount;
            previous = amount;
        }
        assert step.amountAt(1000 + StepAside.DURATION_MS, true) == 1;
        assert step.amountAt(5000, true) == 1 : "it stays aside";
        assert step.amountAt(5000 + StepAside.DURATION_MS / 2, false) == 0.5f : "halfway back";
        assert step.amountAt(5000 + StepAside.DURATION_MS * 3, false) == 0;
    }

    static void turnsBackFromWhereItIs() {
        StepAside step = new StepAside();
        step.amountAt(0, true);
        float out = step.amountAt(StepAside.DURATION_MS / 4, true);
        assert step.amountAt(StepAside.DURATION_MS / 4, false) == out : "no jump when it changes its mind";
        assert step.amountAt(StepAside.DURATION_MS / 2, false) == 0 : "a quarter out is a quarter back";
        assert step.amountAt(StepAside.DURATION_MS, true) >= 0 && step.amountAt(StepAside.DURATION_MS, true) < 1;
    }
}
