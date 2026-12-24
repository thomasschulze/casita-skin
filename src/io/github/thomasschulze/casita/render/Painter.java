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
    /**
     * Fills the outline with a smooth blend through several colors along the line from {@code fromX}, {@code fromY} to
     * {@code toX}, {@code toY}: {@code argbs[i]} at {@code shares[i]} of the way, and beyond either point that end's
     * color. At least two stops, the shares rising from 0 to 1. The painter keeps neither array.
     */
    void fillOutlineGradient(Outline outline, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares);
    /**
     * Fills {@link Outline#roundedPolygon(float[], float[])} of {@code points} and {@code cornerCuts}, for a shape that
     * changes on every frame: the painter keeps neither array, nor anything made of them.
     */
    default void fillRoundedPolygon(float[] points, float[] cornerCuts, int argb) { fillOutline(Outline.roundedPolygon(points, cornerCuts), argb); }
    /** {@link #fillRoundedPolygon} with the blend of {@link #fillOutlineGradient(Outline, float, float, int, float, float, int)}. */
    default void fillRoundedPolygonGradient(float[] points, float[] cornerCuts, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) {
        fillOutlineGradient(Outline.roundedPolygon(points, cornerCuts), fromX, fromY, fromArgb, toX, toY, toArgb);
    }
    /** {@link #fillRoundedPolygon} with the blend of {@link #fillOutlineGradient(Outline, float, float, float, float, int[], float[])}. */
    default void fillRoundedPolygonGradient(float[] points, float[] cornerCuts, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
        fillOutlineGradient(Outline.roundedPolygon(points, cornerCuts), fromX, fromY, toX, toY, argbs, shares);
    }
    /**
     * Fills the first {@code count} shapes in {@code points}, each of {@code corners} corners as x, y pairs, as one path in
     * one color: for many small things that change on every frame, such as drops of rain, at the cost of one call. All
     * must run the same way round, so where two overlap both stay filled. {@code soft} ones are rounded as far as their
     * edges allow. The painter does not keep the array.
     */
    void fillShapes(float[] points, int corners, int count, boolean soft, int argb);
    void fillCircle(float cx, float cy, float radius, int argb);
    void fillOval(float left, float top, float right, float bottom, int argb);
    void fillRoundRect(float left, float top, float right, float bottom, float radius, int argb);
    /** A wedge of the oval in the box, closed through its center: a sweep of 180 is a half disc. */
    void fillArc(float left, float top, float right, float bottom, float startDegrees, float sweepDegrees, int argb);
    void strokeArc(float left, float top, float right, float bottom, float startDegrees, float sweepDegrees, float width, int argb);
    void strokeLine(float x1, float y1, float x2, float y2, float width, int argb);
    /**
     * Fills the box with a smooth blend down through several colors: {@code argbs[i]} at {@code shares[i]} of the way
     * from its top edge, 0, to its bottom edge, 1. At least two stops, the shares rising from 0 to 1. The painter keeps
     * neither array, so they may be written anew for the next frame.
     */
    void fillVerticalGradient(float left, float top, float right, float bottom, int[] argbs, float[] shares);
    /**
     * A disc of light: {@code argb} in the middle, fading out to nothing at {@code radius} along one smooth curve, flat
     * in the middle and at the rim, so neither a core nor a rim shows. Half way out it is half as strong.
     */
    void fillGlow(float cx, float cy, float radius, int argb);
    /**
     * A disc shaded as a ball or a puff: {@code litArgb} where the light falls, blending smoothly to {@code shadeArgb} on
     * the far rim. {@code lightX}, {@code lightY} is where the light stands as seen from the middle, up to a length of 1
     * for a light from the side; the shorter it is, the more the light comes from the front, at 0 with the whole rim in
     * the shade. Both colors may be translucent.
     */
    void fillBall(float cx, float cy, float radius, float lightX, float lightY, int litArgb, int shadeArgb);
}
