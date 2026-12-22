// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.Arrays;

/** A rounded polygon traced straight into a path is the outline the same corners make, step for step. */
public final class OutlineTest {
    private static final float[] SQUARE = {0, 0, 10, 0, 10, 10, 0, 10};
    private static final float[] SOCK = {0.11f, 0.42f, 0.04f, 0.43f, 0.02f, 0.61f, 0.16f, 0.58f};

    public static void main(String[] args) {
        aTracedPolygonTakesTheOutlinesSteps();
        insetIntoMovesTheCornersAsInsetDoes();
        System.out.println("OutlineTest passed");
    }

    static void aTracedPolygonTakesTheOutlinesSteps() {
        float[][] polygons = {SQUARE, SOCK, {0, 0, 4, 1, 1, 5}};
        float[][] cuts = {{0, 0, 0, 0}, {0.002f, 0.002f, 0.002f, 0.002f}, {Float.MAX_VALUE, 1, 0.5f}};
        for (int i = 0; i < polygons.length; i++) {
            Steps traced = new Steps(), outline = new Steps();
            Outline.traceRoundedPolygon(polygons[i], cuts[i], traced);
            traced.close();
            Outline.roundedPolygon(polygons[i], cuts[i]).trace(outline);
            assert traced.steps.toString().equals(outline.steps.toString()) : "the same steps: " + traced.steps + " against " + outline.steps;
        }
        Steps bowed = new Steps();
        Outline.roundedPolygon(SQUARE, new float[] {1, 1, 1, 1}, new float[] {0, 2, 0, -2}).trace(bowed);
        assert bowed.steps.toString().contains("quad 5.0,-2.0 9.0,0.0") : "a bowed edge still bows: " + bowed.steps;
    }

    static void insetIntoMovesTheCornersAsInsetDoes() {
        for (float by : new float[] {0.006f, -0.006f, 1}) {
            for (float[] polygon : new float[][] {SQUARE, SOCK}) {
                float[] into = new float[polygon.length];
                Outline.insetInto(polygon, by, into);
                assert Arrays.equals(into, Outline.inset(polygon, by)) : "the same corners: " + Arrays.toString(into);
            }
        }
    }

    /** The steps of a path, written down exactly. */
    private static final class Steps implements PathSink {
        final StringBuilder steps = new StringBuilder();
        @Override public void moveTo(float x, float y) { steps.append("move ").append(x).append(',').append(y).append('\n'); }
        @Override public void lineTo(float x, float y) { steps.append("line ").append(x).append(',').append(y).append('\n'); }
        @Override public void quadTo(float controlX, float controlY, float x, float y) {
            steps.append("quad ").append(controlX).append(',').append(controlY).append(' ').append(x).append(',').append(y).append('\n');
        }
        @Override public void close() { steps.append("close\n"); }
    }
}
