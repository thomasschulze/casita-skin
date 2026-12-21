// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * A breath or a sway of a house at rest: a wave from -1 to 1 that never repeats exactly, as nothing alive does. Each
 * round lasts up to 14 % more or less than its period and goes up to a fifth less far, never further, so what a gesture
 * makes of it stays within the reach it states. Read off the clock alone, so it keeps no state and is the same every
 * time.
 */
final class Loop {
    /** How far a round may run ahead of or behind an even beat, as a share of a round. */
    private static final float WARP = 0.14f;
    /** How much less far than the full reach a round may go. */
    private static final float SHALLOWER = 0.2f;
    /** Which of the salt's numbers shifts the rounds in time and which makes them shallower. */
    private static final int TIMING = 0, DEPTH = 1;

    final float periodSeconds;
    private final Salt salt;

    /** A wave of about {@code periodSeconds}; {@code salt} gives each loop an unevenness of its own. */
    Loop(float periodSeconds, Salt salt) {
        this.periodSeconds = periodSeconds;
        this.salt = salt;
    }

    /** The wave at {@code seconds}, -1 to 1. */
    float at(float seconds) {
        double rounds = seconds / (double) periodSeconds;
        float position = (float) rounds;
        double uneven = rounds + WARP * Easing.smoothNoise(position, salt, TIMING);
        return (1 - SHALLOWER * Easing.smoothNoise(position, salt, DEPTH)) * (float) Math.sin(2 * Math.PI * uneven);
    }
}
