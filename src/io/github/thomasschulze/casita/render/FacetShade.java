// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * The color of a facet of any part of the solid figure, the house, its board, its legs and its shoes: the part's own
 * color lit by one fixed light shining straight at the resting front wall, so the front shows the house's color exactly
 * as picked. A facet turned away keeps {@link #AMBIENT} of the light and leans part of the way toward a near-black shadow,
 * never all the way, so the house keeps its friendly color all round.
 */
final class FacetShade {
    /** How much light every facet gets, and how much more a facet turned straight to the light gets on top. */
    static final float AMBIENT = 0.6f, DIFFUSE = 0.4f;
    /** Where the light comes from, in the camera's frame: the resting front wall's normal, x right, y down, z toward the camera; unit length. */
    static final float LIGHT_X, LIGHT_Y, LIGHT_Z;
    /** The dark a facet's deep shade is mixed from: the shadow color of Casita's legs and shoes. */
    static final int SHADOW = CasitaStyle.LEG_SHADOW;
    /** How far a facet's color is mixed toward {@link #SHADOW} for its deep shade, the color of a facet in no direct light. */
    static final float SHADOW_SHARE = 0.6f;

    static {
        float[] front = new float[3];
        OrthoCamera.restingDirection(0, 0, 1, front);
        float length = (float) Math.sqrt(front[0] * front[0] + front[1] * front[1] + front[2] * front[2]);
        LIGHT_X = front[0] / length;
        LIGHT_Y = front[1] / length;
        LIGHT_Z = front[2] / length;
    }

    private FacetShade() {}

    /** How brightly a facet is lit whose unit normal, as seen, is {@code nx}, {@code ny}, {@code nz}: {@link #AMBIENT} to 1. */
    static float brightness(float nx, float ny, float nz) {
        return AMBIENT + DIFFUSE * Math.max(0, nx * LIGHT_X + ny * LIGHT_Y + nz * LIGHT_Z);
    }

    /** The color {@code color} takes on a facet whose unit normal, as seen, is {@code nx}, {@code ny}, {@code nz}. */
    static int of(int color, float nx, float ny, float nz) {
        return Colors.mix(Colors.mix(color, SHADOW, SHADOW_SHARE), color, brightness(nx, ny, nz));
    }

    /**
     * The color {@code color} takes on a round part, such as a leg or a truck, stroked rather than built of facets: lit
     * as a facet facing the camera.
     */
    static int facingCamera(int color) {
        return of(color, 0, 0, 1);
    }

    /** The color {@code color} takes on {@code facet} of {@code seen}. */
    static int of(int color, ProjectedMesh seen, int facet) {
        return of(color, seen.normal(facet, 0), seen.normal(facet, 1), seen.normal(facet, 2));
    }
}
