// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** Frame-rate independent easing and the small numeric helpers the animation and drawing share. */
public final class Easing {
    /** The frame length the per-frame rates refer to: 60 frames a second. */
    static final float REFERENCE_FRAME_SECONDS = 1f / 60f;
    /** Penner's s for {@link #backOut}: the overshoot that passes the target by 10 %. */
    private static final float BACK_OVERSHOOT = 1.70158f;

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

    /** 0 to 1 and back to 0 over {@code progress} 0 to 1, smooth at both ends, and exactly 0 outside them. */
    public static float bump(float progress) {
        return progress <= 0 || progress >= 1 ? 0 : (float) Math.sin(Math.PI * progress);
    }

    /** {@code from} taken {@code by} at the most toward {@code to}. */
    static float toward(float from, float to, float by) { return from < to ? Math.min(to, from + by) : Math.max(to, from - by); }

    /** The highest of the {@link #bump}s, each {@code lengthMs} long, that start at {@code atMs}, at {@code ms}. */
    static float bumps(long ms, long[] atMs, long lengthMs) {
        float highest = 0;
        for (long at : atMs) highest = Math.max(highest, bump((ms - at) / (float) lengthMs));
        return highest;
    }

    /**
     * The height of a jump over {@code progress} 0 to 1: 0 at both ends, 1 at the top, on the parabola gravity gives. It
     * leaves and lands at full speed and hangs longer at the top than {@link #bump}, which is for what eases, not flies.
     */
    public static float arc(float progress) {
        float t = clamp01(progress);
        return 4 * t * (1 - t);
    }

    /** The part of {@code value} after the decimal point, 0 to just under 1, also for negative values. */
    public static float fraction(float value) {
        return value - (float) Math.floor(value);
    }

    /** 0 below 0, 1 above 1 and an S-curve between, with no jump in speed at either end. */
    public static float smooth(float progress) {
        float t = clamp01(progress);
        return t * t * (3 - 2 * t);
    }

    /**
     * The value at {@code position} on a curve given as keys: {@code values[i]} at {@code at[i]}, {@code at} rising. It
     * eases from one key to the next with {@link #smooth}, so it never jumps and rests a moment on every key; before
     * the first key and after the last it holds their values.
     */
    static float keyed(float[] at, float[] values, float position) {
        int next = 1;
        while (next < at.length - 1 && at[next] < position) next++;
        float share = (position - at[next - 1]) / (at[next] - at[next - 1]);
        return mix(values[next - 1], values[next], smooth(share));
    }

    /**
     * 0 to 1 over {@code progress} 0 to 1, passing the target by a tenth at about 0.58 and coming back to rest on it:
     * an arrival that overshoots and settles, as follow-through has it. Robert Penner's back ease, out, with his
     * s = 1.70158; held at 0 before and at 1 after.
     */
    static float backOut(float progress) {
        float t = clamp01(progress) - 1;
        return t * t * ((BACK_OVERSHOOT + 1) * t + BACK_OVERSHOOT) + 1;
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
     * fades out over {@code decayMs}. It starts at the event, {@code afterMs} is the time since then; 0 before it.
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
     * {@code salt}, so things read off a clock need no state. Each {@link Salt} gives a different pattern.
     */
    public static float noise(int n, Salt salt) { return noise(n, salt, 0); }

    /** As {@link #noise(int, Salt)}, with the {@code k}th number of {@code salt}, counted from 0. */
    public static float noise(int n, Salt salt, int k) { return noise(n, salt, k, 0); }

    /** As {@link #noise(int, Salt, int)}, with the {@code k}th number in one {@code row} of {@code salt}, counted from 0. */
    public static float noise(int n, Salt salt, int k, int row) { return hashed(n, salt.number(k, row)); }

    /**
     * The {@code k}th number of {@code salt} drifting with {@code position}: the {@link #noise(int, Salt, int)} of each
     * whole number there, and a smooth way from one to the next between them. 0 to just under 1.
     */
    static float smoothNoise(float position, Salt salt, int k) {
        int n = (int) Math.floor(position);
        return smoothNoise(n, position - n, salt, k);
    }

    /** The {@code k}th number of {@code salt} {@code share} of the way from its {@code n}th to the next, for a position too large to keep its share as one float. */
    public static float smoothNoise(int n, float share, Salt salt, int k) { return mix(noise(n, salt, k), noise(n + 1, salt, k), smooth(share)); }

    private static float hashed(int n, int salt) {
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
