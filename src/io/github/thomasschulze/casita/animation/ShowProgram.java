// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** What the screensaver may play: which acts, and the rest between them. Immutable. */
public final class ShowProgram {
    /** Every act, with 15 seconds of rest between them. */
    public static final ShowProgram DEFAULT = new ShowProgram(EnumSet.allOf(Trick.class), 15_000);

    private final Set<Trick> tricks;
    private final long restMillis;

    /**
     * @param tricks the acts to pick from; none leaves the house resting all along
     * @param restMillis the usual rest between two acts; each rest is up to 30% shorter or longer at random
     */
    public ShowProgram(Collection<Trick> tricks, long restMillis) {
        if (restMillis <= 0) throw new IllegalArgumentException("restMillis must be positive, was " + restMillis);
        this.tricks = Collections.unmodifiableSet(tricks.isEmpty() ? EnumSet.noneOf(Trick.class) : EnumSet.copyOf(tricks));
        this.restMillis = restMillis;
    }

    /**
     * The acts to pick from, in their declared order. Which of them may play at a moment, and how long the rests then
     * last, depends on the night rest and on music: see {@link ShowAnimator#setNightRest} and {@link
     * ShowAnimator#setMusicPlaying}.
     */
    public Set<Trick> tricks() { return tricks; }

    /** The usual rest between two acts; each rest is up to 30% shorter or longer at random, and the show mode stretches or shortens it. */
    public long restMillis() { return restMillis; }
}
