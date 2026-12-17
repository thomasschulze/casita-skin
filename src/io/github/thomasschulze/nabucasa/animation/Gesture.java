// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

/**
 * The face and body language of one {@link Phase}. Returns the pose the house moves toward. Each phase holds its
 * gesture, which every animator shares, so a gesture keeps no state: it reads only the {@link Moment}.
 */
interface Gesture {
    Pose target(Moment moment);
}
