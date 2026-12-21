// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/** Filled in black, every act still shows that something happens: at its key moment the outline has clearly changed. */
public final class SilhouetteTest {
    /** The least change that shows on the docked card: a turn of the body in degrees, a squash or stretch, a shift in house widths. */
    static final float TURN = 5, SQUASH = 0.08f, SHIFT = 0.05f;

    /** The moment that tells each act's story, in milliseconds. A new act belongs in here. */
    static final Map<Trick, Long> KEY_MOMENTS = new EnumMap<>(Trick.class);
    static {
        KEY_MOMENTS.put(Trick.CHAT, 2000L); // listening, curled toward the speaker
        KEY_MOMENTS.put(Trick.NAP, 5000L); // asleep, drooping
        KEY_MOMENTS.put(Trick.SNEEZE, SneezeAct.SNEEZE_AT_MS + 270); // thrown forward
        KEY_MOMENTS.put(Trick.DANCE, 750L); // the first sway at its widest
        KEY_MOMENTS.put(Trick.YAWN, 1400L); // arched back, stretching
        KEY_MOMENTS.put(Trick.FLIP, FlipAct.TAKE_OFF_MS + FlipAct.AIR_MS / 2); // upside down
        KEY_MOMENTS.put(Trick.WINK, WinkAct.WINK_AT_MS); // leaning into the wink
        KEY_MOMENTS.put(Trick.SHOOTING_STAR, ShootingStarAct.WISH_FROM_MS); // bent after the star, now gone
        KEY_MOMENTS.put(Trick.HICCUP, HiccupAct.HICCUPS_AT_MS[0] + HiccupAct.HICCUP_MS / 2); // jolted up
        KEY_MOMENTS.put(Trick.WOW, WowAct.GASP_AT_MS + 250); // jerked back
        KEY_MOMENTS.put(Trick.PONDER, PonderAct.AHA_AT_MS - 520); // straining for the idea
        KEY_MOMENTS.put(Trick.KICKFLIP, KickflipAct.POP_AT_MS + KickflipAct.AIR_MS / 2); // over the turning board
        KEY_MOMENTS.put(Trick.OLLIE, OllieAct.POP_AT_MS + 210); // nose up in the air
        KEY_MOMENTS.put(Trick.DANCE_PARTY, DancePartyAct.ROUTINE.indexOf(DanceMove.LEAN) * DanceMove.MOVE_MS + DanceBeat.BEAT_MS); // the lean at its widest
        KEY_MOMENTS.put(Trick.MOONWALK, 2100L); // glided aside
        KEY_MOMENTS.put(Trick.HAPPY, HappyAct.FIRST_HOP_AT_MS + (long) (Hop.APEX * Hop.DURATION_MS)); // at the top of the hop
        KEY_MOMENTS.put(Trick.SAD, SadAct.TEAR_AT_MS); // drooping as the tear wells up
        KEY_MOMENTS.put(Trick.MINI_CASITA, 1500L); // turned aside, looking back
    }

    public static void main(String[] args) {
        everyActsKeyPoseReadsInSilhouette();
        System.out.println("SilhouetteTest passed");
    }

    static void everyActsKeyPoseReadsInSilhouette() {
        for (Trick trick : Trick.values()) {
            Long at = KEY_MOMENTS.get(trick);
            assert at != null : "add the key moment of " + trick;
            Pose pose = keyPose(trick, at);
            float turn = SCurveTest.furthestTurn(pose);
            float squash = Math.abs(pose.scaleY() - 1);
            float shift = Math.max(Math.abs(pose.offsetX()), Math.abs(pose.offsetY()));
            assert turn >= TURN || squash >= SQUASH || shift >= SHIFT
                    : trick + " keeps its outline at " + at + ": turned " + turn + ", squashed " + squash + ", shifted " + shift;
        }
    }

    /**
     * What the act alone makes of a house at rest, so that no idle sway helps it over the line. Where it plays another
     * phase than calm, that phase is part of the pose, and the act is seen as it plays.
     */
    private static Pose keyPose(Trick trick, long at) {
        if (trick.act().phaseAt(at) == Phase.IDLE) return ShowAnimatorTest.shaped(trick, at);
        return new ActStage(trick, new Random(6), 10).frameInto(at).pose();
    }
}
