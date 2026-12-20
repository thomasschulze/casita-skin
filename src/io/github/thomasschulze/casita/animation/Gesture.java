// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The face and body language of one {@link Phase}: the pose the house moves toward. Each phase holds its gesture,
 * which every animator shares, so a gesture keeps no state: it reads only the {@link Moment}.
 */
interface Gesture {
    /** Shapes {@code out}, which starts from the neutral pose, into the pose the house moves toward at {@code moment}. */
    void shape(Moment moment, Pose.Builder out);

    /**
     * How open the gesture's own blinks leave the eyes at {@code moment}, 0 (shut) to 1. Laid over after the pose is
     * eased, as the house's other blinks are, since easing would swallow a blink this short.
     */
    default float blinkOpenness(Moment moment) { return 1; }
}
