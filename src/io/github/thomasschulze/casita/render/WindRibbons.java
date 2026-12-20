// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * Wind: long ribbons of air that flow in from the left, sometimes curling over themselves on the way, and run out again.
 * Each gust draws a broad ribbon and a thin one after it: the head runs ahead along the path, the tail follows and
 * catches up. Gusts overlap in clusters, with rests between. Worked out from the clock alone; the shapes are made once,
 * the first time each is drawn. Main thread only.
 */
final class WindRibbons {
    /** The gusts that take turns, each in a lane of its own: how long until it blows again, when it starts, and how long it blows, in seconds. */
    private static final float[] EVERY = {11, 13, 17}, START = {0, 2.2f, 6.5f}, BLOWS = {4.6f, 5.2f, 4.2f};
    /** The highest and the lowest place of a gust, as shares of the screen's height. */
    private static final float HIGHEST = 0.2f, LOWEST = 0.52f;
    /** Where a ribbon's path may start, as shares of the screen's width, and how far the whole ribbon drifts as it blows, in screens' shorter sides. */
    private static final float LEFTMOST = -0.12f, RIGHTMOST = 0.4f, DRIFT = 0.12f;
    /** The thin ribbon: how much smaller it is, how far above the broad one and how much later, in shares of the gust, and how strong. */
    private static final float THIN = 0.8f, ABOVE = 0.055f, LATER = 0.09f, THIN_STRENGTH = 0.6f;
    private static final float STRENGTH = 0.62f;
    private static final int PLACE_SALT = 81, HEIGHT_SALT = 82, SHAPE_SALT = 83;

    /** Draws the gusts of the moment in {@code color}. */
    void draw(Painter painter, float width, float height, float seconds, int color) {
        float side = Math.min(width, height);
        for (int lane = 0; lane < EVERY.length; lane++) {
            double turns = ((double) seconds + EVERY[lane] - START[lane]) / EVERY[lane];
            int gust = (int) Math.floor(turns) * EVERY.length + lane;
            float through = (float) (turns - Math.floor(turns)) * EVERY[lane] / BLOWS[lane];
            if (through >= 1 + LATER) continue;
            WindPath path = WindPath.all()[(int) (Easing.noise(gust, SHAPE_SALT) * WindPath.all().length)];
            float x = Easing.mix(LEFTMOST, RIGHTMOST, Easing.noise(gust, PLACE_SALT)) * width + DRIFT * side * through;
            float y = Easing.mix(HIGHEST, LOWEST, Easing.noise(gust, HEIGHT_SALT)) * height;
            drawRibbon(painter, path, x, y, side, through, Colors.fade(color, STRENGTH));
            drawRibbon(painter, path, x - 0.05f * side, y - ABOVE * side, THIN * side, through - LATER, Colors.fade(color, STRENGTH * THIN_STRENGTH));
        }
    }

    private static void drawRibbon(Painter painter, WindPath path, float x, float y, float side, float through, int color) {
        if (through <= 0 || through >= 1) return;
        painter.save();
        painter.translate(x, y);
        painter.scale(side / WindPath.UNITS, side / WindPath.UNITS);
        painter.fillOutline(path.ribbonAt(through), color);
        painter.restore();
    }
}
