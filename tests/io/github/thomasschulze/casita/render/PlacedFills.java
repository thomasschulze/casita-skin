// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.stream.Collectors;

/** A painter that keeps each fill with its place on the screen, whatever the canvas was moved, turned and stretched by. */
final class PlacedFills extends CasitaRendererTest.Recorder {
    /** What filled a shape. */
    enum Kind { CIRCLE, GLOW, BALL, OUTLINE, SHADED, GRADIENT }

    /** One fill: what it was, its box on the screen, its color or the two it blends between and, where shaded, from and to which points on the screen. */
    static final class Fill {
        final Kind kind;
        final float left, top, right, bottom;
        final int from, to;
        final float startX, startY, endX, endY;
        /** Points along its edge on the screen, as x, y pairs. */
        private final float[] points;

        private Fill(Kind kind, AffineTransform canvas, float[] points, int from, int to, float... ends) {
            this.kind = kind;
            this.from = from;
            this.to = to;
            this.points = new float[points.length];
            canvas.transform(points, 0, this.points, 0, points.length / 2);
            Rectangle2D.Float box = new Rectangle2D.Float(this.points[0], this.points[1], 0, 0);
            for (int i = 2; i < points.length; i += 2) box.add(this.points[i], this.points[i + 1]);
            left = box.x;
            top = box.y;
            right = box.x + box.width;
            bottom = box.y + box.height;
            canvas.transform(ends, 0, ends, 0, ends.length / 2);
            startX = ends[0];
            startY = ends[1];
            endX = ends[2];
            endY = ends[3];
        }

        float x() { return (left + right) / 2; }
        float y() { return (top + bottom) / 2; }
        float width() { return right - left; }
        float height() { return bottom - top; }
        float alpha() { return Math.max(from >>> 24, to >>> 24) / 255f; }
        /** How much of the screen it covers, in pixels, whatever its color. */
        double area() { return CasitaRendererTest.area(points); }
        /** How near to and how far from {@code x}, {@code y} the shape's edge comes. */
        float nearest(float x, float y) { return reach(x, y, false); }
        float farthest(float x, float y) { return reach(x, y, true); }
        /** How far {@code x}, {@code y} lies from the nearest place on the shape's edge. */
        double distanceTo(float x, float y) { return HouseShapeTest.distanceToOutline(points, x, y); }
        private float reach(float x, float y, boolean far) {
            double reach = far ? 0 : Double.MAX_VALUE;
            for (int i = 0; i < points.length; i += 2) {
                double distance = Math.hypot(points[i] - x, points[i + 1] - y);
                reach = far ? Math.max(reach, distance) : Math.min(reach, distance);
            }
            return (float) reach;
        }
        /** The lowest point of its edge straight below or above {@code x}, or negative infinity if it does not reach there. */
        float lowestAt(float x) {
            float lowest = Float.NEGATIVE_INFINITY;
            for (int i = 0, before = points.length - 2; i < points.length; before = i, i += 2) {
                float x0 = points[before], x1 = points[i];
                if ((x0 - x) * (x1 - x) > 0 || x0 == x1) continue;
                float y = points[before + 1] + (points[i + 1] - points[before + 1]) * (x - x0) / (x1 - x0);
                lowest = Math.max(lowest, y);
            }
            return lowest;
        }
        /** Whether {@code x}, {@code y} lies inside its edge. */
        boolean covers(float x, float y) { return x >= left && x <= right && y >= top && y <= bottom && PixelGrid.inside(points, x, y); }
        /** Whether it is a disc, not stretched along a line. */
        boolean isRound() { return farthest(x(), y()) < 1.05f * nearest(x(), y()); }
        /** Whether it reaches more than {@code inset} into a screen of that size. */
        boolean reachesInto(float width, float height, float inset) { return right > inset && left < width - inset && bottom > inset && top < height - inset; }
        /** How strong a glow is at the point, 0 to 1, as {@link Painter#fillGlow} has it fall off. */
        float glowAt(float x, float y) { return alpha() * Easing.smooth(1 - (float) Math.hypot((x - x()) / (width() / 2), (y - y()) / (height() / 2))); }
        boolean isIn(int argb) { return (from & 0xFFFFFF) == (argb & 0xFFFFFF); }
        @Override public String toString() {
            return kind + " " + hex(from) + " " + hex(to) + " [" + left + ", " + top + ", " + right + ", " + bottom + "]";
        }
    }

