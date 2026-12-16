// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

/**
 * Where the parts of the little house sit, in house widths with the origin at the middle of the house: x from -0.5
 * to 0.5, y from the roof's tip at -0.4875 to the floor at 0.4875. The proportions follow the ESP32-S3-Box casita.
 */
public final class CasitaGeometry {
    public static final float ROOF_TIP_Y = -0.4875f;
    public static final float EAVE_Y = 0.0125f;
    public static final float FLOOR_Y = 0.4875f;
    public static final float HALF_WIDTH = 0.5f;

    static final float EYE_X = 0.219f;
    static final float EYE_Y = 0.056f;
    static final float EYE_RADIUS = 0.069f;
    static final float MOUTH_Y = 0.1875f;
    static final float STROKE = 0.05f;

    /** Everything the figure draws, sound waves, bubbles and z's included, fits this box around the house. */
    static final float FIGURE_WIDTH = 1.7f;
    static final float FIGURE_HEIGHT = 1.22f;
    /** How far the house sits below the middle of that box, as the bubbles and z's need room above it. */
    static final float FIGURE_DROP = 0.06f;

    /** The house's outline: a pentagon with the casita's rounded corners. */
    static final Outline HOUSE = Outline.roundedPolygon(
            new float[] {0, ROOF_TIP_Y, HALF_WIDTH, EAVE_Y, HALF_WIDTH, FLOOR_Y, -HALF_WIDTH, FLOOR_Y, -HALF_WIDTH, EAVE_Y},
            new float[] {0.075f, 0.09f, 0.075f, 0.075f, 0.09f});

    private CasitaGeometry() {}

    /** The largest house width whose whole figure fits a box of {@code width} by {@code height}. */
    public static float houseWidthToFit(float width, float height) {
        return Math.max(0, Math.min(width / FIGURE_WIDTH, height / FIGURE_HEIGHT));
    }

    /** Where to put the house's middle, as a fraction of its width below the box's middle. */
    public static float centerDrop() { return FIGURE_DROP; }
}
