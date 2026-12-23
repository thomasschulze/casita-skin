// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The ride the skateboard tricks share: a board pops up under the house as it hops on, it rolls out to one side, across
 * to the other and back to the middle, crouches for its trick, lands squashed on the board, which gives a little under
 * it, and wobbles, then hops off while the board rolls away. Each trick adds its own jump, board and face. Offsets are
 * in house widths; negative y is up.
 */
final class SkateRide {
    /** Hopping on: crouches and jumps, the board pops up under it once it is high enough, and it lands on the board. */
    static final long HOP_ON_AT_MS = 300, HOP_ON_MS = 400;
    /** How high the hop on rises above the even way up to the deck, in house widths: clear of the deck as the board pops in. */
    static final float HOP_ON_HEIGHT = 0.11f;
    static final long BOARD_IN_AT_MS = 450, BOARD_IN_MS = 120;
    /** Rolling out to one side, across to the other and back to the middle. */
    static final long RIDE_AT_MS = 900;
    /** Hopping off: the board shoots off the way it rode and fades while the house is still above it. */
    static final long HOP_OFF_MS = 400, BOARD_OUT_AFTER_MS = 20, BOARD_OUT_MS = 160;
    /** How high the hop off rises above the even way down from the deck, in house widths: clear of the deck as it leaves. */
    static final float HOP_OFF_HEIGHT = 0.08f;
    static final float ROLL_AWAY_X = 0.2f;
    /** The house draws itself a little smaller in the air, so its roof stays inside the figure's room but for the stretch at the take-off. */
    static final float AIR_SHRINK = 0.12f;
    /** Popping off for the trick it springs from its crouch into a stretch, tallest half way through this time. */
    static final float TAKE_OFF_STRETCH = 0.05f;
    static final long TAKE_OFF_STRETCH_MS = 240;
    /**
     * Leaning into the roll, in degrees: an S, its floor flat on the deck, its middle over the way it rolls and its top
     * nearly upright again.
     */
    static final float ROLL_BEND = 2, ROLL_COUNTER_BEND = 16;
    /** How far the board gives where the house lands on it, as a share of the house's own squash there. */
    static final float BOARD_GIVE = 0.4f;

    private final float direction;
    private final long rideMs;
    private final float rideX;
    private final long crouchAtMs;
    private final long popAtMs;
    private final long airMs;
    private final long hopOffAtMs;
    private final float landingSquash;

    /**
     * @param direction 1 to ride to the right first, -1 to the left
     * @param rideX how far it rolls out to either side
     * @param landingSquash how hard it lands after the trick
     */
    SkateRide(int direction, long rideMs, float rideX, long crouchAtMs, long popAtMs, long airMs, long hopOffAtMs, float landingSquash) {
        this.direction = direction;
        this.rideMs = rideMs;
        this.rideX = direction * rideX;
        this.crouchAtMs = crouchAtMs;
        this.popAtMs = popAtMs;
        this.airMs = airMs;
        this.hopOffAtMs = hopOffAtMs;
        this.landingSquash = landingSquash;
    }

    long landedAtMs() { return popAtMs + airMs; }

    /** How far the jump of the trick is at {@code ms}, 0 to 1 while in the air. */
    float air(long ms) { return (ms - popAtMs) / (float) airMs; }

    static boolean flying(float air) { return air > 0 && air < 1; }

    /** Where the house rolls at {@code ms}, sideways from the middle. */
    float x(long ms) {
        return rideX * (float) Math.sin(rideAngle(ms));
    }

    /** Which way it rolls at {@code ms}, -1 to 1: it leans into it and looks ahead. */
    float heading(long ms) {
        float underway = ms > RIDE_AT_MS && ms < RIDE_AT_MS + rideMs ? Easing.bump((ms - RIDE_AT_MS) / (float) rideMs) : 0;
        return direction * (float) Math.cos(rideAngle(ms)) * underway;
    }

    private double rideAngle(long ms) {
        return 2 * Math.PI * Easing.smooth((ms - RIDE_AT_MS) / (float) rideMs);
    }

