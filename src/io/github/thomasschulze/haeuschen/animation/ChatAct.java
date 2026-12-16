// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/** A pretend voice turn, as the voice skin plays it: wakes with a hop, listens, thinks, then talks. */
final class ChatAct implements Act {
    static final long LISTEN_UNTIL_MS = 2600;
    static final long THINK_UNTIL_MS = 4600;
    static final long SPEAK_UNTIL_MS = 8200;

    @Override public long durationMillis() { return 9000; }

    @Override public Phase phaseAt(long ms) {
        if (ms < LISTEN_UNTIL_MS) return Phase.LISTENING;
        if (ms < THINK_UNTIL_MS) return Phase.THINKING;
        if (ms < SPEAK_UNTIL_MS) return Phase.SPEAKING;
        return Phase.IDLE;
    }

    /** A voice that comes and goes while listening; syllables in phrases with short breaks while speaking. */
    @Override public float levelAt(long ms) {
        Phase phase = phaseAt(ms);
        if (phase == Phase.LISTENING) return ms < 400 ? 0 : (float) Math.abs(Math.sin(ms / 140.0) * Math.sin(ms / 900.0));
        if (phase != Phase.SPEAKING) return 0;
        double syllable = Math.abs(Math.sin(ms / 95.0));
        double phrase = 0.55 + 0.45 * Math.sin(ms / 700.0);
        return ms % 1700 < 220 ? 0 : (float) (syllable * phrase);
    }
}
