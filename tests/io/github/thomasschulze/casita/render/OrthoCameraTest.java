// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

public final class OrthoCameraTest {
    private static final Mesh HOUSE = SolidCasitaRenderer.HOUSE_MESH;

    public static void main(String[] args) {
        seenStraightOnItIsTheFlatHouse();
        atRestItShowsItsFrontLeftWallAndRoof();
        turnedRoundItShowsItsBack();
        seesTheFacetsItsCornersSay();
        mapsTheFrontWallOntoTheFrontFacet();
        itsSilhouetteHoldsEveryCorner();
        tellsHowNearAPartIs();
        setsEachPartDownAtItsPlace();
        rollsAndTipsAPartAboutItsPivot();
        System.out.println("OrthoCameraTest passed");
    }

    /** Not turned and not looked at from above, the front wall lands exactly where the flat house is drawn, floor at 0. */
    static void seenStraightOnItIsTheFlatHouse() {
        PartPlacement place = onItsFloor();
        OrthoCamera camera = new OrthoCamera(HOUSE, 0, CasitaGeometry.FLOOR_Y, 0, 0, 0);
        assert near(camera.restingScale(), 1) : "fits as it is: " + camera.restingScale();
        ProjectedMesh seen = project(camera, place);
        float[] flat = OutlinePoints.of(CasitaGeometry.HOUSE, SolidCasitaRenderer.PIECES_PER_CORNER);
        assert HOUSE.cornerCount(Extrusion.FRONT) == flat.length / 2;
        for (int c = 0; c < HOUSE.cornerCount(Extrusion.FRONT); c++) {
            int v = HOUSE.corner(Extrusion.FRONT, c);
            boolean found = false;
            for (int i = 0; i < flat.length / 2 && !found; i++) {
                found = near(seen.x(v), flat[2 * i]) && near(seen.y(v), flat[2 * i + 1] - CasitaGeometry.FLOOR_Y);
            }
            assert found : "corner " + c + " at " + seen.x(v) + ", " + seen.y(v);
        }
        assert seen.isFacing(Extrusion.FRONT) && !seen.isFacing(Extrusion.BACK);
        for (int f = 2; f < HOUSE.facetCount(); f++) assert !seen.isFacing(f) : "side walls are seen edge-on";
    }

    static void atRestItShowsItsFrontLeftWallAndRoof() {
        PartPlacement place = onItsFloor();
        OrthoCamera camera = new OrthoCamera(HOUSE, 0, CasitaGeometry.FLOOR_Y, 0);
        ProjectedMesh seen = project(camera, place);
        assert seen.isFacing(Extrusion.FRONT) && !seen.isFacing(Extrusion.BACK);
        boolean leftWall = false, roof = false;
        for (int f = 2; f < HOUSE.facetCount(); f++) {
            float x = HOUSE.normal(f, 0), y = HOUSE.normal(f, 1);
            if (x < -0.9f) leftWall |= seen.isFacing(f);
            if (x > 0.9f) assert !seen.isFacing(f) : "the right wall is turned away";
            if (y < -0.5f) roof |= seen.isFacing(f);
            if (y > 0.9f) assert !seen.isFacing(f) : "the floor is hidden";
        }
        assert leftWall && roof;
        float left = Float.MAX_VALUE, right = -Float.MAX_VALUE, top = Float.MAX_VALUE, bottom = -Float.MAX_VALUE;
        for (int v = 0; v < HOUSE.vertexCount(); v++) {
            left = Math.min(left, seen.x(v));
            right = Math.max(right, seen.x(v));
            top = Math.min(top, seen.y(v));
            bottom = Math.max(bottom, seen.y(v));
        }
        float width = right - left, height = bottom - top, flatHeight = CasitaGeometry.FLOOR_Y - CasitaGeometry.ROOF_TIP_Y;
        assert width <= 1 + 1e-4f && height <= flatHeight + 1e-4f : width + " by " + height;
        assert near(width, 1) || near(height, flatHeight) : "as large as the flat house's box allows: " + width + " by " + height;
        assert near(bottom, 0) : "its lowest point on the floor line: " + bottom;
        assert camera.restingScale() < 1 : "turned and seen from above, the house needs more room: " + camera.restingScale();
    }

    static void turnedRoundItShowsItsBack() {
        PartPlacement place = onItsFloor();
        OrthoCamera camera = new OrthoCamera(HOUSE, 0, CasitaGeometry.FLOOR_Y, 0);
        ProjectedMesh seen = project(camera, place.turn(180));
        assert !seen.isFacing(Extrusion.FRONT) && seen.isFacing(Extrusion.BACK);
        ProjectedMesh sideways = project(camera, place.turn(90 - OrthoCamera.REST_YAW));
        assert !sideways.isFacing(Extrusion.FRONT) && !sideways.isFacing(Extrusion.BACK) : "seen from the side, both walls are edge-on";
    }

