// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * What a gesture needs to know about one frame. The animator fills one moment anew for every frame, so a gesture
 * reads it only while it shapes the pose and never keeps it.
 */
final class Moment {
    /** Seconds since the animator started, for loops that should not restart with each phase; see {@link Clock}. */
    float seconds;
    /** The eased voice level, 0 to 1. 0 while Reactive activity bar is off. */
    float level;
    /** How far the mouth should open while speaking, from the level or from babble. */
    float speech;

    /** Whether an act plays over the gesture and has the eyes look where it wants, so the body does not follow their own gaze. */
    boolean acting;

    /** Takes the values of a new frame, with no act. */
    Moment set(float seconds, float level, float speech) { return set(seconds, level, speech, false); }

    /** Takes the values of a new frame. */
    Moment set(float seconds, float level, float speech, boolean acting) {
        this.seconds = seconds;
        this.level = level;
        this.speech = speech;
        this.acting = acting;
        return this;
    }

    /** Where a loop of {@code periodSeconds} is now, 0 to 1. */
    float cycle(float periodSeconds) {
        return Easing.fraction(seconds / periodSeconds);
    }
}
