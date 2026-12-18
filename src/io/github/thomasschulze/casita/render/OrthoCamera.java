// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * How the solid look sees its figure: straight on, without perspective, turned {@link #REST_YAW} degrees about the
 * upright axis and looking {@link #PITCH} degrees from above, so depth shows while the house stands still. Each part
 * comes with its own {@link PartPlacement} into the figure's frame (its class doc sets that frame out); the camera
 * turns and tips the whole figure into its own frame, x right, y down and z toward the camera, and
 * lays it flat onto the drawing. The drawing is in house widths with the figure's origin, the house's resting floor's
 * middle, at 0, 0, scaled by {@link #restingScale()} so the resting house fits the flat house's box and lifted so the
 * house's lowest point at rest sits on the flat house's floor line, y = 0. Depth, how near a point is, is its
 * distance along the camera's line of sight from the figure's origin, positive toward the camera, in unscaled house
 * widths. Lean, shift and size on the page are the caller's, as for the flat house. Its matrices are reused, so a frame allocates nothing. Main thread only.
 */
final class OrthoCamera {
    /** How far the figure is turned at rest, its front swung to the right so its left wall shows, in degrees. */
    static final float REST_YAW = 20;
    /** How far from above the camera looks, in degrees. */
    static final float PITCH = 10;

    private final float restingScale;
    /** How far below the figure's origin the framed part's lowest point lands at rest, before it is lifted onto the floor line. */
    private final float restingDrop;
    // Each matrix is 3 by 3, row after row, acting on x, y, z column vectors.
    // The camera's own turn and tip: the figure's frame to the camera's, x right, y down, z toward the camera.
    private final float[] view = new float[9];
    // The part's placement and the camera together, for points and for normals (the inverse squash instead of the squash).
    private final float[] points = new float[9], normals = new float[9];
    // Where the camera sees the part's pivot set down.
    private final float[] pivotSeen = new float[3];
    // Scratch for building the matrices above.
    private final float[] spin = new float[9], step = new float[9], product = new float[9];
    private final float upright;

    /**
     * The camera framed on {@code framed} at rest, its point {@code pivotX}, {@code pivotY}, {@code pivotZ} on the
     * figure's origin, unscaled and unturned: its resting size and lowest point set the scale and the floor line.
     */
    OrthoCamera(Mesh framed, float pivotX, float pivotY, float pivotZ) { this(framed, pivotX, pivotY, pivotZ, REST_YAW, PITCH); }

    /**
     * As {@link #OrthoCamera(Mesh, float, float, float)}, turned {@code restYaw} and looking {@code pitch} degrees from
     * above. For tests: {@link FacetShade}'s light is aimed for the default {@link #REST_YAW} and {@link #PITCH}.
     */
    OrthoCamera(Mesh framed, float pivotX, float pivotY, float pivotZ, float restYaw, float pitch) {
        view(restYaw, pitch, view, spin, step);
        float left = Float.MAX_VALUE, right = -Float.MAX_VALUE, top = Float.MAX_VALUE, bottom = -Float.MAX_VALUE;
        for (int v = 0; v < framed.vertexCount(); v++) {
            float x = framed.x(v) - pivotX, y = framed.y(v) - pivotY, z = framed.z(v) - pivotZ;
            float seenX = view[0] * x + view[1] * y + view[2] * z, seenY = view[3] * x + view[4] * y + view[5] * z;
            left = Math.min(left, seenX);
            right = Math.max(right, seenX);
            top = Math.min(top, seenY);
            bottom = Math.max(bottom, seenY);
        }
        restingScale = Math.min(2 * CasitaGeometry.HALF_WIDTH / (right - left), (CasitaGeometry.FLOOR_Y - CasitaGeometry.ROOF_TIP_Y) / (bottom - top));
        restingDrop = bottom * restingScale;
        upright = restingScale * (float) Math.cos(Math.toRadians(pitch));
    }

    /**
     * Sets {@code into} to the direction {@code x}, {@code y}, {@code z} of an unturned part, such as the front wall's
     * normal, as a camera at the default {@link #REST_YAW} and {@link #PITCH} sees it: x right, y down, z toward the
     * camera. Allocates; for setting constants up.
     */
    static void restingDirection(float x, float y, float z, float[] into) {
        float[] seen = new float[9];
        view(REST_YAW, PITCH, seen, new float[9], new float[9]);
        into[0] = seen[0] * x + seen[1] * y + seen[2] * z;
        into[1] = seen[3] * x + seen[4] * y + seen[5] * z;
        into[2] = seen[6] * x + seen[7] * y + seen[8] * z;
    }

    /** How much smaller than the flat house the solid one is drawn, so the resting house fits the flat one's box. */
    float restingScale() { return restingScale; }

    /** How long a length of one house width standing upright in the figure is drawn: the resting scale, a little foreshortened by the pitch. */
    float uprightScale() { return upright; }

    /**
     * Lays the mesh of {@code into}, placed by {@code place}, flat as the camera sees it into {@code into}: where its
     * corners land on the drawing, which way its facets point in the camera's frame, and its middle's depth (see the
     * class doc), measured from the figure's origin so parts placed apart compare.
     */
    void project(PartPlacement place, ProjectedMesh into) {
        aim(place);
        Mesh mesh = into.mesh;
        for (int v = 0; v < mesh.vertexCount(); v++) {
            float x = mesh.x(v) - place.pivotX(), y = mesh.y(v) - place.pivotY(), z = mesh.z(v) - place.pivotZ();
            into.setPoint(v, drawnX(x, y, z), drawnY(x, y, z));
        }
        for (int f = 0; f < mesh.facetCount(); f++) {
            float bx = mesh.normal(f, 0), by = mesh.normal(f, 1), bz = mesh.normal(f, 2);
            float x = normals[0] * bx + normals[1] * by + normals[2] * bz;
            float y = normals[3] * bx + normals[4] * by + normals[5] * bz;
            float z = normals[6] * bx + normals[7] * by + normals[8] * bz;
            float length = (float) Math.sqrt(x * x + y * y + z * z);
            into.setNormal(f, x / length, y / length, z / length);
        }
        into.setDepth(depth(mesh.middle(0) - place.pivotX(), mesh.middle(1) - place.pivotY(), mesh.middle(2) - place.pivotZ()));
    }

    /**
     * Sets {@code into}, at least 3 long, to where the point {@code x}, {@code y}, {@code z} of a part placed by {@code
     * place}, in its own mesh's coordinates, lands, as {@link #project} has it for a mesh's corners and middle: {@code
     * into[0]} and {@code into[1]} its x and y on the drawing (house widths at the {@link #restingScale()}, lifted onto
     * the floor line), {@code into[2]} its depth (see the class doc, in unscaled house widths).
     */
    void pointInto(PartPlacement place, float x, float y, float z, float[] into) {
        aim(place);
        float dx = x - place.pivotX(), dy = y - place.pivotY(), dz = z - place.pivotZ();
        into[0] = drawnX(dx, dy, dz);
        into[1] = drawnY(dx, dy, dz);
        into[2] = depth(dx, dy, dz);
    }

    /**
     * Sets {@code map} to carry the plane z = {@code z} of the part's own mesh, placed by {@code place}, such as
     * the house's front wall, from the part's own x, y onto the drawing, so what is drawn flat on that wall lands on it.
     */
    void mapWall(PartPlacement place, float z, WallMap map) {
        aim(place);
        float s = restingScale, ax = place.pivotX(), ay = place.pivotY(), dz = z - place.pivotZ();
        map.set(s * points[0], s * points[3], s * points[1], s * points[4],
                drawnX(-ax, -ay, dz), drawnY(-ax, -ay, dz));
    }

    private float drawnX(float x, float y, float z) {
        return restingScale * (points[0] * x + points[1] * y + points[2] * z + pivotSeen[0]);
    }

    private float drawnY(float x, float y, float z) {
        return restingScale * (points[3] * x + points[4] * y + points[5] * z + pivotSeen[1]) - restingDrop;
    }

    /** A point of the part's depth: along the camera's line of sight from the figure's origin, toward the camera positive, in unscaled house widths. */
    private float depth(float x, float y, float z) {
        return points[6] * x + points[7] * y + points[8] * z + pivotSeen[2];
    }

    /** Sets {@link #points}, {@link #normals} and {@link #pivotSeen} for a part placed by {@code place}. */
    private void aim(PartPlacement place) {
        // The part's own turns: turn (about y) of tip (about z) of roll (about x).
        aboutY(place.turn(), spin);
        aboutZ(place.tip(), step);
        multiply(spin, step, product);
        aboutX(place.roll(), step);
        multiply(product, step, spin);
        multiply(view, spin, product);
        float sx = place.scaleX(), sy = place.scaleY(), sz = place.scaleZ();
        for (int row = 0; row < 3; row++) {
            points[3 * row] = product[3 * row] * sx;
            points[3 * row + 1] = product[3 * row + 1] * sy;
            points[3 * row + 2] = product[3 * row + 2] * sz;
            // Normals go through the turns and the inverse of the squash and stretch.
            normals[3 * row] = product[3 * row] / sx;
            normals[3 * row + 1] = product[3 * row + 1] / sy;
            normals[3 * row + 2] = product[3 * row + 2] / sz;
        }
        float ax = place.atX(), ay = place.atY(), az = place.atZ();
        for (int row = 0; row < 3; row++) pivotSeen[row] = view[3 * row] * ax + view[3 * row + 1] * ay + view[3 * row + 2] * az;
    }

    /**
     * Sets {@code into} to the camera's own turn and tip: {@code yaw} degrees about the upright axis, the front swinging
     * toward +x, then {@code pitch} degrees about the x axis, the top toward the camera. The one place both are built.
     */
    private static void view(float yaw, float pitch, float[] into, float[] scratchA, float[] scratchB) {
        aboutX(-pitch, scratchA);
        aboutY(yaw, scratchB);
        multiply(scratchA, scratchB, into);
    }

    /** About the x axis by {@code degrees}, the top (negative y) swinging toward negative z. */
    private static void aboutX(float degrees, float[] into) {
        double a = Math.toRadians(degrees);
        float c = (float) Math.cos(a), s = (float) Math.sin(a);
        set(into, 1, 0, 0, 0, c, -s, 0, s, c);
    }

    /** About the upright axis by {@code degrees}, the front (positive z) swinging toward +x. */
    private static void aboutY(float degrees, float[] into) {
        double a = Math.toRadians(degrees);
        float c = (float) Math.cos(a), s = (float) Math.sin(a);
        set(into, c, 0, s, 0, 1, 0, -s, 0, c);
    }

    /** About the z axis by {@code degrees}, clockwise on a screen with y down. */
    private static void aboutZ(float degrees, float[] into) {
        double a = Math.toRadians(degrees);
        float c = (float) Math.cos(a), s = (float) Math.sin(a);
        set(into, c, -s, 0, s, c, 0, 0, 0, 1);
    }

    private static void set(float[] m, float m0, float m1, float m2, float m3, float m4, float m5, float m6, float m7, float m8) {
        m[0] = m0; m[1] = m1; m[2] = m2;
        m[3] = m3; m[4] = m4; m[5] = m5;
        m[6] = m6; m[7] = m7; m[8] = m8;
    }

    /** {@code into} = {@code a} times {@code b}; {@code into} must be neither. */
    private static void multiply(float[] a, float[] b, float[] into) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                into[3 * row + column] = a[3 * row] * b[column] + a[3 * row + 1] * b[3 + column] + a[3 * row + 2] * b[6 + column];
            }
        }
    }
}
