// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.Arrays;

/**
 * One small convex solid of the figure with a color for each facet, such as a wheel, a piece of the board's deck or a
 * shoe's sole: placed and seen anew each frame, then drawn facet by facet, lit as {@link FacetShade} says. A convex
 * solid's facets seen never overlap, so they need no order among themselves. Reuses its own arrays, so a frame
 * allocates nothing. Main thread only.
 */
final class SolidPart implements SeenPart {
    private final ProjectedMesh seen;
    private final int[] facetColors;
    private final float[] corners;

    /** {@code mesh} with facet {@code f} in {@code facetColors[f]}. */
    SolidPart(Mesh mesh, int[] facetColors) {
        if (facetColors.length != mesh.facetCount()) {
            throw new IllegalArgumentException(mesh.facetCount() + " facets need as many colors, got " + facetColors.length);
        }
        seen = new ProjectedMesh(mesh);
        this.facetColors = facetColors.clone();
        corners = new float[2 * mesh.mostCorners()];
    }

    /** {@code mesh} all in {@code color}. */
    static SolidPart ofColor(Mesh mesh, int color) {
        int[] colors = new int[mesh.facetCount()];
        Arrays.fill(colors, color);
        return new SolidPart(mesh, colors);
    }

    /** Places the part by {@code place} and lays it flat as {@code camera} sees it, for {@link #draw} and {@link #depth}. */
    void see(OrthoCamera camera, PartPlacement place) { camera.project(place, seen); }

    /** Whether the camera sees the outside of {@code facet}, as last seen. */
    boolean isFacing(int facet) { return seen.isFacing(facet); }

    @Override public float depth() { return seen.depth(); }

    /** Fills each facet the camera sees in its color, lit as it is turned, {@code opacity} visible. */
    @Override public void draw(Painter painter, float opacity) {
        for (int f = 0; f < facetColors.length; f++) {
            if (!seen.isFacing(f)) continue;
            painter.fillPolygon(corners, seen.cornersInto(f, corners), Colors.fade(FacetShade.of(facetColors[f], seen, f), opacity));
        }
    }
}
