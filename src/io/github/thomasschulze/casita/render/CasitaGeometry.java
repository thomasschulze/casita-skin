// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.RoofLine;

/**
 * Where the parts of the little house sit, in house widths with the origin at the middle of the house: x from -0.5
 * to 0.5, y from the roof's tip at -0.4875 to the floor at 0.4875. The proportions follow the ESP32-S3-Box casita.
 */
final class CasitaGeometry {
    static final float FLOOR_Y = Pose.MIDDLE_ABOVE_FLOOR;
    static final float ROOF_TIP_Y = -FLOOR_Y;
    static final float EAVE_Y = RoofLine.EAVE_BELOW_MIDDLE;
    static final float HALF_WIDTH = RoofLine.EAVE_X;

    static final float EYE_X = 0.219f;
    static final float EYE_Y = 0.056f;
    static final float EYE_RADIUS = 0.069f;
    /** How far the eyes travel with a full look to the side and up or down. */
    static final float LOOK_X = 0.035f, LOOK_Y = 0.03f;
    static final float MOUTH_Y = 0.1875f;
    static final float STROKE = 0.05f;

    /**
     * Everything the figure draws, sound waves, bubbles and z's included, fits this box around the house; only the
     * screensaver's music notes rise a hair above it (see AccentRenderer).
     */
    static final float FIGURE_WIDTH = 1.7f;
    static final float FIGURE_HEIGHT = 1.22f;
    /** How far the house sits below the middle of that box, in house widths, as the bubbles and z's need room above it. */
    static final float FIGURE_DROP = 0.06f;

    /** The most two points along a straight edge of the house lie apart, in house widths. */
    static final float POINT_STEP = 0.02f;
    /** How far along each edge the rounding of each corner starts, from the roof's tip around clockwise. */
    private static final float[] CORNER_CUTS = {0.075f, 0.09f, 0.075f, 0.075f, 0.09f};
    /** The house's outline: a pentagon with Casita's rounded corners. */
    static final Outline HOUSE = house(0, 0);

    /**
     * Points along the house's outline, in order around it, as x, y pairs: eight along each rounded corner and at most
     * {@link #POINT_STEP} apart along the edges, but for the left slope, which closes the outline and has none between its
     * ends; close enough to find where the shading's blend starts and ends on a bent house.
     */
    static final float[] HOUSE_POINTS = points(HOUSE);

    /**
     * The house's outline with its roof's tip moved {@code dip} down, in house widths, and its walls bowed out by {@code
     * bow} at their middles (see {@link WallBulge}); the eaves and floor stay where they are.
     */
    static Outline house(float dip, float bow) {
        return Outline.roundedPolygon(new float[] {0, ROOF_TIP_Y + dip, HALF_WIDTH, EAVE_Y, HALF_WIDTH, FLOOR_Y,
                -HALF_WIDTH, FLOOR_Y, -HALF_WIDTH, EAVE_Y}, CORNER_CUTS, new float[] {0, 0, bow, 0, bow});
    }

    /** Points along {@code outline}, a house's, found as {@link #HOUSE_POINTS} are; a bent or bowed edge is a curve and has eight, as a corner. */
    static float[] points(Outline outline) { return outline.points(8, POINT_STEP); }

    /** The area inside {@code outline}, a house's, traced finely enough that its curves count. */
    static float area(Outline outline) {
        float[] p = outline.points(32, 0.005f);
        double sum = 0;
        for (int i = 0, n = p.length / 2; i < n; i++) {
            int j = (i + 1) % n;
            sum += (double) p[2 * i] * p[2 * j + 1] - (double) p[2 * j] * p[2 * i + 1];
        }
        return (float) Math.abs(sum / 2);
    }

    private CasitaGeometry() {}

}
