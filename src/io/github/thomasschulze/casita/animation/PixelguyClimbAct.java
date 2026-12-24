// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import static io.github.thomasschulze.casita.animation.PixelguyRoute.backwards;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.gait;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.jog;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.still;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.stunt;

import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import io.github.thomasschulze.casita.animation.PixelguyRoute.Leg;

/**
 * Pixelguy sneaks up from the right, leaps to the eave, climbs the roof and sits on its tip for a while, facing us
 * and looking to both sides, then climbs down on the left and jogs off. The house suspects nothing until he grabs it: it starts, follows him up with wide
 * eyes and raised brows, gives under him as he sits down, looks up at him, blinks and smiles, and bends after him.
 */
final class PixelguyClimbAct implements Choreography {
    /** Where he stops beside the wall to leap. */
    private static final float WALL = 0.62f;
    /** Where his hip is as he hangs from the eave, and how high his soles are. */
    private static final float HANG = 0.526f, HANG_LIFT = 0.163f;
    /** Where on the slope he starts and ends climbing on all fours. */
    private static final float SLOPE_FOOT = 0.46f, SLOPE_TOP = 0.06f;
    /** How far below the roof under his hip his sprite's floor lies as he climbs: ROOF_AT_HIP in tools/pixelguy/author.py. */
    private static final float CLIMB_DEPTH = 12 * PixelguyRoute.CELL;
    /** How far below his seat his sprite's floor lies as he sits. */
    private static final float SEAT = 29.4f * PixelguyRoute.CELL;
    private static final float TIP_LIFT = RoofLine.heightAt(0), SEAT_LIFT = TIP_LIFT - SEAT,
            FOOT_LIFT = RoofLine.heightAt(SLOPE_FOOT) - CLIMB_DEPTH, TOP_LIFT = RoofLine.heightAt(SLOPE_TOP) - CLIMB_DEPTH;

    /** How long his head is halfway on its way aside or back as he sits, and how long he then looks that way. */
    private static final long TURN_MS = 120, LOOK_MS = 660;

    static final PixelguyRoute ROUTE = new PixelguyRoute(
        jog(PixelguyRoute.OFF, 1.3f),
        gait(Move.SNEAK, 2000, 1.3f, WALL, true, 241),
        still(Move.LOOK_UP, 320, WALL, true),
        still(Move.CROUCH, 200, WALL, true),
        // up the right side, facing the roof
        stunt(Move.LEAP, 280, WALL, HANG, true, 0, 1).onHouse(HANG_LIFT).braking(),
        still(Move.HANG, 420, HANG, true).onHouse(HANG_LIFT),
        stunt(Move.PULL_UP, 620, HANG, SLOPE_FOOT, true, 0, 1).onHouse(FOOT_LIFT),
        gait(Move.CLIMB, 1360, SLOPE_FOOT, SLOPE_TOP, true, 200).onHouse(TOP_LIFT),
        stunt(Move.CROUCH, 180, SLOPE_TOP, 0, true, 0, 1).onHouse(TIP_LIFT),
        // turns to us as he drops onto the tip, and sits looking to us, to the right, to us, to the left and to us
        look(Move.LOOK_LEFT, 200, 0).falling(),
        sit(),
        look(Move.LOOK_RIGHT, TURN_MS, 0), look(Move.LOOK_RIGHT, LOOK_MS, 1), look(Move.LOOK_RIGHT, TURN_MS, 0),
        sit(),
        look(Move.LOOK_LEFT, TURN_MS, 0), look(Move.LOOK_LEFT, LOOK_MS, 1), look(Move.LOOK_LEFT, TURN_MS, 0),
        sit(),
        // gets up, turned to face the roof, and goes down the left side backwards
        still(Move.CROUCH, 220, 0, false).onHouse(TIP_LIFT).braking(),
        still(Move.CROUCH, 180, 0, false).onHouse(TIP_LIFT),
        stunt(Move.CROUCH, 160, 0, -SLOPE_TOP, false, 0, 1).onHouse(TOP_LIFT),
        backwards(Move.CLIMB, 1220, -SLOPE_TOP, -SLOPE_FOOT, false, 179).onHouse(FOOT_LIFT),
        stunt(Move.PULL_UP, 520, -SLOPE_FOOT, -HANG, false, 1, 0).onHouse(HANG_LIFT),
        still(Move.HANG, 280, -HANG, false).onHouse(HANG_LIFT),
        stunt(Move.LEAP, 220, -HANG, -0.56f, false, 1, 0).falling(),
        still(Move.LAND, 200, -0.56f, false),
        still(Move.CROUCH, 140, -0.56f, false),
        still(Move.STAND, 160, -0.56f, true),
        jog(-0.56f, -PixelguyRoute.OFF));

