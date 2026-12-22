// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The moonwalk's step through one glide back: one foot stands planted, its heel up and its toes on the floor, while the
 * other slides flat backwards past it, and on every beat the two swap, the slid foot's heel coming up as the other's
 * goes down, its shoe giving a little as it lands. The house eases into the glide and out of it over
 * {@link #EASE_BEATS}, and between glides back by {@link #LENGTH} a beat, a little faster to make up for the easing. A planted foot stands under its hip in the middle of
 * its beat and does not move on the floor at all; the sliding foot glides from one such footprint to its next, starting
 * and ending softly. Each foot steps about its own hip, so the feet never cross, and at either end of the glide they stand
 * flat under their hips. Lengths are in house widths, time in beats from the glide's start, the feet's ways in steps
 * backwards from where the glide begins. Immutable.
 */
final class MoonwalkStep {
    /** How far the house glides back on each step, one step a beat. */
    static final float LENGTH = 0.1f;
    /** How long the heels take to swap, around each beat. */
    static final float SWAP_BEATS = 0.4f;
    /** How long the house takes to ease into the glide and out of it. */
    static final float EASE_BEATS = 0.4f;
    /** How far a shoe gives as its heel comes down, as {@link Foot#squash()}: most as the heel lands, half way through the swap. */
    static final float GIVE = 0.06f;
    /** How long the first planted foot takes to step back to its footprint, its heel coming up meanwhile. */
    private static final float FIRST_STEP_BEATS = 0.3f;
    /** How long the last planted foot takes to slide in under its hip, after its heel has started down. */
    private static final float LAST_SLIDE_BEATS = 0.36f;

    private final float beats;
    private final float facing;
    private final float ease;
    /** How many steps a beat the house glides between its easing. */
    private final float speed;
    /** The last beat that starts in the glide, counted from 0. */
    private final int last;

    /**
     * The step through a glide of {@code beats}, the house facing {@code facing}: 1 to the right, -1 to the left; it
     * glides the other way.
     */
    MoonwalkStep(float beats, float facing) {
        if (!(beats > 0)) throw new IllegalArgumentException("a glide needs beats, got " + beats);
        if (Math.abs(facing) != 1) throw new IllegalArgumentException("facing must be 1 or -1, was " + facing);
        this.beats = beats;
        this.facing = facing;
        ease = Math.min(EASE_BEATS, beats / 2);
        speed = beats / (beats - ease);
        last = (int) Math.ceil(beats) - 1;
    }

    /** How far the house has glided {@code intoBeats} into the glide, signed: backwards, against the way it faces. */
    float glidedAt(float intoBeats) { return -facing * LENGTH * houseAt(intoBeats); }

    /** How far the house glides over the whole glide, signed as {@link #glidedAt}. */
    float glideDistance() { return glidedAt(beats); }

    /** Where the foot on {@code side} (-1 left, 1 right) steps {@code intoBeats} into the glide, from its own hip. */
    Stride strideAt(int side, float intoBeats) {
        return new Stride(facing * LENGTH * (houseAt(intoBeats) - footAt(side, intoBeats)), heelAt(side, intoBeats), 0, giveAt(side, intoBeats));
    }

    /** How far the house dips, 0 to 1, as the heels swap around each beat. */
    float dipAt(float intoBeats) {
        float dip = 0;
        for (int beat = 1; beat <= last; beat++) dip += Easing.bump((intoBeats - beat) / SWAP_BEATS + 0.5f);
        return dip;
    }

    /**
     * How far the shoe on {@code side} gives, as {@link Foot#squash()}: at each swap the foot planted on the beat before
     * puts its heel down, which lands half way through the swap; its shoe gives most then and springs back as the swap
     * ends. A swap that would end after the glide gives nothing, so the glide ends with its shoes their own shape.
     */
    private float giveAt(int side, float intoBeats) {
        float give = 0;
        for (int beat = 0; beat < last; beat++) {
            if (planted(side, beat) && beat + 1 + SWAP_BEATS <= beats) give += Easing.bump(heelDown(beat, intoBeats) - 0.5f);
        }
        return -GIVE * give;
    }

    /** How many steps back the house is: at the speed of a step a beat while it glides, easing in and out at either end. */
    private float houseAt(float intoBeats) {
        float t = Math.max(0, Math.min(beats, intoBeats));
        return speed * ease * (eased(t / ease) - eased((t - (beats - ease)) / ease));
    }

    /** The way covered by something that speeds up softly from rest to 1 over 1, {@code p} into it: what speeds up as {@link Easing#smooth}. */
    private static float eased(float p) {
        if (p <= 0) return 0;
        return p < 1 ? p * p * p - p * p * p * p / 2 : p - 0.5f;
    }

    /**
     * How many steps back the foot on {@code side} is: on each beat it is planted it stands where its hip is in the middle
     * of that beat, and it slides there over the beat before, on the first beat stepping back as its heel comes up; as the
     * glide ends it slides in under its hip.
     */
    private float footAt(int side, float intoBeats) {
        float at = 0, from = 0;
        for (int beat = 0; beat <= last; beat++) {
            if (!planted(side, beat)) continue;
            float print = houseAt(Math.min(beat + 0.5f, beats));
            float start = beat == 0 ? 0 : beat - 1, end = beat == 0 ? FIRST_STEP_BEATS : beat;
            at += (print - from) * Easing.smooth((intoBeats - start) / (end - start));
            from = print;
        }
        float closing = planted(side, last) ? beats - LAST_SLIDE_BEATS : last;
        return at + (houseAt(beats) - from) * Easing.smooth((intoBeats - closing) / (beats - closing));
    }

    /** How far the heel on {@code side} is up: through each beat it is planted, rising and falling over the swaps around it. */
    private float heelAt(int side, float intoBeats) {
        float lift = 0;
        for (int beat = 0; beat <= last; beat++) {
            if (!planted(side, beat)) continue;
            float up = beat == 0 ? intoBeats / SWAP_BEATS : (intoBeats - beat) / SWAP_BEATS + 0.5f;
            float down = beat == last ? (intoBeats - beats) / SWAP_BEATS + 1 : heelDown(beat, intoBeats);
            lift += Easing.smooth(up) - Easing.smooth(down);
        }
        return Easing.clamp01(lift);
    }

    /**
     * How far the heel of the foot planted on {@code beat} has come down at the swap that ends it, 0 to 1 over the swap's
     * second half and past either end: it lands half way through the swap.
     */
    private static float heelDown(int beat, float intoBeats) { return (intoBeats - beat - 1) / SWAP_BEATS + 0.5f; }

    /** Whether the foot on {@code side} is the planted one on {@code beat}: the foot behind on the first beat, then every other beat. */
    private boolean planted(int side, int beat) {
        boolean behind = side == (facing < 0 ? 1 : -1);
        return behind == ((beat & 1) == 0);
    }
}
