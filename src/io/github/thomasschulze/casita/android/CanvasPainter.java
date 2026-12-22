// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.android;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import io.github.thomasschulze.casita.render.KeptBlends;
import io.github.thomasschulze.casita.render.Outline;
import io.github.thomasschulze.casita.render.Painter;
import io.github.thomasschulze.casita.render.PathSink;
import java.util.Map;
import java.util.WeakHashMap;

/** Draws on an Android canvas. Reuse one per view and point it at each frame's canvas with {@link #on(Canvas)}. */
final class CanvasPainter implements Painter {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** Fills with a blend of colors, dithered so a faint one, such as a night sky, shows no bands. */
    private final Paint blended = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    /** The shaders, each made once for a unit shape that the canvas lays where it goes, and once for all fades of it. */
    private final KeptBlends<Shader> blends = new KeptBlends<>(new KeptBlends.Maker<Shader>() {
        @Override public Shader down(int[] argbs, float[] shares) {
            return new LinearGradient(0, 0, 0, 1, argbs, shares, Shader.TileMode.CLAMP);
        }
        @Override public Shader around(float centerX, float radius, int[] argbs, float[] shares) {
            return new RadialGradient(centerX, 0, radius, argbs, shares, Shader.TileMode.CLAMP);
        }
    });
    /** Turns and stretches an outline's blend onto its ends, as the outline itself stays where it is. */
    private final Matrix outlineEnds = new Matrix();
    private final RectF box = new RectF();
    /** The light {@link #fillBall} last drew in, and its angle in degrees. */
    private float lastLightX = Float.NaN, lastLightY = Float.NaN, lastLightDegrees;
    /** Outlines are immutable and few, so each becomes an Android path once. */
    private final Map<Outline, Path> paths = new WeakHashMap<>();
    /** The path a shape that changes on every frame is traced into, made once and emptied for each. */
    private final Path changing = new Path();
    private final PathSink intoChanging = new PathSink() {
        @Override public void moveTo(float x, float y) { changing.moveTo(x, y); }
        @Override public void lineTo(float x, float y) { changing.lineTo(x, y); }
        @Override public void quadTo(float controlX, float controlY, float x, float y) { changing.quadTo(controlX, controlY, x, y); }
        @Override public void close() { changing.close(); }
    };
    private Canvas canvas;

    CanvasPainter() {
        fill.setStyle(Paint.Style.FILL);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        blended.setStyle(Paint.Style.FILL);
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

    @Override public void fillOutline(Outline outline, int argb) { canvas.drawPath(path(outline), fill(argb)); }

    @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) {
        fillGradient(path(outline), fromX, fromY, fromArgb, toX, toY, toArgb);
    }

    @Override public void fillRoundedPolygon(float[] points, float[] cornerCuts, int argb) { canvas.drawPath(changing(points, cornerCuts), fill(argb)); }

    @Override public void fillRoundedPolygonGradient(float[] points, float[] cornerCuts, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) {
        fillGradient(changing(points, cornerCuts), fromX, fromY, fromArgb, toX, toY, toArgb);
    }

    /** Fills {@code path} with a blend from {@code fromArgb} at the first point to {@code toArgb} at the second. */
    private void fillGradient(Path path, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) {
        if (toX == fromX && toY == fromY) {
            canvas.drawPath(path, fill(fromArgb));
            return;
        }
        fillAlong(path, fromX, fromY, toX, toY, blends.outline(fromArgb, toArgb));
    }

    @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
        if (toX == fromX && toY == fromY) {
            fillOutline(outline, argbs[0]);
            return;
        }
        fillAlong(path(outline), fromX, fromY, toX, toY, blends.outline(argbs, shares));
    }

    /** Fills {@code path} with {@code blend}, the one last asked for, laid from y 0 at the first point to y 1 at the second. */
    private void fillAlong(Path path, float fromX, float fromY, float toX, float toY, Shader blend) {
        // Turns y 1 onto the blend's length and direction: the rotation's sine and cosine, scaled by that length.
        outlineEnds.setSinCos(-(toX - fromX), toY - fromY);
        outlineEnds.postTranslate(fromX, fromY);
        blend.setLocalMatrix(outlineEnds);
        canvas.drawPath(path, blended(blend));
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

    @Override public void fillArc(float left, float top, float right, float bottom, float startDegrees, float sweepDegrees, int argb) {
        box.set(left, top, right, bottom);
        canvas.drawArc(box, startDegrees, sweepDegrees, true, fill(argb));
    }

    @Override public void strokeArc(float left, float top, float right, float bottom, float startDegrees, float sweepDegrees, float width, int argb) {
        box.set(left, top, right, bottom);
        canvas.drawArc(box, startDegrees, sweepDegrees, false, stroke(width, argb));
    }

    @Override public void strokeLine(float x1, float y1, float x2, float y2, float width, int argb) {
        canvas.drawLine(x1, y1, x2, y2, stroke(width, argb));
    }

    @Override public void fillVerticalGradient(float left, float top, float right, float bottom, int[] argbs, float[] shares) {
        Shader blend = blends.down(argbs, shares);
        canvas.save();
        canvas.translate(0, top);
        canvas.scale(1, bottom - top);
        canvas.drawRect(left, 0, right, 1, blended(blend));
        canvas.restore();
    }

    @Override public void fillGlow(float cx, float cy, float radius, int argb) {
        fillUnitDisc(cx, cy, radius, 0, blends.glow(argb));
    }

    @Override public void fillBall(float cx, float cy, float radius, float lightX, float lightY, int litArgb, int shadeArgb) {
        if (lightX != lastLightX || lightY != lastLightY) {
            lastLightDegrees = (float) Math.toDegrees(Math.atan2(lightY, lightX));
            lastLightX = lightX;
            lastLightY = lightY;
        }
        fillUnitDisc(cx, cy, radius, lastLightDegrees, blends.ball(lightX, lightY, litArgb, shadeArgb));
    }

    private void fillUnitDisc(float cx, float cy, float radius, float degrees, Shader blend) {
        canvas.save();
        canvas.translate(cx, cy);
        canvas.rotate(degrees);
        canvas.scale(radius, radius);
        canvas.drawCircle(0, 0, 1, blended(blend));
        canvas.restore();
    }

    /** The paint for {@code blend}, the one last asked for. */
    private Paint blended(Shader blend) {
        blended.setShader(blend);
        blended.setAlpha(blends.alpha());
        return blended;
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

    /** The rounded polygon through {@code points}, traced anew into the one path kept for shapes that change. */
    private Path changing(float[] points, float[] cornerCuts) {
        changing.rewind();
        Outline.traceRoundedPolygon(points, cornerCuts, intoChanging);
        changing.close();
        return changing;
    }

    private Path path(Outline outline) {
        Path path = paths.get(outline);
        if (path == null) {
            path = toPath(outline);
            paths.put(outline, path);
        }
        return path;
    }

    private static Path toPath(Outline outline) {
        Path path = new Path();
        outline.trace(new PathSink() {
            @Override public void moveTo(float x, float y) { path.moveTo(x, y); }
            @Override public void lineTo(float x, float y) { path.lineTo(x, y); }
            @Override public void quadTo(float controlX, float controlY, float x, float y) { path.quadTo(controlX, controlY, x, y); }
            @Override public void close() { path.close(); }
        });
        return path;
    }
}
