// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RectangularShape;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Records where on the screen each thing is drawn, whatever moves and turns of the canvas lead there, with what it costs. */
final class Marks implements Painter {
    /** Draws the moment {@code seconds} of something on the clock. */
    interface Scene { void draw(Painter painter, float seconds); }

    /** One thing drawn: its middle and size on the screen, how far it leans and its color. */
    static final class Mark {
        final String kind;
        /** The middle, and the box around it. */
        final float x, y, left, top, right, bottom;
        final int argb;
        /** Where a ball's light comes from on the screen, in degrees counterclockwise from the right. */
        double lightDegrees = Double.NaN;
        private final Shape shape;

        Mark(String kind, AffineTransform canvas, float left, float top, float right, float bottom, int argb) {
            this.kind = kind;
            this.argb = argb;
            float[] middle = {(left + right) / 2, (top + bottom) / 2};
            canvas.transform(middle, 0, middle, 0, 1);
            x = middle[0];
            y = middle[1];
            boolean round = kind.equals("circle") || kind.equals("oval") || kind.equals("glow") || kind.equals("ball");
            RectangularShape flat = round ? new Ellipse2D.Float() : new Rectangle2D.Float();
            flat.setFrame(left, top, right - left, bottom - top);
            shape = canvas.createTransformedShape(flat);
            Rectangle2D box = shape.getBounds2D();
            this.left = (float) box.getMinX();
            this.top = (float) box.getMinY();
            this.right = (float) box.getMaxX();
            this.bottom = (float) box.getMaxY();
        }

        float alpha() { return (argb >>> 24) / 255f; }
        float tall() { return bottom - top; }
        float wide() { return right - left; }
        boolean within(float width, float height) { return shape.intersects(0, 0, width, height); }
        /** Whether it shows further in than {@code edge} from the screen's edge. */
        boolean seen(float edge, float width, float height) { return argb >>> 24 > 8 && Math.max(wide(), tall()) > 1 && shape.intersects(edge, edge, width - 2 * edge, height - 2 * edge); }
        @Override public String toString() { return kind + " " + CasitaRendererTest.Recorder.hex(argb) + " at " + x + ", " + y + " sized " + wide() + " by " + tall(); }
    }

    final List<Mark> all = new ArrayList<>();
    final SkyBudgetTest.Meter cost;
    private final float width, height;

    Marks(float width, float height) {
        this.width = width;
        this.height = height;
        cost = new SkyBudgetTest.Meter(width, height);
    }

    static Marks of(Scene scene, float seconds, float width, float height) {
        Marks marks = new Marks(width, height);
        scene.draw(marks, seconds);
        assert marks.cost.canvas.isAllRestored() : "every save is restored";
        return marks;
    }

    /** The marks of one kind, in the order drawn. */
    List<Mark> of(String kind) {
        List<Mark> marks = new ArrayList<>();
        for (Mark mark : all) if (mark.kind.equals(kind)) marks.add(mark);
        return marks;
    }

    /** The marks that show on the screen. */
    List<Mark> visible() {
        List<Mark> visible = new ArrayList<>();
        for (Mark mark : all) if (mark.within(width, height) && mark.argb >>> 24 > 0) visible.add(mark);
        return visible;
    }

    /**
     * Holds that over {@code forSeconds} nothing on the screen jumps: from one hundredth of a second to the next each thing
     * moves at most {@code most} pixels and its strength changes by at most a tenth, unless it goes out or comes in over
     * the screen's edge.
     */
    static void assertNothingJumps(String what, Scene scene, float from, float forSeconds, float most, float width, float height) {
        Marks before = of(scene, from, width, height);
        for (int step = 1; step <= forSeconds * 100; step++) {
            Marks after = of(scene, from + step / 100f, width, height);
            for (Mark mark : before.all) if (mark.seen(most, width, height)) assert after.holds(mark, most) : what + " loses, after " + (from + step / 100f) + " s, " + mark;
            for (Mark mark : after.all) if (mark.seen(most, width, height)) assert before.holds(mark, most) : what + " gains, after " + (from + step / 100f) + " s, " + mark;
            before = after;
        }
    }

    /** Whether something like {@code other} is here, at most {@code most} pixels from it. */
    private boolean holds(Mark other, float most) {
        for (Mark mark : all) {
            if (mark.kind.equals(other.kind) && Math.hypot(mark.x - other.x, mark.y - other.y) <= most && Math.abs(mark.alpha() - other.alpha()) <= 0.1f) return true;
        }
        return false;
    }

