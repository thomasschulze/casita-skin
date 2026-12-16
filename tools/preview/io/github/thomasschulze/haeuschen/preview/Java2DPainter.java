// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.preview;

import io.github.thomasschulze.haeuschen.render.Outline;
import io.github.thomasschulze.haeuschen.render.Painter;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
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

    @Override public void fillOutline(Outline outline, int argb) {
        Path2D.Float path = new Path2D.Float();
        for (Outline.Segment s : outline.segments()) {
            switch (s.kind) {
                case MOVE: path.moveTo(s.x1, s.y1); break;
                case LINE: path.lineTo(s.x1, s.y1); break;
                case QUAD: path.quadTo(s.x1, s.y1, s.x2, s.y2); break;
                default: throw new IllegalStateException();
            }
        }
        path.closePath();
        fill(path, argb);
    }

    @Override public void fillCircle(float cx, float cy, float r, int argb) { fill(new Ellipse2D.Float(cx - r, cy - r, 2 * r, 2 * r), argb); }
    @Override public void fillOval(float l, float t, float r, float b, int argb) { fill(new Ellipse2D.Float(l, t, r - l, b - t), argb); }
    @Override public void fillRoundRect(float l, float t, float r, float b, float radius, int argb) {
        fill(new RoundRectangle2D.Float(l, t, r - l, b - t, 2 * radius, 2 * radius), argb);
    }
    @Override public void fillArc(float l, float t, float r, float b, float start, float sweep, int argb) {
        fill(new Arc2D.Float(l, t, r - l, b - t, -start, -sweep, Arc2D.PIE), argb);
    }
    @Override public void strokeArc(float l, float t, float r, float b, float start, float sweep, float width, int argb) {
        stroke(new Arc2D.Float(l, t, r - l, b - t, -start, -sweep, Arc2D.OPEN), width, argb);
    }
    @Override public void strokeLine(float x1, float y1, float x2, float y2, float width, int argb) {
        stroke(new Line2D.Float(x1, y1, x2, y2), width, argb);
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
