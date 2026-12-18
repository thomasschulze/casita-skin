// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * How the solid look sees its figure: straight on, without perspective, turned {@link #REST_YAW} degrees about the
 * upright axis and looking {@link #PITCH} degrees from above, so depth shows while the house stands still. Each part
 * comes with its own {@link PartPlacement}; the camera adds its own turn and tip and lays the result flat onto the
 * drawing. The drawing is in house widths with the house's floor's middle at 0, 0, scaled by {@link #restingScale} so
 * the resting house fits the flat house's box and lifted so its lowest point at rest sits on the flat house's floor
 * line. Lean, shift and size on the page are the caller's, as for the flat house. Its matrices are reused, so a frame
 * allocates nothing. Main thread only.
 */
final class OrthoCamera {
    /** How far the figure is turned at rest, its front swung to the right so its left wall shows, in degrees. */
    static final float REST_YAW = 20;
    /** How far from above the camera looks, in degrees. */
    static final float PITCH = 10;

    /** How much smaller than the flat house the solid one is drawn, so the resting house fits the flat one's box. */
    final float restingScale;
    /** How far below the pivot the framed part's lowest point lands at rest, before it is lifted onto the floor line. */
    private final float restingDrop;
    private final float restYaw, pitch;
    // Part to drawing: x' = m[0] x + m[1] y + m[2] z, y' = m[3] x + m[4] y + m[5] z, toward the viewer = m[6] x + m[7] y + m[8] z.
    private final float[] m = new float[9];
    // Part normals to normals as seen, before they are made unit length again.
    private final float[] n = new float[9];

    /** The camera framed on {@code framed} placed by {@code framing}, whose resting size and lowest point set the scale and floor line. */
    OrthoCamera(Mesh framed, PartPlacement framing) { this(framed, framing, REST_YAW, PITCH); }

    /** As {@link #OrthoCamera(Mesh, PartPlacement)}, turned {@code restYaw} and looking {@code pitch} degrees from above. */
    OrthoCamera(Mesh framed, PartPlacement framing, float restYaw, float pitch) {
        this.restYaw = restYaw;
        this.pitch = pitch;
        aim(1, 1, 1, framing.turn(), 1);
        float left = Float.MAX_VALUE, right = -Float.MAX_VALUE, top = Float.MAX_VALUE, bottom = -Float.MAX_VALUE;
        for (int v = 0; v < framed.vertexCount(); v++) {
            float x = drawnX(framed, v, framing), y = drawnY(framed, v, framing);
            left = Math.min(left, x);
            right = Math.max(right, x);
            top = Math.min(top, y);
            bottom = Math.max(bottom, y);
        }
        restingScale = Math.min(2 * CasitaGeometry.HALF_WIDTH / (right - left), (CasitaGeometry.FLOOR_Y - CasitaGeometry.ROOF_TIP_Y) / (bottom - top));
        restingDrop = bottom * restingScale;
    }

    /**
     * Sets {@code into} to the direction {@code x}, {@code y}, {@code z} of an unturned part, such as the front wall's
     * normal, as the camera sees it at rest: x right, y down, z toward the viewer.
     */
    static void restingDirection(float x, float y, float z, float[] into) {
        double yaw = Math.toRadians(REST_YAW), tip = Math.toRadians(PITCH);
        float cy = (float) Math.cos(yaw), sy = (float) Math.sin(yaw), cp = (float) Math.cos(tip), sp = (float) Math.sin(tip);
        into[0] = cy * x + sy * z;
        into[1] = cp * y + sp * (-sy * x + cy * z);
        into[2] = -sp * y + cp * (-sy * x + cy * z);
    }

    /**
     * Lays {@code mesh}, placed by {@code place}, flat as the camera sees it into {@code into}, which must have been made
     * for that mesh: where its corners land, which way its facets point and how near its middle is.
     */
    void project(PartPlacement place, ProjectedMesh into) {
        aim(place);
        Mesh mesh = into.mesh;
        for (int v = 0; v < mesh.vertexCount(); v++) into.setPoint(v, drawnX(mesh, v, place), drawnY(mesh, v, place) - restingDrop);
        for (int f = 0; f < mesh.facetCount(); f++) {
            float bx = mesh.normal(f, 0), by = mesh.normal(f, 1), bz = mesh.normal(f, 2);
            float x = n[0] * bx + n[1] * by + n[2] * bz;
            float y = n[3] * bx + n[4] * by + n[5] * bz;
            float z = n[6] * bx + n[7] * by + n[8] * bz;
            float length = (float) Math.sqrt(x * x + y * y + z * z);
            into.setNormal(f, x / length, y / length, z / length);
        }
        float dx = mesh.middle(0) - place.pivotX(), dy = mesh.middle(1) - place.pivotY(), dz = mesh.middle(2) - place.pivotZ();
        into.setDepth(m[6] * dx + m[7] * dy + m[8] * dz);
    }

    /**
     * Sets {@code map} to carry the plane at depth {@code z} of the part placed by {@code place}, such as the house's
     * front wall, from the part's own x, y onto the drawing, so what is drawn flat on that wall lands on it.
     */
    void mapWall(PartPlacement place, float z, WallMap map) {
        aim(place);
        float ax = place.pivotX(), ay = place.pivotY(), dz = z - place.pivotZ();
        map.set(m[0], m[3], m[1], m[4], -m[0] * ax - m[1] * ay + m[2] * dz, -m[3] * ax - m[4] * ay + m[5] * dz - restingDrop);
    }

    private float drawnX(Mesh mesh, int v, PartPlacement place) {
        return m[0] * (mesh.x(v) - place.pivotX()) + m[1] * (mesh.y(v) - place.pivotY()) + m[2] * (mesh.z(v) - place.pivotZ());
    }

    private float drawnY(Mesh mesh, int v, PartPlacement place) {
        return m[3] * (mesh.x(v) - place.pivotX()) + m[4] * (mesh.y(v) - place.pivotY()) + m[5] * (mesh.z(v) - place.pivotZ());
    }

    private void aim(PartPlacement place) {
        aim(place.scaleX(), place.scaleY(), place.scaleZ(), place.turn(), restingScale);
    }

    /**
     * Scales by {@code scaleX}, {@code scaleY} and {@code scaleZ}, turns by the resting yaw plus {@code turn} about the
     * upright axis (the front swinging toward +x), tips by the pitch (the top toward the viewer) and scales the whole by
     * {@code size}.
     */
    private void aim(float scaleX, float scaleY, float scaleZ, float turn, float size) {
        double yaw = Math.toRadians(restYaw + turn), tip = Math.toRadians(pitch);
        float cy = (float) Math.cos(yaw), sy = (float) Math.sin(yaw), cp = (float) Math.cos(tip), sp = (float) Math.sin(tip);
        // The turn and the tip together: x' = cy x + sy z; y' = cp y + sp (-sy x + cy z); toward the viewer = -sp y + cp (-sy x + cy z).
        float r0 = cy, r1 = 0, r2 = sy;
        float r3 = -sp * sy, r4 = cp, r5 = sp * cy;
        float r6 = -cp * sy, r7 = -sp, r8 = cp * cy;
        m[0] = size * r0 * scaleX; m[1] = size * r1 * scaleY; m[2] = size * r2 * scaleZ;
        m[3] = size * r3 * scaleX; m[4] = size * r4 * scaleY; m[5] = size * r5 * scaleZ;
        m[6] = size * r6 * scaleX; m[7] = size * r7 * scaleY; m[8] = size * r8 * scaleZ;
        // Normals go through the turn and the tip and the inverse of the squash and stretch.
        n[0] = r0 / scaleX; n[1] = r1 / scaleY; n[2] = r2 / scaleZ;
        n[3] = r3 / scaleX; n[4] = r4 / scaleY; n[5] = r5 / scaleZ;
        n[6] = r6 / scaleX; n[7] = r7 / scaleY; n[8] = r8 / scaleZ;
    }
}
