// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/** Asleep: grey, eyes shut, a soft smile, slow deep breaths and z's drifting up. */
final class SleepingGesture implements Gesture {
    @Override public Pose target(Moment m) {
        float breath = Easing.wave(m.seconds, 4.5f);
        return new Pose.Builder()
                .tilt(-2)
                .scale(1 - 0.012f * breath, 1 + 0.03f * breath)
                .sleepiness(1)
                .eyeOpenness(0)
                .mouth(MouthShape.SOFT_SMILE)
                .snore(1, m.cycle(3f))
                .build();
    }
}
