// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/**
 * Eases the continuous parts of the pose toward each new target, so a change of phase blends instead of jumping.
 * The mouth's shape and opening, which already follow the voice, and the loops pass straight through.
 */
final class PoseSmoother {
    static final float RATE_PER_FRAME = 0.18f;
    private Pose current;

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
                .thoughts(ease(current.thoughtVisibility(), target.thoughtVisibility(), dt), target.thoughtCycle())
                .soundWaves(ease(current.soundWaveVisibility(), target.soundWaveVisibility(), dt), target.soundLevel(), target.soundCycle())
                .snore(ease(current.snoreVisibility(), target.snoreVisibility(), dt), target.snoreCycle())
                .build();
        return current;
    }

    private static float ease(float from, float to, float dt) {
        return Easing.approach(from, to, RATE_PER_FRAME, dt);
    }
}
