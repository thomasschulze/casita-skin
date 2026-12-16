// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import java.util.ArrayList;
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
        int count = points.length / 2;
        if (points.length % 2 != 0 || cornerCuts.length != count || count < 3) {
            throw new IllegalArgumentException("Need at least 3 x, y pairs and one corner cut per corner, got "
                    + points.length + " coordinates and " + cornerCuts.length + " corner cuts");
        }
        List<Step> steps = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            float cx = points[2 * i], cy = points[2 * i + 1];
            int prev = (i + count - 1) % count, next = (i + 1) % count;
            float[] in = toward(cx, cy, points[2 * prev], points[2 * prev + 1], cornerCuts[i]);
            float[] out = toward(cx, cy, points[2 * next], points[2 * next + 1], cornerCuts[i]);
            boolean first = i == 0;
            steps.add(sink -> {
                if (first) sink.moveTo(in[0], in[1]);
                else sink.lineTo(in[0], in[1]);
            });
            steps.add(sink -> sink.quadTo(cx, cy, out[0], out[1]));
        }
        return new Outline(steps);
    }

    private static float[] toward(float fromX, float fromY, float toX, float toY, float distance) {
        float dx = toX - fromX, dy = toY - fromY;
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        float t = length == 0 ? 0 : Math.min(0.5f, distance / length);
        return new float[] {fromX + dx * t, fromY + dy * t};
    }
}
