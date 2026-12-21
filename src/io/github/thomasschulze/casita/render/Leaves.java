// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * Leaves and petals the wind carries across to the right: each rises and dips along arcs, racing down and lingering at the
 * top, and tumbles as it goes, now showing its broad side and now its edge. Most fly behind the house, one or two larger
 * ones before it, below its face. Worked out from the clock alone. Immutable.
 */
final class Leaves {
    private static final int BEHIND = 7, BEFORE = 2;
    private static final int START_SALT = 91, LANE_SALT = 92, SIZE_SALT = 93, TUMBLE_SALT = 94;
    /** How long a leaf takes across, in seconds, for each of the screen's shorter sides. */
    private static final float SECONDS = 6.5f;
    /** A leaf's length, as a share of the screen's shorter side. */
    private static final float SMALLEST = 0.026f, LARGEST = 0.05f, NEAR = 0.066f;
    /** The lanes behind the house, and those before it: their middles, as shares of the screen's height. */
    private static final float HIGHEST = 0.14f, LOWEST = 0.86f, NEAR_HIGHEST = 0.88f, NEAR_LOWEST = 0.93f;
    /** How high the arcs are, as a share of the screen's shorter side. */
    private static final float ARC = 0.07f, NEAR_ARC = 0.018f;
    /** The outlines' units in a leaf's length, about a tablet's pixels. */
    private static final float UNITS = 30;
    /** A pointed leaf with a short stem, and a petal, notched at its tip; lying along x around 0, 0. */
    private static final Outline LEAF = shape(new float[] {-0.5f, -0.03f, -0.36f, -0.04f, -0.16f, -0.25f, 0.16f, -0.2f, 0.5f, 0, 0.16f, 0.2f, -0.16f, 0.25f, -0.36f, 0.04f, -0.5f, 0.03f});
    private static final Outline PETAL = shape(new float[] {-0.45f, 0, -0.1f, -0.3f, 0.3f, -0.3f, 0.44f, -0.1f, 0.34f, 0, 0.44f, 0.1f, 0.3f, 0.3f, -0.1f, 0.3f});

    /** The leaves on {@code layer}'s side of the house; {@code light} falls on them, white by day and dim at night. */
    void draw(Painter painter, Screen screen, float seconds, Layer layer, int light) {
        boolean near = layer == Layer.IN_FRONT;
        float width = screen.width, height = screen.height, side = screen.side;
        for (int k = 0; k < (near ? BEFORE : BEHIND); k++) {
            int i = layer.numbered(k);
            float size = side * (near ? NEAR : Easing.mix(SMALLEST, LARGEST, Easing.noise(i, SIZE_SALT))), run = width + 4 * size;
            // The larger, so the nearer, the faster.
            double trips = Easing.noise(i, START_SALT) + k / (double) (near ? BEFORE : BEHIND) + seconds * size / (0.04 * SECONDS * run);
            int trip = (int) Math.floor(trips);
            float along = (float) (trips - trip), lane = Easing.noise(7919 * i + trip, LANE_SALT);
            float swing = 6.28f * (along * run / (0.42f * side) + Easing.noise(i, TUMBLE_SALT)), arc = side * (near ? NEAR_ARC : ARC);
            float x = along * run - 2 * size + 0.45f * ARC * side * (float) Math.sin(swing), y = height * (near ? Easing.mix(NEAR_HIGHEST, NEAR_LOWEST, lane) : Easing.mix(HIGHEST, LOWEST, lane));
            float tumble = (float) Math.cos(0.5f * swing + 1.7f * seconds), broad = 0.22f + 0.78f * Math.abs(tumble);
            int kind = Math.floorMod(i, WeatherPalette.LEAVES.length);
            int lit = Colors.multiply(WeatherPalette.LEAVES[kind], light), shade = Colors.multiply(WeatherPalette.LEAF_SHADES[kind], light);
            painter.save();
            painter.translate(x, y + arc * (float) Math.cos(swing));
            painter.rotate(-34 * (float) Math.sin(swing) + 25 * (float) Math.sin(0.5f * swing));
            painter.scale(size / UNITS, broad * size / UNITS);
            painter.fillOutlineGradient(kind == WeatherPalette.PETAL ? PETAL : LEAF, 0, -0.25f * UNITS, tumble > 0 ? lit : shade, 0, 0.25f * UNITS, tumble > 0 ? shade : lit);
            painter.restore();
        }
    }

    private static Outline shape(float[] corners) {
        float[] points = new float[corners.length], cuts = new float[corners.length / 2];
        for (int i = 0; i < corners.length; i++) points[i] = corners[i] * UNITS;
        for (int i = 0; i < cuts.length; i++) cuts[i] = 0.16f * UNITS;
        return Outline.roundedPolygon(points, cuts);
    }
}
