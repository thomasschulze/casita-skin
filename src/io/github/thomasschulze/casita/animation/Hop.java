// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The wake-up hop: the house crouches, jumps with a stretch, lands with a squash and settles, in 450 ms. Offsets are
 * in house widths; negative y is up. A lower hop, such as the house perking up (see {@link PerkUp}), runs the same
 * curve with its squash and lift scaled down.
 *
 * <p>The house squashes like something soft, keeping its area, and stretches where it moves fast: the crouch springs
 * straight into the stretch at take-off, the stretch melts away toward the slow top of the jump, builds again on the
 * way down and turns into the squash the moment the house lands.
 */
final class Hop {
    static final long DURATION_MS = 450;
    /** Where the house leaves the floor and lands again, as shares of the hop. */
    static final float TAKE_OFF = 0.2f, TOUCH_DOWN = 0.65f;
    /** The top of the jump, where the house is slowest. */
    static final float APEX = (TAKE_OFF + TOUCH_DOWN) / 2;
    /**
     * The squash's keys, as shares of the hop: at rest, crouched at take-off, sprung tall just after it, natural at the
     * top, tall again as it touches down, squashed just after, and at rest.
     */
    private static final float[] SQUASH_AT = {0, TAKE_OFF, 0.3f, APEX, TOUCH_DOWN, 0.73f, 1};
    private static final float[] SQUASH = {0, -0.12f, 0.08f, 0, 0.08f, -0.10f, 0};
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
        pose.squashOrStretch(strength * squash(p));
        pose.offset(pose.offsetX(), pose.offsetY() - lift(p) * Easing.clamp01(strength));
    }

    private static boolean during(long intoMillis) {
        return intoMillis >= 0 && intoMillis < DURATION_MS;
    }

    private static float progress(long intoMillis) {
        return intoMillis / (float) DURATION_MS;
    }

    /**
     * The squash at {@code p} of the way through, as {@link Pose.Builder#squashOrStretch} takes it: negative is
     * squashed flat, positive stretched tall. It eases from one key to the next, so it never jumps.
     */
    static float squash(float p) {
        int next = 1;
        while (next < SQUASH_AT.length - 1 && SQUASH_AT[next] < p) next++;
        float share = (p - SQUASH_AT[next - 1]) / (SQUASH_AT[next] - SQUASH_AT[next - 1]);
        return Easing.mix(SQUASH[next - 1], SQUASH[next], Easing.smooth(share));
    }

    /** How high the house is in the air at {@code p} of the way through, in house widths. */
    private static float lift(float p) {
        if (p < TAKE_OFF || p >= TOUCH_DOWN) return 0;
        return 0.14f * Easing.bump((p - TAKE_OFF) / (TOUCH_DOWN - TAKE_OFF));
    }
}
