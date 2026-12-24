// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The house squashes and stretches like something soft: as it gets taller it gets slimmer, and its area stays as it
 * was, in every act. An act that draws it smaller or turns it says so apart from the squash, as its size and its turn
 * width, or its turn where it turns as a solid house.
 */
public final class ActAreaTest {
    private static final long FRAME_MS = 5;
    /** How far from its area a squash may take the house: none, but for rounding. */
    private static final float TOLERANCE = 1e-3f;

    public static void main(String[] args) {
        everyActKeepsTheAreaAsItSquashes();
        noActDrawsTheHouseLargerThanItIs();
        System.out.println("ActAreaTest passed");
    }

    static void everyActKeepsTheAreaAsItSquashes() {
        for (Act act : Act.values()) {
            for (long ms = 0; ms < act.choreography().durationMillis(); ms += FRAME_MS) {
                Pose pose = ShowAnimatorTest.shaped(act, ms);
                float area = pose.scaleX() * pose.scaleY();
                assert Math.abs(area - 1) < TOLERANCE : act + " area at " + ms + " ms: " + area;
            }
        }
    }

    /** An act may draw the house smaller, to stay in the figure's room or on its legs, and turn it, but never larger or wider. */
    static void noActDrawsTheHouseLargerThanItIs() {
        for (Act act : Act.values()) {
            for (long ms = 0; ms < act.choreography().durationMillis(); ms += FRAME_MS) {
                Pose pose = ShowAnimatorTest.shaped(act, ms);
                assert pose.size() <= 1 && pose.size() > 0.8f : act + " size at " + ms + " ms: " + pose.size();
                assert Math.abs(pose.turnWidth()) <= 1 : act + " turn width at " + ms + " ms: " + pose.turnWidth();
                assert Math.abs(pose.turn()) <= 180 : act + " turn at " + ms + " ms: " + pose.turn();
            }
        }
    }
}
