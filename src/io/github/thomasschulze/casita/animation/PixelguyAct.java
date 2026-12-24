// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import static io.github.thomasschulze.casita.animation.PixelguyRoute.gait;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.jog;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.run;

import io.github.thomasschulze.casita.animation.Pixelguy.Face;
import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import io.github.thomasschulze.casita.animation.PixelguyRoute.Leg;

/**
 * Pixelguy runs in, tumbles in front of the house, strolls back, waves and jogs off. The
 * house grows its brows and follows him with its eyes, up too as he flies; its brows shoot up and its eyes widen at
 * the somersault, its brows rise again with a little "oh" as he waves, and it bends toward him and after him.
 */
final class PixelguyAct implements Choreography {
    /** Where he stands beside the house to look up and wave, clear of its eye and mouth. */
    static final float STOP = -0.46f;

    static final PixelguyRoute ROUTE = new PixelguyRoute(
        run(-PixelguyRoute.OFF, -0.40f),
        stunt(Move.SKID, 520, -0.40f, -0.02f, 0, 1).braking(),
        still(Move.CROUCH, 200, -0.02f),
        still(Move.STAND, 240, -0.02f).wearing(Face.FOCUS),
        // the cartwheel: a lunge, then over the hands with the legs straddled
        stunt(Move.CARTWHEEL, 180, -0.02f, 0, 0, 1 / 12f).wearing(Face.FOCUS),
        stunt(Move.CARTWHEEL, 660, 0, 0.30f, 1 / 12f, 1),
        still(Move.CROUCH, 140, 0.30f).wearing(Face.JOY),
        // the flick-flack: sit back, fly back onto the hands, push off them onto the feet
        stunt(Move.FLICK_FLACK, 180, 0.30f, 0.30f, 0, 1 / 12f).wearing(Face.JOY),
        stunt(Move.FLICK_FLACK, 360, 0.30f, 0.17f, 1 / 12f, 7 / 12f).flying(16 * PixelguyRoute.CELL),
        stunt(Move.FLICK_FLACK, 300, 0.17f, 0.06f, 7 / 12f, 1).flying(9 * PixelguyRoute.CELL),
        still(Move.LAND, 140, 0.06f).wearing(Face.JOY),
        still(Move.CROUCH, 120, 0.06f).wearing(Face.JOY),
        // the forward somersault: wind up deep, stretch off the floor, fly high and tucked, land deep
        stunt(Move.SOMERSAULT, 240, 0.06f, 0.075f, 0, 0.1f).wearing(Face.FOCUS),
        stunt(Move.SOMERSAULT, 80, 0.075f, 0.08f, 0.1f, 0.2f).wearing(Face.FOCUS),
        stunt(Move.SOMERSAULT, 720, 0.08f, 0.34f, 0.2f, 1).flying(PixelguyRoute.bowOf(720)),
        still(Move.LAND, 220, 0.34f),
        still(Move.CROUCH, 160, 0.34f).wearing(Face.JOY),
        still(Move.STAND, 440, 0.34f).wearing(Face.JOY),
        gait(Move.STROLL, 2500, 0.34f, STOP, true, 600),
        still(Move.STAND, 400, STOP).blinking(220),
        still(Move.LOOK_UP, 600, STOP).blinking(420),
        gait(Move.WAVE, 1200, STOP, STOP, false, 200),
        still(Move.LOOK_UP, 400, STOP).blinking(200),
        still(Move.STAND, 300, STOP),
        jog(STOP, -PixelguyRoute.OFF));

    static final long GONE_AT_MS = ROUTE.length();
    static final long DURATION_MS = GONE_AT_MS + 700;
    private static final long SOMERSAULT_AT_MS = ROUTE.takeOffOf(Move.SOMERSAULT);
    private static final long LANDED_AT_MS = ROUTE.endOf(Move.SOMERSAULT);
    private static final long WAVE_AT_MS = ROUTE.startOf(Move.WAVE);
    private static final long WAVED_AT_MS = ROUTE.endOf(Move.WAVE);
    /** How far the house bends toward him at most, in degrees. */
    private static final float BEND = 8;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public Pixelguy pixelguyAt(long ms) { return ROUTE.at(ms); }

    @Override public void shape(long ms, Pose.Builder pose) {
        float on = Easing.window(ms, DURATION_MS, 500, 700);
        // Once he is gone the house keeps looking and bending after him until the act lets go.
        float side = PixelguyWatch.bodySide(ROUTE, ms);
        float amazed = Easing.backOut((ms - SOMERSAULT_AT_MS) / 250f) * (1 - Easing.smooth((ms - LANDED_AT_MS - 200) / 600f));
        float greeted = 0.9f * Easing.backOut((ms - WAVE_AT_MS) / 250f) * (1 - Easing.smooth((ms - WAVED_AT_MS) / 500f));
        PixelguyWatch.lookAt(pose, ROUTE.lastSeenAt(ms), on);
        pose.bend(pose.bend() + BEND * side * on);
        pose.tilt(pose.tilt() + 2 * side * on);
        pose.brows(on).browLift(on * Math.max(amazed, greeted));
        pose.eyeSize(pose.eyeSize() * (1 + 0.15f * amazed * on));
        if (greeted * on > 0.3f) pose.mouth(MouthShape.OPEN).mouthOpenness(0.25f).mouthWidth(0.45f);
        pose.squashOrStretch(0.04f * greeted * on);
    }

    /** A move at one place, facing right. */
    private static Leg still(Move move, long ms, float x) { return PixelguyRoute.still(move, ms, x, false); }

    /** Part of a move that runs once, facing right. */
    private static Leg stunt(Move move, long ms, float fromX, float toX, float fromProgress, float toProgress) {
        return PixelguyRoute.stunt(move, ms, fromX, toX, false, fromProgress, toProgress);
    }
}
