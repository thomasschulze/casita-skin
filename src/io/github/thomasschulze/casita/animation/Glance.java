// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Eyes that look about the way living eyes do: they rest on one spot, then dart to the next in a blink of time and
 * rest again, instead of gliding like a pendulum. Every {@link #SLOT_SECONDS} the eyes may dart; they do about half
 * the time, and at the latest after {@link #MAX_SLOTS} slots, so a rest lasts 0.6 to 3 seconds. Every so often they
 * come back to look nearly straight ahead. Read off the clock alone, so it keeps no state and is the same every time.
 */
final class Glance {
    static final float SLOT_SECONDS = 0.6f;
    static final int MAX_SLOTS = 5;
    /** How long a dart from one spot to the next takes. */
    static final float DART_SECONDS = 0.06f;
    private static final float DART_CHANCE = 0.45f;
    private static final float AHEAD_CHANCE = 0.3f;
    /** How close to straight ahead a look ahead is, as a share of the reach. */
    static final float AHEAD_SPREAD = 0.15f;

    private final float reachX, reachY;
    private final int salt;

    /**
     * Eyes that wander up to {@code reachX} to either side and {@code reachY} up and down; {@code salt} gives each
     * use its own pattern.
     */
    Glance(float reachX, float reachY, int salt) {
        this.reachX = reachX;
        this.reachY = reachY;
        this.salt = salt;
    }

    /** How far the eyes look to the side at {@code seconds}, -reachX (left) to reachX (right). */
    float x(float seconds) { return at(seconds, 0); }

    /** How far the eyes look up or down at {@code seconds}, -reachY (up) to reachY (down). */
    float y(float seconds) { return at(seconds, 1); }

    private float at(float seconds, int axis) {
        int slot = (int) Math.floor(seconds / SLOT_SECONDS);
        int dartAt = lastDartAtOrBefore(slot);
        float into = seconds - dartAt * SLOT_SECONDS;
        float reach = axis == 0 ? reachX : reachY;
        float to = spot(dartAt, axis) * reach;
        float from = spot(lastDartAtOrBefore(dartAt - 1), axis) * reach;
        return Easing.mix(from, to, Easing.smooth(into / DART_SECONDS));
    }

    /** The slot of the latest dart at or before {@code slot}: at most {@link #MAX_SLOTS} - 1 slots back. */
    private int lastDartAtOrBefore(int slot) {
        int back = 0;
        while (back < MAX_SLOTS - 1 && !darts(slot - back)) back++;
        return slot - back;
    }

    /**
     * Whether the eyes dart at the start of {@code slot}. Slots a whole multiple of {@link #MAX_SLOTS} always dart, so
     * no rest outlasts that many slots, wherever on the clock it is.
     */
    private boolean darts(int slot) {
        return Math.floorMod(slot, MAX_SLOTS) == 0 || Easing.noise(slot, salt) < DART_CHANCE;
    }

    /**
     * Where the eyes rest from the dart in {@code slot} on, -1 to 1 on {@code axis}. Now and then it is close to
     * straight ahead; close rather than exactly, so two such spots in a row still make a small dart.
     */
    private float spot(int slot, int axis) {
        float spread = Easing.noise(slot, salt + 1) < AHEAD_CHANCE ? AHEAD_SPREAD : 1;
        return spread * (2 * Easing.noise(slot, salt + 2 + axis) - 1);
    }
}
