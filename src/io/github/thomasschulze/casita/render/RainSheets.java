// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** The sheets heavy rain comes in: broad, soft shafts of mist behind the house that sweep across to the left, where the rain is densest. */
final class RainSheets {
    /** How many sheets the screen's width holds, and how many pass a place in a second. */
    private static final double ACROSS = 1.15, A_SECOND = 0.14;
    private static final float STRENGTH = 0.2f;
    /** A shaft's reach to either side and up and down, as shares of the screen. */
    private static final float HALF_WIDTH = 0.3f, HALF_HEIGHT = 0.56f;

    private RainSheets() {}

    /** Draws the sheets of {@code rainfall} on a canvas turned as the rain falls. */
    static void draw(Painter painter, float width, float height, double seconds, Rainfall rainfall, int color, LeaningFall falls) {
        double passed = seconds * A_SECOND + 0.5;
        passed -= Math.floor(passed);
        // One save for all: each sheet moves the stretched canvas on from where the one before it stood.
        float stretchX = HALF_WIDTH * width, stretchY = HALF_HEIGHT * height, lastX = 0, lastY = 0;
        int shown = Colors.fade(color, STRENGTH * rainfall.sheets);
        painter.save();
        painter.scale(stretchX, stretchY);
        for (int k = 0; k <= Math.ceil(ACROSS); k++) {
            float x = (float) ((k - passed) / ACROSS) * width, y = 0.45f * height;
            float toX = (x * falls.cos() + y * falls.sin()) / stretchX, toY = (y * falls.cos() - x * falls.sin()) / stretchY;
            painter.translate(toX - lastX, toY - lastY);
            painter.fillGlow(0, 0, 1, shown);
            lastX = toX;
            lastY = toY;
        }
        painter.restore();
    }

    /** How dense the rain is {@code across} the screen, 0 (left) to 1: 1 in a sheet, and thinner by {@code sheets} between two. */
    static float densityAt(double across, double seconds, float sheets) {
        if (sheets == 0) return 1;
        return 1 - sheets * (0.5f + 0.5f * (float) Math.cos(2 * Math.PI * (across * ACROSS + seconds * A_SECOND)));
    }
}
