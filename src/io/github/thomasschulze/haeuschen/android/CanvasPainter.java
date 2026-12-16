// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.android;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import io.github.thomasschulze.haeuschen.render.Outline;
import io.github.thomasschulze.haeuschen.render.Painter;
import java.util.Map;
import java.util.WeakHashMap;

/** Draws on an Android canvas. Reuse one per view and point it at each frame's canvas with {@link #on(Canvas)}. */
final class CanvasPainter implements Painter {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    /** Outlines are immutable and few, so each becomes an Android path once. */
    private final Map<Outline, Path> paths = new WeakHashMap<>();
    private Canvas canvas;

    CanvasPainter() {
        fill.setStyle(Paint.Style.FILL);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
    }

    CanvasPainter on(Canvas canvas) {
        this.canvas = canvas;
        return this;
    }

    @Override public void save() { canvas.save(); }
    @Override public void restore() { canvas.restore(); }
    @Override public void translate(float dx, float dy) { canvas.translate(dx, dy); }
    @Override public void rotate(float degrees) { canvas.rotate(degrees); }
    @Override public void scale(float sx, float sy) { canvas.scale(sx, sy); }

    @Override public void fillOutline(Outline outline, int argb) {
        Path path = paths.get(outline);
        if (path == null) {
            path = toPath(outline);
            paths.put(outline, path);
        }
        canvas.drawPath(path, fill(argb));
    }

    @Override public void fillCircle(float cx, float cy, float radius, int argb) { canvas.drawCircle(cx, cy, radius, fill(argb)); }

    @Override public void fillOval(float left, float top, float right, float bottom, int argb) {
        box.set(left, top, right, bottom);
        canvas.drawOval(box, fill(argb));
    }

    @Override public void fillRoundRect(float left, float top, float right, float bottom, float radius, int argb) {
        box.set(left, top, right, bottom);
        canvas.drawRoundRect(box, radius, radius, fill(argb));
    }

    @Override public void fillArc(float left, float top, float right, float bottom, float start, float sweep, int argb) {
        box.set(left, top, right, bottom);
        canvas.drawArc(box, start, sweep, true, fill(argb));
    }

    @Override public void strokeArc(float left, float top, float right, float bottom, float start, float sweep, float width, int argb) {
        box.set(left, top, right, bottom);
        canvas.drawArc(box, start, sweep, false, stroke(width, argb));
    }

    @Override public void strokeLine(float x1, float y1, float x2, float y2, float width, int argb) {
        canvas.drawLine(x1, y1, x2, y2, stroke(width, argb));
    }

    private Paint fill(int argb) {
        fill.setColor(argb);
        return fill;
    }

    private Paint stroke(float width, int argb) {
        stroke.setStrokeWidth(width);
        stroke.setColor(argb);
        return stroke;
    }

    private static Path toPath(Outline outline) {
        Path path = new Path();
        for (Outline.Segment s : outline.segments()) {
            switch (s.kind) {
                case MOVE: path.moveTo(s.x1, s.y1); break;
                case LINE: path.lineTo(s.x1, s.y1); break;
                case QUAD: path.quadTo(s.x1, s.y1, s.x2, s.y2); break;
                default: throw new IllegalStateException("Unknown segment " + s.kind);
            }
        }
        path.close();
        return path;
    }
}
