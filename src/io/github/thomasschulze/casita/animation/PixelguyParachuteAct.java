// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import static io.github.thomasschulze.casita.animation.PixelguyRoute.gait;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.still;

import io.github.thomasschulze.casita.animation.Pixelguy.Face;
import io.github.thomasschulze.casita.animation.Pixelguy.Move;

/**
 * Pixelguy sinks from above on a parachute, floating to the right and the left, and lands to the left of the house. It has
 * looked up for him, watches him come with a little "oh" and hops for joy that he has landed; he looks up at it, gathers
 * the parachute, swings the pack onto his back and strolls off to the left.
 */
final class PixelguyParachuteAct implements Choreography {
    /** From how high up he comes: above the top edge of every usual screen, as on his rope. */
    static final float ABOVE = PixelguyDropInAct.ABOVE;
    /** Where he lands: clear of the house, and room for the parachute to his left on every usual screen. */
    static final float LANDS_X = -0.66f;
    static final long LANDS_AT_MS = 4600;
    /** How fast he sinks, in house widths a second, once the parachute has slowed him down, and when it has. */
    private static final float SINKS = 0.42f;
    private static final long SLOWED_AT_MS = 1500;
    /** When he sees that it carries him and his fright becomes joy. */
    private static final long CALMS_AT_MS = 2200;
    /** Where he turns from floating one way to the other, and how the parachute leans there, -1 (left) to 1 (right): back to the middle. */
    private static final float[] TURNS_AT_MS = {0, 800, 1900, 3200, 4000, LANDS_AT_MS};
    private static final float[] TURNS_AT = {-0.15f, -0.38f, -0.10f, -0.68f, -0.62f, LANDS_X}, LEANS = {0, 0.75f, -1, 1, -0.5f, 0};

    /** How long one hand pulls at the cloth, and how many times he pulls. */
    private static final long GRIP_MS = 350;
    private static final int GRIPS = 4;

    static final PixelguyRoute ROUTE = new PixelguyRoute(
        PixelguyRoute.floating(Move.PARACHUTE, LANDS_AT_MS, PixelguyParachuteAct::sinking)
                .wearing(Face.FRIGHT, 0, CALMS_AT_MS).wearing(Face.FOCUS, LANDS_AT_MS - 500, LANDS_AT_MS),
        still(Move.LAND, 220, LANDS_X, false),
        still(Move.CROUCH, 160, LANDS_X, false).wearing(Face.EFFORT),
        still(Move.STAND, 120, LANDS_X, false).wearing(Face.JOY),
        still(Move.LOOK_UP, 900, LANDS_X, false).wearing(Face.JOY, 0, 500).blinking(680),
        // turns to the parachute, kneels, gathers it and swings the pack onto his back
        still(Move.STAND, 100, LANDS_X, true).wearing(Face.FOCUS),
        still(Move.CROUCH, 100, LANDS_X, true),
        gait(Move.GATHER, GRIPS * GRIP_MS, LANDS_X, LANDS_X, true, GRIP_MS),
        still(Move.SHOULDER, 400, LANDS_X, true),
        gait(Move.CARRY, 3350, LANDS_X, -PixelguyRoute.OFF, true, 600));

    /** When the parachute lies in a heap; while he gathers it, it changes half a grip after his hands. */
    private static final long LIES_AT_MS = LANDS_AT_MS + 800, GATHERS_AT_MS = ROUTE.startOf(Move.GATHER), GATHERED_AT_MS = ROUTE.endOf(Move.GATHER);

    /** When the house looks up for him, and when it sees him: he comes into view on a landscape screen. */
    static final long LOOKS_UP_AT_MS = 600, SEES_AT_MS = 1600;
    /** When it hops for joy, once he looks up at it. */
    static final long HOP_AT_MS = 5300;
    /** How long it grins after him: until just after he has left a landscape screen. */
    static final long GRINS_MS = 2000;
    static final long GONE_AT_MS = ROUTE.length();
    static final long DURATION_MS = GONE_AT_MS + 700;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public Pixelguy pixelguyAt(long ms) { return ROUTE.at(ms); }