    private void mark(String kind, float left, float top, float right, float bottom, int argb) { all.add(new Mark(kind, cost.canvas.toScreen(), left, top, right, bottom, argb)); }

    public void save() { cost.save(); }
    public void restore() { cost.restore(); }
    public void translate(float dx, float dy) { cost.translate(dx, dy); }
    public void rotate(float degrees) { cost.rotate(degrees); }
    public void scale(float sx, float sy) { cost.scale(sx, sy); }

    public void fillOutline(Outline outline, int argb) {
        cost.fillOutline(outline, argb);
        outline("outline", outline, argb);
    }
    public void fillOutlineGradient(Outline outline, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) {
        cost.fillOutlineGradient(outline, fromX, fromY, fromArgb, toX, toY, toArgb);
        outline("shaded", outline, fromArgb);
    }
    @Override
    public void fillOutlineGradient(Outline outline, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
        cost.fillOutlineGradient(outline, fromX, fromY, toX, toY, argbs, shares);
        outline("shaded", outline, argbs[0]);
    }
    private void outline(String kind, Outline outline, int argb) {
        float left = Float.MAX_VALUE, top = Float.MAX_VALUE, right = -Float.MAX_VALUE, bottom = -Float.MAX_VALUE;
        float[] points = outline.points(4, Float.MAX_VALUE);
        for (int i = 0; i < points.length; i += 2) {
            left = Math.min(left, points[i]);
            right = Math.max(right, points[i]);
            top = Math.min(top, points[i + 1]);
            bottom = Math.max(bottom, points[i + 1]);
        }
        mark(kind, left, top, right, bottom, argb);
    }
    /** Each of the shapes is a mark. */
    public void fillShapes(float[] points, int corners, int count, boolean soft, int argb) {
        cost.fillShapes(points, corners, count, soft, argb);
        float[] cuts = new float[corners];
        Arrays.fill(cuts, soft ? Float.MAX_VALUE : 0);
        for (int shape = 0; shape < count; shape++) {
            outline("shape", Outline.roundedPolygon(Arrays.copyOfRange(points, 2 * corners * shape, 2 * corners * (shape + 1)), cuts), argb);
        }
    }
    public void fillCircle(float cx, float cy, float r, int argb) {
        cost.fillCircle(cx, cy, r, argb);
        mark("circle", cx - r, cy - r, cx + r, cy + r, argb);
    }
    public void fillOval(float l, float t, float r, float b, int argb) {
        cost.fillOval(l, t, r, b, argb);
        mark("oval", l, t, r, b, argb);
    }
    public void fillRoundRect(float l, float t, float r, float b, float radius, int argb) {
        cost.fillRoundRect(l, t, r, b, radius, argb);
        mark("roundRect", l, t, r, b, argb);
    }
    public void fillArc(float l, float t, float r, float b, float start, float sweep, int argb) {
        cost.fillArc(l, t, r, b, start, sweep, argb);
        mark("arc", l, t, r, b, argb);
    }
    public void strokeArc(float l, float t, float r, float b, float start, float sweep, float w, int argb) {
        cost.strokeArc(l, t, r, b, start, sweep, w, argb);
        mark("strokeArc", l, t, r, b, argb);
    }
    public void strokeLine(float x1, float y1, float x2, float y2, float w, int argb) {
        cost.strokeLine(x1, y1, x2, y2, w, argb);
        mark("line", Math.min(x1, x2), Math.min(y1, y2), Math.max(x1, x2), Math.max(y1, y2), argb);
    }
    public void fillVerticalGradient(float l, float t, float r, float b, int[] argbs, float[] shares) {
        cost.fillVerticalGradient(l, t, r, b, argbs, shares);
        mark("gradient", l, t, r, b, argbs[0]);
    }
    public void fillGlow(float cx, float cy, float r, int argb) {
        cost.fillGlow(cx, cy, r, argb);
        mark("glow", cx - r, cy - r, cx + r, cy + r, argb);
    }
    public void fillBall(float cx, float cy, float r, float lightX, float lightY, int litArgb, int shadeArgb) {
        cost.fillBall(cx, cy, r, lightX, lightY, litArgb, shadeArgb);
        mark("ball", cx - r, cy - r, cx + r, cy + r, litArgb);
        Point2D.Float light = new Point2D.Float();
        cost.canvas.toScreen().deltaTransform(new Point2D.Float(lightX, lightY), light);
        all.get(all.size() - 1).lightDegrees = Math.toDegrees(Math.atan2(-light.y, light.x));
    }
}
