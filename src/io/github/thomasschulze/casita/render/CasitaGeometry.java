// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

/**
 * Where the parts of the little house sit, in house widths with the origin at the middle of the house: x from -0.5
 * to 0.5, y from the roof's tip at -0.4875 to the floor at 0.4875. The proportions follow the ESP32-S3-Box casita.
 */
final class CasitaGeometry {
    static final float FLOOR_Y = Pose.MIDDLE_ABOVE_FLOOR;
    static final float ROOF_TIP_Y = -FLOOR_Y;
    static final float EAVE_Y = 0.0125f;
    static final float HALF_WIDTH = 0.5f;

    static final float EYE_X = 0.219f;
    static final float EYE_Y = 0.056f;
    static final float EYE_RADIUS = 0.069f;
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

    /** The house's outline: a pentagon with Casita's rounded corners. */
    static final Outline HOUSE = Outline.roundedPolygon(
            new float[] {0, ROOF_TIP_Y, HALF_WIDTH, EAVE_Y, HALF_WIDTH, FLOOR_Y, -HALF_WIDTH, FLOOR_Y, -HALF_WIDTH, EAVE_Y},
            new float[] {0.075f, 0.09f, 0.075f, 0.075f, 0.09f});

    /**
     * Points along the house's outline, in order around it, as x, y pairs: eight along each rounded corner and at most
     * 0.02 house widths apart along the edges, close enough that the rim ends near where an edge turns away.
     */
    static final float[] HOUSE_POINTS = HOUSE.points(8, 0.02f);

    private CasitaGeometry() {}

}
