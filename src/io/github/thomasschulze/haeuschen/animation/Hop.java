// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/**
 * The wake-up hop: the house crouches, jumps with a stretch, lands with a squash and settles, in 450 ms. Offsets are
 * in house widths; negative y is up.
 */
final class Hop {
    static final long DURATION_MS = 450;
    private long startedAt = Long.MIN_VALUE;

    void start(long nowMillis) { startedAt = nowMillis; }

    boolean running(long nowMillis) {
        return startedAt != Long.MIN_VALUE && nowMillis - startedAt < DURATION_MS;
    }

    /** Applies the hop at {@code nowMillis} on top of the pose. */
    void apply(long nowMillis, Pose.Builder pose) {
        if (running(nowMillis)) shape(nowMillis - startedAt, pose);
    }

    /** Applies the hop {@code intoMillis} after it started on top of the pose; nothing before or after it. */
    static void shape(long intoMillis, Pose.Builder pose) {
        if (intoMillis < 0 || intoMillis >= DURATION_MS) return;
        float p = intoMillis / (float) DURATION_MS;
        float squash;
        float lift = 0;
        if (p < 0.2f) {
            squash = -0.12f * Easing.bump(p / 0.4f);
        } else if (p < 0.65f) {
            float air = (p - 0.2f) / 0.45f;
            lift = 0.14f * Easing.bump(air);
            squash = 0.08f * Easing.bump(air);
        } else {
            squash = -0.10f * Easing.bump((p - 0.65f) / 0.35f);
        }
        pose.scale(pose.scaleX() * (1 - squash * 0.6f), pose.scaleY() * (1 + squash));
        pose.offset(pose.offsetX(), pose.offsetY() - lift);
    }
}
