// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** Asleep: grey, eyes shut, a soft smile, its top drooping to the left, slow deep breaths and z's drifting up. */
final class SleepingGesture implements Gesture {
    static final Loop BREATH = new Loop(4.5f, Salt.SLEEPING_BREATH);

    @Override public void shape(Moment m, Pose.Builder out) {
        float breath = BREATH.at(m.seconds);
        out.tilt(-0.5f)
                .bend(-6)
                .scale(1 - 0.012f * breath, 1 + 0.03f * breath)
                .sleepiness(1)
                .eyeOpenness(0)
                .mouth(MouthShape.SOFT_SMILE)
                .snore(1, m.cycle(3f));
    }
}
