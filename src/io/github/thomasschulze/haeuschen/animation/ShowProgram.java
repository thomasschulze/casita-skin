// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** What the screensaver may play: which acts, and the rest between them. Immutable. */
public final class ShowProgram {
    /** Every act, with 15 seconds of rest between them. */
    public static final ShowProgram DEFAULT = new ShowProgram(EnumSet.allOf(Trick.class), 15_000);
    /** During the night rest the rests are this many times as long, and at least {@link #MIN_NIGHT_PAUSE_MS}. */
    static final int NIGHT_PAUSE_FACTOR = 4;
    static final long MIN_NIGHT_PAUSE_MS = 60_000;

    private final Set<Trick> tricks;
    private final long pauseMillis;

    /**
     * @param tricks the acts to pick from; none leaves the house resting all along
     * @param pauseMillis the usual rest between two acts; each rest is up to 30% shorter or longer at random
     */
    public ShowProgram(Collection<Trick> tricks, long pauseMillis) {
        if (pauseMillis <= 0) throw new IllegalArgumentException("pauseMillis must be positive, was " + pauseMillis);
        this.tricks = Collections.unmodifiableSet(tricks.isEmpty() ? EnumSet.noneOf(Trick.class) : EnumSet.copyOf(tricks));
        this.pauseMillis = pauseMillis;
    }

    /** The acts to pick from, in their declared order. */
    public Set<Trick> tricks() { return tricks; }

    public long pauseMillis() { return pauseMillis; }

    /** The program for the night rest: only its acts that {@link Trick#playsDuringNightRest() play during it}, with much longer rests between them. */
    ShowProgram forNightRest() {
        EnumSet<Trick> duringNightRest = EnumSet.noneOf(Trick.class);
        for (Trick trick : tricks) if (trick.playsDuringNightRest()) duringNightRest.add(trick);
        return new ShowProgram(duringNightRest, Math.max(MIN_NIGHT_PAUSE_MS, pauseMillis * NIGHT_PAUSE_FACTOR));
    }
}
