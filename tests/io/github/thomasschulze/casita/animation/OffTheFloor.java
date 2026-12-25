// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** Which acts jump or leave the floor. A new act belongs in one of the two lists. */
public final class OffTheFloor {
    private static final Set<Act> LEAVES = EnumSet.of(
            Act.CHAT, // the hop is the house's own, as it wakes
            Act.NAP,
            Act.DANCE, // bounces on the beat, not a jump
            Act.FLIP,
            Act.HICCUP, // a jolt, not a jump
            Act.WOW,
            Act.PONDER,
            Act.KICKFLIP,
            Act.OLLIE,
            Act.DANCE_PARTY,
            Act.MOONWALK, // stands on its legs
            Act.HAPPY,
            Act.ZAK_CASITA, // lifts a little as the disguise pops on
            Act.PIXELGUY_SKATE,
            Act.PIXELGUY_PARACHUTE,
            Act.PIXELGUY_DRIVE_IN);

    private static final Set<Act> STAYS = EnumSet.of(
            Act.SNEEZE,
            Act.YAWN,
            Act.WINK,
            Act.SHOOTING_STAR,
            Act.SAD,
            Act.MINI_CASITA,
            Act.PIXEL,
            Act.PIXELGUY,
            Act.PIXELGUY_CLIMB,
            Act.PIXELGUY_DROP_IN, // only swings its hips aside
            Act.PIXELGUY_RUN_THROUGH,
            Act.PIXELGUY_SPELL);

    private OffTheFloor() {}

    /** The acts that jump or leave the floor. Fails for an act that is in neither list, or in both. */
    public static Set<Act> acts() {
        for (Act act : Act.values()) {
            assert LEAVES.contains(act) != STAYS.contains(act) : "list " + act + " in OffTheFloor, in LEAVES if it jumps or leaves the floor, else in STAYS";
        }
        return Collections.unmodifiableSet(LEAVES);
    }
}
