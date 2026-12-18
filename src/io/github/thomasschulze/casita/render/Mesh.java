// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.Arrays;

/**
 * A solid made of flat, convex facets, in its part's own coordinates: x to the right, y down and z out of its front
 * ({@link PartPlacement} sets the frames out), in house widths, such as the house's body lengths with its middle at
 * 0, 0, 0. Each facet's corners run clockwise as seen from outside the solid on a screen with y down; its normal,
 * Newell's algebraic cross product of those corners, then points out of the solid.
 * Immutable.
 */
final class Mesh {
    private final float[] vertices;
    private final int[][] facets;
    private final float[] normals;
    private final float[] middle = new float[3];

    /** The mesh with {@code vertices} as x, y, z triples and {@code facets} as lists of vertex indices, wound as the class says. */
    Mesh(float[] vertices, int[][] facets) {
        if (vertices.length % 3 != 0) throw new IllegalArgumentException("vertices are x, y, z triples, got " + vertices.length + " numbers");
        this.vertices = vertices.clone();
        this.facets = new int[facets.length][];
        for (int f = 0; f < facets.length; f++) {
            if (facets[f].length < 3) throw new IllegalArgumentException("facet " + f + " needs at least 3 corners");
            for (int v : facets[f]) {
                if (v < 0 || 3 * v >= vertices.length) throw new IllegalArgumentException("facet " + f + " names a missing vertex " + v);
            }
            this.facets[f] = facets[f].clone();
        }
        normals = new float[3 * facets.length];
        for (int f = 0; f < facets.length; f++) newellNormal(f);
        for (int v = 0; v < vertexCount(); v++) {
            for (int axis = 0; axis < 3; axis++) middle[axis] += vertices[3 * v + axis] / vertexCount();
        }
    }

    int vertexCount() { return vertices.length / 3; }

    int facetCount() { return facets.length; }

    float x(int vertex) { return vertices[3 * vertex]; }

    float y(int vertex) { return vertices[3 * vertex + 1]; }

    float z(int vertex) { return vertices[3 * vertex + 2]; }

    /** The x, y or z ({@code axis} 0, 1 or 2) of the middle of the mesh's vertices, where its depth is told from. */
    float middle(int axis) { return middle[axis]; }

    /** How many corners {@code facet} has. */
    int cornerCount(int facet) { return facets[facet].length; }

    /** The vertex at corner {@code corner} of {@code facet}. */
    int corner(int facet, int corner) { return facets[facet][corner]; }

    /** The x, y or z ({@code axis} 0, 1 or 2) of {@code facet}'s outward unit normal. */
    float normal(int facet, int axis) { return normals[3 * facet + axis]; }

    /** The most corners any facet has, so a caller can size one array for every facet. */
    int mostCorners() {
        int most = 0;
        for (int[] facet : facets) most = Math.max(most, facet.length);
        return most;
    }

    @Override public String toString() {
        return "Mesh(" + vertexCount() + " vertices, " + facetCount() + " facets: " + Arrays.deepToString(facets) + ")";
    }

    /** Newell's normal, which holds for any flat polygon, however its corners are spaced. */
    private void newellNormal(int f) {
        int[] facet = facets[f];
        float nx = 0, ny = 0, nz = 0;
        for (int i = 0; i < facet.length; i++) {
            int a = facet[i], b = facet[(i + 1) % facet.length];
            nx += (y(a) - y(b)) * (z(a) + z(b));
            ny += (z(a) - z(b)) * (x(a) + x(b));
            nz += (x(a) - x(b)) * (y(a) + y(b));
        }
        float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (!(length > 0)) throw new IllegalArgumentException("facet " + f + " has no area");
        normals[3 * f] = nx / length;
        normals[3 * f + 1] = ny / length;
        normals[3 * f + 2] = nz / length;
    }
}
