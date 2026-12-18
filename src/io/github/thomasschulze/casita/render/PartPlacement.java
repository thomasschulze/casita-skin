// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * Where one part of the solid figure sits before the {@link OrthoCamera} sees it, in the figure's frame: the house's
 * resting floor's middle at 0, 0, 0, x to the right, y down and z toward the viewer, in house widths. A point of the
 * part's own mesh is moved from its {@link #pivotAt pivot}, squashed or stretched along the part's own axes, rolled
 * about its own x axis, tipped about its own z axis, turned about the upright axis and set down {@link #at} a point
 * of the figure:
 *
 * <pre>figure point = at + turn(tip(roll(scale(mesh point - pivot))))</pre>
 *
 * The house pivots on its floor's middle, a shoe on its toe, the skateboard on its deck's middle. Turns are in
 * degrees. Reused frame after frame, so a frame allocates nothing. Main thread only.
 */
final class PartPlacement {
    private float pivotX, pivotY, pivotZ;
    private float atX, atY, atZ;
    private float scaleX = 1, scaleY = 1, scaleZ = 1;
    private float roll, tip, turn;

    /** Pivots the part on its point {@code x}, {@code y}, {@code z}, in its own mesh's coordinates. */
    PartPlacement pivotAt(float x, float y, float z) {
        pivotX = x;
        pivotY = y;
        pivotZ = z;
        return this;
    }

    /** Sets the part's pivot down at {@code x}, {@code y}, {@code z} of the figure; 0, 0, 0 is the house's resting floor's middle. */
    PartPlacement at(float x, float y, float z) {
        atX = x;
        atY = y;
        atZ = z;
        return this;
    }

    /** Squashes or stretches the part by {@code x} across, {@code y} up and down and {@code z} in depth; 1 leaves it as built. */
    PartPlacement scale(float x, float y, float z) {
        scaleX = x;
        scaleY = y;
        scaleZ = z;
        return this;
    }

    /** Rolls the part {@code degrees} about its own x axis, its top swinging away from the viewer, as a kickflip turns a board. */
    PartPlacement roll(float degrees) {
        roll = degrees;
        return this;
    }

    /** Tips the part {@code degrees} about its own z axis, clockwise as the viewer sees it, as {@link Painter#rotate} turns. */
    PartPlacement tip(float degrees) {
        tip = degrees;
        return this;
    }

    /** Turns the part {@code degrees} about the upright axis, its front swinging toward +x; 0 faces the camera's resting way. */
    PartPlacement turn(float degrees) {
        turn = degrees;
        return this;
    }

    float pivotX() { return pivotX; }

    float pivotY() { return pivotY; }

    float pivotZ() { return pivotZ; }

    float atX() { return atX; }

    float atY() { return atY; }

    float atZ() { return atZ; }

    float scaleX() { return scaleX; }

    float scaleY() { return scaleY; }

    float scaleZ() { return scaleZ; }

    float roll() { return roll; }

    float tip() { return tip; }

    float turn() { return turn; }
}
