// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

/**
 * The sunny day's sky: light blue, paling smoothly toward the bottom, with the sun. Like the moon, the sun and its rays
 * stay still, high on the right, clear of the house's roof on landscape and portrait screens. Immutable.
 */
final class DaySky {
    /** The sun's fixed place in the sky, as a share of the width and height, and its radius as a share of the shorter side. */
    static final float SUN_X = 0.8f, SUN_Y = 0.13f, SUN_RADIUS = 0.055f;
    static final int RAYS = 12;

    void draw(Painter painter, float width, float height) {
        painter.fillVerticalGradient(0, 0, width, height, WeatherPalette.DAY_SKY, WeatherPalette.DAY_SKY_LOW);
        float side = Math.min(width, height);
        float r = SUN_RADIUS * side;
        float cx = SUN_X * width, cy = SUN_Y * height;
        painter.fillCircle(cx, cy, r * 1.7f, WeatherPalette.SUN_GLOW);
        for (int i = 0; i < RAYS; i++) {
            double angle = 2 * Math.PI * i / RAYS;
            float from = r * 1.35f, to = r * (i % 2 == 0 ? 1.95f : 1.7f);
            float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle);
            painter.strokeLine(cx + cos * from, cy + sin * from, cx + cos * to, cy + sin * to, 0.012f * side, WeatherPalette.SUN_RAY);
        }
        painter.fillCircle(cx, cy, r, WeatherPalette.SUN);
    }
}
