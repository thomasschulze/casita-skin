// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * A {@link Mesh} as one frame sees it through an {@link OrthoCamera}: where each vertex lands on the drawing, which way
 * each facet points as seen, so which facets the camera sees, and how near the mesh's middle is, so parts can be drawn
 * far to near. Made once per mesh and filled anew every frame, so a frame allocates nothing. Main thread only.
 */
final class ProjectedMesh {
    final Mesh mesh;
    /** Below this, a facet is seen edge-on or from behind and is left out. */
    private static final float FACING_FROM = 1e-4f;
    private final float[] xy;
    private final float[] normals;
    private float depth;

    ProjectedMesh(Mesh mesh) {
        this.mesh = mesh;
        xy = new float[2 * mesh.vertexCount()];
        normals = new float[3 * mesh.facetCount()];
    }

    void setPoint(int vertex, float x, float y) {
        xy[2 * vertex] = x;
        xy[2 * vertex + 1] = y;
    }

    void setNormal(int facet, float x, float y, float z) {
        normals[3 * facet] = x;
        normals[3 * facet + 1] = y;
        normals[3 * facet + 2] = z;
    }

    void setDepth(float towardCamera) { depth = towardCamera; }

    float x(int vertex) { return xy[2 * vertex]; }

    float y(int vertex) { return xy[2 * vertex + 1]; }

    /**
     * How near the mesh's middle lies: its distance along the camera's line of sight from the figure's origin, positive
     * toward the camera, in unscaled house widths. Of two parts, the one with more is nearer.
     */
    float depth() { return depth; }

    /** The x, y or z ({@code axis} 0, 1 or 2) of {@code facet}'s unit normal in the camera's frame: x right, y down, z toward the camera. */
    float normal(int facet, int axis) { return normals[3 * facet + axis]; }

    /** Whether the camera sees {@code facet}'s outside. In a convex solid the facets seen never overlap one another. */
    boolean isFacing(int facet) { return normals[3 * facet + 2] > FACING_FROM; }

    /** Wraps {@code hull} round the whole mesh as seen, which for a convex solid is its silhouette. */
    void silhouetteInto(ConvexHull hull) { hull.wrap(xy, mesh.vertexCount()); }

    /** Copies {@code facet}'s corners on the drawing into {@code xy} as x, y pairs and returns how many there are. */
    int cornersInto(int facet, float[] xy) {
        int corners = mesh.cornerCount(facet);
        for (int c = 0; c < corners; c++) {
            int v = mesh.corner(facet, c);
            xy[2 * c] = this.xy[2 * v];
            xy[2 * c + 1] = this.xy[2 * v + 1];
        }
        return corners;
    }
}
