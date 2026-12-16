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
        float dt = dtSeconds;
        current = target.toBuilder()
                .tilt(ease(current.tilt(), target.tilt(), dt))
                .offset(ease(current.offsetX(), target.offsetX(), dt), ease(current.offsetY(), target.offsetY(), dt))
                .scale(ease(current.scaleX(), target.scaleX(), dt), ease(current.scaleY(), target.scaleY(), dt))
                .sleepiness(ease(current.sleepiness(), target.sleepiness(), dt))
                .eyeOpenness(ease(current.eyeOpenness(), target.eyeOpenness(), dt))
                .eyeSize(ease(current.eyeSize(), target.eyeSize(), dt))
                .look(ease(current.lookX(), target.lookX(), dt), ease(current.lookY(), target.lookY(), dt))
                .mouthWidth(ease(current.mouthWidth(), target.mouthWidth(), dt))
                .thoughts(eased(current.thoughts(), target.thoughts(), dt))
                .soundWaves(eased(current.soundWaves(), target.soundWaves(), dt), target.soundLevel())
                .snore(eased(current.snore(), target.snore(), dt))
                .build();
        return current;
    }

    /** The target's accent, its visibility eased from the current one's; the loop passes straight through. */
    private static Accent eased(Accent from, Accent to, float dt) {
        return to.withVisibility(ease(from.visibility(), to.visibility(), dt));
    }

    private static float ease(float from, float to, float dt) {
        return Easing.approach(from, to, RATE_PER_FRAME, dt);
    }
}
