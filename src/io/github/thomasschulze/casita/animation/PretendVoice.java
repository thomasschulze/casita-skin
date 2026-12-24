// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** The voices of a pretend conversation, for the chat act and the README's animation: what the house hears and what it answers. */
public final class PretendVoice {
    private static final long SYLLABLE_MS = 290;
    /**
     * How far each syllable opens the mouth: three phrases with a pause of one syllable (0) between them. None is so weak
     * that the mouth only twitches.
     */
    private static final float[] SYLLABLES = {0.75f, 1, 0.8f, 0.65f, 0, 0.9f, 0.7f, 0.8f, 0, 0.8f, 1, 0.65f};
    /** How long to speak, so that the mouth can close after the last syllable before it smiles. */
    public static final long ANSWER_MS = 3600;

    private PretendVoice() {}

    /** The level of the voice it listens to {@code ms} into the turn: it comes and goes. */
    public static float heardAt(long ms) { return (float) Math.abs(Math.sin(ms / 140.0) * Math.sin(ms / 900.0)); }

    /** The level of its own voice {@code ms} after the answer began: whole syllables in phrases with short pauses. */
    public static float levelAt(long ms) {
        float spoken = ms / (float) SYLLABLE_MS;
        int syllable = (int) spoken;
        return syllable < SYLLABLES.length ? SYLLABLES[syllable] * Easing.bump(Easing.fraction(spoken)) : 0;
    }
}
