// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Awake and content: breathes, smiles and lets its eyes wander a little, resting on one spot and darting to the next,
 * now and then with a blink.
 */
final class IdleGesture implements Gesture {
    /** Where the eyes wander, and the blinks that come with their large darts. */
    static final Glance GLANCE = new Glance(0.22f, 0.08f, 0x1D1E);

    @Override public void shape(Moment m, Pose.Builder out) {
        float breath = Easing.wave(m.seconds, 3.2f);
        out.scale(1 - 0.006f * breath, 1 + 0.015f * breath)
                .look(GLANCE.x(m.seconds), GLANCE.y(m.seconds))
                .mouth(MouthShape.SMILE);
    }

    @Override public float blinkOpenness(Moment m) { return GLANCE.openness(m.seconds); }
}
