// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

/**
 * The house perks up as a follow-up question opens the microphone: Voice Satellite listens again right after the
 * answer, which a plain blend from speaking to listening hardly shows. In 450 ms it hops a little, flicks its ear
 * toward the speaker, its eyes pop and the sound waves are there at once, so the user sees when to answer. The face
 * and the body are laid over separately, as the body stays still while body motion is off. Offsets are in house
 * widths, angles in degrees.
 */
final class PerkUp {
    static final long DURATION_MS = Hop.DURATION_MS;
    /** How high it hops, as a share of the wake-up hop. */
    static final float HOP_HEIGHT = 0.4f;
    /** How far the ear flicks over on top of the listening tilt, at its furthest; negative leans the ear left. */
    static final float EAR_FLICK_DEGREES = -6f;
    /** How much larger the eyes pop at the flick's furthest. */
    static final float EYE_POP = 0.15f;
    /** Share of the cue the flick takes to reach its furthest; it settles over the rest. */
    private static final float FLICK_PEAK = 0.25f;

    private final Hop hop = new Hop(HOP_HEIGHT);
    private long startedAt = Long.MIN_VALUE;

    void start(long nowMillis) {
        startedAt = nowMillis;
        hop.start(nowMillis);
    }

    /** Lays the eyes' pop and the sound waves at full strength over the pose; nothing outside the cue. */
    void applyToFace(long nowMillis, Pose.Builder pose) {
        if (!during(nowMillis)) return;
        pose.eyeSize(pose.eyeSize() * (1 + EYE_POP * flick(nowMillis)));
        pose.soundWaves(pose.soundWaves().withVisibility(1), pose.soundLevel());
    }

    /** Lays the little hop and the ear's flick over the pose; nothing outside the cue. */
    void applyToBody(long nowMillis, Pose.Builder pose) {
        if (!during(nowMillis)) return;
        pose.tilt(pose.tilt() + EAR_FLICK_DEGREES * flick(nowMillis));
        hop.apply(nowMillis, pose);
    }

    private boolean during(long nowMillis) {
        return startedAt != Long.MIN_VALUE && nowMillis - startedAt >= 0 && nowMillis - startedAt < DURATION_MS;
    }

    /** How far over the ear is, 0 to 1: quickly over, then settling back. */
    private float flick(long nowMillis) {
        float p = (nowMillis - startedAt) / (float) DURATION_MS;
        return p < FLICK_PEAK ? Easing.smooth(p / FLICK_PEAK) : 1 - Easing.smooth((p - FLICK_PEAK) / (1 - FLICK_PEAK));
    }
}
