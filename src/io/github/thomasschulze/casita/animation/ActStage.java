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
 * The sun stays at the animator's {@link SunPosition#TYPICAL_NIGHT}, so acts that need the night sky play too, and the
 * weather is {@link Weather#UNKNOWN}, or for an act that shows a mood the first {@link Weather} that brings it, unless
 * the caller sets others through {@link #animator()} before asking for the act. Not thread safe.
 */
public final class ActStage {
    /** The program's pause: short, so the act comes soon. */
    private static final long PAUSE_MS = 5_000;
    /**
     * How long the stage waits for its act before it gives up: longer than two of the longest pauses, those of the night
     * rest. An act that cannot play, such as one that needs the night sky under the day's, fails rather than hangs.
     */
    static final long GIVE_UP_AFTER_MS = 3 * 60_000;

    private final Act act;
    private final ShowAnimator animator;
    private final long stepMillis;
    private List<ShowFrame> actFrames;
    private long actStartMillis;
    /** The first frame after the act, which ending the act's frames took, and when it plays. */
    private ShowFrame firstPauseFrame;
    private long firstPauseMillis;
    private boolean pauseTaken;

    /**
     * @param act the act to play
     * @param random the show's randomness, which fixes the show for a seed
     * @param stepMillis the time between two frames
     */
    public ActStage(Act act, Random random, long stepMillis) {
        if (act == null) throw new IllegalArgumentException("act is required");
        if (stepMillis <= 0) throw new IllegalArgumentException("stepMillis must be positive, was " + stepMillis);
        this.act = act;
        this.stepMillis = stepMillis;
        animator = new ShowAnimator(random);
        animator.setProgram(new ShowProgram(EnumSet.of(act), PAUSE_MS));
        animator.setMusicPlaying(act.musicRole().needsMusic());
        animator.setWeather(firstSuiting(act));
    }

    /** The first weather, in their declared order, in which {@code act} may play. */
    private static Weather firstSuiting(Act act) {
        for (Weather weather : Weather.values()) if (act.suits(weather)) return weather;
        throw new IllegalArgumentException(act + " suits no weather");
    }

    /** The show's animator, to set the weather or the sun before the act; its program and music are the stage's. */
    public ShowAnimator animator() { return animator; }

    /**
     * Every frame of the act, one step apart, from its first to its last; runs the show there on the first call.
     *
     * @throws IllegalStateException if the act has not started within {@link #GIVE_UP_AFTER_MS}
     */
    public List<ShowFrame> actFrames() {
        if (actFrames != null) return actFrames;
        long ms = 0;
        ShowFrame frame;
        while (!(frame = animator.frameAt(ms)).act().isPresent()) {
            ms += stepMillis;
            if (ms > GIVE_UP_AFTER_MS) {
                throw new IllegalStateException(act + " did not start within " + GIVE_UP_AFTER_MS + " ms");
            }
        }
        actStartMillis = ms;
        List<ShowFrame> frames = new ArrayList<>();
        for (; frame.act().isPresent(); frame = animator.frameAt(ms)) {
            frames.add(frame);
            ms += stepMillis;
        }
        firstPauseFrame = frame;
        firstPauseMillis = ms;
        actFrames = Collections.unmodifiableList(frames);
        return actFrames;
    }

    /** When the act's first frame plays, on the show's clock; frame {@code i} of the act plays {@code i} steps later. */
    public long actStartMillis() {
        actFrames();
        return actStartMillis;
    }

    /** The act's frame {@code millis} into it, to the step before. */
    public ShowFrame frameInto(long millis) {
        List<ShowFrame> frames = actFrames();
        int index = (int) (millis / stepMillis);
        if (millis < 0 || index >= frames.size()) {
            throw new IllegalArgumentException(millis + " ms is not within " + act + ", " + frames.size() * stepMillis + " ms");
        }
        return frames.get(index);
    }

    /**
     * The pause after the act, one step apart, until {@code millis} past the act's length from its first frame. The
     * music stops as the act ends, so the house settles: for an act that needs music the pause's first frame, found
     * with the music still on, is drawn again without it. Ask once.
     */
    public List<ShowFrame> pauseAfter(long millis) {
        actFrames();
        if (pauseTaken) throw new IllegalStateException("the pause after the act has been asked for already");
        pauseTaken = true;
        animator.setMusicPlaying(false);
        long end = actStartMillis + act.durationMillis() + millis;
        List<ShowFrame> frames = new ArrayList<>();
        if (firstPauseMillis < end) {
            frames.add(act.musicRole().needsMusic() ? animator.frameAt(firstPauseMillis) : firstPauseFrame);
        }
        for (long ms = firstPauseMillis + stepMillis; ms < end; ms += stepMillis) frames.add(animator.frameAt(ms));
        return Collections.unmodifiableList(frames);
    }
}
