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
    private final PathSink intoChanging = into(changing);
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
        fillAlong(path(outline), fromX, fromY, toX, toY, fromArgb, blends.outline(fromArgb, toArgb));
    }

    @Override public void fillRoundedPolygon(float[] points, float[] cornerCuts, int argb) { canvas.drawPath(changing(points, cornerCuts), fill(argb)); }

    @Override public void fillRoundedPolygonGradient(float[] points, float[] cornerCuts, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) {
        fillAlong(changing(points, cornerCuts), fromX, fromY, toX, toY, fromArgb, blends.outline(fromArgb, toArgb));
    }

    @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
        fillAlong(path(outline), fromX, fromY, toX, toY, argbs[0], blends.outline(argbs, shares));
    }

    @Override public void fillRoundedPolygonGradient(float[] points, float[] cornerCuts, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
        fillAlong(changing(points, cornerCuts), fromX, fromY, toX, toY, argbs[0], blends.outline(argbs, shares));
    }

    /** Fills {@code path} with {@code blend}, the one last asked for, laid from y 0 at the first point to y 1 at the second; in {@code plain} where the two are one. */
    private void fillAlong(Path path, float fromX, float fromY, float toX, float toY, int plain, Shader blend) {
        if (toX == fromX && toY == fromY) {
            canvas.drawPath(path, fill(plain));
            return;
        }
        // Turns y 1 onto the blend's length and direction: the rotation's sine and cosine, scaled by that length.
        outlineEnds.setSinCos(-(toX - fromX), toY - fromY);
        outlineEnds.postTranslate(fromX, fromY);
        blend.setLocalMatrix(outlineEnds);
        canvas.drawPath(path, blended(blend));
    }

    @Override public void fillShapes(float[] points, int corners, int count, boolean soft, int argb) {
        changing.rewind();
        Outline.traceShapes(points, corners, count, soft, intoChanging);
        canvas.drawPath(changing, fill(argb));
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
        outline.trace(into(path));
        return path;
    }

    /** What adds each step of an outline to {@code path}. */
    private static PathSink into(Path path) {
        return new PathSink() {
            @Override public void moveTo(float x, float y) { path.moveTo(x, y); }
            @Override public void lineTo(float x, float y) { path.lineTo(x, y); }
            @Override public void quadTo(float controlX, float controlY, float x, float y) { path.quadTo(controlX, controlY, x, y); }
            @Override public void close() { path.close(); }
        };
    }
}
