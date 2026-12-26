// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** The mouths the little house can make. */
public enum MouthShape {
    /** A closed, happy smile. */
    SMILE,
    /** A smaller, relaxed smile while asleep. */
    SOFT_SMILE,
    /** An open mouth whose size follows the voice. */
    OPEN,
    /** A flat line with a bump: "hmm". */
    HMM,
    /** A sad, downturned arc. Only the screensaver's {@link SadAct} makes it. */
    FROWN,
    /** A round "O" of surprise, a ring that grows as it opens. Only the screensaver's {@link PixelAct}, {@link PixelguyClimbAct},
     * {@link PixelguyDropInAct}, {@link PixelguyRunThroughAct}, {@link PixelguySkateAct}, {@link PixelguyParachuteAct},
     * {@link PixelguySpellAct}, {@link PixelguyDriveInAct} and {@link PixelguyCrashTestAct} make it. */
    ROUND
}
