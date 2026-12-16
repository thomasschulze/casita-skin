// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/** The face and body language of one {@link Phase}. Returns the pose the house moves toward. */
interface Gesture {
    Pose target(Moment moment);
}
