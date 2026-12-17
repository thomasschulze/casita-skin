// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

/**
 * A kickflip: a skateboard pops up under the house as it hops on, it rolls happily to the right and back, crouches,
 * pops the board nose up and jumps while the board flips a full turn under it, watching it with big eyes. It lands
 * squashed on the board, beams while glints burst around the roof, then hops off and the board rolls away.
 */
final class KickflipAct implements Act {
    static final long DURATION_MS = 5400;
    /** Hopping on: crouches and jumps, the board pops up under it once it is high enough, and it lands on the board. */
    static final long HOP_ON_AT_MS = 300, HOP_ON_MS = 400;
    static final long BOARD_IN_AT_MS = 450, BOARD_IN_MS = 120;
    /** Rolling to the right and back to the middle. */
    static final long RIDE_AT_MS = 900, RIDE_MS = 1800;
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
    /** The house draws itself a little smaller in the air, so its roof stays inside the figure's room. */
    static final float AIR_SHRINK = 0.1f;
    /** The flip turns the board while the house is in the air, from this share of the jump for that share. */
    static final float FLIP_FROM = 0.15f, FLIP_SHARE = 0.7f;
    static final long LANDED_AT_MS = POP_AT_MS + AIR_MS;
    static final long SPARKLES_MS = 1300;
    /** Hopping off: the board shoots off to the right and fades while the house is still above it. */
    static final long HOP_OFF_AT_MS = 4600, HOP_OFF_MS = 400, BOARD_OUT_AT_MS = 4620, BOARD_OUT_MS = 160;
    static final float ROLL_AWAY_X = 0.2f;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float hopOn = (ms - HOP_ON_AT_MS) / (float) HOP_ON_MS;
        float hopOff = (ms - HOP_OFF_AT_MS) / (float) HOP_OFF_MS;
        float air = (ms - POP_AT_MS) / (float) AIR_MS;
        boolean flying = air > 0 && air < 1;
        float pop = flying ? Easing.bump(air) : 0;

        // Up on the board, up in the jumps and down again, in house widths above the resting floor.
        float riding = Easing.smooth(hopOn) * (1 - Easing.smooth(hopOff));
        float lift = Skateboard.STANDING_HEIGHT * riding + 0.09f * hopBump(hopOn) + HOUSE_POP * pop + 0.06f * hopBump(hopOff);

        float ride = Easing.smooth((ms - RIDE_AT_MS) / (float) RIDE_MS);
        float underway = ms > RIDE_AT_MS && ms < RIDE_AT_MS + RIDE_MS ? Easing.bump((ms - RIDE_AT_MS) / (float) RIDE_MS) : 0;
        double rideAngle = 2 * Math.PI * ride;
        float x = RIDE_X * (float) Math.sin(rideAngle);
        // Which way it rolls, -1 to 1: it leans into it and looks ahead.
        float heading = (float) Math.cos(rideAngle) * underway;

        float crouch = Easing.bump(ms / 400f)
                + Easing.smooth((ms - CROUCH_AT_MS) / (float) (POP_AT_MS - CROUCH_AT_MS)) * (1 - Easing.smooth((ms - POP_AT_MS) / 100f));
        float squash = 0.12f * crouch + 0.1f * landing(ms - HOP_ON_AT_MS - HOP_ON_MS) + 0.12f * landing(ms - LANDED_AT_MS)
                + 0.1f * landing(ms - HOP_OFF_AT_MS - HOP_OFF_MS);
        float shrink = AIR_SHRINK * pop;
        float wobble = Easing.settle(ms - LANDED_AT_MS - 220, 3, 0.25f, 600);

        pose.tilt(pose.tilt() + 4 * heading + wobble);
        pose.scale(pose.scaleX() * (1 + 0.6f * squash - shrink), pose.scaleY() * (1 - squash - shrink));
        pose.offset(pose.offsetX() + x, pose.offsetY() - lift);

        float cruising = Easing.window(ms - RIDE_AT_MS, RIDE_MS, 300, 300);
        float focused = Easing.window(ms - CROUCH_AT_MS, LANDED_AT_MS - CROUCH_AT_MS, 150, 150);
        float beaming = Easing.window(ms - LANDED_AT_MS, HOP_OFF_AT_MS + HOP_OFF_MS - LANDED_AT_MS, 150, 400);
        pose.look(Easing.mix(pose.lookX(), 0.6f * heading, cruising), pose.lookY());
        pose.look(Easing.mix(pose.lookX(), 0, focused), Easing.mix(pose.lookY(), 0.85f, focused));
        pose.eyeSmile(Math.max(pose.eyeSmile(), Math.max(0.5f * cruising, 0.85f * beaming)));
        pose.eyeOpenness(Easing.mix(pose.eyeOpenness(), 1, Math.max(focused, beaming)));
        if (flying) {
            pose.eyeSize(pose.eyeSize() * (1 + 0.3f * pop)).eyeSmile(0)
                    .mouth(MouthShape.OPEN).mouthOpenness(0.25f + 0.25f * pop).mouthWidth(0.55f);
        } else if (beaming > 0.05f) {
            pose.mouth(MouthShape.SMILE);
        }
        pose.sparkles(Easing.window(ms - LANDED_AT_MS, SPARKLES_MS, 80, 600), Easing.clamp01((ms - LANDED_AT_MS) / (float) SPARKLES_MS));

        float boardIn = Easing.smooth((ms - BOARD_IN_AT_MS) / (float) BOARD_IN_MS);
        float boardOut = Easing.smooth((ms - BOARD_OUT_AT_MS) / (float) BOARD_OUT_MS);
        float rollAway = ROLL_AWAY_X * Easing.smooth((ms - HOP_OFF_AT_MS) / 300f);
        float flip = flying ? Easing.smooth((air - FLIP_FROM) / FLIP_SHARE) : 0;
        // The pop snaps the tail down, so the nose (on the right) comes up first.
        float noseUp = Easing.bump((ms - POP_AT_MS + 30) / 350f);
        float tailLift = Math.min(TAIL_LIFT * noseUp, (HOUSE_POP - BOARD_POP) * pop);
        pose.skateboard(Skateboard.of(boardIn * (1 - boardOut), x + rollAway, -BOARD_POP * pop - tailLift, -NOSE_UP * noseUp, flip));
    }

    /** The extra height of a hop over its progress 0 to 1; nothing before or after it. */
    private static float hopBump(float progress) {
        return progress > 0 && progress < 1 ? Easing.bump(progress) : 0;
    }

    /** The squash of a landing {@code sinceMs} after touching down. */
    private static float landing(long sinceMs) {
        return Easing.bump(sinceMs / 220f);
    }
}
