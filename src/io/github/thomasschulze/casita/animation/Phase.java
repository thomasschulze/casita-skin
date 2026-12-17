// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** What the little house is doing. Each phase has its own face and gestures. */
public enum Phase {
    /** Awake and content: the overlay shows, but no turn runs, such as during Preview or while an answer lingers. */
    IDLE(new IdleGesture()),
    /** The microphone captures the request. */
    LISTENING(new ListeningGesture()),
    /** The request is with the assistant. */
    THINKING(new ThinkingGesture()),
    /** The answer or an announcement plays. */
    SPEAKING(new SpeakingGesture()),
    /** Voice Satellite is off: grey house, closed eyes, snoring. */
    SLEEPING(new SleepingGesture()),
    /**
     * Half awake, as the screensaver shows it: eyes a slit, it looks slowly around. At the end of a nap, and during the
     * night rest while it falls asleep, peeks around or wakes. Voice Satellite's states never lead here.
     *
     * @see Trick#NAP
     * @see NightRest
     */
    DOZING(new DozingGesture());

    private final Gesture gesture;

    Phase(Gesture gesture) { this.gesture = gesture; }

    /** The face and body language the house moves toward in this phase. */
    Gesture gesture() { return gesture; }
}
