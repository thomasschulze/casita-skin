// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** What the screensaver may play: which acts, and the pause between them. Immutable. */
public final class ShowProgram {
    /** Every act, with a pause of 15 seconds between them. */
    public static final ShowProgram DEFAULT = new ShowProgram(EnumSet.allOf(Act.class), 15_000);

    private final Set<Act> acts;
    private final long pauseMillis;

    /**
     * @param acts the acts to pick from; none leaves the house pausing all along
     * @param pauseMillis the usual pause between two acts; each pause is up to 30% shorter or longer at random
     */
    public ShowProgram(Collection<Act> acts, long pauseMillis) {
        if (pauseMillis <= 0) throw new IllegalArgumentException("pauseMillis must be positive, was " + pauseMillis);
        this.acts = Collections.unmodifiableSet(acts.isEmpty() ? EnumSet.noneOf(Act.class) : EnumSet.copyOf(acts));
        this.pauseMillis = pauseMillis;
    }

    /**
     * The acts to pick from, in their declared order. Which of them may play at a moment, and how long the pauses then
     * last, depends on the night rest and on music: see {@link ShowAnimator#setNightRest} and {@link
     * ShowAnimator#setMusicPlaying}.
     */
    public Set<Act> acts() { return acts; }

    /** The usual pause between two acts; each pause is up to 30% shorter or longer at random, and the show mode stretches or shortens it. */
    public long pauseMillis() { return pauseMillis; }
}
