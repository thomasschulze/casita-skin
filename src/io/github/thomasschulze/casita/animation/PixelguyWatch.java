// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** Where the house looks to see Pixelguy, and to which side of it he is. */
final class PixelguyWatch {
    /** How long the body lags behind the eyes as they follow him. */
    static final long BODY_BEHIND_MS = 150;
    /** How far aside or below the eyes, in house widths, he must be for them to look fully that way. */
    private static final float LOOK_REACH = 0.5f;
    /** How far his head lies below the house's eyes while he stands, in house widths. */
    private static final float HEAD_BELOW_EYES = 0.16f;

    private PixelguyWatch() {}

    /** How far aside the eyes look to see {@code guy}, -1 (left) to 1 (right); also how far the body turns to him. */
    static float aside(Pixelguy guy) { return clampUnit(guy.x() / LOOK_REACH); }

    /** How far down they look, -1 (up) to 1. */
    static float down(Pixelguy guy) { return clampUnit((HEAD_BELOW_EYES - guy.lift()) / LOOK_REACH); }

    private static float clampUnit(float value) { return Math.max(-1, Math.min(1, value)); }
}