    /** The points along each outline, kept as a scene draws the same outlines on every frame. */
    private static final Map<Outline, float[]> POINTS = new WeakHashMap<>();

    final List<Fill> fills = new ArrayList<>();
    private final MovedCanvas canvas = new MovedCanvas();

    List<Fill> of(Kind kind) { return fills.stream().filter(f -> f.kind == kind).collect(Collectors.toList()); }

    /** The only fill of {@code kind}. */
    Fill only(Kind kind) {
        List<Fill> all = of(kind);
        assert all.size() == 1 : "one " + kind + ": " + all;
        return all.get(0);
    }

    @Override public void save() { super.save(); canvas.save(); }
    @Override public void restore() { super.restore(); canvas.restore(); }
    @Override public void translate(float dx, float dy) { super.translate(dx, dy); canvas.translate(dx, dy); }
    @Override public void rotate(float degrees) { canvas.rotate(degrees); }
    @Override public void scale(float sx, float sy) { canvas.scale(sx, sy); }

    @Override public void fillOutline(Outline outline, int argb) {
        super.fillOutline(outline, argb);
        add(Kind.OUTLINE, pointsOf(outline), argb, argb);
    }
    @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) {
        super.fillOutlineGradient(outline, fromX, fromY, fromArgb, toX, toY, toArgb);
        add(Kind.SHADED, pointsOf(outline), fromArgb, toArgb, fromX, fromY, toX, toY);
    }
    @Override public void fillVerticalGradient(float left, float top, float right, float bottom, int[] argbs, float[] shares) {
        super.fillVerticalGradient(left, top, right, bottom, argbs, shares);
        add(Kind.GRADIENT, new float[] {left, top, right, top, right, bottom, left, bottom}, argbs[0], argbs[argbs.length - 1]);
    }
    @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
        super.fillOutlineGradient(outline, fromX, fromY, toX, toY, argbs, shares);
        add(Kind.SHADED, pointsOf(outline), argbs[0], argbs[argbs.length - 1], fromX, fromY, toX, toY);
    }
    @Override public void fillCircle(float cx, float cy, float radius, int argb) {
        super.fillCircle(cx, cy, radius, argb);
        add(Kind.CIRCLE, disc(cx, cy, radius), argb, argb);
    }
    @Override public void fillGlow(float cx, float cy, float radius, int argb) {
        super.fillGlow(cx, cy, radius, argb);
        add(Kind.GLOW, disc(cx, cy, radius), argb, argb);
    }
    @Override public void fillBall(float cx, float cy, float radius, float lightX, float lightY, int litArgb, int shadeArgb) {
        super.fillBall(cx, cy, radius, lightX, lightY, litArgb, shadeArgb);
        add(Kind.BALL, disc(cx, cy, radius), litArgb, shadeArgb);
    }

    private void add(Kind kind, float[] points, int from, int to) { add(kind, points, from, to, 0, 0, 0, 0); }
    private void add(Kind kind, float[] points, int from, int to, float... ends) { fills.add(new Fill(kind, canvas.toScreen(), points, from, to, ends)); }

    private static float[] pointsOf(Outline outline) { return POINTS.computeIfAbsent(outline, o -> o.points(8, Float.MAX_VALUE)); }

    private static float[] disc(float cx, float cy, float radius) {
        float[] points = new float[2 * 72];
        for (int i = 0; i < 72; i++) {
            points[2 * i] = cx + radius * (float) Math.cos(Math.PI * i / 36);
            points[2 * i + 1] = cy + radius * (float) Math.sin(Math.PI * i / 36);
        }
        return points;
    }
}
