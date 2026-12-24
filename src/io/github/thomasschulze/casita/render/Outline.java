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

    /** The same with every corner cut {@code cut} long. */
    static Outline scaled(float[] points, float cut, float scale) {
        float[] cuts = new float[points.length / 2];
        Arrays.fill(cuts, cut);
        return scaled(points, cuts, scale);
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
        if (bows.length != points.length / 2) throw new IllegalArgumentException("Need one bow per corner, got " + bows.length);
        Recorded recorded = new Recorded();
        tracePolygon(points, cornerCuts, bows, recorded);
        return new Outline(recorded.steps);
    }

    /**
     * Traces {@link #roundedPolygon(float[], float[])} of {@code points} and {@code cornerCuts} into {@code sink}, short
     * of closing it, and keeps nothing: for a shape that changes on every frame, which a painter draws through one path.
     */
    public static void traceRoundedPolygon(float[] points, float[] cornerCuts, PathSink sink) { tracePolygon(points, cornerCuts, null, sink); }

    /** Traces the shapes of {@link Painter#fillShapes} into {@code sink}, each closed, and keeps nothing. */
    public static void traceShapes(float[] points, int corners, int count, boolean soft, PathSink sink) {
        for (int shape = 0; shape < count; shape++) {
            int first = 2 * corners * shape;
            if (soft) sink.moveTo((points[first + 2 * corners - 2] + points[first]) / 2, (points[first + 2 * corners - 1] + points[first + 1]) / 2);
            else sink.moveTo(points[first], points[first + 1]);
            for (int k = soft ? 0 : 1; k < corners; k++) {
                int at = first + 2 * k, next = first + 2 * ((k + 1) % corners);
                float x = points[at], y = points[at + 1];
                // Rounded, the curve runs from the middle of one edge to the middle of the next.
                if (soft) sink.quadTo(x, y, (x + points[next]) / 2, (y + points[next + 1]) / 2);
                else sink.lineTo(x, y);
            }
            sink.close();
        }
    }

    /** The steps of a rounded polygon, its edges bowed by {@code bows} unless that is null, into {@code sink}, short of closing it. */
    private static void tracePolygon(float[] points, float[] cornerCuts, float[] bows, PathSink sink) {
        int count = points.length / 2;
        if (points.length % 2 != 0 || cornerCuts.length != count || count < 3) {
            throw new IllegalArgumentException("Need at least 3 x, y pairs and one corner cut per corner, got "
                    + points.length + " coordinates and " + cornerCuts.length + " corner cuts");
        }
        for (int i = 0; i < count; i++) {
            float cx = points[2 * i], cy = points[2 * i + 1];
            int prev = (i + count - 1) % count, next = (i + 1) % count;
            float prevX = points[2 * prev], prevY = points[2 * prev + 1], nextX = points[2 * next], nextY = points[2 * next + 1];
            float in = share(cx, cy, prevX, prevY, cornerCuts[i]), out = share(cx, cy, nextX, nextY, cornerCuts[i]);
            float inX = cx + (prevX - cx) * in, inY = cy + (prevY - cy) * in;
            if (i == 0) {
                sink.moveTo(inX, inY);
            } else if (bows == null || bows[i] == 0) {
                sink.lineTo(inX, inY);
            } else {
                // The control point bows the edge out by half of the bow.
                float from = share(prevX, prevY, cx, cy, cornerCuts[prev]);
                float fromX = prevX + (cx - prevX) * from, fromY = prevY + (cy - prevY) * from;
                float dx = inX - fromX, dy = inY - fromY, length = (float) Math.sqrt(dx * dx + dy * dy);
                sink.quadTo((fromX + inX) / 2 + bows[i] * dy / length, (fromY + inY) / 2 - bows[i] * dx / length, inX, inY);
            }
            // A sharp corner is reached already.
            if (cornerCuts[i] != 0) sink.quadTo(cx, cy, cx + (nextX - cx) * out, cy + (nextY - cy) * out);
        }
    }

    /** Keeps the steps traced into it, as an outline replays them. */
    private static final class Recorded implements PathSink {
        final List<Step> steps = new ArrayList<>();
        @Override public void moveTo(float x, float y) { steps.add(sink -> sink.moveTo(x, y)); }
        @Override public void lineTo(float x, float y) { steps.add(sink -> sink.lineTo(x, y)); }
        @Override public void quadTo(float controlX, float controlY, float x, float y) { steps.add(sink -> sink.quadTo(controlX, controlY, x, y)); }
        @Override public void close() {}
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

    /**
     * The polygon through {@code points} moved in by {@code by} all round, out if it is negative: each corner along the
     * middle between its two edges' inward sides.
     */
    static float[] inset(float[] points, float by) {
        float[] moved = new float[points.length];
        insetInto(points, by, moved);
        return moved;
    }

    /** {@link #inset} of {@code points} by {@code by}, written into {@code into}, as long as they: for a shape that moves on every frame. */
    static void insetInto(float[] points, float by, float[] into) {
        int count = points.length / 2;
        float area = 0;
        for (int i = 0, j = count - 1; i < count; j = i++) area += points[2 * j] * points[2 * i + 1] - points[2 * i] * points[2 * j + 1];
        float inward = area > 0 ? 1 : -1;
        for (int i = 0; i < count; i++) {
            int before = (i + count - 1) % count, after = (i + 1) % count;
            float inX = normalX(points, before, i, inward), inY = normalY(points, before, i, inward);
            float mx = inX + normalX(points, i, after, inward), my = inY + normalY(points, i, after, inward), length = (float) Math.hypot(mx, my);
            float along = length > 1e-6f ? by / Math.max(0.35f, (mx * inX + my * inY) / length) / length : 0;
            into[2 * i] = points[2 * i] + mx * along;
            into[2 * i + 1] = points[2 * i + 1] + my * along;
        }
    }

    /** The unit normal of the edge from point {@code from} to point {@code to}, toward the inside: its x, then its y. */
    private static float normalX(float[] points, int from, int to, float inward) {
        float dx = points[2 * to] - points[2 * from], dy = points[2 * to + 1] - points[2 * from + 1], length = (float) Math.hypot(dx, dy);
        return length < 1e-6f ? 0 : -dy / length * inward;
    }

    private static float normalY(float[] points, int from, int to, float inward) {
        float dx = points[2 * to] - points[2 * from], dy = points[2 * to + 1] - points[2 * from + 1], length = (float) Math.hypot(dx, dy);
        return length < 1e-6f ? 0 : dx / length * inward;
    }

    /** How far a point {@code distance} from {@code fromX}, {@code fromY} toward {@code toX}, {@code toY} lies along the way, at most half of it. */
    private static float share(float fromX, float fromY, float toX, float toY, float distance) {
        float dx = toX - fromX, dy = toY - fromY;
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        return length == 0 ? 0 : Math.min(0.5f, distance / length);
    }
}