    @Override public Parachute parachuteAt(long ms) {
        if (ms < 0 || ms >= GATHERED_AT_MS) return Parachute.NONE;
        if (ms < LANDS_AT_MS) return Parachute.of(floatsAt(ms), liftAt(ms), Parachute.State.OPEN, (1 + leanAt(ms)) / 2);
        if (ms < LIES_AT_MS) return Parachute.of(LANDS_X, 0, Parachute.State.FALLING, (ms - LANDS_AT_MS) / (float) (LIES_AT_MS - LANDS_AT_MS));
        long gathered = ms - GATHERS_AT_MS - GRIP_MS / 2;
        if (gathered < 0) return Parachute.of(LANDS_X, 0, Parachute.State.HEAP, 0);
        return Parachute.of(LANDS_X, 0, Parachute.State.GATHERED, gathered / (float) (GRIPS * GRIP_MS));
    }

    @Override public void shape(long ms, Pose.Builder pose) {
        if (ms <= LOOKS_UP_AT_MS) return;
        float on = Easing.window(ms, DURATION_MS, 500, 700);
        float looks = Easing.smooth((ms - LOOKS_UP_AT_MS) / 300f) * on;
        PixelguyWatch.lookAt(pose, ROUTE.lastSeenAt(ms), looks);
        PixelguyWatch.leanToward(pose, PixelguyWatch.bodySide(ROUTE, ms) * Easing.smooth((ms - LOOKS_UP_AT_MS - PixelguyWatch.BODY_BEHIND_MS) / 400f) * on);

        float startled = PixelguyWatch.startled(ms - SEES_AT_MS);
        float marvels = 1 - Easing.smooth((ms - LANDS_AT_MS - 100) / 300f);
        pose.brows(looks).browLift(Math.max(startled, 0.6f * marvels * looks));
        pose.eyeSize(pose.eyeSize() * (1 + Math.max(0.15f * startled, 0.08f * marvels * looks)));
        if (ms > SEES_AT_MS && marvels > 0.3f) pose.mouth(MouthShape.ROUND).mouthOpenness(0.3f + 0.3f * startled);

        // Joy: a wide laugh around the hop. It watches him gather with open eyes, and grins as he strolls off until he is past the edge of most screens.
        float laughs = Easing.window(ms - LANDS_AT_MS - 300, 1500, 250, 350), grins = Easing.window(ms - ROUTE.startOf(Move.CARRY), GRINS_MS, 350, 500);
        if (laughs > 0.2f) pose.mouth(MouthShape.OPEN).mouthOpenness(0.45f * laughs).mouthWidth(1 + 0.08f * laughs);
        pose.eyeSmile(Math.max(pose.eyeSmile(), Math.max(laughs, 0.85f * grins)));
        Hop.shape(ms - HOP_AT_MS, pose);
    }

    /** Him on his parachute, his body swinging out below it to the other side than it leans to. */
    private static Pixelguy sinking(long ms) { return Pixelguy.of(floatsAt(ms), liftAt(ms), false, Move.PARACHUTE, (1 - leanAt(ms)) / 2); }

    private static float floatsAt(long ms) { return Easing.keyed(TURNS_AT_MS, TURNS_AT, ms); }

    private static float leanAt(long ms) { return Easing.keyed(TURNS_AT_MS, LEANS, ms); }

    /** He comes fast and slows down as the parachute takes the air, then sinks steadily to the floor. */
    private static float liftAt(long ms) {
        float steady = SINKS * LANDS_AT_MS / 1000, still = Math.max(0, 1 - ms / (float) SLOWED_AT_MS);
        return steady * (1 - ms / (float) LANDS_AT_MS) + (ABOVE - steady) * still * still;
    }
}
