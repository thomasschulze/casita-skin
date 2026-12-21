// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Awake and content: breathes, smiles, bends a little from side to side over a long sway and lets its eyes
 * wander a little, resting on one spot and darting to the next, now and then with a blink.
 */
final class IdleGesture implements Gesture {
    /** Where the eyes wander, and the blinks that come with their large darts. */
    static final Glance GLANCE = new Glance(0.22f, 0.08f, Salt.IDLE_GLANCE);
    /** How far the body bends at most, in degrees. */
    static final float SWAY_BEND = 2.5f;
    /** The breath, 3 to 4 s long as at rest, and the sway; its period is no whole multiple of the breath's. */
    static final Loop BREATH = new Loop(3.5f, Salt.IDLE_BREATH), SWAY = new Loop(15.5345f, Salt.IDLE_SWAY);

    @Override public void shape(Moment m, Pose.Builder out) {
        float breath = BREATH.at(m.seconds);
        out.scale(1 - 0.006f * breath, 1 + 0.015f * breath)
                .bend(SWAY_BEND * SWAY.at(m.seconds))
                .look(GLANCE.x(m.seconds), GLANCE.y(m.seconds))
                .mouth(MouthShape.SMILE);
    }

    @Override public float blinkOpenness(Moment m) { return GLANCE.openness(m.seconds); }
}
