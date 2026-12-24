// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import static io.github.thomasschulze.casita.animation.PixelguyRoute.gait;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.stunt;

import io.github.thomasschulze.casita.animation.Pixelguy.Face;
import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import io.github.thomasschulze.casita.animation.PixelguyRoute.Flight;
import io.github.thomasschulze.casita.animation.PixelguyRoute.Leg;

/**
 * Pixelguy skates in from the left, pushing, jumps half a turn with his board, rolls on with his back to us, turns back
 * on the floor in front of the house, does a heelflip and leaves to the right on his back wheels. The house grows
 * curious, gapes at the half turn, is amazed at the heelflip, hops twice for joy, grinning, and looks after him.
 */
final class PixelguySkateAct implements Choreography {
    /** How long he takes to roll a house width until he has landed the heelflip, and on his back wheels after it. */
    private static final float ROLL_MS_PER_HOUSE = 2000, MANUAL_MS_PER_HOUSE = 2 * ROLL_MS_PER_HOUSE;
    /** How long he takes for a push, and in the manual to sway his arms one way or back. */
    private static final long PUSH_MS = 640, SWAY_MS = 360;
    /** When he takes off for the half turn and for the heelflip, and how long he flies. */
    static final long TURN_AT_MS = 2600, TURN_AIR_MS = 480, FLIP_AT_MS = 4760, FLIP_AIR_MS = 560;
    static final long TURNED_AT_MS = TURN_AT_MS + TURN_AIR_MS, FLIPPED_AT_MS = FLIP_AT_MS + FLIP_AIR_MS;
    /** How long the tail is down at each take-off. */
    private static final long POP_MS = 80;
    /** When he turns back on the floor, and for how long. */
    static final long PIVOT_AT_MS = 3610, PIVOT_MS = 300;
    private static final long LANDING_MS = 170;
    private static final Flight TURN = flight(TURN_AT_MS, TURN_AIR_MS), FLIP = flight(FLIP_AT_MS, FLIP_AIR_MS);
    /** Where he lifts his front wheels for the manual: slowing to half his speed as he lands, he comes three quarters as far. */
    private static final float MANUAL_FROM = rolledTo(FLIPPED_AT_MS) + 0.75f * LANDING_MS / ROLL_MS_PER_HOUSE;

    /** Where he goes to: just off the widest usual screen, as he takes his time. */
    static final float AWAY = 1.9f;

    static final PixelguyRoute ROUTE = new PixelguyRoute(
        // he comes into view in the middle of his pushes, the last one done as he stands up on the board
        rolling(Move.PUSH, 0, 7 * PUSH_MS / 2, 1, 8),
        rolling(Move.RIDE, 7 * PUSH_MS / 2, TURN_AT_MS - 170, 0, 0),
        rolling(Move.RIDE, TURN_AT_MS - 170, TURN_AT_MS, 1, 1).wearing(Face.FOCUS),
        TURN.part(Move.POP, 0, POP_MS, 0, 1),
        TURN.part(Move.SKATE_TURN, POP_MS, 280, 0, 1),
        TURN.part(Move.FAKIE, 280, TURN_AIR_MS, 0, 0).wearing(Face.EFFORT),
        rolling(Move.FAKIE, TURNED_AT_MS, TURNED_AT_MS + 140, 1, 1),
        rolling(Move.FAKIE, TURNED_AT_MS + 140, PIVOT_AT_MS, 0, 0),
        rolling(Move.SKATE_TURN, PIVOT_AT_MS, PIVOT_AT_MS + PIVOT_MS, 1, 0).wearing(Face.SMILE),
        rolling(Move.RIDE, PIVOT_AT_MS + PIVOT_MS, FLIP_AT_MS - 240, 0, 0),
        rolling(Move.RIDE, FLIP_AT_MS - 240, FLIP_AT_MS, 1, 1).wearing(Face.FOCUS),
        FLIP.part(Move.POP, 0, POP_MS, 0, 1),
        FLIP.part(Move.HEELFLIP, POP_MS, 450, 0, 1),
        FLIP.part(Move.RIDE, 450, FLIP_AIR_MS, 0, 0).wearing(Face.EFFORT),
        stunt(Move.RIDE, LANDING_MS, rolledTo(FLIPPED_AT_MS), MANUAL_FROM, false, 1, 1).halving().wearing(Face.JOY),
        gait(Move.MANUAL, Math.round((AWAY - MANUAL_FROM) * MANUAL_MS_PER_HOUSE), MANUAL_FROM, AWAY, false, SWAY_MS)
                .wearing(Face.MISCHIEF).wearing(Face.JOY, 0, 900).wearing(Face.FOCUS, 900, 1900));

