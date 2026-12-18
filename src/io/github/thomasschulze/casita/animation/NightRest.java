// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The house's night rest between frames: whether it is on, since when, and what that makes the house do. Resting, it
 * sleeps and peeks around half way through a long rest; during the night rest an act starts with the house dozing
 * awake and ends with it dozing off over its last moments. After the night rest begins or ends the house dozes for a
 * moment, and in the morning it then wakes with a hop. That doze, and the hop after it, count from the change's doze
 * start: the change itself when the house rests, the end of the act when one plays on. {@link #restPhase} and {@link
 * #intoMorningHopMillis} are asked only from then on, as rests begin there. Only {@link ShowSchedule} keeps one. Ask it in
 * time order. Not thread safe.
 */
final class NightRest {
    /** How long the house dozes between sleeping and being awake: falling asleep, waking for an act or in the morning. */
    static final long DOZE_MS = 1200;
    /** A rest at least this long has the house peek around half way through it, for {@link #PEEK_MS}. */
    static final long PEEK_IN_RESTS_FROM_MS = 30_000;
    static final long PEEK_MS = 4000;

    private boolean on;
    /**
     * When the doze after the latest change starts, which lies ahead while an act plays on; {@link Long#MIN_VALUE}
     * for no change since the show started.
     */
    private long dozeFrom = Long.MIN_VALUE;
    /** The doze start before the latest change, back in force when that change is undone before its doze starts. */
    private long dozeFromBefore = Long.MIN_VALUE;

    /** Starts over, such as when the show does: on or off as {@code on} says, with no dozing or hop to come. */
    void reset(boolean on) {
        this.on = on;
        dozeFrom = dozeFromBefore = Long.MIN_VALUE;
    }

    /**
     * Turns the night rest {@code on} or off at {@code nowMillis}, at once. The doze, and in the morning the hop, count
     * from {@code dozeFromMillis}, which may lie ahead. A change undone before its doze starts is dropped, doze and hop
     * included, as if it had never come.
     */
    void update(boolean on, long nowMillis, long dozeFromMillis) {
        if (on == this.on) return;
        this.on = on;
        if (dozeFrom != Long.MIN_VALUE && dozeFrom > nowMillis) {
            dozeFrom = dozeFromBefore;
            dozeFromBefore = Long.MIN_VALUE;
        } else {
            dozeFromBefore = dozeFrom;
            dozeFrom = dozeFromMillis;
        }
    }

    /**
     * What the house does {@code intoRestMillis} into a rest of {@code restMillis}: awake without the night rest,
     * asleep with it, peeking around half way through a long rest, and dozing right after a change.
     */
    Phase restPhase(long nowMillis, long intoRestMillis, long restMillis) {
        if (sinceDozeFrom(nowMillis) < DOZE_MS) return Phase.DOZING;
        if (!on) return Phase.IDLE;
        long peekAt = restMillis / 2;
        boolean peeking = restMillis >= PEEK_IN_RESTS_FROM_MS && intoRestMillis >= peekAt && intoRestMillis < peekAt + PEEK_MS;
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
