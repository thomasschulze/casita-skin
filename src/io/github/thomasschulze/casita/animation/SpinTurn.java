// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * How wide the house looks as it spins about its upright axis: full width facing you, its mirror side half a turn
 * on, and a sliver rather than nothing while it is edge-on. Shared by the dance party's spin and the moonwalk's.
 */
final class SpinTurn {
    /** How narrow the house gets, as a share of its width, while it is edge-on. */
    static final float MIN_WIDTH = 0.06f;

    private SpinTurn() {}

    /** The house's width, as a share of its resting width, {@code turn} radians into a spin; negative shows its mirror side. */
    static float widthAt(double turn) {
        float width = (float) Math.cos(turn);
        // Edge-on the house would vanish; a sliver keeps it there.
        return Math.abs(width) < MIN_WIDTH ? (float) Math.copySign(MIN_WIDTH, width) : width;
    }
}