    /**
     * Squashed, stretched and turned, every normal stays unit length, and a facet counts as seen exactly when its corners
     * on the drawing run the way the front wall's do at rest: the normals follow the squash as the corners do.
     */
    static void seesTheFacetsItsCornersSay() {
        PartPlacement place = onItsFloor();
        OrthoCamera camera = new OrthoCamera(HOUSE, 0, CasitaGeometry.FLOOR_Y, 0);
        float[] corners = new float[2 * HOUSE.mostCorners()];
        for (float scaleX : new float[] {0.6f, 1, 1.4f}) {
            for (float scaleY : new float[] {0.7f, 1, 1.5f}) {
                for (float turn = -180; turn <= 180; turn += 15) {
                    ProjectedMesh seen = project(camera, place.scale(scaleX, scaleY, scaleX).turn(turn));
                    for (int f = 0; f < HOUSE.facetCount(); f++) {
                        float x = seen.normal(f, 0), y = seen.normal(f, 1), z = seen.normal(f, 2);
                        assert near(x * x + y * y + z * z, 1) : "unit length";
                        if (Math.abs(z) < 0.05f) continue;
                        float area = area(corners, seen.cornersInto(f, corners));
                        assert (area > 0) == seen.isFacing(f)
                                : "facet " + f + " at " + scaleX + ", " + scaleY + ", " + turn + ": area " + area + ", normal z " + z;
                    }
                }
            }
        }
    }

    /** What the face draws on the front wall, in body lengths, lands on the front wall's corners as seen. */
    static void mapsTheFrontWallOntoTheFrontFacet() {
        PartPlacement place = onItsFloor();
        OrthoCamera camera = new OrthoCamera(HOUSE, 0, CasitaGeometry.FLOOR_Y, 0);
        WallMap map = new WallMap();
        for (float[] at : new float[][] {{1, 1, 0}, {1.3f, 0.8f, -35}}) {
            ProjectedMesh seen = project(camera, place.scale(at[0], at[1], at[0]).turn(at[2]));
            camera.mapWall(place, SolidCasitaRenderer.FRONT_Z, map);
            CasitaRendererTest.TurnedExtent painter = new CasitaRendererTest.TurnedExtent();
            map.enter(painter);
            for (int c = 0; c < HOUSE.cornerCount(Extrusion.FRONT); c++) {
                int v = HOUSE.corner(Extrusion.FRONT, c);
                float[] p = painter.map(HOUSE.x(v), HOUSE.y(v));
                assert near(p[0], seen.x(v)) && near(p[1], seen.y(v)) : "corner " + c + ": " + p[0] + ", " + p[1] + " not " + seen.x(v) + ", " + seen.y(v);
            }
        }
        assert SolidCasitaRenderer.FRONT_Z == CasitaGeometry.DEPTH / 2 : "the front wall is half the depth in front";
    }

    static void itsSilhouetteHoldsEveryCorner() {
        PartPlacement place = onItsFloor();
        OrthoCamera camera = new OrthoCamera(HOUSE, 0, CasitaGeometry.FLOOR_Y, 0);
        ConvexHull hull = new ConvexHull(HOUSE.vertexCount());
        for (float turn = -180; turn < 180; turn += 20) {
            ProjectedMesh seen = project(camera, place.scale(1.2f, 0.9f, 1.2f).turn(turn));
            seen.silhouetteInto(hull);
            float[] h = hull.corners();
            int n = hull.cornerCount();
            assert n >= 3 && n <= HOUSE.vertexCount();
            float way = Math.signum(area(h, n));
            for (int v = 0; v < HOUSE.vertexCount(); v++) {
                for (int i = 0; i < n; i++) {
                    int j = (i + 1) % n;
                    float side = (h[2 * j] - h[2 * i]) * (seen.y(v) - h[2 * i + 1]) - (h[2 * j + 1] - h[2 * i + 1]) * (seen.x(v) - h[2 * i]);
                    assert side * way >= -1e-5f : "corner " + v + " outside the silhouette at turn " + turn;
                }
            }
        }
        float[] square = {0, 0, 1, 0, 1, 1, 0, 1, 0.5f, 0.5f, 1, 0};
        hull.wrap(square, 6);
        assert hull.cornerCount() == 4 : "inner and repeated points are left out: " + hull.cornerCount();
    }

    /** A part's depth is how far toward the viewer its middle lies: none at its pivot, more as it comes forward. */
    static void tellsHowNearAPartIs() {
        PartPlacement place = new PartPlacement().pivotAt(HOUSE.middle(0), HOUSE.middle(1), HOUSE.middle(2));
        OrthoCamera camera = new OrthoCamera(HOUSE, HOUSE.middle(0), HOUSE.middle(1), HOUSE.middle(2));
        assert near(project(camera, place).depth(), 0) : "the pivot on the middle: no depth";
        float behind = project(camera, place.pivotAt(HOUSE.middle(0), HOUSE.middle(1), HOUSE.middle(2) + 1)).depth();
        float before = project(camera, place.pivotAt(HOUSE.middle(0), HOUSE.middle(1), HOUSE.middle(2) - 1)).depth();
        assert behind < 0 && before > 0 : "a part in front of the pivot is nearer: " + behind + ", " + before;
        float lower = project(camera, place.pivotAt(HOUSE.middle(0), HOUSE.middle(1) - 1, HOUSE.middle(2))).depth();
        assert lower < 0 : "looked at from above, a lower part lies farther away: " + lower;
        float setForward = project(camera, new PartPlacement().pivotAt(HOUSE.middle(0), HOUSE.middle(1), HOUSE.middle(2)).at(0, 0, 1)).depth();
        assert near(setForward, before) : "set down nearer in the figure, a part is as near as its pivot moved back: " + setForward + ", " + before;
    }

