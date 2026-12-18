// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * The drawing operations the little house needs, so it can be drawn on an Android canvas on the kiosk and with
 * Java2D for previews and thumbnails. Colors are ARGB ints. Angles follow Android: 0 degrees points right and a
 * positive sweep turns clockwise on screen, where y grows downward. Strokes have round caps.
 */
public interface Painter {
    void save();
    void restore();
    void translate(float dx, float dy);
    void rotate(float degrees);
    void scale(float sx, float sy);
    void fillOutline(Outline outline, int argb);
    /**
     * Fills the outline with a smooth blend from {@code fromArgb} at {@code fromX}, {@code fromY} to {@code toArgb} at
     * {@code toX}, {@code toY}: the color changes only along the line between the two points, and beyond either point
     * it stays that point's color.
     */
    void fillOutlineGradient(Outline outline, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb);
    void fillCircle(float cx, float cy, float radius, int argb);
    void fillOval(float left, float top, float right, float bottom, int argb);
    void fillRoundRect(float left, float top, float right, float bottom, float radius, int argb);
    /** A wedge of the oval in the box, closed through its center: a sweep of 180 is a half disc. */
    void fillArc(float left, float top, float right, float bottom, float startDegrees, float sweepDegrees, int argb);
    void strokeArc(float left, float top, float right, float bottom, float startDegrees, float sweepDegrees, float width, int argb);
    void strokeLine(float x1, float y1, float x2, float y2, float width, int argb);
    /** Fills the box with a smooth blend from {@code topArgb} along its top edge to {@code bottomArgb} along its bottom edge. */
    void fillVerticalGradient(float left, float top, float right, float bottom, int topArgb, int bottomArgb);
}
