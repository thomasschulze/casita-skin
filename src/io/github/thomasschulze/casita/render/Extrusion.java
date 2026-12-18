// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * A flat shape pushed out into a solid of even depth: a front wall facing +z, a back wall and a strip of side
 * walls between their rims, as the solid house is made from {@link CasitaGeometry#HOUSE} and the board's deck, its
 * wheels and the shoes from their side views. The shape must be convex, so each wall is one flat, convex facet.
 */
final class Extrusion {
    /** The facet of every extrusion that faces +z, its front, and the one opposite it. */
    static final int FRONT = 0, BACK = 1;

    private Extrusion() {}

    /**
     * {@code outline} pushed out {@code depth} deep, centred on z = 0, each of its curves cut into {@code piecesPerCurve}
     * straight pieces. The front wall is facet {@link #FRONT}, the back wall {@link #BACK}, then the side walls in order
     * round the rim. Refuses an outline that is not convex.
     */
    static Mesh of(Outline outline, float depth, int piecesPerCurve) {
        if (!(depth > 0)) throw new IllegalArgumentException("depth must be positive, was " + depth);
        return between(OutlinePoints.of(outline, piecesPerCurve), -depth / 2, depth / 2);
    }

    /**
     * The polygon through the x, y pairs of {@code rim}, in either direction, pushed out from {@code backZ} to {@code
     * frontZ}, {@code frontZ} the greater: facets as {@link #of(Outline, float, int)} has them. Refuses a rim of an odd
     * count of numbers, or one that is not convex.
     */
    static Mesh between(float[] rim, float backZ, float frontZ) {
        if (!(frontZ > backZ)) throw new IllegalArgumentException("the front must lie nearer than the back, was " + backZ + " to " + frontZ);
        if (rim.length % 2 != 0) throw new IllegalArgumentException("the rim must hold x, y pairs, was " + rim.length + " numbers");
        int n = rim.length / 2;
        if (!convex(rim)) throw new IllegalArgumentException("the outline must be convex");
        // Clockwise on screen (positive signed area) makes the front wall face +z.
        boolean clockwise = signedArea(rim) > 0;
        float[] vertices = new float[6 * n];
        for (int i = 0; i < n; i++) {
            int at = clockwise ? i : n - 1 - i;
            for (int side = 0; side < 2; side++) {
                int v = 3 * (i + side * n);
                vertices[v] = rim[2 * at];
                vertices[v + 1] = rim[2 * at + 1];
                vertices[v + 2] = side == 0 ? frontZ : backZ;
            }
        }
        int[][] facets = new int[n + 2][];
        facets[FRONT] = new int[n];
        facets[BACK] = new int[n];
        for (int i = 0; i < n; i++) {
            facets[FRONT][i] = i;
            facets[BACK][i] = n + (n - 1 - i);
            int next = (i + 1) % n;
            facets[2 + i] = new int[] {i, n + i, n + next, next};
        }
        return new Mesh(vertices, facets);
    }

    /** Twice the area of the polygon through the x, y pairs, positive when it runs clockwise on a screen with y down. */
    private static float signedArea(float[] xy) {
        int n = xy.length / 2;
        float area = 0;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            area += xy[2 * i] * xy[2 * j + 1] - xy[2 * j] * xy[2 * i + 1];
        }
        return area;
    }

    /** Whether every corner of the polygon through the x, y pairs turns the same way, a straight run counting as either. */
    private static boolean convex(float[] xy) {
        int n = xy.length / 2;
        if (n < 3) return false;
        int way = 0;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n, k = (i + 2) % n;
            float turn = (xy[2 * j] - xy[2 * i]) * (xy[2 * k + 1] - xy[2 * j + 1]) - (xy[2 * j + 1] - xy[2 * i + 1]) * (xy[2 * k] - xy[2 * j]);
            if (Math.abs(turn) < 1e-9f) continue;
            int sign = turn > 0 ? 1 : -1;
            if (way == 0) way = sign;
            else if (sign != way) return false;
        }
        return way != 0;
    }
}
