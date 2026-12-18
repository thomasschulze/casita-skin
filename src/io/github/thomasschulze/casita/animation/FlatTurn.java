// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * How the flat drawing shows a house turned about its upright axis: seen from in front it narrows by the cosine of the
 * turn, full width facing you, its mirror side past a quarter turn, and a sliver rather than nothing while it is
 * edge-on. Only the flat look narrows the house; a renderer that turns it in depth reads {@link Pose#turn()} instead.
 */
final class FlatTurn {
    /** How narrow the house gets, as a share of its width, while it is edge-on. */
    static final float MIN_WIDTH = 0.06f;

    private FlatTurn() {}

    /**
     * The house's width seen from in front, as a share of its width before any squash or stretch, turned
     * {@code degrees} about its upright axis: 1 facing you, negative while its mirror side faces you.
     */
    static float width(float degrees) {
        float width = (float) Math.cos(Math.toRadians(degrees));
        // Edge-on the house would vanish; a sliver keeps it there.
        return Math.abs(width) < MIN_WIDTH ? (float) Math.copySign(MIN_WIDTH, width) : width;
    }
}
