// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

/**
 * Irregular beats read off a clock, the same every time: time is cut into slots and each slot has one beat at a
 * moment of its own. Tears, lightning and the sun's and moon's moments use it, so they need no state and the sky
 * and the house agree on them.
 */
final class Beats {
    private Beats() {}

    /** The slot {@code seconds} falls in. */
    static int slotAt(float seconds, float slotSeconds) {
        return (int) Math.floor(seconds / slotSeconds);
    }

    /**
     * Seconds since this slot's beat, or a negative number while the beat is still to come. Each slot's beat lies
     * from 0 to {@code jitterSeconds} after the slot starts, so beats are {@code slotSeconds} apart give or take
     * {@code jitterSeconds}. {@code salt} gives each kind of beat its own pattern.
     */
    static float sinceBeat(float seconds, float slotSeconds, float jitterSeconds, int salt) {
        int slot = slotAt(seconds, slotSeconds);
        return seconds - (slot * slotSeconds + jitterSeconds * Easing.noise(slot, salt));
    }
}
