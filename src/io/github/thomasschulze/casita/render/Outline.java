// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** A closed shape made of lines and quadratic curves, independent of any drawing library. Immutable. */
public final class Outline {
    private interface Step {
        void replay(PathSink sink);
    }

    private final List<Step> steps;

    private Outline(List<Step> steps) { this.steps = Collections.unmodifiableList(steps); }

    /** Replays the shape into {@code sink}, ending with {@link PathSink#close()}. */
    public void trace(PathSink sink) {
        for (Step step : steps) step.replay(sink);
        sink.close();
    }

    /**
     * A polygon whose corners are rounded with quadratic curves. {@code points} holds x, y pairs and
     * {@code cornerCuts} one length per corner: how far from the corner along each edge the rounding starts.
     */
    public static Outline roundedPolygon(float[] points, float[] cornerCuts) {
        return roundedPolygon(points, cornerCuts, new float[points.length / 2]);
    }

    /**
     * {@link #roundedPolygon(float[], float[])} of {@code points} and {@code cornerCuts} made {@code scale} times as large,
     * as a drawing in large units builds its shapes. Neither array changes.
     */
    static Outline scaled(float[] points, float[] cornerCuts, float scale) {
        float[] scaledPoints = new float[points.length], scaledCuts = new float[cornerCuts.length];
        for (int i = 0; i < points.length; i++) scaledPoints[i] = points[i] * scale;
        for (int i = 0; i < cornerCuts.length; i++) scaledCuts[i] = cornerCuts[i] * scale;
        return roundedPolygon(scaledPoints, scaledCuts);
    }

    /** A polygon whose every corner is cut as far as its edges allow, so its outline runs on one curve through their middles. */
    static Outline smoothPolygon(float[] points) {
        float[] cuts = new float[points.length / 2];
        Arrays.fill(cuts, Float.MAX_VALUE);
        return roundedPolygon(points, cuts);
    }

