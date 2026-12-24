// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * Many small shapes of one color, gathered over a frame and filled in one call ({@link Painter#fillShapes}): drops as
 * rounds, pixel cells as boxes. All run clockwise, so where two overlap both stay filled. It keeps its points from frame
 * to frame, so nothing is allocated; a shape that no longer fits is left out. Main thread only.
 */
final class ShapeBatch {
    /** The corners of each shape, and how many shapes one batch holds. */
    static final int CORNERS = 8, MOST = 128;
    /** How far out a round's corners lie, as shares of its radii, so that the curve between them keeps its size. */
    private static final float OUT = 1.08f;
    private static final float[] COS = new float[CORNERS], SIN = new float[CORNERS];

    static {
        for (int k = 0; k < CORNERS; k++) {
            COS[k] = OUT * (float) Math.cos(2 * Math.PI * k / CORNERS);
            SIN[k] = OUT * (float) Math.sin(2 * Math.PI * k / CORNERS);
        }
    }

    private final float[] points = new float[2 * CORNERS * MOST];
    private int count;

    /** Empties it for the next frame. */
    void start() { count = 0; }

    /** How many shapes it holds. */
    int count() { return count; }

    /** Adds a round with its middle at {@code x}, {@code y}, {@code alongRadius} long to either side along the unit vector {@code alongX}, {@code alongY} and {@code acrossRadius} across it. */
    void round(float x, float y, float alongRadius, float acrossRadius, float alongX, float alongY) {
        if (!(alongRadius > 0) || !(acrossRadius > 0) || count == MOST) return;
        int at = 2 * CORNERS * count++;
        for (int k = 0; k < CORNERS; k++) {
            float along = alongRadius * COS[k], across = acrossRadius * SIN[k];
            points[at + 2 * k] = x + along * alongX - across * alongY;
            points[at + 2 * k + 1] = y + along * alongY + across * alongX;
        }
    }

    /** Adds a circle. */
    void circle(float x, float y, float radius) { round(x, y, radius, radius, 1, 0); }

    /** Adds a shape of four sharp corners, clockwise. */
    void quad(float ax, float ay, float bx, float by, float cx, float cy, float dx, float dy) {
        if (count == MOST) return;
        int at = 2 * CORNERS * count++;
        corner(at, ax, ay);
        corner(at + 4, bx, by);
        corner(at + 8, cx, cy);
        corner(at + 12, dx, dy);
    }

    /** Adds a shape of {@link #CORNERS} corners, clockwise, as x, y pairs. */
    void shape(float[] corners) {
        if (count < MOST) System.arraycopy(corners, 0, points, 2 * CORNERS * count++, 2 * CORNERS);
    }

    /** Adds an upright box. */
    void box(float left, float top, float right, float bottom) { quad(left, top, right, top, right, bottom, left, bottom); }

    /** A sharp corner takes two of the shape's. */
    private void corner(int at, float x, float y) {
        points[at] = points[at + 2] = x;
        points[at + 1] = points[at + 3] = y;
    }

    /** Fills all it holds in {@code argb}, with their corners rounded if {@code soft}; nothing if it is empty. */
    void paint(Painter painter, boolean soft, int argb) {
        if (count > 0) painter.fillShapes(points, CORNERS, count, soft, argb);
    }
}
