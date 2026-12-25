// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * As it pops off for its trick on the board, the house springs from its crouch into a short stretch, as it does in the
 * somersault. The hops on and off the board only crouch and land.
 */
public final class BoardTakeOffTest {
    private static final long STEP_MS = 5;

    public static void main(String[] args) {
        for (BoardTrick trick : BoardTrick.all()) {
            takesOffTallAndIsItselfAgainAtTheTop(trick);
            stretchesOnlyInTheTrick(trick);
        }
        System.out.println("BoardTakeOffTest passed");
    }

    /** Still crouched as it pops, about 5 % taller in the first third of the leap, and its own size from the top until it lands. */
    static void takesOffTallAndIsItselfAgainAtTheTop(BoardTrick trick) {
        Act act = trick.act;
        assert squash(act, trick.popAtMs) < -0.1f : act + " is still crouched as it pops: " + squash(act, trick.popAtMs);
        float tallest = 0;
        for (long ms = trick.popAtMs; ms < trick.popAtMs + trick.airMs / 3; ms += STEP_MS) tallest = Math.max(tallest, squash(act, ms));
        assert tallest > 0.04f && tallest < 0.06f : act + " stretches by about 5 % early in the leap: " + tallest;
        for (long ms = trick.popAtMs + trick.airMs / 2; ms <= trick.landedAtMs; ms += STEP_MS) {
            assert Math.abs(squash(act, ms)) < 0.001f : act + " is its own size again at " + ms + ": " + squash(act, ms);
        }
    }

    /** Hopping on, rolling, landing and hopping off, it never grows taller than it is. */
    static void stretchesOnlyInTheTrick(BoardTrick trick) {
        Act act = trick.act;
        for (long ms = 0; ms <= act.durationMillis(); ms += STEP_MS) {
            if (ms > trick.popAtMs && ms < trick.landedAtMs) continue;
            assert squash(act, ms) < 0.001f : act + " stretches only in its trick, not at " + ms + ": " + squash(act, ms);
        }
    }

    /** The squash or stretch at {@code ms}, without the shrink in the air: negative is squashed flat. */
    private static float squash(Act act, long ms) {
        return ShowAnimatorTest.shaped(act, ms).squash();
    }
}
