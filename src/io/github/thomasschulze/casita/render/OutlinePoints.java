// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.Arrays;

/**
 * The corners of an {@link Outline} laid flat into a polygon: its lines as they are and each curve cut into a few
 * straight pieces, the low-poly look of the solid house. Built once per shape, not per frame.
 */
final class OutlinePoints implements PathSink {
    private final int piecesPerCurve;
    private float[] xy = new float[32];
    private int count;
    private float lastX, lastY;

    private OutlinePoints(int piecesPerCurve) { this.piecesPerCurve = piecesPerCurve; }

    /** The polygon through {@code outline}, x, y pairs in its own order, each curve cut into {@code piecesPerCurve} lines. */
    static float[] of(Outline outline, int piecesPerCurve) {
        if (piecesPerCurve < 1) throw new IllegalArgumentException("a curve needs at least one piece, got " + piecesPerCurve);
        OutlinePoints points = new OutlinePoints(piecesPerCurve);
        outline.trace(points);
        return Arrays.copyOf(points.xy, 2 * points.count);
    }

    @Override public void moveTo(float x, float y) { add(x, y); }

    @Override public void lineTo(float x, float y) { add(x, y); }

    @Override public void quadTo(float controlX, float controlY, float x, float y) {
        float fromX = lastX, fromY = lastY;
        for (int piece = 1; piece <= piecesPerCurve; piece++) {
            float t = piece / (float) piecesPerCurve, u = 1 - t;
            add(u * u * fromX + 2 * u * t * controlX + t * t * x, u * u * fromY + 2 * u * t * controlY + t * t * y);
        }
    }

    /** The polygon closes back to its first point by itself; a last point on top of the first is dropped. */
    @Override public void close() {
        if (count > 1 && xy[0] == lastX && xy[1] == lastY) count--;
    }

    private void add(float x, float y) {
        if (count > 0 && x == lastX && y == lastY) return;
        if (2 * count + 2 > xy.length) xy = Arrays.copyOf(xy, 2 * xy.length);
        xy[2 * count] = x;
        xy[2 * count + 1] = y;
        count++;
        lastX = x;
        lastY = y;
    }
}
