// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * Fills the house's body in a {@link HouseLight}: across the whole body its color, already tinted by the light, grows
 * a little lighter toward the light and, away from it, leans toward the fill light's color ({@link LightTint#shadow})
 * and grows a little darker, so it works for any color the house is painted, the sleeping grey too. The blend runs
 * straight across the body along the light's direction in it, from the body's farthest point toward the light to its
 * farthest point away from it, so it leans and squashes with the house. How far it lightens and darkens follows the
 * light's strength: fully by the light of a clear day, less by night and under clouds, never more. Main thread only.
 */
final class Shading {
    /** How far the lit side is mixed toward white, and the far side toward a deep shadow, at the most. */
    static final float DEPTH = 0.08f;
    /** The light's strength that shades fully: that of a clear day. */
    static final float FULL_AT_STRENGTH = HourLight.DAY_STRENGTH;
    /** What the far side is mixed toward: the deep shadow the legs are shaded with. */
    static final int SHADOW = CasitaStyle.LEG_SHADOW;
    private static final int LIGHT = 0xFFFFFFFF;
    /** For each whole degree of light direction in the body, where the blend starts and ends: from x, y, to x, y. */
    private static final float[] ENDS = ends(CasitaGeometry.HOUSE_POINTS);
    /** The ends of the blend for the frame being drawn. */
    private final float[] bentEnds = new float[4];

    /**
     * Fills the body {@code frame}, already entered (see {@link BodyFrame#enter}), showing {@code body} in the light (see
     * {@link LightTint#lit}) and lit by {@code light}. Squeezed flat, it has no direction to be lit from and is filled
     * plain.
     */
    void fill(Painter painter, BodyFrame frame, int body, HouseLight light) {
        HouseShape shape = frame.shape();
        int degrees = degreesInBody(frame, light);
        if (degrees < 0) {
            painter.fillOutline(shape.outline(), body);
            return;
        }
        float[] ends = ends(shape, degrees, bentEnds);
        painter.fillOutlineGradient(shape.outline(), ends[0], ends[1], nearColor(body, light), ends[2], ends[3], farColor(body, light));
    }

    /**
     * The light's direction in the body {@code frame}, in whole degrees from 0 to 359 (0 is right, 90 down), or -1 if
     * the body is squeezed flat (see {@link BodyFrame#angleInBody}).
     */
    static int degreesInBody(BodyFrame frame, HouseLight light) {
        double radians = frame.angleInBody(light.towardX(), light.towardY());
        if (Double.isNaN(radians)) return -1;
        return (int) Math.floorMod(Math.round(Math.toDegrees(radians)), 360L);
    }

    /** The color at the near end of the blend, on a house showing {@code body} in {@code light}: a little lighter. */
    static int nearColor(int body, HouseLight light) { return Colors.mix(body, LIGHT, depth(light)); }

    /**
     * The color at the far end of the blend, on a house showing {@code body} in {@code light}: leaning toward the fill
     * light's color, then as far toward a deep shadow as the lit side goes toward white, so every color darkens there,
     * one in the fill's own hue too.
     */
    static int farColor(int body, HouseLight light) { return Colors.mix(LightTint.shadow(body, light), SHADOW, depth(light)); }

    /** How far {@code light} shades the house, each way, 0 to {@link #DEPTH}. */
    static float depth(HouseLight light) { return DEPTH * Math.min(1, light.strength() / FULL_AT_STRENGTH); }

    /**
     * Puts into {@code ends} where the blend starts, toward a light from {@code degrees} in the body, and ends, as from
     * x, y, to x, y, across the house in {@code shape}; returns {@code ends}. The resting house's are kept for each
     * degree; a bent house's are found on its bent outline.
     */
    static float[] ends(HouseShape shape, int degrees, float[] ends) {
        if (!shape.axis().straight()) return ends(shape.points(), degrees, ends, 0);
        System.arraycopy(ENDS, 4 * degrees, ends, 0, 4);
        return ends;
    }

    /** The ends for each whole degree, for the house sampled as {@code outline}'s x, y pairs around its middle at 0, 0. */
    private static float[] ends(float[] outline) {
        float[] ends = new float[4 * 360];
        for (int degrees = 0; degrees < 360; degrees++) ends(outline, degrees, ends, 4 * degrees);
        return ends;
    }

    /**
     * Puts into {@code ends} from {@code at} on where the blend starts and ends toward a light from {@code degrees}, for
     * that outline; returns {@code ends}.
     */
    private static float[] ends(float[] outline, int degrees, float[] ends, int at) {
        double radians = Math.toRadians(degrees);
        float dx = (float) Math.cos(radians), dy = (float) Math.sin(radians);
        float nearest = Float.MAX_VALUE, farthest = -Float.MAX_VALUE;
        for (int i = 0; i < outline.length; i += 2) {
            float along = outline[i] * dx + outline[i + 1] * dy;
            nearest = Math.min(nearest, along);
            farthest = Math.max(farthest, along);
        }
        ends[at] = farthest * dx;
        ends[at + 1] = farthest * dy;
        ends[at + 2] = nearest * dx;
        ends[at + 3] = nearest * dy;
        return ends;
    }
}
