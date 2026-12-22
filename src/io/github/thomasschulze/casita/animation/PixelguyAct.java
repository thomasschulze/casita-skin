// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import io.github.thomasschulze.casita.animation.Pixelguy.Move;

/**
 * Pixelguy runs in, tumbles in front of the house, strolls back, waves and jogs off (see {@link PixelguyRoute}). The
 * house grows its brows and follows him with its eyes, up too as he flies; its brows shoot up and its eyes widen at
 * the somersault, its brows rise again with a little "oh" as he waves, and it bends toward him and after him.
 */
final class PixelguyAct implements Choreography {
    static final long GONE_AT_MS = PixelguyRoute.endOf(Move.JOG);
    static final long DURATION_MS = GONE_AT_MS + 700;
    private static final long SOMERSAULT_AT_MS = PixelguyRoute.takeOffOf(Move.SOMERSAULT);
    private static final long LANDED_AT_MS = PixelguyRoute.endOf(Move.SOMERSAULT);
    private static final long WAVE_AT_MS = PixelguyRoute.startOf(Move.WAVE);
    private static final long WAVED_AT_MS = PixelguyRoute.endOf(Move.WAVE);
    /** How long the body lags behind the eyes as they follow him. */
    private static final long BODY_BEHIND_MS = 150;
    /** How far aside or below the eyes, in house widths, he must be for them to look fully that way. */
    private static final float LOOK_REACH = 0.5f;
    /** How far his head lies below the house's eyes while he stands, in house widths. */
    private static final float HEAD_BELOW_EYES = 0.16f;
    /** How far the house bends toward him at most, in degrees. */
    private static final float BEND = 8;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public Pixelguy pixelguyAt(long ms) { return PixelguyRoute.at(ms); }

    @Override public void shape(long ms, Pose.Builder pose) {
        float on = Easing.window(ms, DURATION_MS, 500, 700);
        // Once he is gone the house keeps looking and bending after him until the act lets go.
        Pixelguy guy = PixelguyRoute.at(Math.min(ms, GONE_AT_MS - 1)), behind = PixelguyRoute.at(Math.min(ms - BODY_BEHIND_MS, GONE_AT_MS - 1));
        float side = behind.showing() ? clampUnit(behind.x() / LOOK_REACH) : -1;
        float amazed = Easing.backOut((ms - SOMERSAULT_AT_MS) / 250f) * (1 - Easing.smooth((ms - LANDED_AT_MS - 200) / 600f));
        float greeted = 0.9f * Easing.backOut((ms - WAVE_AT_MS) / 250f) * (1 - Easing.smooth((ms - WAVED_AT_MS) / 500f));
        pose.look(Easing.mix(pose.lookX(), clampUnit(guy.x() / LOOK_REACH), on),
                Easing.mix(pose.lookY(), clampUnit((HEAD_BELOW_EYES - guy.lift()) / LOOK_REACH), on));
        pose.bend(pose.bend() + BEND * side * on);
        pose.tilt(pose.tilt() + 2 * side * on);
        pose.brows(on).browLift(on * Math.max(amazed, greeted));
        pose.eyeSize(pose.eyeSize() * (1 + 0.15f * amazed * on));
        if (greeted * on > 0.3f) pose.mouth(MouthShape.OPEN).mouthOpenness(0.25f).mouthWidth(0.45f);
        pose.squashOrStretch(0.04f * greeted * on);
    }

    private static float clampUnit(float value) { return Math.max(-1, Math.min(1, value)); }
}
