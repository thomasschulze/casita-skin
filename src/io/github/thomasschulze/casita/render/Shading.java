// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * Shades the house's body by a {@link HouseLight}: across the whole body its color grows a little lighter toward the
 * light and a little darker away from it, so it works for any color the house is painted, the sleeping grey too. The
 * blend runs straight across the body along the light's direction in it, from the body's farthest point toward the
 * light to its farthest point away from it, so it leans and squashes with the house. How far it shades follows the
 * light's strength: fully by the light of a clear day, less by night and under clouds, never more. Stateless.
 */
final class Shading {
    /** How far the lit side is mixed toward white, and the far side toward a deep shadow, at the most. */
    static final float DEPTH = 0.08f;
    /** The light's strength that shades fully: that of a clear day. */
    static final float FULL_AT_STRENGTH = SkyLight.DAY_STRENGTH;
    /** What the far side is mixed toward: the deep shadow the legs are shaded with. */
    static final int SHADOW = CasitaStyle.LEG_SHADOW;
    private static final int LIGHT = 0xFFFFFFFF;
    /** For each whole degree of light direction in the body, where the blend starts and ends: from x, y, to x, y. */
    private static final float[] ENDS = ends(CasitaGeometry.HOUSE_POINTS);

    /**
     * Fills the house in {@code shape}, already entered (see {@link BodyFrame#enter}), painted {@code body}, lit by
     * {@code light} from {@code degrees} in the body. The blend's ends are the resting house's: the roof drag moves the
     * tip too little to matter.
     */
    void fill(Painter painter, int degrees, int body, HouseLight light, HouseShape shape) {
        float depth = depth(light);
        int i = 4 * degrees;
        painter.fillOutlineGradient(shape.outline(), ENDS[i], ENDS[i + 1], Colors.mix(body, LIGHT, depth),
                ENDS[i + 2], ENDS[i + 3], Colors.mix(body, SHADOW, depth));
    }

    /** How far {@code light} shades the house, 0 to {@link #DEPTH}. */
    static float depth(HouseLight light) { return DEPTH * Math.min(1, light.strength() / FULL_AT_STRENGTH); }

    /** Where the blend starts, toward a light from {@code degrees} in the body, and ends, as from x, y, to x, y. */
    static float[] endsFor(int degrees) {
        int i = 4 * degrees;
        return new float[] {ENDS[i], ENDS[i + 1], ENDS[i + 2], ENDS[i + 3]};
    }

    /** The ends for each whole degree, for the house sampled as {@code outline}'s x, y pairs around its middle at 0, 0. */
    private static float[] ends(float[] outline) {
        float[] ends = new float[4 * 360];
        for (int degrees = 0; degrees < 360; degrees++) {
            double radians = Math.toRadians(degrees);
            float dx = (float) Math.cos(radians), dy = (float) Math.sin(radians);
            float nearest = Float.MAX_VALUE, farthest = -Float.MAX_VALUE;
            for (int i = 0; i < outline.length; i += 2) {
                float along = outline[i] * dx + outline[i + 1] * dy;
                nearest = Math.min(nearest, along);
                farthest = Math.max(farthest, along);
            }
            ends[4 * degrees] = farthest * dx;
            ends[4 * degrees + 1] = farthest * dy;
            ends[4 * degrees + 2] = nearest * dx;
            ends[4 * degrees + 3] = nearest * dy;
        }
        return ends;
    }
}
