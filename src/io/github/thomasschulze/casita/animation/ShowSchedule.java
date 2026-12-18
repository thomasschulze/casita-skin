// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * When the screensaver rests and which act comes next: it starts with a rest, then plays a random act of the program,
 * rests again and so on. Two acts in a row differ whenever the program has more than one. An act that has begun plays
 * to its end even if the program drops it meanwhile. Ask it in time order. Not thread safe.
 */
final class ShowSchedule {
    /**
     * After a longer gap, such as with the screen off, the show starts over with a rest instead of catching up;
     * {@link ShowAnimator} decides that and calls {@link #restart}.
     */
    static final long RESTART_AFTER_MS = 60_000;
    /** Each rest is the program's pause times 0.7 to 1.3. */
    static final float PAUSE_SPREAD = 0.3f;

    /** What plays at a moment: an act, or a rest when {@link #trick} is null, how long it has been going and how long it lasts. */
    static final class Cue {
        final Trick trick;
        final long intoMillis;
        final long lengthMillis;

        Cue(Trick trick, long intoMillis, long lengthMillis) {
            this.trick = trick;
            this.intoMillis = intoMillis;
            this.lengthMillis = lengthMillis;
        }

        /** Whether the house rests: no act plays. */
        boolean isRest() { return trick == null; }

        /** How long it goes on from the moment asked about: until the act ends, or the rest. */
        long remainingMillis() { return lengthMillis - intoMillis; }
    }

    private final Random random;
    private Trick playing;
    private Trick last;
    private long startedAt;
    private long endsAt = Long.MIN_VALUE;

    ShowSchedule(Random random) { this.random = random; }

    /** Starts over at {@code nowMillis} with a rest, such as after a long gap with the screen off. */
    void restart(long nowMillis, ShowProgram program) {
        rest(nowMillis, program);
    }

    /** What plays at {@code nowMillis}; while {@code withoutNightSky} acts that need the night sky are not picked. */
    Cue cueAt(long nowMillis, ShowProgram program, boolean withoutNightSky) {
        if (endsAt == Long.MIN_VALUE) rest(nowMillis, program);
        while (nowMillis >= endsAt) {
            if (playing != null) {
                last = playing;
                rest(endsAt, program);
            } else {
                Trick next = pick(program, withoutNightSky);
                if (next == null) {
                    rest(endsAt, program);
                } else {
                    playing = next;
                    startedAt = endsAt;
                    endsAt = startedAt + next.durationMillis();
                }
            }
        }
        return new Cue(playing, nowMillis - startedAt, endsAt - startedAt);
    }

    private void rest(long fromMillis, ShowProgram program) {
        playing = null;
        startedAt = fromMillis;
        float spread = 1 + PAUSE_SPREAD * (2 * random.nextFloat() - 1);
        endsAt = fromMillis + Math.max(1, (long) (program.pauseMillis() * spread));
    }

    /**
     * A random act of the program that suits the sky, not the last one if there is another; null when there is none.
     */
    private Trick pick(ShowProgram program, boolean withoutNightSky) {
        List<Trick> choices = new ArrayList<>(program.tricks());
        if (withoutNightSky) choices.removeIf(Trick::needsNightSky);
        if (choices.size() > 1) choices.remove(last);
        return choices.isEmpty() ? null : choices.get(random.nextInt(choices.size()));
    }
}
