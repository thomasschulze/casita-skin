// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The moonwalk's step while the house glides back: one foot stands planted on its toe while the other slides flat
 * backwards past it, and on every beat the two swap, the slid foot popping up onto its toe as the other's heel snaps
 * down. The house glides back by one step length a beat, just as fast as the planted foot falls behind, so that foot
 * stays put on the floor. Each foot steps about its own hip, so the feet never cross. Lengths are in house widths,
 * time in beats; facing is 1 to the right and -1 to the left. Immutable.
 */
final class MoonwalkStep {
    /** How long the heels take to swap, and how long the feet take to fall into the step at the start and end of a glide. */
    static final float SWAP_BEATS = 0.2f;

    private final float stepLength;

    /** A step that glides back {@code stepLength} house widths a beat. */
    MoonwalkStep(float stepLength) {
        if (!(stepLength > 0)) throw new IllegalArgumentException("stepLength must be positive, was " + stepLength);
        this.stepLength = stepLength;
    }

    /** How far the house has glided {@code beats} into a glide while it faces {@code facing}: backwards, against it. */
    float glided(float beats, float facing) { return -facing * stepLength * beats; }

    /**
     * Where the foot on {@code side} (-1 left, 1 right) stands from its hip, {@code beats} into a glide of
     * {@code glideBeats}: the planted foot moves forward from half a step behind to half a step ahead as the house
     * glides back over it, while the sliding foot goes the other way.
     */
    float footShift(int side, float beats, float glideBeats, float facing) {
        float intoBeat = Easing.fraction(beats);
        float along = planted(side, beats, facing) ? intoBeat - 0.5f : 0.5f - intoBeat;
        return facing * stepLength * along * settled(beats, glideBeats);
    }

    /** How far the heel of the foot on {@code side} is up {@code beats} into a glide of {@code glideBeats}. */
    float heelLift(int side, float beats, float glideBeats, float facing) {
        float swap = Easing.smooth(Easing.fraction(beats) / SWAP_BEATS);
        boolean firstBeat = beats < 1;
        float lift = planted(side, beats, facing) ? swap : firstBeat ? 0 : 1 - swap;
        return lift * Easing.smooth((glideBeats - beats) / SWAP_BEATS);
    }

    /** How far the house dips, 0 to 1, as the heels swap at the start of each beat. */
    float dip(float beats) { return Easing.bump(Easing.fraction(beats) / SWAP_BEATS); }

    /** Whether the foot on {@code side} is the planted one: the foot behind on the first beat, then every other beat. */
    private static boolean planted(int side, float beats, float facing) {
        boolean behind = side == (facing < 0 ? 1 : -1);
        boolean evenBeat = ((int) Math.floor(beats) & 1) == 0;
        return behind == evenBeat;
    }

    /** 1 through the glide, falling in and out over {@link #SWAP_BEATS} at either end, so the feet start and end under their hips. */
    private static float settled(float beats, float glideBeats) {
        return Math.min(Easing.smooth(beats / SWAP_BEATS), Easing.smooth((glideBeats - beats) / SWAP_BEATS));
    }
}
