// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

/**
 * The face and body language of one {@link Phase}: the pose the house moves toward. Each phase holds its gesture,
 * which every animator shares, so a gesture keeps no state: it reads only the {@link Moment}.
 */
interface Gesture {
    /** Shapes {@code out}, which starts from the neutral pose, into the pose the house moves toward at {@code moment}. */
    void shape(Moment moment, Pose.Builder out);
}
