// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The house's night rest between frames: whether it is on, since when, and what that makes the house do. In a
 * pause it sleeps and peeks around half way through a long one; during the night rest an act starts with the house dozing
 * awake and ends with it dozing off over its last moments. After the night rest begins or ends the house dozes for a
 * moment, and in the morning it then wakes with a hop. That doze, and the hop after it, count from the change's doze
 * start: the change itself in a pause, the end of the act when one plays on. A change undone while that act
 * plays brings neither doze nor hop. {@link #pausePhase} and {@link #intoMorningHopMillis} are asked only from the doze
 * start on, as pauses begin there; by then an earlier change's doze and hop are over, as even the shortest act outlasts
 * them. Only {@link ShowSchedule} keeps one. Ask it in time order. Not thread safe.
 */
final class NightRest {
    /** How long the house dozes between sleeping and being awake: falling asleep, waking for an act or in the morning. */
    static final long DOZE_MS = 1200;
    /** A pause at least this long has the house peek around half way through it, for {@link #PEEK_MS}. */
    static final long PEEK_IN_PAUSES_FROM_MS = 30_000;
    static final long PEEK_MS = 4000;

    private boolean on;
    /**
     * When the doze after the latest change starts, which lies ahead while an act plays on; {@link Long#MIN_VALUE}
     * for none since the show started or since a change was undone.
     */
    private long dozeFrom = Long.MIN_VALUE;

    /** Starts over, such as when the show does: on or off as {@code on} says, with no dozing or hop to come. */
    void reset(boolean on) {
        this.on = on;
        dozeFrom = Long.MIN_VALUE;
    }

    /**
     * Turns the night rest {@code on} or off at {@code nowMillis}, at once. The doze, and in the morning the hop, count
     * from {@code dozeFromMillis}, which may lie ahead. A change undone before its doze starts is dropped, doze and hop
     * included: the house neither dozes nor hops after the act.
     */
    void update(boolean on, long nowMillis, long dozeFromMillis) {
        if (on == this.on) return;
        this.on = on;
        boolean undone = dozeFrom != Long.MIN_VALUE && dozeFrom > nowMillis;
        dozeFrom = undone ? Long.MIN_VALUE : dozeFromMillis;
    }

    /**
     * What the house does {@code intoPauseMillis} into a pause of {@code pauseMillis}: awake without the night rest,
     * asleep with it, peeking around half way through a long pause, and dozing right after a change.
     */
    Phase pausePhase(long nowMillis, long intoPauseMillis, long pauseMillis) {
        if (sinceDozeFrom(nowMillis) < DOZE_MS) return Phase.DOZING;
        if (!on) return Phase.IDLE;
        long peekAt = pauseMillis / 2;
        boolean peeking = pauseMillis >= PEEK_IN_PAUSES_FROM_MS && intoPauseMillis >= peekAt && intoPauseMillis < peekAt + PEEK_MS;
        return peeking ? Phase.DOZING : Phase.SLEEPING;
    }

    /**
     * The phase an act plays {@code intoActMillis} into its {@code actMillis}, where the act asks for {@code phase}:
     * during the night rest the house dozes awake for it and dozes off again at its end.
     */
    Phase actPhase(Phase phase, long intoActMillis, long actMillis) {
        boolean edge = intoActMillis < DOZE_MS || actMillis - intoActMillis < DOZE_MS;
        return on && edge ? Phase.DOZING : phase;
    }

    /**
     * How far into the morning's hop the house is at {@code nowMillis}, as it wakes after dozing; negative before and
     * after the hop, and during the night rest.
     */
    long intoMorningHopMillis(long nowMillis) {
        if (on) return -1;
        long since = sinceDozeFrom(nowMillis);
        if (since == Long.MAX_VALUE) return -1;
        long into = since - DOZE_MS;
        return into < Hop.DURATION_MS ? into : -1;
    }

    private long sinceDozeFrom(long nowMillis) {
        return dozeFrom == Long.MIN_VALUE ? Long.MAX_VALUE : nowMillis - dozeFrom;
    }
}
