// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * One turn about the house's upright axis, straight from rest and back to it, easing in and out, as the house spins as a
 * solid thing ({@link Pose#turn()}). Every method takes how far the spin has got, 0 at its start to 1 once round. Shared
 * by the dance party's spin and the moonwalk's.
 */
final class SpinTurn {
    private SpinTurn() {}

    /**
     * How far a spin to {@code side}, 1 to the right or -1 to the left, has turned the house, in degrees for {@link
     * Pose#turn()}: counted the short way round, so once round it faces you again rather than being a whole turn away.
     */
    static float turnAt(float side, float progress) { return side * (float) Math.IEEEremainder(degreesAt(progress), 360); }

    /** How far its front has swung to the side it turns to, -1 to 1: there first, at a quarter turn. */
    static float sidewaysAt(float progress) { return (float) Math.sin(Math.toRadians(degreesAt(progress))); }

    /**
     * Which way something pointing the way the house faces points {@code progress} into the spin, as its shoes do: 1
     * as it started, through 0 seen head on, to -1 once round, when the house faces the other way.
     */
    static float pointingAt(float progress) { return (float) Math.cos(Math.toRadians(degreesAt(progress)) / 2); }

    private static float degreesAt(float progress) { return 360 * Easing.smooth(progress); }
}
