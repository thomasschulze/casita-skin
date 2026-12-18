// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * A short nod on emphasis: when the spoken level rises past a threshold, the house lifts a hair, as if drawing
 * breath, then dips and squashes a little. Hysteresis and a cooldown keep it from nodding on every syllable.
 */
final class Nod {
    static final float RISE_THRESHOLD = 0.45f;
    static final float REARM_THRESHOLD = 0.25f;
    static final long DURATION_MS = 320;
    /** The lift before the dip: how long it takes, and how high it goes as a share of the dip's depth. */
    static final long LIFT_MS = 80;
    static final float LIFT = 0.3f;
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
        return into >= DURATION_MS ? 0 : Easing.bump((into - LIFT_MS) / (float) (DURATION_MS - LIFT_MS));
    }
}
