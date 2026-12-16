// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/**
 * A short nod on emphasis: when the spoken level rises past a threshold, the house dips and squashes a little.
 * Hysteresis and a cooldown keep it from nodding on every syllable.
 */
final class Nod {
    static final float RISE_THRESHOLD = 0.45f;
    static final float REARM_THRESHOLD = 0.25f;
    static final long DURATION_MS = 320;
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

    /** How deep the nod is now, 0 to 1. */
    float depth(long nowMillis) {
        if (!nodded) return 0;
        long into = nowMillis - startedAt;
        return into >= DURATION_MS ? 0 : Easing.bump(into / (float) DURATION_MS);
    }
}
