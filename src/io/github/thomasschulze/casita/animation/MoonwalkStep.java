// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The moonwalk's step through one glide back: one foot stands planted on its toe while the other slides flat
 * backwards past it, and on every beat the two swap, the slid foot popping up onto its toe as the other's heel snaps
 * down. The house glides back by {@link #LENGTH} a beat, just as fast as the planted foot falls behind, so that foot
 * stays put on the floor. Each foot steps about its own hip, so the feet never cross, and at either end of the glide
 * they fall in under their hips. Lengths are in house widths, time in beats from the glide's start. Immutable.
 */
final class MoonwalkStep {
    /** How far the house glides back on each step, one step a beat. */
    static final float LENGTH = 0.1f;
    /** How long the heels take to swap, and how long the feet take to fall into the step at the start and end of a glide. */
    static final float SWAP_BEATS = 0.2f;

    private final float beats;
    private final float facing;

    /**
     * The step through a glide of {@code beats}, the house facing {@code facing}: 1 to the right, -1 to the left; it
     * glides the other way.
     */
    MoonwalkStep(float beats, float facing) {
        if (!(beats > 0)) throw new IllegalArgumentException("a glide needs beats, got " + beats);
        if (Math.abs(facing) != 1) throw new IllegalArgumentException("facing must be 1 or -1, was " + facing);
        this.beats = beats;
        this.facing = facing;
    }

    /** How far the house has glided {@code intoBeats} into the glide, signed: backwards, against the way it faces. */
    float glidedAt(float intoBeats) { return -facing * LENGTH * intoBeats; }

    /** How far the house glides over the whole glide, signed as {@link #glidedAt}. */
    float glideDistance() { return glidedAt(beats); }

    /**
     * Where the foot on {@code side} (-1 left, 1 right) steps {@code intoBeats} into the glide, from its own hip: the
     * planted foot, up on its toe, moves forward from half a step behind to half a step ahead as the house glides back
     * over it, while the sliding foot goes flat the other way.
     */
    Stride strideAt(int side, float intoBeats) {
        boolean planted = planted(side, intoBeats);
        float intoBeat = Easing.fraction(intoBeats);
        float along = planted ? intoBeat - 0.5f : 0.5f - intoBeat;
        float swap = Easing.smooth(intoBeat / SWAP_BEATS);
        float lift = planted ? swap : intoBeats < 1 ? 0 : 1 - swap;
        return new Stride(facing * LENGTH * along * settled(intoBeats), lift * Easing.smooth((beats - intoBeats) / SWAP_BEATS));
    }

    /** How far the house dips, 0 to 1, as the heels swap at the start of each beat. */
    float dipAt(float intoBeats) { return Easing.bump(Easing.fraction(intoBeats) / SWAP_BEATS); }

    /** Whether the foot on {@code side} is the planted one: the foot behind on the first beat, then every other beat. */
    private boolean planted(int side, float intoBeats) {
        boolean behind = side == (facing < 0 ? 1 : -1);
        boolean evenBeat = ((int) Math.floor(intoBeats) & 1) == 0;
        return behind == evenBeat;
    }

    /** 1 through the glide, falling in and out over {@link #SWAP_BEATS} at either end, so the feet start and end under their hips. */
    private float settled(float intoBeats) {
        return Math.min(Easing.smooth(intoBeats / SWAP_BEATS), Easing.smooth((beats - intoBeats) / SWAP_BEATS));
    }
}
