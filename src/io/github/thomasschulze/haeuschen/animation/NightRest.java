// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/**
 * The house's night rest between frames: whether it is on, since when, and what that makes the house do. Resting, it
 * sleeps and peeks around half way through a long rest; for an act it dozes awake first and dozes off again after.
 * Right after the night rest begins or ends it dozes for a moment, and in the morning it then wakes with a hop. Ask
 * it in time order. Not thread safe.
 */
final class NightRest {
    /** How long the house dozes between sleeping and being awake: falling asleep, waking for an act or in the morning. */
    static final long DOZE_MS = 1200;
    /** A rest at least this long has the house peek around half way through it, for {@link #PEEK_MS}. */
    static final long PEEK_IN_RESTS_FROM_MS = 30_000;
    static final long PEEK_MS = 4000;

    private boolean on;
    /** When the night rest last began or ended; {@link Long#MIN_VALUE} for not since the show started. */
    private long changedAt = Long.MIN_VALUE;

    /** Starts over, such as when the show does: on or off as {@code nightRest} says, with no dozing or hop to come. */
    void reset(boolean nightRest) {
        on = nightRest;
        changedAt = Long.MIN_VALUE;
    }

    /** Follows {@code nightRest} at {@code nowMillis}; true if it began or ended just now. */
    boolean update(boolean nightRest, long nowMillis) {
        if (nightRest == on) return false;
        on = nightRest;
        changedAt = nowMillis;
        return true;
    }

    /** Whether the night rest is on. */
    boolean on() { return on; }

    /**
     * What the house does {@code intoRestMillis} into a rest of {@code restMillis}: awake without the night rest,
     * asleep with it, peeking around half way through a long rest, and dozing right after a change.
     */
    Phase restPhase(long nowMillis, long intoRestMillis, long restMillis) {
        if (sinceChange(nowMillis) < DOZE_MS) return Phase.DOZING;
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

    /** The morning's hop as the house wakes after dozing, at {@code nowMillis}; nothing during the night rest. */
    void morningHop(Pose.Builder pose, long nowMillis) {
        if (!on) Hop.shape(sinceChange(nowMillis) - DOZE_MS, pose);
    }

    private long sinceChange(long nowMillis) {
        return changedAt == Long.MIN_VALUE ? Long.MAX_VALUE : nowMillis - changedAt;
    }
}
