// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * The form of the solid house in depth, in house widths: every number that says how thick it looks as it turns stands
 * here, and {@link SolidHouse} draws whatever they say. {@link #DEPTH} and {@link #ROUNDING} alone make a house as deep at
 * its roof's tip as at its floor; {@link #NARROWING} brings its roof in and {@link #SWELL} rounds its front and back.
 * Sides are given by the cosine and sine of how far they have turned. Stateless.
 */
final class SolidForm {
    /** How deep the house is, seen edge-on, the swell of its front and back included. */
    static final float DEPTH = 0.6f;
    /** How far in from the front and the back its edges are rounded, toward the middle of its depth as far as along its face. */
    private static final float ROUNDING = 0.09f;
    /** How much less deep the house is at its roof's tip than at its eaves, as a share: 0 for a ridge as long as the house is deep. */
    private static final float NARROWING = 0;
    /** How gently the roof starts to come in at the eaves: 1 for a straight slope. */
    private static final float NARROWING_POWER = 1.5f;
    /**
     * How far the middles of the front and the back stand out, as a share of half the house's width: 0 for flat ones. A flat
     * front has a hard waist at the height where a twisted house is edge-on; a swell of 0.08 smooths it away.
     */
    private static final float SWELL = 0.08f;

    private SolidForm() {}

    /** Half the depth between the edges of the front and the back at height {@code y}. */
    static float halfDepthAt(float y) {
        float up = Easing.clamp01((CasitaGeometry.EAVE_Y - y) / (CasitaGeometry.EAVE_Y - CasitaGeometry.ROOF_TIP_Y));
        return (DEPTH / 2 - CasitaGeometry.HALF_WIDTH * SWELL) * (1 - NARROWING * (float) Math.pow(up, NARROWING_POWER));
    }

    /** How far in depth the edges are rounded at height {@code y}: no farther than there is depth. */
    static float roundingAt(float y) { return Math.min(ROUNDING, halfDepthAt(y)); }

    /** How large the outline still is {@code along} the rounding, from 0 where it starts to 1 at the very front. */
    static float shrunk(float along) { return 1 - 2 * ROUNDING * (1 - (float) Math.sqrt(Math.max(0, 1 - along * along))); }

    /** How far up the rounding, from 0 to 1, an outline shrunk to {@code size} lies: where {@link #shrunk} gives it. */
    static float alongAt(float size) {
        float up = 1 - (1 - size) / (2 * ROUNDING);
        return (float) Math.sqrt(Math.max(0, 1 - up * up));
    }

    /** How much farther out a part of the house {@code half} as wide reaches for its front's and back's swell: nothing facing you, all of it edge-on. */
    static float swell(float half, float cos, float sin) {
        return half * ((float) Math.hypot(cos, SWELL * sin) - Math.abs(cos));
    }

    /** How far to the right the middle of the front lies below the eaves, for what sits on it. */
    static float frontShift(float cos, float sin) {
        float half = halfDepthAt(CasitaGeometry.FLOOR_Y);
        return (half - roundingAt(CasitaGeometry.FLOOR_Y) * cos / 2) * sin + Math.signum(sin) * swell(CasitaGeometry.HALF_WIDTH, cos, sin);
    }
}
