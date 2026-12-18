// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * Where one part of the solid figure sits before the {@link OrthoCamera} sees it: squashed or stretched along its own
 * axes and turned about its upright axis, both about its pivot, the point of the part that lands where the camera's
 * drawing has its origin. The house pivots on its floor's middle. Lengths are in house widths, turns in degrees.
 * Reused frame after frame, so a frame allocates nothing. Main thread only.
 */
final class PartPlacement {
    private float pivotX, pivotY, pivotZ;
    private float scaleX = 1, scaleY = 1, scaleZ = 1;
    private float turn;

    /** Pivots the part on its point {@code x}, {@code y}, {@code z}, in its own coordinates. */
    PartPlacement pivotAt(float x, float y, float z) {
        pivotX = x;
        pivotY = y;
        pivotZ = z;
        return this;
    }

    /** Squashes or stretches the part by {@code x} across, {@code y} up and down and {@code z} in depth; 1 leaves it as built. */
    PartPlacement scale(float x, float y, float z) {
        scaleX = x;
        scaleY = y;
        scaleZ = z;
        return this;
    }

    /** Turns the part {@code degrees} about its upright axis, its front swinging toward +x; 0 faces the camera's resting way. */
    PartPlacement turn(float degrees) {
        turn = degrees;
        return this;
    }

    float pivotX() { return pivotX; }

    float pivotY() { return pivotY; }

    float pivotZ() { return pivotZ; }

    float scaleX() { return scaleX; }

    float scaleY() { return scaleY; }

    float scaleZ() { return scaleZ; }

    float turn() { return turn; }
}