    /**
     * Each part is set down at its point of the figure: two parts placed apart land as far apart on the drawing as the
     * camera sees the gap between them, and one point of a part lands where {@link OrthoCamera#project} puts it.
     */
    static void setsEachPartDownAtItsPlace() {
        OrthoCamera camera = new OrthoCamera(HOUSE, 0, CasitaGeometry.FLOOR_Y, 0);
        PartPlacement place = onItsFloor().scale(1.1f, 0.9f, 1.1f).turn(30).tip(12).roll(25);
        ProjectedMesh here = project(camera, place);
        ProjectedMesh there = project(camera, onItsFloor().scale(1.1f, 0.9f, 1.1f).turn(30).tip(12).roll(25).at(0.3f, -0.2f, 0.1f));
        float[] gap = new float[3];
        OrthoCamera.restingDirection(0.3f, -0.2f, 0.1f, gap);
        float[] point = new float[3];
        for (int v = 0; v < HOUSE.vertexCount(); v++) {
            assert near(there.x(v) - here.x(v), camera.restingScale() * gap[0]) && near(there.y(v) - here.y(v), camera.restingScale() * gap[1])
                    : "vertex " + v + " moved with its part";
            camera.pointInto(place, HOUSE.x(v), HOUSE.y(v), HOUSE.z(v), point);
            assert near(point[0], here.x(v)) && near(point[1], here.y(v)) : "a point lands where its vertex does: " + v;
        }
        assert near(there.depth() - here.depth(), gap[2]) : "the part set nearer is that much nearer";
        camera.pointInto(onItsFloor(), 0, CasitaGeometry.FLOOR_Y, 0, point);
        assert near(point[0], 0) && near(point[2], 0) : "the pivot lands on the figure's origin, sideways and in depth";
        assert near(camera.uprightScale(), camera.restingScale() * (float) Math.cos(Math.toRadians(OrthoCamera.PITCH)));
    }

    /**
     * A part rolls about its own long axis, its top swinging away from the viewer, and tips clockwise as the viewer sees
     * it; both turn it about its pivot and the normals follow.
     */
    static void rollsAndTipsAPartAboutItsPivot() {
        OrthoCamera camera = new OrthoCamera(HOUSE, 0, CasitaGeometry.FLOOR_Y, 0, 0, 0);
        int roof = -1, floor = -1;
        for (int f = 2; f < HOUSE.facetCount(); f++) {
            if (HOUSE.normal(f, 1) > 0.99f) floor = f;
            if (roof < 0 && HOUSE.normal(f, 1) < -0.5f) roof = f;
        }
        ProjectedMesh rolled = project(camera, onItsFloor().roll(90));
        assert rolled.isFacing(floor) && !rolled.isFacing(roof) : "rolled a quarter turn, the floor faces the viewer";
        assert !rolled.isFacing(Extrusion.FRONT) : "and the front faces up";
        ProjectedMesh upsideDown = project(camera, onItsFloor().roll(180));
        assert upsideDown.isFacing(Extrusion.BACK) : "rolled half round, the back faces the viewer";
        ProjectedMesh tipped = project(camera, onItsFloor().tip(90));
        float[] tip = new float[3];
        camera.pointInto(onItsFloor().tip(90), 0, CasitaGeometry.ROOF_TIP_Y, 0, tip);
        assert tip[0] > 0.5f && near(tip[1], 0) : "tipped clockwise a quarter turn, the roof points right: " + tip[0] + ", " + tip[1];
        assert tipped.isFacing(Extrusion.FRONT) : "tipping keeps the front to the viewer";
    }

    private static PartPlacement onItsFloor() { return new PartPlacement().pivotAt(0, CasitaGeometry.FLOOR_Y, 0); }

    private static ProjectedMesh project(OrthoCamera camera, PartPlacement place) {
        ProjectedMesh seen = new ProjectedMesh(HOUSE);
        camera.project(place, seen);
        return seen;
    }

    /** Twice the signed area of the first {@code n} x, y pairs, as {@link Extrusion} counts it. */
    private static float area(float[] xy, int n) {
        float area = 0;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            area += xy[2 * i] * xy[2 * j + 1] - xy[2 * j] * xy[2 * i + 1];
        }
        return area;
    }

    private static boolean near(float a, float b) { return Math.abs(a - b) < 1e-4f; }
}
