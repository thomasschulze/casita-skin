// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/** What a gesture needs to know about one frame. */
final class Moment {
    /** Seconds since the animator started, for loops that should not restart with each phase. */
    final float seconds;
    /** The eased voice level, 0 to 1. 0 while Reactive activity bar is off. */
    final float level;
    /** How far the mouth should open while speaking, from the level or from babble. */
    final float speech;
    /** How deep the current emphasis nod is, 0 to 1. */
    final float nod;

    Moment(float seconds, float level, float speech, float nod) {
        this.seconds = seconds;
        this.level = level;
        this.speech = speech;
        this.nod = nod;
    }

    /** Where a loop of {@code periodSeconds} is now, 0 to 1. */
    float cycle(float periodSeconds) {
        float turns = seconds / periodSeconds;
        return turns - (float) Math.floor(turns);
    }
}
