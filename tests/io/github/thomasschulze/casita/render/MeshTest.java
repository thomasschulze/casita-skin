// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.HashMap;
import java.util.Map;

public final class MeshTest {
    public static void main(String[] args) {
        flattensTheHouseOutline();
        theSolidHouseIsClosed();
        itsNormalsPointOutAndAreUnitLength();
        itsWallsSitAtItsDepth();
        refusesBrokenMeshes();
        System.out.println("MeshTest passed");
    }

    /** Each rounded corner becomes its pieces, so the polygon keeps the outline's corners and adds points on the curves. */
    static void flattensTheHouseOutline() {
        float[] corners = OutlinePoints.of(CasitaGeometry.HOUSE, 1);
        assert corners.length == 2 * 10 : "a start and an end of the rounding at each of the five corners: " + corners.length / 2;
        float[] pieces = OutlinePoints.of(CasitaGeometry.HOUSE, 3);
        assert pieces.length == 2 * 20 : "two more points on each curve: " + pieces.length / 2;
        for (int i = 0; i < pieces.length / 2; i++) {
            assert pieces[2 * i] >= -CasitaGeometry.HALF_WIDTH - 1e-6f && pieces[2 * i] <= CasitaGeometry.HALF_WIDTH + 1e-6f;
            assert pieces[2 * i + 1] >= CasitaGeometry.ROOF_TIP_Y - 1e-6f && pieces[2 * i + 1] <= CasitaGeometry.FLOOR_Y + 1e-6f;
        }
        boolean refused = false;
        try { OutlinePoints.of(CasitaGeometry.HOUSE, 0); } catch (IllegalArgumentException expected) { refused = true; }
        assert refused : "a curve needs a piece";
    }

    /** Every edge is shared by exactly two facets, which run along it in opposite directions: no hole, no facet turned inside out. */
    static void theSolidHouseIsClosed() {
        Mesh house = SolidCasitaRenderer.HOUSE_MESH;
        Map<Long, Integer> edges = new HashMap<>();
        for (int f = 0; f < house.facetCount(); f++) {
            for (int c = 0; c < house.cornerCount(f); c++) {
                long from = house.corner(f, c), to = house.corner(f, (c + 1) % house.cornerCount(f));
                edges.merge(from * 100_000 + to, 1, Integer::sum);
            }
        }
        for (Map.Entry<Long, Integer> edge : edges.entrySet()) {
            long from = edge.getKey() / 100_000, to = edge.getKey() % 100_000;
            assert edge.getValue() == 1 : "each way once: " + from + " to " + to;
            assert edges.containsKey(to * 100_000 + from) : "the neighbour runs back along " + from + " to " + to;
        }
        assert house.facetCount() == 2 + 20 : "front, back and a wall for each edge of the rim: " + house.facetCount();
        assert house.facetCount() + 1 <= SolidCasitaRenderer.POLYGON_CAP : "the house and its silhouette fit the cap";
    }

    static void itsNormalsPointOutAndAreUnitLength() {
        Mesh house = SolidCasitaRenderer.HOUSE_MESH;
        float[] middle = new float[3];
        for (int v = 0; v < house.vertexCount(); v++) {
            middle[0] += house.x(v) / house.vertexCount();
            middle[1] += house.y(v) / house.vertexCount();
            middle[2] += house.z(v) / house.vertexCount();
        }
        for (int f = 0; f < house.facetCount(); f++) {
            float nx = house.normal(f, 0), ny = house.normal(f, 1), nz = house.normal(f, 2);
            assert Math.abs(nx * nx + ny * ny + nz * nz - 1) < 1e-5f : "unit length: facet " + f;
            float[] centre = new float[3];
            for (int c = 0; c < house.cornerCount(f); c++) {
                int v = house.corner(f, c);
                centre[0] += house.x(v) / house.cornerCount(f);
                centre[1] += house.y(v) / house.cornerCount(f);
                centre[2] += house.z(v) / house.cornerCount(f);
            }
            float out = (centre[0] - middle[0]) * nx + (centre[1] - middle[1]) * ny + (centre[2] - middle[2]) * nz;
            assert out > 0 : "facet " + f + " points out of the house";
        }
        assert house.normal(Extrusion.FRONT, 2) == 1 && house.normal(Extrusion.BACK, 2) == -1 : "the front faces the viewer, the back away";
    }

    static void itsWallsSitAtItsDepth() {
        Mesh house = SolidCasitaRenderer.HOUSE_MESH;
        for (int c = 0; c < house.cornerCount(Extrusion.FRONT); c++) {
            assert house.z(house.corner(Extrusion.FRONT, c)) == CasitaGeometry.DEPTH / 2;
            assert house.z(house.corner(Extrusion.BACK, c)) == -CasitaGeometry.DEPTH / 2;
        }
        assert CasitaGeometry.DEPTH == 0.5f : "half a house deep, as ADR 0001 decided";
    }

    static void refusesBrokenMeshes() {
        assert refused(() -> new Mesh(new float[] {0, 0}, new int[0][])) : "x, y, z triples";
        assert refused(() -> new Mesh(new float[] {0, 0, 0, 1, 0, 0}, new int[][] {{0, 1}})) : "a facet needs three corners";
        assert refused(() -> new Mesh(new float[] {0, 0, 0, 1, 0, 0, 0, 1, 0}, new int[][] {{0, 1, 3}})) : "corners name vertices";
        assert refused(() -> new Mesh(new float[] {0, 0, 0, 1, 0, 0, 2, 0, 0}, new int[][] {{0, 1, 2}})) : "a facet has area";
        assert refused(() -> Extrusion.of(CasitaGeometry.HOUSE, 0, 1)) : "a solid has depth";
        Outline notch = Outline.roundedPolygon(new float[] {-0.5f, -0.5f, 0.5f, -0.5f, 0, 0, 0.5f, 0.5f, -0.5f, 0.5f}, new float[5]);
        assert refused(() -> Extrusion.of(notch, 0.5f, 1)) : "a notched outline would hide facets behind one another";
    }

    static boolean refused(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException expected) {
            return true;
        }
    }
}
