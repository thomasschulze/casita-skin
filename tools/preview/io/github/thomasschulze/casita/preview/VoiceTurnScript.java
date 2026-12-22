// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.preview;

import io.github.thomasschulze.casita.animation.Phase;
import io.github.thomasschulze.casita.animation.PretendVoice;

/** One scripted voice turn for the README's animation: wake, listen, think, speak, linger, then Voice Satellite off. */
final class VoiceTurnScript {
    static final long END_MS = 12000;
    private static final long THINK_UNTIL_MS = 4500;
    private static final long SPEAK_UNTIL_MS = THINK_UNTIL_MS + PretendVoice.ANSWER_MS;

    private VoiceTurnScript() {}

    static Phase phaseAt(long ms) {
        if (ms < 2500) return Phase.LISTENING;
        if (ms < THINK_UNTIL_MS) return Phase.THINKING;
        if (ms < SPEAK_UNTIL_MS) return Phase.SPEAKING;
        if (ms < 9500) return Phase.IDLE;
        return Phase.SLEEPING;
    }

    static float levelAt(long ms) {
        Phase phase = phaseAt(ms);
        if (phase == Phase.LISTENING) return ms < 600 ? 0 : (float) Math.abs(Math.sin(ms / 140.0) * Math.sin(ms / 900.0));
        return phase == Phase.SPEAKING ? PretendVoice.levelAt(ms - THINK_UNTIL_MS) : 0;
    }
}
