// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * The convex hull of points on the drawing, the silhouette of a convex solid as seen. Reused frame after frame with
 * arrays sized once for the most points it takes, so it allocates nothing. Main thread only.
 */
final class ConvexHull {
    private final int[] order;
    private final float[] hull;
    private int cornerCount;

    /** A hull for up to {@code mostPoints} points. */
    ConvexHull(int mostPoints) {
        order = new int[mostPoints];
        hull = new float[2 * (mostPoints + 1)];
    }

    /** Wraps the hull round the first {@code pointCount} x, y pairs of {@code xy}, replacing the one before (Andrew's monotone chain). */
    void wrap(float[] xy, int pointCount) {
        if (pointCount > order.length) throw new IllegalArgumentException("room for " + order.length + " points, got " + pointCount);
        for (int i = 0; i < pointCount; i++) order[i] = i;
        // Insertion sort by x, then y: the few dozen corners of a low-poly solid need nothing faster.
        for (int i = 1; i < pointCount; i++) {
            int point = order[i], j = i - 1;
            while (j >= 0 && before(xy, point, order[j])) {
                order[j + 1] = order[j];
                j--;
            }
            order[j + 1] = point;
        }
        cornerCount = 0;
        for (int i = 0; i < pointCount; i++) push(xy, order[i], 2);
        for (int i = pointCount - 2, lower = cornerCount + 1; i >= 0; i--) push(xy, order[i], lower);
        // The chain ends on its first point again.
        if (cornerCount > 1) cornerCount--;
    }

    /** How many corners the hull has. */
    int cornerCount() { return cornerCount; }

    /** The hull's corners as x, y pairs, in order round it; only the first {@link #cornerCount()} pairs count. */
    float[] corners() { return hull; }

    private void push(float[] xy, int point, int keep) {
        float x = xy[2 * point], y = xy[2 * point + 1];
        while (cornerCount >= keep
                && turn(hull[2 * cornerCount - 4], hull[2 * cornerCount - 3], hull[2 * cornerCount - 2], hull[2 * cornerCount - 1], x, y) <= 0) {
            cornerCount--;
        }
        hull[2 * cornerCount] = x;
        hull[2 * cornerCount + 1] = y;
        cornerCount++;
    }

    private static boolean before(float[] xy, int a, int b) {
        return xy[2 * a] < xy[2 * b] || (xy[2 * a] == xy[2 * b] && xy[2 * a + 1] < xy[2 * b + 1]);
    }

    /** Positive when a, b, c turn one way, negative the other, 0 in a line. */
    private static float turn(float ax, float ay, float bx, float by, float cx, float cy) {
        return (bx - ax) * (cy - ay) - (by - ay) * (cx - ax);
    }
}
