// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** How the weather makes the house feel, which it shows in the act of that mood now and then. */
enum Mood {
    NEUTRAL,
    /** Shown by {@link SadAct}. */
    SAD,
    /** Shown by {@link HappyAct}. */
    HAPPY;

    /** From this much of a mood on, 0 to 1, the mouth turns. */
    private static final float MOUTH_TURNS_AT = 0.5f;

    /**
     * Whether a mood {@code strength} strong, 0 to 1, turns the house's mouth: from half way in on, and only its smile, so
     * a house that dozes off keeps its sleepy mouth.
     */
    static boolean turnsMouth(Pose.Builder pose, float strength) {
        return pose.mouth() == MouthShape.SMILE && strength >= MOUTH_TURNS_AT;
    }
}
