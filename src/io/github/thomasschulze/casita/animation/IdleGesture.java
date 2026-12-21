// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Awake and content: breathes, smiles, bends a little from side to side over a long sway and lets its eyes
 * wander a little, resting on one spot and darting to the next, now and then with a blink. When they look far to one
 * side, it leans a little after them, unless an act plays, which has the eyes look elsewhere.
 */
final class IdleGesture implements Gesture {
    /** How far to either side the eyes wander. */
    static final float LOOK_REACH = 0.22f;
    /** Where the eyes wander, and the blinks that come with their large darts. */
    static final Glance GLANCE = new Glance(LOOK_REACH, 0.08f, Salt.IDLE_GLANCE);
    /** How far the body bends at most, in degrees. */
    static final float SWAY_BEND = 2.5f;
    /** How far the body leans at most after the eyes, in degrees, once they look far to one side. */
    static final float LEAN_TILT = 1.5f;
    /** The body sets off only when the longest dart is over: eyes first, then the body, as living things look round. */
    private static final float LEAN_AFTER_SECONDS = Glance.MAX_DART_SECONDS;
    /** The breath, 3 to 4 s long as at rest, and the sway; its period is no whole multiple of the breath's. */
    static final Loop BREATH = new Loop(3.5f, Salt.IDLE_BREATH), SWAY = new Loop(15.5345f, Salt.IDLE_SWAY);

    @Override public void shape(Moment m, Pose.Builder out) {
        float breath = BREATH.at(m.seconds);
        float lean = m.acting ? 0 : LEAN_TILT * GLANCE.farX(m.seconds - LEAN_AFTER_SECONDS);
        out.scale(1 - 0.006f * breath, 1 + 0.015f * breath)
                .tilt(lean)
                .bend(SWAY_BEND * SWAY.at(m.seconds))
                .look(GLANCE.x(m.seconds), GLANCE.y(m.seconds))
                .mouth(MouthShape.SMILE);
    }

    @Override public float blinkOpenness(Moment m) { return GLANCE.openness(m.seconds); }
}
