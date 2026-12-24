// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.preview;

import io.github.thomasschulze.casita.render.KeptBlends;
import io.github.thomasschulze.casita.render.Outline;
import io.github.thomasschulze.casita.render.Painter;
import io.github.thomasschulze.casita.render.PathSink;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.Paint;
import java.awt.RadialGradientPaint;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.NoninvertibleTransformException;
import java.awt.geom.Rectangle2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayDeque;
import java.util.Deque;

/** Draws with Java2D, for previews and thumbnails rendered off the kiosk. Java2D turns arcs the other way round. */
final class Java2DPainter implements Painter {
    private static final Shape UNIT_DISC = new Ellipse2D.Float(-1, -1, 2, 2);

    private final Graphics2D graphics;
    private final KeptBlends<Paint> blends = new KeptBlends<>(new KeptBlends.Maker<Paint>() {
        @Override public Paint down(int[] argbs, float[] shares) {
            return new LinearGradientPaint(0, 0, 0, 1, shares, colors(argbs));
        }
        @Override public Paint around(float centerX, float radius, int[] argbs, float[] shares) {
            return new RadialGradientPaint(centerX, 0, radius, shares, colors(argbs));
        }
    });
    private final Deque<AffineTransform> saved = new ArrayDeque<>();

    Java2DPainter(Graphics2D graphics) { this.graphics = graphics; }

    @Override public void save() { saved.push(graphics.getTransform()); }
    @Override public void restore() { graphics.setTransform(saved.pop()); }
    @Override public void translate(float dx, float dy) { graphics.translate(dx, dy); }
    @Override public void rotate(float degrees) { graphics.rotate(Math.toRadians(degrees)); }
    @Override public void scale(float sx, float sy) { graphics.scale(sx, sy); }

    @Override public void fillOutline(Outline outline, int argb) { fill(path(outline), argb); }

    @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) {
        if (toX == fromX && toY == fromY) {
            fillOutline(outline, fromArgb);
            return;
        }
        fillAlong(outline, fromX, fromY, toX, toY, blends.outline(fromArgb, toArgb));
    }

    @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
        if (toX == fromX && toY == fromY) {
            fillOutline(outline, argbs[0]);
            return;
        }
        fillAlong(outline, fromX, fromY, toX, toY, blends.outline(argbs, shares));
    }

    /**
     * Fills {@code outline} with {@code blend}, the one last asked for, laid from y 0 at the first point to y 1 at the
     * second, as the kiosk's canvas lays it. Java2D cannot move a paint on its own, so the canvas moves onto the blend's
     * line and the outline back by as much.
     */
    private void fillAlong(Outline outline, float fromX, float fromY, float toX, float toY, Paint blend) {
        float dx = toX - fromX, dy = toY - fromY;
        // Turns y 1 onto the line's length and direction, x 1 square to it, then moves 0, 0 to the first point.
        AffineTransform ontoLine = new AffineTransform(dy, -dx, dx, dy, fromX, fromY);
        Shape onBlend;
        try {
            onBlend = ontoLine.createInverse().createTransformedShape(path(outline));
        } catch (NoninvertibleTransformException e) {
            throw new AssertionError("a line between two points apart turns into a transform", e);
        }
        AffineTransform before = graphics.getTransform();
        graphics.transform(ontoLine);
        fillBlended(blend, onBlend);
        graphics.setTransform(before);
    }

    @Override public void fillShapes(float[] points, int corners, int count, boolean soft, int argb) {
        Path2D.Float path = new Path2D.Float();
        Outline.traceShapes(points, corners, count, soft, into(path));
        fill(path, argb);
    }

    @Override public void fillCircle(float cx, float cy, float radius, int argb) {
        fill(new Ellipse2D.Float(cx - radius, cy - radius, 2 * radius, 2 * radius), argb);
    }
    @Override public void fillOval(float left, float top, float right, float bottom, int argb) {
        fill(new Ellipse2D.Float(left, top, right - left, bottom - top), argb);
    }
    @Override public void fillRoundRect(float left, float top, float right, float bottom, float radius, int argb) {
        fill(new RoundRectangle2D.Float(left, top, right - left, bottom - top, 2 * radius, 2 * radius), argb);
    }
    @Override public void fillArc(float left, float top, float right, float bottom, float startDegrees, float sweepDegrees, int argb) {
        fill(new Arc2D.Float(left, top, right - left, bottom - top, -startDegrees, -sweepDegrees, Arc2D.PIE), argb);
    }
    @Override public void strokeArc(float left, float top, float right, float bottom, float startDegrees, float sweepDegrees, float width, int argb) {
        stroke(new Arc2D.Float(left, top, right - left, bottom - top, -startDegrees, -sweepDegrees, Arc2D.OPEN), width, argb);
    }
    @Override public void strokeLine(float x1, float y1, float x2, float y2, float width, int argb) {
        stroke(new Line2D.Float(x1, y1, x2, y2), width, argb);
    }

    @Override public void fillVerticalGradient(float left, float top, float right, float bottom, int[] argbs, float[] shares) {
        fillBlend(blends.down(argbs, shares), new Rectangle2D.Float(left, 0, right - left, 1), 0, top, 1, bottom - top, 0);
    }
    @Override public void fillGlow(float cx, float cy, float radius, int argb) {
        fillBlend(blends.glow(argb), UNIT_DISC, cx, cy, radius, radius, 0);
    }
    @Override public void fillBall(float cx, float cy, float radius, float lightX, float lightY, int litArgb, int shadeArgb) {
        fillBlend(blends.ball(lightX, lightY, litArgb, shadeArgb), UNIT_DISC, cx, cy, radius, radius, Math.atan2(lightY, lightX));
    }

    /** Fills {@code shape} with {@code blend}, as opaque as it was last asked for, both moved, stretched and turned onto the picture. */
    private void fillBlend(Paint blend, Shape shape, double dx, double dy, double sx, double sy, double radians) {
        AffineTransform before = graphics.getTransform();
        graphics.translate(dx, dy);
        graphics.scale(sx, sy);
        graphics.rotate(radians);
        fillBlended(blend, shape);
        graphics.setTransform(before);
    }

    /** Fills {@code shape} with {@code blend}, as opaque as it was last asked for. */
    private void fillBlended(Paint blend, Shape shape) {
        Composite composite = graphics.getComposite();
        graphics.setPaint(blend);
        graphics.setComposite(AlphaComposite.SrcOver.derive(blends.alpha() / 255f));
        graphics.fill(shape);
        graphics.setComposite(composite);
    }

    private static Color[] colors(int[] argbs) {
        Color[] colors = new Color[argbs.length];
        for (int i = 0; i < colors.length; i++) colors[i] = new Color(argbs[i], true);
        return colors;
    }

    private static Path2D.Float path(Outline outline) {
        Path2D.Float path = new Path2D.Float();
        outline.trace(into(path));
        return path;
    }

    private static PathSink into(Path2D.Float path) {
        return new PathSink() {
            @Override public void moveTo(float x, float y) { path.moveTo(x, y); }
            @Override public void lineTo(float x, float y) { path.lineTo(x, y); }
            @Override public void quadTo(float controlX, float controlY, float x, float y) { path.quadTo(controlX, controlY, x, y); }
            @Override public void close() { path.closePath(); }
        };
    }

    private void fill(Shape shape, int argb) {
        graphics.setColor(new Color(argb, true));
        graphics.fill(shape);
    }

    private void stroke(Shape shape, float width, int argb) {
        graphics.setColor(new Color(argb, true));
        graphics.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        graphics.draw(shape);
    }
}
