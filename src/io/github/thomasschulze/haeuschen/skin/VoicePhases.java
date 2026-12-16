// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.skin;

import io.github.thomasschulze.haeuschen.animation.Phase;

/** Maps Voice Satellite's state to what the house does. */
final class VoicePhases {
    private VoicePhases() {}

    /**
     * {@code idle} while the overlay shows, such as during Preview or while an answer lingers, is the awake idle
     * look. The house sleeps only while Voice Satellite itself is off.
     */
    static Phase of(String voiceState, boolean satelliteEnabled) {
        if (!satelliteEnabled) return Phase.SLEEPING;
        if ("listening".equals(voiceState)) return Phase.LISTENING;
        if ("processing".equals(voiceState)) return Phase.THINKING;
        if ("responding".equals(voiceState)) return Phase.SPEAKING;
        return Phase.IDLE;
    }
}
