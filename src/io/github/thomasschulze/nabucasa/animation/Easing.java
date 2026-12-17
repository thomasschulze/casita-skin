// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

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
        return approachKeeping(current, target, keep(ratePerFrame, dtSeconds));
    }

    /**
     * The share of the distance to its target a value keeps after {@code dtSeconds} at {@code ratePerFrame}, for
     * {@link #approachKeeping}: worked out once, it moves several values by the same step.
     */
    static float keep(float ratePerFrame, float dtSeconds) {
        return (float) Math.pow(1 - clamp01(ratePerFrame), dtSeconds / REFERENCE_FRAME_SECONDS);
    }

    /** Moves {@code current} toward {@code target}, keeping {@code keep} of the distance, as {@link #keep} gives it. */
    static float approachKeeping(float current, float target, float keep) {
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

    /** 0 below 0, 1 above 1 and an S-curve between, with no jump in speed at either end. */
    static float smooth(float progress) {
        float t = clamp01(progress);
        return t * t * (3 - 2 * t);
    }

    /**
     * How far an act's effect is in at {@code ms} of {@code durationMs}: it eases in over {@code inMs}, holds at 1 and
     * eases out over the last {@code outMs}, so it starts and ends at rest.
     */
    static float window(long ms, long durationMs, long inMs, long outMs) {
        return Math.min(smooth(ms / (float) inMs), smooth((durationMs - ms) / (float) outMs));
    }

    /**
     * A shake that dies away after something happened: a wave of {@code amplitude} and {@code periodSeconds} that
     * fades out over {@code decayMs}, starting {@code afterMs} after the event; 0 before it.
     */
    static float settle(long afterMs, float amplitude, float periodSeconds, long decayMs) {
        if (afterMs <= 0) return 0;
        return amplitude * wave(afterMs / 1000f, periodSeconds) * (1 - smooth(afterMs / (float) decayMs));
    }

    /** {@code from} moved toward {@code to} by {@code amount}, 0 to 1. */
    public static float mix(float from, float to, float amount) {
        return from + (to - from) * clamp01(amount);
    }

    /**
     * A number from 0 to just under 1 that looks random but is always the same for the same {@code n} and
     * {@code salt}, so things read off a clock need no state. A different salt gives a different pattern.
     */
    public static float noise(int n, int salt) {
        int h = n * 0x9E3779B1 + salt * 0x85EBCA77;
        h ^= h >>> 16;
        h *= 0x7FEB352D;
        h ^= h >>> 15;
        h *= 0x846CA68B;
        h ^= h >>> 16;
        return (h >>> 8) / (float) (1 << 24);
    }

    /** A sine wave from -1 to 1 with the given period. */
    public static float wave(float seconds, float periodSeconds) {
        return (float) Math.sin(2 * Math.PI * seconds / periodSeconds);
    }
}