    /**
     * Carries the house through the ride on top of the pose: up on the board, the hops on and off with their crouches
     * and landings, the roll with an S into it, the stretch as it pops off for the trick, the wobble from the trick's
     * touchdown on, plus the trick's own {@code jump} height and {@code tilt} in degrees, by which its floor tips.
     */
    void carry(long ms, Pose.Builder pose, float jump, float tilt) {
        float hopOn = (ms - HOP_ON_AT_MS) / (float) HOP_ON_MS;
        float hopOff = (ms - hopOffAtMs) / (float) HOP_OFF_MS;
        float air = air(ms);
        // Up to the deck and down again at an even pace, which with the hop's own arc is still the arc of a jump.
        // It stands on the deck as low as the board gives under it.
        float deck = Skateboard.STANDING_HEIGHT * (1 + boardSquash(ms)) * (Easing.clamp01(hopOn) - Easing.clamp01(hopOff));
        float lift = deck + HOP_ON_HEIGHT * Easing.arc(hopOn) + jump + HOP_OFF_HEIGHT * Easing.arc(hopOff);

        float crouch = Easing.bump(ms / 400f)
                + Easing.smooth((ms - crouchAtMs) / (float) (popAtMs - crouchAtMs)) * (1 - Easing.smooth((ms - popAtMs) / 100f));
        float squash = 0.12f * crouch + onTheBoard(ms) + 0.1f * landing(ms - hopOffAtMs - HOP_OFF_MS);
        float stretch = TAKE_OFF_STRETCH * Easing.bump((ms - popAtMs) / (float) TAKE_OFF_STRETCH_MS);
        float shrink = flying(air) ? AIR_SHRINK * Easing.bump(air) : 0;
        float wobble = Easing.settle(ms - landedAtMs(), 3, 0.25f, 600);

        float heading = heading(ms);
        pose.tilt(pose.tilt() + tilt + wobble);
        pose.bend(pose.bend() + ROLL_BEND * heading).counterBend(pose.counterBend() + ROLL_COUNTER_BEND * heading);
        pose.squashOrStretch(stretch - squash);
        pose.size(pose.size() * (1 - shrink));
        pose.offset(pose.offsetX() + x(ms), pose.offsetY() - lift);
    }

    /** 1 while it rolls to either side and back to the middle, easing in and out. */
    float cruising(long ms) { return Easing.window(ms - RIDE_AT_MS, rideMs, 300, 300); }

    /** 1 from the crouch for the trick until the landing. */
    float focused(long ms) { return Easing.window(ms - crouchAtMs, landedAtMs() - crouchAtMs, 150, 150); }

    /** 1 from the landing until it is off the board again. */
    float landed(long ms) { return Easing.window(ms - landedAtMs(), hopOffAtMs + HOP_OFF_MS - landedAtMs(), 150, 400); }

    /** While cruising the house looks the way it rolls. */
    void lookAhead(long ms, Pose.Builder pose) {
        pose.look(Easing.mix(pose.lookX(), 0.6f * heading(ms), cruising(ms)), pose.lookY());
    }

    /** The board at {@code ms}: it pops in, rides with the house and rolls away; {@code y}, {@code tilt} and {@code flip} are the trick's. */
    Skateboard board(long ms, float y, float tilt, float flip) {
        float boardIn = Easing.smooth((ms - BOARD_IN_AT_MS) / (float) BOARD_IN_MS);
        float boardOut = Easing.smooth((ms - hopOffAtMs - BOARD_OUT_AFTER_MS) / (float) BOARD_OUT_MS);
        float rollAway = direction * ROLL_AWAY_X * Easing.smooth((ms - hopOffAtMs) / 300f);
        return Skateboard.of(boardIn * (1 - boardOut), x(ms) + rollAway, y, tilt, flip, boardSquash(ms));
    }

    /** How hard the house lands on the board at {@code ms}: as it hops on and as it lands its trick. */
    private float onTheBoard(long ms) {
        return 0.1f * landing(ms - HOP_ON_AT_MS - HOP_ON_MS) + landingSquash * landing(ms - landedAtMs());
    }

    /** How far the board gives at {@code ms}, as {@link Skateboard#squash()}: where the house lands on it. */
    private float boardSquash(long ms) { return -BOARD_GIVE * onTheBoard(ms); }

    /** The squash of a landing {@code sinceMs} after touching down. */
    private static float landing(long sinceMs) {
        return Easing.bump(sinceMs / 220f);
    }
}
