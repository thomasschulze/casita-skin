// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.skin;

/**
 * Tells when the answer becomes audible while Voice Satellite still says {@code processing}. KS can report
 * {@code responding} only once the answer already plays, but the voice level follows the answer at once. The
 * microphone's last level may still ring when processing starts, so speech counts only after the level was quiet
 * and rose again. Without levels, as with the reactive bar off, it never hears anything.
 */
final class SpeechOnset {
    /** At or below this the level counts as silence. */
    static final float QUIET = 0.05f;
    /** At or above this, after silence, the level counts as speech. */
    static final float VOICED = 0.15f;
    private boolean armed;
    private boolean heard;

    /** Starts listening afresh, as when a new voice state begins; {@code lastLevel} is the level heard before. */
    void restart(float lastLevel) {
        armed = lastLevel <= QUIET;
        heard = false;
    }

    /** Follows one level and says whether speech was heard since the last restart. */
    boolean hear(float level) {
        if (level <= QUIET) armed = true;
        else if (armed && level >= VOICED) heard = true;
        return heard;
    }

    /** Whether speech was heard since the last restart. */
    boolean heard() { return heard; }
}
