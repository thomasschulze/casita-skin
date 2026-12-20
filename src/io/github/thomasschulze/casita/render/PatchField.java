// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * A field of fine things far off, such as rain or snow dust: a few patches, each one outline of many specks, side by side
 * over the whole screen and sliding along together. So hundreds of specks cost a few dozen calls. Immutable.
 */
final class PatchField {
    /** A patch's outline spans this many units, about a tablet's pixels, so a painter that makes it an image makes a sharp one. */
    static final float UNITS = 480;

    /** The patches take turns, so no two next to each other are alike. */
    private final Outline[] patches;
    /** A patch's side as a share of the screen's shorter side. */
    private final float size;
    /** How far specks hang out below their patch, in patches. */
    private final float overhang;

    PatchField(float size, float overhang, Outline... patches) {
        this.size = size;
        this.overhang = overhang;
        this.patches = patches;
    }

    /**
     * Draws the field in {@code color} after it slid {@code right} and {@code down} in all, on a canvas turned by the angle of
     * {@code cos} and {@code sin}, up to a quarter turn clockwise: the patches stand in rows on the screen and each leans with the canvas. It thins out by
     * {@code sheets} between two {@link RainSheets}, 0 for an even field.
     */
    void draw(Painter painter, float width, float height, double right, double down, float cos, float sin, float sheets, double seconds, int color) {
        float side = size * Math.min(width, height), unit = side / UNITS, lastX = 0, lastY = 0, lean = Math.abs(sin);
        int firstColumn = (int) Math.floor(-right / side - 1 - lean), lastColumn = (int) Math.floor((width - right) / side + (1 + overhang) * lean);
        int firstRow = (int) Math.floor(-down / side - 1 - overhang - lean), lastRow = (int) Math.floor((height - down) / side + lean);
        painter.save();
        painter.scale(unit, unit);
        for (int column = firstColumn; column <= lastColumn; column++) {
            for (int row = firstRow; row <= lastRow; row++) {
                float x = (float) (column * (double) side + right), y = (float) (row * (double) side + down);
                float turnedX = (x * cos + y * sin) / unit, turnedY = (y * cos - x * sin) / unit;
                painter.translate(turnedX - lastX, turnedY - lastY);
                painter.fillOutline(patches[Math.floorMod(column + 2 * row, patches.length)],
                        Colors.fade(color, RainSheets.densityAt((x + side / 2) / width, seconds, sheets)));
                lastX = turnedX;
                lastY = turnedY;
            }
        }
        painter.restore();
    }

    /**
     * One outline of many specks: they hang on a thread that runs past all of them and back the same way, so it has no
     * width itself. {@code shape} holds a speck's corners as x, y pairs around the point it hangs on, each scaled by its
     * {@code scales} and hung at its {@code xy}.
     */
    static Outline threaded(float[] xy, float[] scales, float[] shape) {
        int specks = scales.length;
        float[] points = new float[specks * (6 + shape.length)];
        int at = 0;
        for (int i = 0; i < specks; i++) {
            points[at++] = xy[2 * i];
            points[at++] = xy[2 * i + 1];
        }
        for (int i = specks - 1; i >= 0; i--) {
            points[at++] = xy[2 * i];
            points[at++] = xy[2 * i + 1];
            for (int k = 0; k < shape.length; k++) points[at++] = xy[2 * i + k % 2] + scales[i] * shape[k];
            points[at++] = xy[2 * i];
            points[at++] = xy[2 * i + 1];
        }
        return Outline.roundedPolygon(points, new float[points.length / 2]);
    }
}
