// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/** Thinking: looks up to the right, says "hmm", sways slowly and thought bubbles rise from the roof. */
final class ThinkingGesture implements Gesture {
    @Override public Pose target(Moment m) {
        float sway = Easing.wave(m.seconds, 2.6f);
        return new Pose.Builder()
                .tilt(3 * sway)
                .offset(0.015f * sway, 0)
                .eyeSize(0.95f)
                .look(0.55f, -0.6f)
                .mouth(MouthShape.HMM)
                .thoughts(1, m.cycle(1.8f))
                .build();
    }
}
