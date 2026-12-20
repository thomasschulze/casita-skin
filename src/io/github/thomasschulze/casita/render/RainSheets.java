// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** The sheets heavy rain comes in: broad, soft shafts of mist behind the house that sweep across to the left, where the rain is densest. */
final class RainSheets {
    /** How many sheets the screen's width holds, and how many pass a place in a second. */
    private static final double ACROSS = 1.15, A_SECOND = 0.14;
    private static final float STRENGTH = 0.17f;
    /** A shaft's reach to either side and up and down, as shares of the screen. */
    private static final float HALF_WIDTH = 0.36f, HALF_HEIGHT = 0.9f;

    private RainSheets() {}

    /** Draws the sheets of {@code rainfall} on a canvas turned as the rain falls, by the angle of {@code cos} and {@code sin}. */
    static void draw(Painter painter, float width, float height, double seconds, Rainfall rainfall, int color, float cos, float sin) {
        double passed = seconds * A_SECOND + 0.5;
        passed -= Math.floor(passed);
        for (int k = 0; k <= Math.ceil(ACROSS) + 1; k++) {
            float x = (float) ((k - passed) / ACROSS) * width, y = 0.45f * height;
            painter.save();
            painter.translate(x * cos + y * sin, y * cos - x * sin);
            painter.scale(HALF_WIDTH * width, HALF_HEIGHT * height);
            painter.fillGlow(0, 0, 1, Colors.fade(color, STRENGTH * rainfall.sheets));
            painter.restore();
        }
    }

    /** How dense the rain is {@code across} the screen, 0 (left) to 1: 1 in a sheet, and thinner by {@code sheets} between two. */
    static float densityAt(double across, double seconds, float sheets) {
        double wave = 0.5 - 0.5 * Math.cos(2 * Math.PI * (across * ACROSS + seconds * A_SECOND));
        return 1 - sheets * (1 - (float) wave);
    }
}
