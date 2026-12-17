// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

/**
 * Eases the continuous parts of the pose toward each new target, so a change of phase blends instead of jumping.
 * The mouth's shape and opening, which already follow the voice, and the loops pass straight through.
 */
final class PoseSmoother {
    static final float RATE_PER_FRAME = 0.18f;
    private Pose current;

    /** Forgets the current pose, so the next target is taken as it is. */
    void reset() { current = null; }

    Pose follow(Pose target, float dtSeconds) {
        if (current == null) {
            current = target;
            return current;
        }
        float keep = Easing.keep(RATE_PER_FRAME, dtSeconds);
        current = target.toBuilder()
                .tilt(ease(current.tilt(), target.tilt(), keep))
                .offset(ease(current.offsetX(), target.offsetX(), keep), ease(current.offsetY(), target.offsetY(), keep))
                .scale(ease(current.scaleX(), target.scaleX(), keep), ease(current.scaleY(), target.scaleY(), keep))
                .sleepiness(ease(current.sleepiness(), target.sleepiness(), keep))
                .eyeOpenness(ease(current.eyeOpenness(), target.eyeOpenness(), keep))
                .eyeSize(ease(current.eyeSize(), target.eyeSize(), keep))
                .look(ease(current.lookX(), target.lookX(), keep), ease(current.lookY(), target.lookY(), keep))
                .mouthWidth(ease(current.mouthWidth(), target.mouthWidth(), keep))
                .thoughts(eased(current.thoughts(), target.thoughts(), keep))
                .soundWaves(eased(current.soundWaves(), target.soundWaves(), keep), target.soundLevel())
                .snore(eased(current.snore(), target.snore(), keep))
                .build();
        return current;
    }

    /** The target's accent, its visibility eased from the current one's; the loop passes straight through. */
    private static Accent eased(Accent from, Accent to, float keep) {
        return to.withVisibility(ease(from.visibility(), to.visibility(), keep));
    }

    private static float ease(float from, float to, float keep) {
        return Easing.approachKeeping(from, to, keep);
    }
}
