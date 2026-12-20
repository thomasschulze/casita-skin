// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** A pretend voice turn, as the voice skin plays it: wakes with a hop, listens, thinks, then talks. */
final class ChatAct implements Act {
    static final long LISTEN_UNTIL_MS = 2600;
    static final long THINK_UNTIL_MS = 4600;
    static final long SPEAK_UNTIL_MS = 8200;
    private static final long SYLLABLE_MS = 290;
    /**
     * How far each syllable opens the mouth: three phrases with a pause of one syllable (0) between them. None is so weak
     * that the mouth only twitches, and the last one ends early enough for the mouth to close before the smile.
     */
    private static final float[] SYLLABLES = {0.75f, 1, 0.8f, 0.65f, 0, 0.9f, 0.7f, 0.8f, 0, 0.8f, 1, 0.65f};

    @Override public long durationMillis() { return 9000; }

    @Override public Phase phaseAt(long ms) {
        if (ms < LISTEN_UNTIL_MS) return Phase.LISTENING;
        if (ms < THINK_UNTIL_MS) return Phase.THINKING;
        if (ms < SPEAK_UNTIL_MS) return Phase.SPEAKING;
        return Phase.IDLE;
    }

    /** A voice that comes and goes while listening; whole syllables in phrases with short pauses while speaking. */
    @Override public float levelAt(long ms) {
        Phase phase = phaseAt(ms);
        if (phase == Phase.LISTENING) return ms < 400 ? 0 : (float) Math.abs(Math.sin(ms / 140.0) * Math.sin(ms / 900.0));
        if (phase != Phase.SPEAKING) return 0;
        float spoken = (ms - THINK_UNTIL_MS) / (float) SYLLABLE_MS;
        int syllable = (int) spoken;
        return syllable < SYLLABLES.length ? SYLLABLES[syllable] * Easing.bump(Easing.fraction(spoken)) : 0;
    }
}
