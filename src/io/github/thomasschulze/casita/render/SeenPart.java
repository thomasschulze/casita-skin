// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * A part of the solid figure as this frame sees it, already placed and laid flat by the {@link OrthoCamera}: how near
 * it is, so a {@link DepthOrder} can draw a group of parts far to near, and how it is drawn.
 */
interface SeenPart {
    /**
     * How near the part lies: its distance along the camera's line of sight from the figure's origin, positive toward
     * the camera, in unscaled house widths, before any shift the group's owner adds on the drawing. Comparable only
     * within one {@link DepthOrder} group: of two parts there, the one with more is nearer.
     */
    float depth();

    /**
     * Draws the part, {@code opacity} visible, 0 to 1, in the camera's drawing coordinates ({@link OrthoCamera}), on a
     * painter whose origin the group's owner has set: the resting floor ({@link BodyFrame#enterRestingFloor}), moved
     * by whatever that owner adds, such as the board's offset; an implementation may add its own sideways shift, as a
     * shoe does.
     */
    void draw(Painter painter, float opacity);
}
