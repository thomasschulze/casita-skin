// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The dance party, only while music plays: the house dances a whole routine of different moves to the dance beat
 * ({@link DanceBeat}), each {@link DanceMove#BEATS_PER_MOVE} beats long, in the order of {@link #ROUTINE}, while music
 * notes rise all along. Between two moves it eases back to rest for a moment, so each move starts clean.
 */
final class DancePartyAct implements Choreography {
    /** The moves, in the order the house dances them; the finale comes last. */
    static final List<DanceMove> ROUTINE = Collections.unmodifiableList(Arrays.asList(DanceMove.STEP_TOUCH, DanceMove.TWIST,
            DanceMove.SPIN, DanceMove.MOONWALK, DanceMove.JUMP, DanceMove.ROCK_OUT, DanceMove.LEAN, DanceMove.FINALE));
    static final long DURATION_MS = ROUTINE.size() * DanceMove.MOVE_MS;
    /** How long the act eases in and out, and how long each move eases in and out of the next. */
    static final long EASE_IN_MS = 400, EASE_OUT_MS = 600, MOVE_EASE_MS = 200;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public MusicRole musicRole() { return MusicRole.DANCE_ONLY_TO_MUSIC; }

    @Override public void shape(long ms, Pose.Builder pose) {
        float on = Easing.window(ms, DURATION_MS, EASE_IN_MS, EASE_OUT_MS);
        int index = moveIndexAt(ms);
        long intoMove = ms - index * DanceMove.MOVE_MS;
        float strength = on * Easing.window(intoMove, DanceMove.MOVE_MS, MOVE_EASE_MS, MOVE_EASE_MS);
        ROUTINE.get(index).shape(intoMove / (float) DanceBeat.BEAT_MS, strength, pose);
        pose.notes(on, ms / (float) DanceBeat.NOTES_CYCLE_MS);
    }

    /** The index in {@link #ROUTINE} of the move the house dances {@code ms} into the act. */
    static int moveIndexAt(long ms) {
        return (int) Math.max(0, Math.min(ROUTINE.size() - 1, ms / DanceMove.MOVE_MS));
    }
}
