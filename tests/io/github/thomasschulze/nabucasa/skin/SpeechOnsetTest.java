// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.skin;

public final class SpeechOnsetTest {
    public static void main(String[] args) {
        startsOnceAtTheFirstSpokenLevel();
        theThresholdsCountAsTheirSide();
        aRingingLevelMustFallSilentFirst();
        aResetIsSilentAndReady();
        System.out.println("SpeechOnsetTest passed");
    }

    static void startsOnceAtTheFirstSpokenLevel() {
        SpeechOnset onset = new SpeechOnset();
        assert !onset.startsSpeech(0.1f) : "between silence and speech is a murmur";
        assert !onset.speechHeard();
        assert onset.startsSpeech(0.4f) : "the first spoken level starts speech";
        assert !onset.startsSpeech(0.6f) : "it starts once, not with every level";
        assert !onset.startsSpeech(0) && onset.speechHeard() : "a pause between words keeps it heard";
        assert !onset.startsSpeech(0.5f) && onset.speechHeard();
    }

    static void theThresholdsCountAsTheirSide() {
        SpeechOnset onset = new SpeechOnset();
        assert !onset.startsSpeech(SpeechOnset.SILENCE_LEVEL) : "exactly the silence level is silence";
        assert onset.startsSpeech(SpeechOnset.SPEECH_LEVEL) : "exactly the speech level is speech";
        onset.restart();
        assert !onset.speechHeard() : "a restart forgets what was heard";
    }

    static void aRingingLevelMustFallSilentFirst() {
        SpeechOnset onset = new SpeechOnset();
        onset.startsSpeech(0.6f);
        onset.restart();
        assert !onset.startsSpeech(0.5f) : "the microphone still rings as the new state starts";
        assert !onset.startsSpeech(0.1f) : "a murmur is not yet silence";
        assert !onset.startsSpeech(0.3f) : "so this is still the ringing";
        assert !onset.startsSpeech(SpeechOnset.SILENCE_LEVEL);
        assert onset.startsSpeech(0.3f) : "after the silence the level is speech";

        onset.startsSpeech(SpeechOnset.SILENCE_LEVEL);
        onset.restart();
        assert onset.startsSpeech(0.3f) : "a state that starts in silence hears the first spoken level";
    }

    static void aResetIsSilentAndReady() {
        SpeechOnset onset = new SpeechOnset();
        onset.startsSpeech(0.8f);
        onset.reset();
        assert !onset.speechHeard();
        onset.restart();
        assert onset.startsSpeech(0.3f) : "after a reset nothing rings any more";
    }
}
