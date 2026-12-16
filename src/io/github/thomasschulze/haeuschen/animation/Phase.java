// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/** What the little house is doing. Each phase has its own face and gestures. */
public enum Phase {
    /** Awake and content: the overlay shows, but no turn runs, such as during Preview or while an answer lingers. */
    IDLE,
    /** The microphone captures the request. */
    LISTENING,
    /** The request is with the assistant. */
    THINKING,
    /** The answer or an announcement plays. */
    SPEAKING,
    /** Voice Satellite is off: grey house, closed eyes, snoring. */
    SLEEPING,
    /**
     * Half awake between two naps, as the screensaver shows it: eyes a slit, it looks around, then sleeps again. Voice
     * Satellite's states never lead here.
     *
     * @see NapAnimator
     */
    DOZING
}
