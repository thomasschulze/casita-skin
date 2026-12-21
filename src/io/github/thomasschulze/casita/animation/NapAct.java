// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** A short nap: falls asleep with z's, dozes for a moment and wakes with a hop. */
final class NapAct implements Choreography {
    static final long SLEEP_UNTIL_MS = 8000;
    static final long DOZE_UNTIL_MS = 10_000;

    @Override public long durationMillis() { return 11_000; }

    @Override public Phase phaseAt(long ms) {
        if (ms < SLEEP_UNTIL_MS) return Phase.SLEEPING;
        if (ms < DOZE_UNTIL_MS) return Phase.DOZING;
        return Phase.IDLE;
    }

    @Override public void shape(long ms, Pose.Builder pose) {
        Hop.shape(ms - DOZE_UNTIL_MS, pose);
    }
}
