// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * A flat wall of the solid house as it lands on the drawing: an affine map that a {@link Painter} can take with its
 * translate, rotate and scale alone, so the face, drawn flat as the flat look draws it, lands on the turned and tipped
 * front wall. A wall seen straight on, without perspective, is always such a map. Reused frame after frame: {@link
 * #set} it, then {@link #enter} it. Main thread only.
 */
final class WallMap {
    private float shiftX, shiftY, firstTurn, scaleX, scaleY, secondTurn;

    /**
     * Sets the map that carries x, y to {@code a} x + {@code c} y + {@code shiftX}, {@code b} x + {@code d} y +
     * {@code shiftY}. It is split into a turn, a scale (negative when the map mirrors) and a second turn.
     */
    void set(float a, float b, float c, float d, float shiftX, float shiftY) {
        this.shiftX = shiftX;
        this.shiftY = shiftY;
        // The closed-form split of a 2 by 2 matrix into turn, scale and turn: [a c; b d] = R(first) S R(second).
        float e = (a + d) / 2, f = (a - d) / 2, g = (b + c) / 2, h = (b - c) / 2;
        float q = (float) Math.hypot(e, h), r = (float) Math.hypot(f, g);
        double a1 = Math.atan2(g, f), a2 = Math.atan2(h, e);
        scaleX = q + r;
        scaleY = q - r;
        firstTurn = (float) Math.toDegrees((a2 + a1) / 2);
        secondTurn = (float) Math.toDegrees((a2 - a1) / 2);
    }

    /** Moves {@code painter} onto the wall: afterwards it draws in the wall's own lengths. */
    void enter(Painter painter) {
        painter.translate(shiftX, shiftY);
        painter.rotate(firstTurn);
        painter.scale(scaleX, scaleY);
        painter.rotate(secondTurn);
    }
}
