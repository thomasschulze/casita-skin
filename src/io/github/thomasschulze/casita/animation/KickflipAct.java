// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * A kickflip: a skateboard pops up under the house as it hops on, it rolls happily to the right, across to the left and
 * back to the middle, crouches, pops the board nose up and jumps while the board flips a full turn under it, watching
 * it with big eyes. It lands squashed on the board, beams while glints burst around the roof, then hops off and the
 * board rolls away.
 */
final class KickflipAct implements Act {
    static final long DURATION_MS = 5400;
    /** Rolling to the right, across to the left and back to the middle. */
    static final long RIDE_MS = 1800;
    static final float RIDE_X = 0.17f;
    /** Crouching for the trick, then the pop and the flip in the air. */
    static final long CROUCH_AT_MS = 2600, POP_AT_MS = 2950, AIR_MS = 650;
    /** How high the house and the board rise above where they ride; the house goes higher so the turning board fits under it. */
    static final float HOUSE_POP = 0.12f, BOARD_POP = 0.01f;
    /** The pop tips the board's nose up by up to this many degrees. */
    static final float NOSE_UP = 12;
    /**
     * How much higher the board rises while its nose is all the way up, so its tail and wheels stay in the figure's
     * room; never more than the house has risen above it, so it does not push into the house's floor.
     */
    static final float TAIL_LIFT = 0.03f;
    /** The flip turns the board while the house is in the air, from this share of the jump for that share. */
    static final float FLIP_FROM = 0.15f, FLIP_SHARE = 0.7f;
    static final long LANDED_AT_MS = POP_AT_MS + AIR_MS;
    static final long SPARKLES_MS = 1300;
    static final long HOP_OFF_AT_MS = 4600;
    private static final SkateRide RIDE = new SkateRide(1, RIDE_MS, RIDE_X, CROUCH_AT_MS, POP_AT_MS, AIR_MS, HOP_OFF_AT_MS, 0.12f);

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float air = RIDE.air(ms);
        boolean flying = SkateRide.flying(air);
        float pop = flying ? Easing.arc(air) : 0;
        RIDE.carry(ms, pose, HOUSE_POP * pop, 0);

        float cruising = RIDE.cruising(ms);
        float focused = RIDE.focused(ms);
        float beaming = RIDE.landed(ms);
        RIDE.lookAhead(ms, pose);
        pose.look(Easing.mix(pose.lookX(), 0, focused), Easing.mix(pose.lookY(), 0.85f, focused));
        pose.eyeSmile(Math.max(pose.eyeSmile(), Math.max(0.5f * cruising, 0.85f * beaming)));
        pose.eyeOpenness(Easing.mix(pose.eyeOpenness(), 1, Math.max(focused, beaming)));
        if (flying) {
            float thrill = Easing.bump(air);
            pose.eyeSize(pose.eyeSize() * (1 + 0.3f * thrill)).eyeSmile(0)
                    .mouth(MouthShape.OPEN).mouthOpenness(0.25f + 0.25f * thrill).mouthWidth(0.55f);
        } else if (beaming > 0.05f) {
            pose.mouth(MouthShape.SMILE);
        }
        pose.sparkles(Easing.window(ms - LANDED_AT_MS, SPARKLES_MS, 80, 600), Easing.clamp01((ms - LANDED_AT_MS) / (float) SPARKLES_MS));

        float flip = flying ? Easing.smooth((air - FLIP_FROM) / FLIP_SHARE) : 0;
        // The pop snaps the tail down, so the nose (on the right) comes up first.
        float noseUp = Easing.bump((ms - POP_AT_MS + 30) / 350f);
        float tailLift = Math.min(TAIL_LIFT * noseUp, (HOUSE_POP - BOARD_POP) * pop);
        pose.skateboard(RIDE.board(ms, -BOARD_POP * pop - tailLift, -NOSE_UP * noseUp, flip));
    }
}
