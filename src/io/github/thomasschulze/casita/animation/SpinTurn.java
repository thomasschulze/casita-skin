// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * One turn about the house's upright axis, easing in and out, as the house spins: full width facing you, its mirror
 * side halfway round, and a sliver rather than nothing while it is edge-on. The methods ending in {@code At} take how
 * far the spin has got, 0 at its start to 1 once round. Shared by the dance party's spin and the moonwalk's, which
 * set the pose's {@link Pose#turn() turn} from {@link #degreesAt}.
 */
final class SpinTurn {
    /** How narrow the house gets, as a share of its width, while it is edge-on. */
    static final float MIN_WIDTH = 0.06f;

    private SpinTurn() {}

    /**
     * How far the house has turned {@code progress} into the spin, in degrees: from 0 at its start toward 360, and 0
     * again once round, so a dance that fades out after its spin does not turn the house partway back.
     */
    static float degreesAt(float progress) { return 360 * Easing.smooth(progress) % 360; }

    /**
     * The house's width seen from in front, as a share of its resting width, turned {@code degrees} about its upright
     * axis: negative shows its mirror side. See {@link Pose#turnedWidth()}.
     */
    static float widthTurned(float degrees) {
        float width = (float) Math.cos(Math.toRadians(degrees));
        // Edge-on the house would vanish; a sliver keeps it there.
        return Math.abs(width) < MIN_WIDTH ? (float) Math.copySign(MIN_WIDTH, width) : width;
    }

    /** How far its front has swung sideways {@code progress} into the spin, -1 to 1: to the right first, at a quarter turn. */
    static float sidewaysAt(float progress) { return (float) Math.sin(angle(progress)); }

    /**
     * Which way something pointing the way the house faces points {@code progress} into the spin, as its shoes do: 1
     * as it started, through 0 seen head on, to -1 once round, when the house faces the other way.
     */
    static float pointingAt(float progress) { return (float) Math.cos(angle(progress) / 2); }

    /** The angle turned {@code progress} into the spin, in radians. */
    private static double angle(float progress) { return 2 * Math.PI * Easing.smooth(progress); }
}