    /** When the house sees him: he comes into view on a landscape screen. */
    static final long NOTICES_AT_MS = 1700;
    static final long GONE_AT_MS = ROUTE.length();
    static final long DURATION_MS = GONE_AT_MS + 700;
    /** The hops for joy once he has landed the heelflip, the second lower. */
    static final long FIRST_HOP_AT_MS = FLIPPED_AT_MS + 200, SECOND_HOP_AT_MS = FIRST_HOP_AT_MS + 700;
    /** When it has calmed down enough to blink after him, and for how long each time. */
    private static final long[] BLINKS_AT_MS = {GONE_AT_MS - 1300, GONE_AT_MS - 1050};
    private static final long BLINK_MS = 200;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public Pixelguy pixelguyAt(long ms) { return ROUTE.at(ms); }

    @Override public void shape(long ms, Pose.Builder pose) {
        long seen = ms - NOTICES_AT_MS;
        if (seen <= 0) return;
        float on = Easing.window(ms, DURATION_MS, 500, 700);
        float noticed = Easing.smooth(seen / 300f) * on;
        float curious = noticed * (1 - Easing.smooth((ms - FIRST_HOP_AT_MS) / 300f));
        float gaping = surprise(ms - TURN_AT_MS, TURN_AIR_MS + 250), amazed = surprise(ms - FLIP_AT_MS, FLIP_AIR_MS);
        float joy = Easing.window(ms - FLIPPED_AT_MS - 60, 3200, 250, 700);
        // Once he is gone it keeps looking and bending to where he went until the act lets go.
        PixelguyWatch.lookAt(pose, ROUTE.lastSeenAt(ms), noticed);
        PixelguyWatch.leanToward(pose, PixelguyWatch.bodySide(ROUTE, ms) * noticed);
        pose.brows(noticed).browLift(Math.max(0.4f * curious, Math.max(0.8f * gaping, amazed)));
        pose.eyeSize(pose.eyeSize() * (1 + Math.max(0.05f * curious, Math.max(0.1f * gaping, 0.2f * amazed))));
        pose.eyeSmile(Math.max(pose.eyeSmile(), 0.85f * joy));
        // Its own blinks wait while he jumps.
        pose.eyeOpenness(Easing.mix(pose.eyeOpenness(), 1, Easing.window(ms - TURN_AT_MS + 300, FLIPPED_AT_MS - TURN_AT_MS + 600, 200, 200)) * (1 - Easing.bumps(ms, BLINKS_AT_MS, BLINK_MS)));
        float o = Math.max(0.6f * gaping, amazed);
        if (o > 0.3f) pose.mouth(MouthShape.ROUND).mouthOpenness(0.3f + 0.3f * o);
        else if (Mood.turnsMouth(pose, joy)) pose.mouth(MouthShape.OPEN).mouthOpenness(0.45f).mouthWidth(1.08f);
        pose.squashOrStretch(0.06f * amazed);
        Hop.shape(ms - FIRST_HOP_AT_MS, pose);
        Hop.shape(ms - SECOND_HOP_AT_MS, 0.7f, pose);
    }

    /** How surprised it is {@code afterMs} after he has taken off: popping a little past 1, then calming down after {@code holdMs}. */
    private static float surprise(long afterMs, long holdMs) {
        return Easing.backOut(afterMs / 250f) * (1 - Easing.smooth((afterMs - holdMs) / 300f));
    }

    /** Where he has rolled to {@code ms} into the act, until the heelflip is landed. */
    private static float rolledTo(long ms) { return ms / ROLL_MS_PER_HOUSE - PixelguyRoute.OFF; }

    /** Him rolling on, in part of a move, between two moments of the act. */
    private static Leg rolling(Move move, long fromMs, long toMs, float fromProgress, float toProgress) {
        return stunt(move, toMs - fromMs, rolledTo(fromMs), rolledTo(toMs), false, fromProgress, toProgress);
    }

    private static Flight flight(long takeOffMs, long airMs) { return new Flight(airMs, rolledTo(takeOffMs), rolledTo(takeOffMs + airMs), 0, false); }
}
