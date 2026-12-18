// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * One turn about the house's upright axis, easing in and out, as the house spins. The methods ending in {@code At}
 * take how far the spin has got, 0 at its start to 1 once round. Shared by the dance party's spin and the moonwalk's,
 * which set the pose's {@link Pose#turn() turn} from {@link #degreesAt}, faded by {@link #faded}.
 */
final class SpinTurn {
    private SpinTurn() {}

    /**
     * How far the house has turned {@code progress} into the spin, in degrees: from 0 at its start toward 360, and 0
     * again once round, so a dance that fades out after its spin does not turn the house partway back.
     */
    static float degreesAt(float progress) { return 360 * Easing.smooth(progress) % 360; }

    /**
     * A turn of {@code degrees}, 0 to 360, as strongly as {@code strength}, 0 to 1: the house turned that share of the
     * way from facing you, along the shorter way round, so a spin faded out late in its turn finishes toward the front
     * instead of turning back to show its back. 0 to 360 again, all of the turn at a strength of 1 and none at 0.
     */
    static float faded(float degrees, float strength) {
        // The other way round is shorter past a half turn; both subtractions are exact for these angles.
        float shorter = degrees > 180 ? degrees - 360 : degrees;
        float turned = strength * shorter;
        return turned < 0 ? turned + 360 : turned;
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
