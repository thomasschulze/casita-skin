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
        thePropsKeepTheFlatSizes();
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

    /** The house and every other solid part, each built once. */
    private static final Mesh[] PARTS = {SolidCasitaRenderer.HOUSE_MESH, SolidBoard.MIDDLE, SolidBoard.TAIL, SolidBoard.NOSE,
            SolidBoard.wheel(0.3f, 0.05f), SolidShoe.SOLE_MESH, SolidShoe.UPPER_MESH};

    /** Every edge is shared by exactly two facets, which run along it in opposite directions: no hole, no facet turned inside out. */
    static void theSolidHouseIsClosed() {
        for (Mesh part : PARTS) assertClosed(part);
        Mesh house = SolidCasitaRenderer.HOUSE_MESH;
        assert house.facetCount() == 2 + 20 : "front, back and a wall for each edge of the rim: " + house.facetCount();
        assert house.facetCount() + 1 <= SolidCasitaRenderer.POLYGON_CAP : "the house and its silhouette fit the cap";
        assert SolidBoard.MIDDLE.facetCount() == 6 && SolidBoard.TAIL.facetCount() == 6 : "the deck's pieces are boxes";
        assert SolidBoard.wheel(0, 0).facetCount() == 2 + SolidBoard.WHEEL_SIDES : "a wheel is an eight-sided drum";
    }

    private static void assertClosed(Mesh mesh) {
        Map<Long, Integer> edges = new HashMap<>();
        for (int f = 0; f < mesh.facetCount(); f++) {
            for (int c = 0; c < mesh.cornerCount(f); c++) {
                long from = mesh.corner(f, c), to = mesh.corner(f, (c + 1) % mesh.cornerCount(f));
                edges.merge(from * 100_000 + to, 1, Integer::sum);
            }
        }
        for (Map.Entry<Long, Integer> edge : edges.entrySet()) {
            long from = edge.getKey() / 100_000, to = edge.getKey() % 100_000;
            assert edge.getValue() == 1 : mesh + ": each way once: " + from + " to " + to;
            assert edges.containsKey(to * 100_000 + from) : mesh + ": the neighbour runs back along " + from + " to " + to;
        }
    }

    static void itsNormalsPointOutAndAreUnitLength() {
        for (Mesh part : PARTS) {
            for (int f = 0; f < part.facetCount(); f++) {
                float nx = part.normal(f, 0), ny = part.normal(f, 1), nz = part.normal(f, 2);
                assert Math.abs(nx * nx + ny * ny + nz * nz - 1) < 1e-5f : part + ": unit length: facet " + f;
                float[] centre = new float[3];
                for (int c = 0; c < part.cornerCount(f); c++) {
                    int v = part.corner(f, c);
                    centre[0] += part.x(v) / part.cornerCount(f);
                    centre[1] += part.y(v) / part.cornerCount(f);
                    centre[2] += part.z(v) / part.cornerCount(f);
                }
                float out = (centre[0] - part.middle(0)) * nx + (centre[1] - part.middle(1)) * ny + (centre[2] - part.middle(2)) * nz;
                assert out > 0 : part + ": facet " + f + " points out of the part";
            }
            assert part.normal(Extrusion.FRONT, 2) == 1 && part.normal(Extrusion.BACK, 2) == -1 : "the front faces the viewer, the back away";
        }
    }

    /** The board's and the shoe's parts keep the flat board's and the flat shoe's sizes. */
    static void thePropsKeepTheFlatSizes() {
        assert near(extent(SolidBoard.MIDDLE, 0) + extent(SolidBoard.TAIL, 0) + extent(SolidBoard.NOSE, 0), 2 * SkateboardRenderer.HALF_LENGTH)
                : "the deck is the flat deck's length";
        assert near(extent(SolidBoard.MIDDLE, 2), SkateboardRenderer.DECK_WIDTH) && near(extent(SolidBoard.MIDDLE, 1), SkateboardRenderer.DECK_THICKNESS);
        assert near(extent(SolidBoard.TAIL, 1), SkateboardRenderer.KICK + SkateboardRenderer.DECK_THICKNESS) : "the tail kicks up as far as the flat one";
        Mesh wheel = SolidBoard.wheel(0, 0);
        float bottom = -Float.MAX_VALUE;
        for (int v = 0; v < wheel.vertexCount(); v++) bottom = Math.max(bottom, wheel.y(v));
        assert near(bottom, SkateboardRenderer.WHEEL_DROP + SkateboardRenderer.WHEEL_RADIUS * (float) Math.cos(Math.PI / SolidBoard.WHEEL_SIDES))
                : "a wheel stands on a flat side under its axle";
        assert near(extent(SolidShoe.SOLE_MESH, 0), LegsRenderer.SHOE_LENGTH) && near(extent(SolidShoe.UPPER_MESH, 1) + SolidShoe.SOLE, LegsRenderer.SHOE_HEIGHT)
                : "the shoe is the flat shoe's length and height";
        assert extent(SolidShoe.UPPER_MESH, 0) < extent(SolidShoe.SOLE_MESH, 0) && extent(SolidShoe.UPPER_MESH, 2) < extent(SolidShoe.SOLE_MESH, 2)
                : "the sole shows round the upper";
    }

    /** How far {@code mesh} reaches along {@code axis}, 0, 1 or 2. */
    private static float extent(Mesh mesh, int axis) {
        float low = Float.MAX_VALUE, high = -Float.MAX_VALUE;
        for (int v = 0; v < mesh.vertexCount(); v++) {
            float at = axis == 0 ? mesh.x(v) : axis == 1 ? mesh.y(v) : mesh.z(v);
            low = Math.min(low, at);
            high = Math.max(high, at);
        }
        return high - low;
    }

    private static boolean near(float a, float b) { return Math.abs(a - b) < 1e-5f; }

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
        assert refused(() -> Extrusion.between(new float[] {0, 0, 1, 0, 0, 1}, 0.2f, 0.1f)) : "the front lies nearer than the back";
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
