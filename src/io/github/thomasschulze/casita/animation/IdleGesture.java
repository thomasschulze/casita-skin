// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Awake and content: breathes, smiles, bends a little from side to side over a long, uneven sway and lets its eyes
 * wander a little, resting on one spot and darting to the next, now and then with a blink.
 */
final class IdleGesture implements Gesture {
    /** Where the eyes wander, and the blinks that come with their large darts. */
    static final Glance GLANCE = new Glance(0.22f, 0.08f, Salt.IDLE_GLANCE);
    /** How far the body bends at most, in degrees, and the sway's period, in seconds: no whole multiple of the breath's. */
    static final float SWAY_BEND = 2.5f, SWAY_SECONDS = 15.5345f;

    @Override public void shape(Moment m, Pose.Builder out) {
        float breath = Easing.wave(m.seconds, 3.2f);
        out.scale(1 - 0.006f * breath, 1 + 0.015f * breath)
                .bend(SWAY_BEND * Easing.wave(m.seconds, SWAY_SECONDS))
                .look(GLANCE.x(m.seconds), GLANCE.y(m.seconds))
                .mouth(MouthShape.SMILE);
    }

    @Override public float blinkOpenness(Moment m) { return GLANCE.openness(m.seconds); }
}
