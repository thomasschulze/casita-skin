// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

/**
 * The wake-up hop: the house crouches, jumps with a stretch, lands with a squash and settles, in 450 ms. Offsets are
 * in house widths; negative y is up. A lower hop, such as the house perking up (see {@link PerkUp}), runs the same
 * curve with its squash and lift scaled down.
 */
final class Hop {
    static final long DURATION_MS = 450;
    /** The wake-up hop's strength. */
    private static final float FULL_STRENGTH = 1;
    private long startedAt = Long.MIN_VALUE;

    void start(long nowMillis) { startedAt = nowMillis; }

    /** Applies the full hop at {@code nowMillis} on top of the pose. */
    void apply(long nowMillis, Pose.Builder pose) {
        if (startedAt != Long.MIN_VALUE) shape(nowMillis - startedAt, pose);
    }

    /** Applies the full hop {@code intoMillis} after it started on top of the pose; nothing before or after it. */
    static void shape(long intoMillis, Pose.Builder pose) {
        shape(intoMillis, FULL_STRENGTH, pose);
    }

    /**
     * Applies a hop {@code strength} times as strong as the wake-up hop, {@code intoMillis} after it started, on top
     * of the pose: its lift, squash and stretch scaled alike. Nothing before or after it, and nothing at a strength of
     * 0 or less.
     *
     * @param strength 0 (no hop) to 1 (the full wake-up hop)
     */
    static void shape(long intoMillis, float strength, Pose.Builder pose) {
        if (!during(intoMillis) || !(strength > 0)) return;
        float p = progress(intoMillis);
        float squash = squash(p);
        pose.stretch(Easing.mix(1, widthFactor(squash), strength), Easing.mix(1, heightFactor(squash), strength));
        pose.offset(pose.offsetX(), pose.offsetY() - lift(p) * Easing.clamp01(strength));
    }

    private static boolean during(long intoMillis) {
        return intoMillis >= 0 && intoMillis < DURATION_MS;
    }

    private static float progress(long intoMillis) {
        return intoMillis / (float) DURATION_MS;
    }

    /** The squash at {@code p} of the way through: negative is squashed flat, positive stretched tall. */
    private static float squash(float p) {
        if (p < 0.2f) return -0.12f * Easing.bump(p / 0.4f);
        if (p < 0.65f) return 0.08f * Easing.bump((p - 0.2f) / 0.45f);
        return -0.10f * Easing.bump((p - 0.65f) / 0.35f);
    }

    /** How much wider a {@code squash} makes the house: squashed flat it bulges, stretched tall it slims. */
    private static float widthFactor(float squash) { return 1 - squash * 0.6f; }

    /** How much taller a {@code squash} makes the house. */
    private static float heightFactor(float squash) { return 1 + squash; }

    /** How high the house is in the air at {@code p} of the way through, in house widths. */
    private static float lift(float p) {
        if (p < 0.2f || p >= 0.65f) return 0;
        return 0.14f * Easing.bump((p - 0.2f) / 0.45f);
    }
}
