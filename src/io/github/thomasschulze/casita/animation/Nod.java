// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * A short nod on emphasis: when the spoken level rises past a threshold, the house lifts a hair, as if drawing
 * breath, then dips and squashes a little, its top bending into the nod and its eyes going down with it. Hysteresis and a
 * cooldown keep it from nodding on every syllable. It is laid over the eased pose, face and body apart, as the body
 * stays still while body motion is off, and runs to its end even if the house stops speaking. Offsets are in house
 * widths; positive y is down.
 */
final class Nod {
    static final float RISE_THRESHOLD = 0.45f;
    static final float REARM_THRESHOLD = 0.25f;
    static final long DURATION_MS = 320;
    /** The lift before the dip: how long it takes, and how high it goes as a share of the dip's depth. */
    static final long LIFT_MS = 80;
    static final float LIFT = 0.2f;
    /** How far the nod bends the body at its deepest, in degrees at the roof's tip. */
    static final float BEND = 2.9f;
    /** How far it dips and how much lower it squashes the house at its deepest. */
    static final float DIP = 0.025f, SQUASH = 0.032f;
    /** How far down the eyes look at its deepest. */
    static final float LOOK_DOWN = 0.225f;
    static final long COOLDOWN_MS = 420;
    private boolean armed = true;
    private boolean nodded;
    private long startedAt;

    /** Feeds the eased level; starts a nod on a rising edge. */
    void listen(float level, long nowMillis) {
        if (armed && level >= RISE_THRESHOLD && (!nodded || nowMillis - startedAt >= COOLDOWN_MS)) {
            nodded = true;
            startedAt = nowMillis;
            armed = false;
        } else if (level <= REARM_THRESHOLD) {
            armed = true;
        }
    }

    /** How deep the nod is now: 1 at the bottom of the dip, negative (down to -{@link #LIFT}) in the lift before it. */
    float depth(long nowMillis) {
        if (!nodded) return 0;
        long into = nowMillis - startedAt;
        if (into < LIFT_MS) return -LIFT * Easing.bump(into / (float) LIFT_MS);
        float dip = (into - LIFT_MS) / (float) (DURATION_MS - LIFT_MS);
        // Down as fast as an emphasis is, back up slowing into its rest.
        return dip < 0.5f ? Easing.bump(dip) : 1 - Easing.smooth(2 * dip - 1);
    }

    /** Lays the eyes' part of the nod over the pose; nothing while the house does not nod. */
    void applyToFace(long nowMillis, Pose.Builder pose) {
        pose.look(pose.lookX(), pose.lookY() + LOOK_DOWN * depth(nowMillis));
    }

    /** Lays the bend, the dip and the squash over the pose; nothing while the house does not nod. */
    void applyToBody(long nowMillis, Pose.Builder pose) {
        float depth = depth(nowMillis);
        pose.bend(pose.bend() + BEND * depth);
        pose.offset(pose.offsetX(), pose.offsetY() + DIP * depth);
        pose.scale(pose.scaleX(), pose.scaleY() - SQUASH * depth);
    }
}
