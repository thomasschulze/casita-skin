// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

/**
 * An ollie: a skateboard pops up under the house as it hops on, it rolls happily to the left and back, crouches and
 * snaps the tail down, so board and house tip nose up and leap together, the board stuck to its floor. High in the
 * air the board levels out, it lands squashed on it and winks with a grin, then hops off and the board rolls away.
 */
final class OllieAct implements Act {
    static final long DURATION_MS = 5000;
    /** Hopping on: crouches and jumps, the board pops up under it once it is high enough, and it lands on the board. */
    static final long HOP_ON_AT_MS = 300, HOP_ON_MS = 400;
    static final long BOARD_IN_AT_MS = 450, BOARD_IN_MS = 120;
    /** Rolling to the left and back to the middle, the other way than the kickflip. */
    static final long RIDE_AT_MS = 900, RIDE_MS = 1400;
    static final float RIDE_X = 0.15f;
    /** Crouching for the trick, then the pop and the leap. */
    static final long CROUCH_AT_MS = 2300, POP_AT_MS = 2650, AIR_MS = 750;
    /** How high board and house leap together: higher than the kickflip, as the ollie is all about height. */
    static final float POP = 0.15f;
    /** The house draws itself a little smaller in the air, so its roof stays inside the figure's room. */
    static final float AIR_SHRINK = 0.1f;
    /** The pop tips the board nose up by up to this many degrees early in the leap; the front foot then levels it, dipping the nose a little. */
    static final float NOSE_UP = 18, NOSE_DIP = 5;
    static final long LANDED_AT_MS = POP_AT_MS + AIR_MS;
    /** The wink of a trick well done after the landing. */
    static final long WINK_AT_MS = LANDED_AT_MS + 250, WINK_HOLD_MS = 450;
    /** Hopping off: the board shoots off to the left and fades while the house is still above it. */
    static final long HOP_OFF_AT_MS = 4200, HOP_OFF_MS = 400, BOARD_OUT_AT_MS = 4220, BOARD_OUT_MS = 160;
    static final float ROLL_AWAY_X = -0.2f;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float hopOn = (ms - HOP_ON_AT_MS) / (float) HOP_ON_MS;
        float hopOff = (ms - HOP_OFF_AT_MS) / (float) HOP_OFF_MS;
        float air = (ms - POP_AT_MS) / (float) AIR_MS;
        boolean flying = air > 0 && air < 1;
        // Board and house leap together, so the deck stays right under the house's floor.
        float leap = flying ? POP * Easing.bump(air) : 0;
        float boardTilt = flying ? -NOSE_UP * Easing.bump(air / 0.55f) + NOSE_DIP * Easing.bump((air - 0.45f) / 0.45f) : 0;

        // Up on the board, up in the jumps and down again, in house widths above the resting floor.
        float riding = Easing.smooth(hopOn) * (1 - Easing.smooth(hopOff));
        float lift = Skateboard.STANDING_HEIGHT * riding + 0.09f * hopBump(hopOn) + leap + 0.06f * hopBump(hopOff);

        float ride = Easing.smooth((ms - RIDE_AT_MS) / (float) RIDE_MS);
        float underway = ms > RIDE_AT_MS && ms < RIDE_AT_MS + RIDE_MS ? Easing.bump((ms - RIDE_AT_MS) / (float) RIDE_MS) : 0;
        double rideAngle = 2 * Math.PI * ride;
        float x = -RIDE_X * (float) Math.sin(rideAngle);
        // Which way it rolls, -1 to 1: it leans into it and looks ahead.
        float heading = -(float) Math.cos(rideAngle) * underway;

        float crouch = Easing.bump(ms / 400f)
                + Easing.smooth((ms - CROUCH_AT_MS) / (float) (POP_AT_MS - CROUCH_AT_MS)) * (1 - Easing.smooth((ms - POP_AT_MS) / 100f));
        float squash = 0.12f * crouch + 0.1f * landing(ms - HOP_ON_AT_MS - HOP_ON_MS) + 0.14f * landing(ms - LANDED_AT_MS)
                + 0.1f * landing(ms - HOP_OFF_AT_MS - HOP_OFF_MS);
        float shrink = flying ? AIR_SHRINK * Easing.bump(air) : 0;
        float wobble = Easing.settle(ms - LANDED_AT_MS - 220, 3, 0.25f, 600);

        // Its feet stay flat on the deck: the house tips with the board.
        pose.tilt(pose.tilt() + 4 * heading + boardTilt + wobble);
        pose.scale(pose.scaleX() * (1 + 0.6f * squash - shrink), pose.scaleY() * (1 - squash - shrink));
        pose.offset(pose.offsetX() + x, pose.offsetY() - lift);

        float cruising = Easing.window(ms - RIDE_AT_MS, RIDE_MS, 300, 300);
        float focused = Easing.window(ms - CROUCH_AT_MS, LANDED_AT_MS - CROUCH_AT_MS, 150, 150);
        float proud = Easing.window(ms - LANDED_AT_MS, HOP_OFF_AT_MS + HOP_OFF_MS - LANDED_AT_MS, 150, 400);
        pose.look(Easing.mix(pose.lookX(), 0.6f * heading, cruising), pose.lookY());
        // Eyes on the sky while it leaps, then back at you for the wink.
        pose.look(Easing.mix(pose.lookX(), 0, Math.max(focused, proud)), Easing.mix(pose.lookY(), -0.5f * focused, Math.max(focused, proud)));
        pose.eyeSmile(Math.max(pose.eyeSmile(), Math.max(0.5f * cruising, 0.6f * proud)));
        pose.eyeOpenness(Easing.mix(pose.eyeOpenness(), 1, Math.max(focused, proud)));
        if (flying) {
            float high = Easing.bump(air);
            pose.eyeSize(pose.eyeSize() * (1 + 0.25f * high)).eyeSmile(0)
                    .mouth(MouthShape.OPEN).mouthOpenness(0.3f + 0.3f * high).mouthWidth(0.6f);
        } else if (proud > 0.05f) {
            pose.mouth(MouthShape.SMILE);
        }
        pose.wink(Math.min(Easing.smooth((ms - WINK_AT_MS) / 180f), 1 - Easing.smooth((ms - WINK_AT_MS - WINK_HOLD_MS) / 220f)));

        float boardIn = Easing.smooth((ms - BOARD_IN_AT_MS) / (float) BOARD_IN_MS);
        float boardOut = Easing.smooth((ms - BOARD_OUT_AT_MS) / (float) BOARD_OUT_MS);
        float rollAway = ROLL_AWAY_X * Easing.smooth((ms - HOP_OFF_AT_MS) / 300f);
        pose.skateboard(Skateboard.of(boardIn * (1 - boardOut), x + rollAway, -leap, boardTilt, 0));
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
