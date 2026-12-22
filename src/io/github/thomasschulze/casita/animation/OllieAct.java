// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * An ollie: a skateboard pops up under the house as it hops on, it rolls happily to the left, across to the right and
 * back to the middle, crouches and snaps the tail down, so board and house tip nose up and leap together, the board
 * stuck to its floor and its top bending back toward upright. High in the air the board levels out, it lands squashed on
 * it and winks with a grin, then hops off and the board rolls away.
 */
final class OllieAct implements Choreography {
    static final long DURATION_MS = 5000;
    /** Rolling to the left, across to the right and back to the middle, the other way round than the kickflip. */
    static final long RIDE_MS = 1400;
    static final float RIDE_X = 0.15f;
    /** Crouching for the trick, then the pop and the leap. */
    static final long CROUCH_AT_MS = 2300, POP_AT_MS = 2650, AIR_MS = 750;
    /** How high board and house leap together: higher than the kickflip, as the ollie is all about height. */
    static final float POP = 0.145f;
    /** The pop tips the board nose up by up to this many degrees early in the leap; the front foot then levels it, dipping the nose a little. */
    static final float NOSE_UP = 18, NOSE_DIP = 5;
    /** How much of the board's tipping the house's top takes back, as it bends to stay more upright than its floor. */
    static final float TOP_UPRIGHT = 0.6f;
    static final long LANDED_AT_MS = POP_AT_MS + AIR_MS;
    /** The wink of a trick well done after the landing. */
    static final long WINK_AT_MS = LANDED_AT_MS + 250, WINK_HOLD_MS = 450;
    static final long HOP_OFF_AT_MS = 4200;
    private static final SkateRide RIDE = new SkateRide(-1, RIDE_MS, RIDE_X, CROUCH_AT_MS, POP_AT_MS, AIR_MS, HOP_OFF_AT_MS, 0.14f);

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float air = RIDE.air(ms);
        boolean flying = SkateRide.flying(air);
        // Board and house leap together, so the deck stays right under the house's floor.
        float leap = POP * Easing.arc(air);
        float boardTilt = flying ? -NOSE_UP * Easing.bump(air / 0.55f) + NOSE_DIP * Easing.bump((air - 0.45f) / 0.45f) : 0;
        // Its feet stay flat on the deck: its floor tips with the board, and its top bends back toward upright.
        RIDE.carry(ms, pose, leap, boardTilt);
        pose.bend(pose.bend() - TOP_UPRIGHT * boardTilt);

        float cruising = RIDE.cruising(ms);
        float focused = RIDE.focused(ms);
        float proud = RIDE.landed(ms);
        RIDE.lookAhead(ms, pose);
        // Eyes on the sky while it leaps, then back at you for the wink.
        pose.look(Easing.mix(pose.lookX(), 0, Math.max(focused, proud)), Easing.mix(pose.lookY(), -0.5f * focused, Math.max(focused, proud)));
        pose.eyeSmile(Math.max(pose.eyeSmile(), Math.max(0.5f * cruising, 0.6f * proud)));
        pose.eyeOpenness(Easing.mix(pose.eyeOpenness(), 1, Math.max(focused, proud)));
        if (flying) {
            float thrill = Easing.bump(air);
            pose.eyeSize(pose.eyeSize() * (1 + 0.25f * thrill)).eyeSmile(0)
                    .mouth(MouthShape.OPEN).mouthOpenness(0.3f + 0.3f * thrill).mouthWidth(0.6f);
        } else if (proud > 0.05f) {
            pose.mouth(MouthShape.SMILE);
        }
        pose.wink(Math.min(Easing.smooth((ms - WINK_AT_MS) / 180f), 1 - Easing.smooth((ms - WINK_AT_MS - WINK_HOLD_MS) / 220f)));

        pose.skateboard(RIDE.board(ms, -leap, boardTilt, 0));
    }
}
