// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

/**
 * The wake-up hop: the house crouches, jumps with a stretch, lands with a squash and settles, in 450 ms. Offsets are
 * in house widths; negative y is up.
 */
final class Hop {
    static final long DURATION_MS = 450;
    private long startedAt = Long.MIN_VALUE;

    void start(long nowMillis) { startedAt = nowMillis; }

    /** Applies the hop at {@code nowMillis} on top of the pose. */
    void apply(long nowMillis, Pose.Builder pose) {
        if (startedAt != Long.MIN_VALUE) shape(nowMillis - startedAt, pose);
    }

    /** Applies the hop {@code intoMillis} after it started on top of the pose; nothing before or after it. */
    static void shape(long intoMillis, Pose.Builder pose) {
        if (!during(intoMillis)) return;
        float p = progress(intoMillis);
        float squash = squash(p);
        pose.scale(pose.scaleX() * widthFactor(squash), pose.scaleY() * heightFactor(squash));
        pose.offset(pose.offsetX(), pose.offsetY() - lift(p));
    }

    /** How much wider the hop makes the house {@code intoMillis} after it started: 1 before and after it. */
    static float scaleXFactorAt(long intoMillis) {
        return during(intoMillis) ? widthFactor(squash(progress(intoMillis))) : 1;
    }

    /** How much taller the hop makes the house {@code intoMillis} after it started: 1 before and after it. */
    static float scaleYFactorAt(long intoMillis) {
        return during(intoMillis) ? heightFactor(squash(progress(intoMillis))) : 1;
    }

    /**
     * How far the hop moves a house at rest {@code intoMillis} after it started, negative up: 0 before and after it.
     * Written as {@code 0 - lift}, as {@link #shape} gives it to a house at rest, so no lift gives 0 and not -0.
     */
    static float offsetYAt(long intoMillis) {
        return during(intoMillis) ? 0 - lift(progress(intoMillis)) : 0;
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
