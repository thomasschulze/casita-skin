// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.skin;

import io.github.thomasschulze.nabucasa.animation.Phase;

/** Maps Voice Satellite's state to what the house does. */
final class VoicePhases {
    private VoicePhases() {}

    /**
     * {@code idle} while the overlay shows, such as during Preview or while an answer lingers, is the awake idle
     * look. The house sleeps only while Voice Satellite itself is off. It speaks as soon as the answer is audible,
     * even while KS still says {@code processing}.
     *
     * @param voiceState Voice Satellite's state as KS names it, such as {@code listening}
     * @param satelliteEnabled whether Voice Satellite is on
     * @param answerAudible whether the voice level already carries the answer; counts only during {@code processing}
     */
    static Phase of(String voiceState, boolean satelliteEnabled, boolean answerAudible) {
        if (!satelliteEnabled) return Phase.SLEEPING;
        if ("listening".equals(voiceState)) return Phase.LISTENING;
        if ("processing".equals(voiceState)) return answerAudible ? Phase.SPEAKING : Phase.THINKING;
        if ("responding".equals(voiceState)) return Phase.SPEAKING;
        return Phase.IDLE;
    }
}
