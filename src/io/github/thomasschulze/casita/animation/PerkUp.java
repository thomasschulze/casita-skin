// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The house perks up as a follow-up question opens the microphone: Voice Satellite listens again right after the
 * answer, which a plain blend from speaking to listening hardly shows. In 450 ms it hops a little, flicks its ear
 * toward the speaker, its eyes pop and the sound waves are there at once, so the user sees when to answer. The face
 * and the body are laid over separately, as the body stays still while body motion is off. Offsets are in house
 * widths, angles in degrees.
 */
final class PerkUp {
    static final long DURATION_MS = Hop.DURATION_MS;
    /** How strong its hop is, as a share of the wake-up hop: lift, squash and stretch alike. */
    static final float HOP_STRENGTH = 0.4f;
    /**
     * How much further the house leans toward its listening side, its "ear" (see {@link ListeningGesture}), at the
     * flick's furthest; negative leans left.
     */
    static final float EXTRA_TILT_DEGREES = -6f;
    /** How much larger the eyes pop at the flick's furthest. */
    static final float EYE_POP = 0.15f;
    /** Share of the cue the flick takes to reach its furthest; it settles over the rest. */
    private static final float FLICK_PEAK = 0.25f;

    private long startedAt = Long.MIN_VALUE;

    void start(long nowMillis) { startedAt = nowMillis; }

    /** Lays the eyes' pop and the sound waves at full strength over the pose; nothing outside the cue. */
    void applyToFace(long nowMillis, Pose.Builder pose) {
        if (!during(nowMillis)) return;
        pose.eyeSize(pose.eyeSize() * (1 + EYE_POP * flick(nowMillis, false)));
        pose.soundWaves(pose.soundWaves().withVisibility(1), pose.soundLevel());
    }

    /** Lays the little hop and the ear's flick over the pose; nothing outside the cue. */
    void applyToBody(long nowMillis, Pose.Builder pose) {
        if (!during(nowMillis)) return;
        pose.tilt(pose.tilt() + EXTRA_TILT_DEGREES * flick(nowMillis, true));
        Hop.shape(nowMillis - startedAt, HOP_STRENGTH, pose);
    }

    private boolean during(long nowMillis) {
        return startedAt != Long.MIN_VALUE && nowMillis - startedAt >= 0 && nowMillis - startedAt < DURATION_MS;
    }

    /**
     * How far the flick is over, 0 to 1: quickly over, then back. With {@code swingsPast}, as the ear does, it swings a
     * tenth past where it came from on the way back, below 0, and settles there. The way back starts slowly either way,
     * so the turn at the top has no jolt.
     */
    private float flick(long nowMillis, boolean swingsPast) {
        float p = (nowMillis - startedAt) / (float) DURATION_MS;
        if (p < FLICK_PEAK) return Easing.smooth(p / FLICK_PEAK);
        float back = Easing.smooth((p - FLICK_PEAK) / (1 - FLICK_PEAK));
        return 1 - (swingsPast ? Easing.backOut(back) : back);
    }
}
