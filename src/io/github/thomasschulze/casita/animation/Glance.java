// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Eyes that look about the way living eyes do: they rest on one spot, then dart to the next in a blink of time and
 * rest again, instead of gliding like a pendulum. Every {@link #SLOT_SECONDS} the eyes may dart; they do about half
 * the time, and at the latest after {@link #MAX_SLOTS} slots, so a rest lasts 0.6 to 3 seconds. Every so often they
 * come back to look nearly straight ahead. A short dart takes 30 ms and one across the whole reach 80 ms, and about
 * half the large darts come with a blink, as a large shift of gaze in people often does. Read off the clock alone, so
 * it keeps no state and is the same every time.
 */
final class Glance {
    static final float SLOT_SECONDS = 0.6f;
    static final int MAX_SLOTS = 5;
    /** How long a dart takes at the least, and how much longer for each reach it covers, in seconds. */
    private static final float MIN_DART_SECONDS = 0.03f, DART_SECONDS_PER_REACH = 0.025f;
    /** How long the longest dart takes, from one end of the reach to the other: two reaches. */
    static final float MAX_DART_SECONDS = MIN_DART_SECONDS + 2 * DART_SECONDS_PER_REACH;
    /** A dart larger than this, in reaches, is large: about half of them come with a blink. */
    static final float LARGE_DART = 1.2f;
    private static final float BLINK_CHANCE = 0.5f;
    private static final float DART_CHANCE = 0.45f;
    private static final float AHEAD_CHANCE = 0.3f;
    /** How close to straight ahead a look ahead is, as a share of the reach. */
    static final float AHEAD_SPREAD = 0.15f;

    /** A look to the side farther than this, as a share of the reach, is far. */
    static final float FAR_FROM = 0.6f;
    /** The body follows a far look only if the eyes rest there for at least this many slots, so that it seldom moves. */
    static final int FAR_SLOTS = 3;

    /** Which of the salt's numbers picks whether the eyes dart, whether they look ahead, where they look on the first axis, the next one on the second, and whether they blink. */
    private static final int DART = 0, AHEAD = 1, SPOT = 2, BLINK = 4;

    private final float reachX, reachY;
    private final Salt salt;

    /**
     * Eyes that wander up to {@code reachX} to either side and {@code reachY} up and down; {@code salt} gives each
     * use its own pattern.
     */
    Glance(float reachX, float reachY, Salt salt) {
        this.reachX = reachX;
        this.reachY = reachY;
        this.salt = salt;
    }

    /** How far the eyes look to the side at {@code seconds}, -reachX (left) to reachX (right). */
    float x(float seconds) { return at(seconds, 0); }

    /**
     * How much the body should follow the eyes at {@code seconds}, -1 (left) to 1 (right): 0 for a look that is not far
     * or soon over, growing smoothly from {@link #FAR_FROM} on to the end of the reach for one that rests there.
     */
    float farX(float seconds) {
        int dartAt = dartAt(seconds), fromAt = lastDartAtOrBefore(dartAt - 1);
        float into = seconds - dartAt * SLOT_SECONDS;
        return Easing.mix(far(fromAt), far(dartAt), Easing.smooth(into / dartSeconds(span(dartAt, fromAt))));
    }

    /** How far the look from the dart in {@code slot} on goes to the side for the body to follow it, -1 to 1. */
    private float far(int slot) {
        for (int next = 1; next < FAR_SLOTS; next++) if (darts(slot + next)) return 0;
        float share = spot(slot, 0);
        return Math.signum(share) * Easing.smooth((Math.abs(share) - FAR_FROM) / (1 - FAR_FROM));
    }

    /** How far the eyes look up or down at {@code seconds}, -reachY (up) to reachY (down). */
    float y(float seconds) { return at(seconds, 1); }

    /**
     * How open the eyes are at {@code seconds}, from the blinks that come with large darts: 0 (shut) to 1. The lid
     * moves as {@link Blinker}'s does, starting with the dart.
     */
    float openness(float seconds) {
        int dartAt = dartAt(seconds);
        boolean blinks = span(dartAt, lastDartAtOrBefore(dartAt - 1)) > LARGE_DART && Easing.noise(dartAt, salt, BLINK) < BLINK_CHANCE;
        long intoMillis = (long) ((seconds - dartAt * SLOT_SECONDS) * 1000);
        return blinks ? Blinker.shape(intoMillis) : 1;
    }

    /** How long a dart across {@code span} reaches takes, in seconds: longer the further it goes, as in living eyes. */
    static float dartSeconds(float span) {
        return MIN_DART_SECONDS + DART_SECONDS_PER_REACH * span;
    }

    private float at(float seconds, int axis) {
        int dartAt = dartAt(seconds), fromAt = lastDartAtOrBefore(dartAt - 1);
        float into = seconds - dartAt * SLOT_SECONDS;
        float reach = axis == 0 ? reachX : reachY;
        float to = spot(dartAt, axis) * reach, from = spot(fromAt, axis) * reach;
        return Easing.mix(from, to, Easing.smooth(into / dartSeconds(span(dartAt, fromAt))));
    }

    /**
     * How far the dart in slot {@code dartAt} goes from the spot of the dart in slot {@code from}, in reaches of the
     * wider axis: the larger of its moves sideways and up or down, 0 to 2.
     */
    private float span(int dartAt, int from) {
        float x = Math.abs(spot(dartAt, 0) - spot(from, 0)) * reachX, y = Math.abs(spot(dartAt, 1) - spot(from, 1)) * reachY;
        return Math.max(x, y) / Math.max(reachX, reachY);
    }

    /** The slot of the latest dart at or before {@code seconds}. */
    private int dartAt(float seconds) { return lastDartAtOrBefore(Beats.slotAt(seconds, SLOT_SECONDS)); }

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
        return Math.floorMod(slot, MAX_SLOTS) == 0 || Easing.noise(slot, salt, DART) < DART_CHANCE;
    }

    /**
     * Where the eyes rest from the dart in {@code slot} on, -1 to 1 on {@code axis}. Now and then it is close to
     * straight ahead; close rather than exactly, so two such spots in a row still make a small dart.
     */
    private float spot(int slot, int axis) {
        float spread = Easing.noise(slot, salt, AHEAD) < AHEAD_CHANCE ? AHEAD_SPREAD : 1;
        return spread * (2 * Easing.noise(slot, salt, SPOT + axis) - 1);
    }
}
