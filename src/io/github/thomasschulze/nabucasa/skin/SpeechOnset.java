// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.skin;

/**
 * Tells when the answer becomes audible while Voice Satellite still says {@code processing}. KS can report
 * {@code responding} only once the answer already plays, but the voice level follows the answer at once. The
 * microphone's last level may still ring when a new state starts, so speech counts only after the level was silent
 * and rose again. Without levels, as with the reactive bar off, it never hears anything.
 */
final class SpeechOnset {
    /** At or below this the level counts as silence. */
    static final float SILENCE_LEVEL = 0.05f;
    /** At or above this, after silence, the level counts as speech. */
    static final float SPEECH_LEVEL = 0.15f;
    private float lastLevel;
    private boolean armed = true;
    private boolean heard;

    /** Listens afresh, as when a new voice state begins. A level still ringing from before must fall silent first. */
    void restart() {
        armed = lastLevel <= SILENCE_LEVEL;
        heard = false;
    }

    /** Forgets everything, as when a new session starts: silent and ready to hear. */
    void reset() {
        lastLevel = 0;
        armed = true;
        heard = false;
    }

    /** Follows one level and says whether speech starts with it: true once per restart, at the first spoken level. */
    boolean startsSpeech(float level) {
        lastLevel = level;
        if (level <= SILENCE_LEVEL) {
            armed = true;
            return false;
        }
        if (heard || !armed || level < SPEECH_LEVEL) return false;
        heard = true;
        return true;
    }

    /** Whether speech was heard since the last restart. */
    boolean speechHeard() { return heard; }
}