    /**
     * A polygon whose corners are rounded, as {@link #roundedPolygon(float[], float[])} makes it, and whose edges bow
     * out: {@code bows} holds one length per corner, how far the control point of the edge running into that corner
     * lies out from the edge's middle, so the edge bulges out by half that. 0 keeps the edge straight. The polygon runs
     * clockwise on screen, y down, so out is to the left of the way it runs.
     */
    static Outline roundedPolygon(float[] points, float[] cornerCuts, float[] bows) {
        int count = points.length / 2;
        if (points.length % 2 != 0 || cornerCuts.length != count || bows.length != count || count < 3) {
            throw new IllegalArgumentException("Need at least 3 x, y pairs and one corner cut per corner, got "
                    + points.length + " coordinates and " + cornerCuts.length + " corner cuts");
        }
        List<Step> steps = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            float cx = points[2 * i], cy = points[2 * i + 1];
            int prev = (i + count - 1) % count, next = (i + 1) % count;
            float[] in = toward(cx, cy, points[2 * prev], points[2 * prev + 1], cornerCuts[i]);
            float[] out = toward(cx, cy, points[2 * next], points[2 * next + 1], cornerCuts[i]);
            if (i == 0) {
                steps.add(sink -> sink.moveTo(in[0], in[1]));
            } else if (bows[i] == 0) {
                steps.add(sink -> sink.lineTo(in[0], in[1]));
            } else {
                float[] from = toward(points[2 * prev], points[2 * prev + 1], cx, cy, cornerCuts[prev]);
                float[] control = bowed(from, in, bows[i]);
                steps.add(sink -> sink.quadTo(control[0], control[1], in[0], in[1]));
            }
            steps.add(sink -> sink.quadTo(cx, cy, out[0], out[1]));
        }
        return new Outline(steps);
    }

    /**
     * This shape as {@code axis} bends it. Each line and curve becomes a curve through where the axis takes its ends
     * and its middle; the edge that closes the shape back to its start too, so no edge stays straight.
     */
    Outline mapped(BentAxis axis) {
        List<Step> mapped = new ArrayList<>();
        trace(new PathSink() {
            private float startX, startY, x, y;
            @Override public void moveTo(float toX, float toY) {
                float mx = axis.x(toX, toY), my = axis.y(toX, toY);
                mapped.add(sink -> sink.moveTo(mx, my));
                startX = x = toX;
                startY = y = toY;
            }
            @Override public void lineTo(float toX, float toY) { curve((x + toX) / 2, (y + toY) / 2, toX, toY); }
            @Override public void quadTo(float controlX, float controlY, float toX, float toY) {
                curve((x + 2 * controlX + toX) / 4, (y + 2 * controlY + toY) / 4, toX, toY);
            }
            @Override public void close() {
                if (x != startX || y != startY) lineTo(startX, startY);
            }
            /** A curve from the current point to {@code toX}, {@code toY} that passes, bent, where its middle {@code midX}, {@code midY} goes. */
            private void curve(float midX, float midY, float toX, float toY) {
                float fromX = axis.x(x, y), fromY = axis.y(x, y), endX = axis.x(toX, toY), endY = axis.y(toX, toY);
                float controlX = 2 * axis.x(midX, midY) - (fromX + endX) / 2, controlY = 2 * axis.y(midX, midY) - (fromY + endY) / 2;
                mapped.add(sink -> sink.quadTo(controlX, controlY, endX, endY));
                x = toX;
                y = toY;
            }
        });
        return new Outline(mapped);
    }

    /**
     * Points along the shape, in order, as x, y pairs: {@code perCurve} along each curve, and along each straight edge
     * as many as keep them at most {@code maxStep} apart.
     */
    float[] points(int perCurve, float maxStep) {
        Points points = new Points(perCurve, maxStep);
        trace(points);
        return Arrays.copyOf(points.xy, points.size);
    }

    /** Collects the points along a shape into a growing array: a bent house makes them for each new shape. */
    private static final class Points implements PathSink {
        private final int perCurve;
        private final float maxStep;
        private float[] xy = new float[256];
        private int size;
        private float x, y;

        Points(int perCurve, float maxStep) {
            this.perCurve = perCurve;
            this.maxStep = maxStep;
        }

        @Override public void moveTo(float toX, float toY) { add(toX, toY); }

        @Override public void lineTo(float toX, float toY) {
            float fromX = x, fromY = y;
            int steps = Math.max(1, (int) Math.ceil(Math.hypot(toX - fromX, toY - fromY) / maxStep));
            for (int i = 1; i <= steps; i++) add(fromX + (toX - fromX) * i / steps, fromY + (toY - fromY) * i / steps);
        }

        @Override public void quadTo(float controlX, float controlY, float toX, float toY) {
            float fromX = x, fromY = y;
            for (int i = 1; i <= perCurve; i++) {
                float t = i / (float) perCurve, u = 1 - t;
                add(u * u * fromX + 2 * u * t * controlX + t * t * toX, u * u * fromY + 2 * u * t * controlY + t * t * toY);
            }
        }

        @Override public void close() {}

        private void add(float toX, float toY) {
            if (size + 2 > xy.length) xy = Arrays.copyOf(xy, 2 * xy.length);
            xy[size++] = toX;
            xy[size++] = toY;
            x = toX;
            y = toY;
        }
    }

    /** The control point that bows the edge from {@code from} to {@code to} out by half of {@code bow}. */
    private static float[] bowed(float[] from, float[] to, float bow) {
        float dx = to[0] - from[0], dy = to[1] - from[1];
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        return new float[] {(from[0] + to[0]) / 2 + bow * dy / length, (from[1] + to[1]) / 2 - bow * dx / length};
    }

    /**
     * The polygon through {@code points} moved in by {@code by} all round, out if it is negative: each corner along the
     * middle between its two edges' inward sides.
     */
    static float[] inset(float[] points, float by) {
        int count = points.length / 2;
        float area = 0;
        for (int i = 0, j = count - 1; i < count; j = i++) area += points[2 * j] * points[2 * i + 1] - points[2 * i] * points[2 * j + 1];
        float inward = area > 0 ? 1 : -1;
        float[] moved = new float[points.length];
        for (int i = 0; i < count; i++) {
            int before = (i + count - 1) % count, after = (i + 1) % count;
            float[] in = normal(points, before, i, inward), out = normal(points, i, after, inward);
            float mx = in[0] + out[0], my = in[1] + out[1], length = (float) Math.hypot(mx, my);
            float along = length > 1e-6f ? by / Math.max(0.35f, (mx * in[0] + my * in[1]) / length) / length : 0;
            moved[2 * i] = points[2 * i] + mx * along;
            moved[2 * i + 1] = points[2 * i + 1] + my * along;
        }
        return moved;
    }

    /** The unit normal of the edge from point {@code from} to point {@code to}, toward the inside. */
    private static float[] normal(float[] points, int from, int to, float inward) {
        float dx = points[2 * to] - points[2 * from], dy = points[2 * to + 1] - points[2 * from + 1], length = (float) Math.hypot(dx, dy);
        if (length < 1e-6f) return new float[] {0, 0};
        return new float[] {-dy / length * inward, dx / length * inward};
    }

    private static float[] toward(float fromX, float fromY, float toX, float toY, float distance) {
        float dx = toX - fromX, dy = toY - fromY;
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        float t = length == 0 ? 0 : Math.min(0.5f, distance / length);
        return new float[] {fromX + dx * t, fromY + dy * t};
    }
}