    static final long GRAB_AT_MS = ROUTE.startOf(Move.HANG);
    /** When he comes down on the tip. */
    static final long SITS_AT_MS = ROUTE.startOf(Move.SIT);
    static final long GETS_UP_AT_MS = ROUTE.endOf(Move.SIT);
    static final long GONE_AT_MS = ROUTE.length();
    static final long DURATION_MS = GONE_AT_MS + 700;
    /** When it blinks up at him, and for how long each time. */
    private static final long[] BLINKS_AT_MS = {SITS_AT_MS + 900, SITS_AT_MS + 1150};
    private static final long BLINK_MS = 200;
    /** When it takes to him and its little "oh" becomes a smile. */
    private static final long SMILES_AT_MS = SITS_AT_MS + 1600;
    /** How the house gives under him as he sits down: milliseconds after it, and the squash. It holds the deepest one. */
    private static final float[] GIVES_AT_MS = {0, 70, 110, 330, 600}, GIVES = {0, -0.09f, -0.09f, 0.025f, 0};
    /** How far the house bends toward him at most, in degrees. */
    private static final float BEND = 6;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public Pixelguy pixelguyAt(long ms) { return ROUTE.at(ms); }

    @Override public void shape(long ms, Pose.Builder pose) {
        float on = Easing.window(ms, DURATION_MS, 500, 700);
        float noticed = Easing.smooth((ms - GRAB_AT_MS) / 160f);
        Pixelguy guy = ROUTE.lastSeenAt(ms);
        // Until he grabs it, it looks the other way.
        pose.look(Easing.mix(pose.lookX(), Easing.mix(-0.4f, PixelguyWatch.aside(guy), noticed), on),
                Easing.mix(pose.lookY(), Easing.mix(0, PixelguyWatch.down(guy), noticed), on));
        if (ms <= GRAB_AT_MS) return;

        float startled = Easing.backOut((ms - GRAB_AT_MS) / 250f) * (1 - Easing.smooth((ms - GRAB_AT_MS - 700) / 600f));
        float puzzled = noticed * (1 - Easing.smooth((ms - SMILES_AT_MS) / 500f));
        float bodyNoticed = Easing.smooth((ms - GRAB_AT_MS - PixelguyWatch.BODY_BEHIND_MS) / 250f);
        float side = PixelguyWatch.aside(ROUTE.lastSeenAt(ms - PixelguyWatch.BODY_BEHIND_MS)) * bodyNoticed * on;
        pose.bend(pose.bend() + BEND * side);
        pose.tilt(pose.tilt() + 1.5f * side);
        pose.brows(noticed * on).browLift(on * Math.max(startled, 0.6f * puzzled));
        pose.eyeSize(pose.eyeSize() * (1 + on * Math.max(0.18f * startled, 0.08f * puzzled)));
        if (puzzled > 0.3f) pose.mouth(MouthShape.ROUND).mouthOpenness(0.3f + 0.4f * startled);
        pose.eyeOpenness(pose.eyeOpenness() * (1 - Easing.bumps(ms, BLINKS_AT_MS, BLINK_MS)));
        pose.squashOrStretch(0.04f * startled * on + Easing.keyed(GIVES_AT_MS, GIVES, ms - SITS_AT_MS));
    }

    /** Him seated on the tip facing us for 0.9 s, swinging one leg, then the other. */
    private static Leg sit() { return gait(Move.SIT, 900, 0, 0, false, 450).onHouse(SEAT_LIFT); }

    /** Him seated on the tip with his head turned aside, halfway with a {@code turn} of 0 and into profile with 1. */
    private static Leg look(Move aside, long ms, float turn) {
        return stunt(aside, ms, 0, 0, false, turn, turn).onHouse(SEAT_LIFT);
    }
}
