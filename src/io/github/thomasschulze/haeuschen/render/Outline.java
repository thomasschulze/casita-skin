// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A closed shape made of lines and quadratic curves, independent of any drawing library. Immutable. */
public final class Outline {
    /** One step of the outline. MOVE and LINE use x1 and y1; QUAD uses the control point x1, y1 and the end x2, y2. */
    public static final class Segment {
        public enum Kind { MOVE, LINE, QUAD }

        public final Kind kind;
        public final float x1;
        public final float y1;
        public final float x2;
        public final float y2;

        Segment(Kind kind, float x1, float y1, float x2, float y2) {
            this.kind = kind;
            this.x1 = x1;
            this.y1 = y1;
            this.x2 = x2;
            this.y2 = y2;
        }
    }

    private final List<Segment> segments;

    private Outline(List<Segment> segments) { this.segments = Collections.unmodifiableList(segments); }

    /** The steps in order. The outline closes from the last point back to the first. */
    public List<Segment> segments() { return segments; }

    /**
     * A polygon whose corners are rounded with quadratic curves. {@code points} holds x, y pairs and {@code radii}
     * one cut length per corner: how far from the corner along each edge the rounding starts.
     */
    public static Outline roundedPolygon(float[] points, float[] radii) {
        int count = points.length / 2;
        if (points.length % 2 != 0 || radii.length != count || count < 3) throw new IllegalArgumentException("points and radii do not match");
        List<Segment> segments = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            float cx = points[2 * i], cy = points[2 * i + 1];
            int prev = (i + count - 1) % count, next = (i + 1) % count;
            float[] in = toward(cx, cy, points[2 * prev], points[2 * prev + 1], radii[i]);
            float[] out = toward(cx, cy, points[2 * next], points[2 * next + 1], radii[i]);
            segments.add(new Segment(i == 0 ? Segment.Kind.MOVE : Segment.Kind.LINE, in[0], in[1], 0, 0));
            segments.add(new Segment(Segment.Kind.QUAD, cx, cy, out[0], out[1]));
        }
        return new Outline(segments);
    }

    private static float[] toward(float fromX, float fromY, float toX, float toY, float distance) {
        float dx = toX - fromX, dy = toY - fromY;
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        float t = length == 0 ? 0 : Math.min(0.5f, distance / length);
        return new float[] {fromX + dx * t, fromY + dy * t};
    }
}
