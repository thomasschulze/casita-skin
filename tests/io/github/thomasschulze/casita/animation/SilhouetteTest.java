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
    static final Map<Act, Long> KEY_MOMENTS = new EnumMap<>(Act.class);
    static {
        KEY_MOMENTS.put(Act.CHAT, 2000L); // listening, curled toward the speaker
        KEY_MOMENTS.put(Act.NAP, 5000L); // asleep, drooping
        KEY_MOMENTS.put(Act.SNEEZE, SneezeAct.SNEEZE_AT_MS + 270); // thrown forward
        KEY_MOMENTS.put(Act.DANCE, 750L); // the first sway at its widest
        KEY_MOMENTS.put(Act.YAWN, 1400L); // arched back, stretching
        KEY_MOMENTS.put(Act.FLIP, FlipAct.TAKE_OFF_MS + FlipAct.AIR_MS / 2); // upside down
        KEY_MOMENTS.put(Act.WINK, WinkAct.WINK_AT_MS); // leaning into the wink
        KEY_MOMENTS.put(Act.SHOOTING_STAR, ShootingStarAct.WISH_FROM_MS); // bent after the star, now gone
        KEY_MOMENTS.put(Act.HICCUP, HiccupAct.HICCUPS_AT_MS[0] + HiccupAct.HICCUP_MS / 2); // jolted up
        KEY_MOMENTS.put(Act.WOW, WowAct.GASP_AT_MS + 250); // jerked back
        KEY_MOMENTS.put(Act.PONDER, PonderAct.LETS_GO_AT_MS - PonderAct.PRESS_MS / 2); // straining for the idea
        KEY_MOMENTS.put(Act.KICKFLIP, KickflipAct.POP_AT_MS + KickflipAct.AIR_MS / 2); // over the turning board
        KEY_MOMENTS.put(Act.OLLIE, OllieAct.POP_AT_MS + 210); // nose up in the air
        KEY_MOMENTS.put(Act.DANCE_PARTY, DancePartyAct.ROUTINE.indexOf(DanceMove.LEAN) * DanceMove.MOVE_MS + DanceBeat.BEAT_MS); // the lean at its widest
        KEY_MOMENTS.put(Act.MOONWALK, 2100L); // glided aside
        KEY_MOMENTS.put(Act.HAPPY, HappyAct.FIRST_HOP_AT_MS + (long) (Hop.APEX * Hop.DURATION_MS)); // at the top of the hop
        KEY_MOMENTS.put(Act.SAD, SadAct.TEAR_AT_MS); // drooping as the tear wells up
        KEY_MOMENTS.put(Act.MINI_CASITA, 1500L); // turned aside, looking back
        KEY_MOMENTS.put(Act.PIXEL, PixelAct.LOOK_LEFT_AT_MS + 400); // a pixel sprite, leaning after its glance to the left
        KEY_MOMENTS.put(Act.ZAK_CASITA, ZakCasitaAct.POP_AT_MS + 120); // stretched tall as the disguise pops on
        KEY_MOMENTS.put(Act.PIXELGUY, PixelguyAct.GONE_AT_MS - 100); // bent after Pixelguy as he leaves
        KEY_MOMENTS.put(Act.PIXELGUY_CLIMB, PixelguyClimbAct.SITS_AT_MS + 90); // squashed as Pixelguy plops onto the roof
        KEY_MOMENTS.put(Act.PIXELGUY_DROP_IN, PixelguyDropInAct.BUMP_AT_MS - 150); // its hips swung out for the bump
        KEY_MOMENTS.put(Act.PIXELGUY_RUN_THROUGH, 2400L); // bent after Pixelguy, on his way out
        KEY_MOMENTS.put(Act.PIXELGUY_SKATE, PixelguySkateAct.FIRST_HOP_AT_MS + (long) (Hop.APEX * Hop.DURATION_MS)); // hopping for joy, bent after him
        KEY_MOMENTS.put(Act.PIXELGUY_PARACHUTE, PixelguyParachuteAct.HOP_AT_MS + 190); // in the air, bent toward Pixelguy
        KEY_MOMENTS.put(Act.PIXELGUY_SPELL, PixelguySpellAct.HIT_AT_MS + 260); // thrown back and stretched by the spell
        KEY_MOMENTS.put(Act.PIXELGUY_DRIVE_IN, PixelguyDriveInAct.GASP_AT_MS + 120); // leaping up and stretched tall with the gasp
        KEY_MOMENTS.put(Act.PIXELGUY_CRASH_TEST, CrashTestRide.CRASH_AT_MS + 300); // shoved aside by the car, bent away from it
    }

    public static void main(String[] args) {
        everyActsKeyPoseReadsInSilhouette();
        System.out.println("SilhouetteTest passed");
    }

    static void everyActsKeyPoseReadsInSilhouette() {
        for (Act act : Act.values()) {
            Long at = KEY_MOMENTS.get(act);
            assert at != null : "add the key moment of " + act;
            Pose pose = keyPose(act, at);
            float turn = SCurveTest.furthestTurn(pose);
            float squash = Math.abs(pose.scaleY() - 1);
            float shift = Math.max(Math.abs(pose.offsetX()), Math.abs(pose.offsetY()));
            assert turn >= TURN || squash >= SQUASH || shift >= SHIFT
                    : act + " keeps its outline at " + at + ": turned " + turn + ", squashed " + squash + ", shifted " + shift;
        }
    }

    /**
     * What the act alone makes of a house at rest, so that no idle sway helps it over the line. Where it plays another
     * phase than calm, that phase is part of the pose, and the act is seen as it plays.
     */
    private static Pose keyPose(Act act, long at) {
        if (act.choreography().phaseAt(at) == Phase.IDLE) return ShowAnimatorTest.shaped(act, at);
        return new ActStage(act, new Random(6), 10).frameInto(at).pose();
    }
}
