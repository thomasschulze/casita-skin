// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.preview;

import io.github.thomasschulze.casita.render.Outline;
import io.github.thomasschulze.casita.render.Painter;
import io.github.thomasschulze.casita.render.PathSink;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayDeque;
import java.util.Deque;

/** Draws with Java2D, for previews and thumbnails rendered off the kiosk. Java2D turns arcs the other way round. */
final class Java2DPainter implements Painter {
    private final Graphics2D graphics;
    private final Deque<AffineTransform> saved = new ArrayDeque<>();

    Java2DPainter(Graphics2D graphics) { this.graphics = graphics; }

    @Override public void save() { saved.push(graphics.getTransform()); }
    @Override public void restore() { graphics.setTransform(saved.pop()); }
    @Override public void translate(float dx, float dy) { graphics.translate(dx, dy); }
    @Override public void rotate(float degrees) { graphics.rotate(Math.toRadians(degrees)); }
    @Override public void scale(float sx, float sy) { graphics.scale(sx, sy); }

    @Override public void fillOutline(Outline outline, int argb) { fill(path(outline), argb); }

    @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) {
        graphics.setPaint(new GradientPaint(fromX, fromY, new Color(fromArgb, true), toX, toY, new Color(toArgb, true)));
        graphics.fill(path(outline));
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

    @Override public void fillVerticalGradient(float left, float top, float right, float bottom, int topArgb, int bottomArgb) {
        graphics.setPaint(new GradientPaint(0, top, new Color(topArgb, true), 0, bottom, new Color(bottomArgb, true)));
        graphics.fill(new Rectangle2D.Float(left, top, right - left, bottom - top));
    }

    private static Path2D.Float path(Outline outline) {
        Path2D.Float path = new Path2D.Float();
        outline.trace(new PathSink() {
            @Override public void moveTo(float x, float y) { path.moveTo(x, y); }
            @Override public void lineTo(float x, float y) { path.lineTo(x, y); }
            @Override public void quadTo(float controlX, float controlY, float x, float y) { path.quadTo(controlX, controlY, x, y); }
            @Override public void close() { path.closePath(); }
        });
        return path;
    }

    private void fill(java.awt.Shape shape, int argb) {
        graphics.setColor(new Color(argb, true));
        graphics.fill(shape);
    }

    private void stroke(java.awt.Shape shape, float width, int argb) {
        graphics.setColor(new Color(argb, true));
        graphics.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        graphics.draw(shape);
    }
}
