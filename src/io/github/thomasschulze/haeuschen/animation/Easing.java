// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/** Frame-rate independent easing and the small numeric helpers the animation and drawing share. */
public final class Easing {
    /** The frame length the per-frame rates refer to: 60 frames a second. */
    static final float REFERENCE_FRAME_SECONDS = 1f / 60f;

    private Easing() {}

    /**
     * Moves {@code current} toward {@code target} by {@code ratePerFrame} of the distance for every 1/60 second in
     * {@code dtSeconds}, so 30 and 60 frames a second end up at the same place.
     */
    static float approach(float current, float target, float ratePerFrame, float dtSeconds) {
        float keep = (float) Math.pow(1 - clamp01(ratePerFrame), dtSeconds / REFERENCE_FRAME_SECONDS);
        return target + (current - target) * keep;
    }

    /** {@code value} limited to 0 to 1. */
    public static float clamp01(float value) {
        return value < 0 ? 0 : value > 1 ? 1 : value;
    }

    /** 0 to 1 and back to 0 over {@code progress} 0 to 1, smooth at both ends. */
    public static float bump(float progress) {
        return (float) Math.sin(Math.PI * clamp01(progress));
    }

    /** The part of {@code value} after the decimal point, 0 to just under 1, also for negative values. */
    public static float fraction(float value) {
        return value - (float) Math.floor(value);
    }

    /** A sine wave from -1 to 1 with the given period. */
    public static float wave(float seconds, float periodSeconds) {
        return (float) Math.sin(2 * Math.PI * seconds / periodSeconds);
    }
}
