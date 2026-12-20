// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** Thinking: looks up to the right, says "hmm", sways slowly, bending more than leaning, and thought bubbles rise from the roof. */
final class ThinkingGesture implements Gesture {
    @Override public void shape(Moment m, Pose.Builder out) {
        float sway = Easing.wave(m.seconds, 2.6f);
        out.tilt(sway)
                .bend(6 * sway)
                .offset(0.015f * sway, 0)
                .eyeSize(0.95f)
                .look(0.55f, -0.6f)
                .mouth(MouthShape.HMM)
                .thoughts(1, m.cycle(1.8f));
    }
}
