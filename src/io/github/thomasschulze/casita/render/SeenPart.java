// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * A part of the solid figure as this frame sees it, already placed and laid flat by the {@link OrthoCamera}: how near
 * it is, so a {@link DepthOrder} can draw a group of parts far to near, and how it is drawn.
 */
interface SeenPart {
    /** How far toward the viewer the part lies, in house widths: of two parts, the one with more is nearer. */
    float depth();

    /** Draws the part on the drawing, {@code opacity} visible, 0 to 1. */
    void draw(Painter painter, float opacity);
}
