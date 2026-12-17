// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

/** Awake and content: breathes, smiles and lets its eyes wander a little. */
final class IdleGesture implements Gesture {
    @Override public void shape(Moment m, Pose.Builder out) {
        float breath = Easing.wave(m.seconds, 3.2f);
        out.scale(1 - 0.006f * breath, 1 + 0.015f * breath)
                .look(0.18f * Easing.wave(m.seconds, 7f), 0)
                .mouth(MouthShape.SMILE);
    }
}
