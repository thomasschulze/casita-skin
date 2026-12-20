// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.EnumSet;
import java.util.Set;

/**
 * The house squashes and stretches like something soft: as it gets taller it gets slimmer, and its area stays as it
 * was. Only a few acts scale it on purpose, each for a reason given here.
 */
public final class ActAreaTest {
    private static final long FRAME_MS = 5;
    /** How far from its area a squash may take the house: none, but for rounding. */
    private static final float TOLERANCE = 1e-3f;
    /** The somersault and the board tricks draw the house smaller in the air, so its corners stay in the figure's room. */
    private static final Set<Trick> SHRINK_IN_THE_AIR = EnumSet.of(Trick.FLIP, Trick.KICKFLIP, Trick.OLLIE);
    /** The spin narrows the house to a sliver, and the moonwalk draws it smaller, standing on its legs. */
    private static final Set<Trick> RESIZED_ON_PURPOSE = EnumSet.of(Trick.DANCE_PARTY, Trick.MOONWALK);

    public static void main(String[] args) {
        everyActKeepsTheAreaAsItSquashes();
        theAirShrinkIsTheOnlyChangeOfSizeInTheAir();
        System.out.println("ActAreaTest passed");
    }

    static void everyActKeepsTheAreaAsItSquashes() {
        for (Trick trick : Trick.values()) {
            if (SHRINK_IN_THE_AIR.contains(trick) || RESIZED_ON_PURPOSE.contains(trick)) continue;
            for (long ms = 0; ms < trick.act().durationMillis(); ms += FRAME_MS) {
                float area = areaAt(trick, ms);
                assert Math.abs(area - 1) < TOLERANCE : trick + " area at " + ms + " ms: " + area;
            }
        }
    }

    /** In the air the house may get smaller, never larger, and by no more than its shrink; everywhere else, as above. */
    static void theAirShrinkIsTheOnlyChangeOfSizeInTheAir() {
        for (Trick trick : SHRINK_IN_THE_AIR) {
            float shrink = trick == Trick.FLIP ? FlipAct.AIR_SHRINK : SkateRide.AIR_SHRINK;
            float smallest = (1 - shrink) * (1 - shrink);
            for (long ms = 0; ms < trick.act().durationMillis(); ms += FRAME_MS) {
                float area = areaAt(trick, ms);
                assert area < 1 + TOLERANCE && area > smallest - TOLERANCE : trick + " area at " + ms + " ms: " + area;
            }
        }
    }

    /** Width times height, both taken as sizes: a house turned to show its mirror side has a negative width. */
    private static float areaAt(Trick trick, long ms) {
        Pose.Builder pose = new Pose.Builder();
        trick.act().shape(ms, pose);
        return Math.abs(pose.scaleX() * pose.scaleY());
    }
}
