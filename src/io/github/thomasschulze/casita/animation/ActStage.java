// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;

/**
 * Plays one act on its own, for the tests and the preview: a show whose program holds only that act, with music playing
 * if the act {@link MusicRole#needsMusic() needs music}, run in fixed steps from the start until the act has played.
 * The sun stays at the animator's {@link SunPosition#TYPICAL_NIGHT}, so acts that need the night sky play too, unless
 * the caller sets another through {@link #animator()} before asking for the act. Not thread safe.
 */
public final class ActStage {
    /** The program's rest: short, so the act comes soon. */
    public static final long REST_MILLIS = 5_000;
    /**
     * How long the stage waits for its act before it gives up: longer than two of the longest rests, those of the night
     * rest. An act that cannot play, such as one that needs the night sky under the day's, fails rather than hangs.
     */
    static final long GIVE_UP_AFTER_MS = 3 * 60_000;

    private final Trick trick;
    private final ShowAnimator animator;
    private final long stepMillis;
    private List<ShowFrame> act;
    private long actStartMillis;
    /** The first frame after the act, which ending the act's frames took. */
    private ShowFrame firstRestFrame;
    private long nextMillis;
    private boolean rested;

    /**
     * @param trick the act to play
     * @param random the show's randomness, which fixes the show for a seed
     * @param stepMillis the time between two frames
     */
    public ActStage(Trick trick, Random random, long stepMillis) {
        if (trick == null) throw new IllegalArgumentException("trick is required");
        if (stepMillis <= 0) throw new IllegalArgumentException("stepMillis must be positive, was " + stepMillis);
        this.trick = trick;
        this.stepMillis = stepMillis;
        animator = new ShowAnimator(random);
        animator.setProgram(new ShowProgram(EnumSet.of(trick), REST_MILLIS));
        animator.setMusicPlaying(trick.musicRole().needsMusic());
    }

    /** The show's animator, to set the weather or the sun before the act; its program and music are the stage's. */
    public ShowAnimator animator() { return animator; }

    /**
     * Every frame of the act, one step apart, from its first to its last; runs the show there on the first call.
     *
     * @throws IllegalStateException if the act has not started within {@link #GIVE_UP_AFTER_MS}
     */
    public List<ShowFrame> act() {
        if (act != null) return act;
        long ms = 0;
        ShowFrame frame;
        while (!(frame = animator.frameAt(ms)).trick().isPresent()) {
            ms += stepMillis;
            if (ms > GIVE_UP_AFTER_MS) throw new IllegalStateException(trick + " did not start within " + GIVE_UP_AFTER_MS + " ms");
        }
        actStartMillis = ms;
        List<ShowFrame> frames = new ArrayList<>();
        for (; frame.trick().isPresent(); frame = animator.frameAt(ms)) {
            frames.add(frame);
            ms += stepMillis;
        }
        firstRestFrame = frame;
        nextMillis = ms + stepMillis;
        act = Collections.unmodifiableList(frames);
        return act;
    }

    /** When the act's first frame plays, on the show's clock; frame {@code i} of the act plays {@code i} steps later. */
    public long actStartMillis() {
        act();
        return actStartMillis;
    }

    /**
     * The rest after the act, one step apart, until {@code millis} past the act's length from its first frame. The
     * music stops as the act ends, so the house settles. Ask once.
     */
    public List<ShowFrame> restAfter(long millis) {
        act();
        if (rested) throw new IllegalStateException("the rest after the act has been asked for already");
        rested = true;
        animator.setMusicPlaying(false);
        long end = actStartMillis + trick.durationMillis() + millis;
        List<ShowFrame> frames = new ArrayList<>();
        long firstRestMillis = nextMillis - stepMillis;
        if (firstRestMillis < end) frames.add(firstRestFrame);
        for (long ms = nextMillis; ms < end; ms += stepMillis) frames.add(animator.frameAt(ms));
        return Collections.unmodifiableList(frames);
    }
}
