// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import io.github.thomasschulze.haeuschen.animation.Easing;

/**
 * The sunny day's sky: light blue, paling smoothly toward the bottom, with a sun whose rays turn slowly. Like the moon, the sun
 * drifts slowly to the left and comes round again, so it never stays on one spot. Immutable.
 */
final class DaySky {
    /** The sun's place in the sky, as a share of the width and height, and its radius as a share of the shorter side. */
    private static final float SUN_X = 0.8f, SUN_Y = 0.13f, SUN_RADIUS = 0.055f;
    static final int RAYS = 12;
    /** One turn of the rays, in seconds. */
    private static final float RAY_TURN_SECONDS = 90f;

    void draw(Painter painter, float width, float height, float seconds) {
        painter.fillVerticalGradient(0, 0, width, height, WeatherPalette.DAY_SKY, WeatherPalette.DAY_SKY_LOW);
        float side = Math.min(width, height);
        float r = SUN_RADIUS * side;
        float cx = Easing.fraction(SUN_X - seconds / StarField.SCROLL_SECONDS) * width, cy = SUN_Y * height;
        painter.fillCircle(cx, cy, r * 1.7f, WeatherPalette.SUN_GLOW);
        double turn = 2 * Math.PI * seconds / RAY_TURN_SECONDS;
        for (int i = 0; i < RAYS; i++) {
            double angle = turn + 2 * Math.PI * i / RAYS;
            float from = r * 1.35f, to = r * (i % 2 == 0 ? 1.95f : 1.7f);
            float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle);
            painter.strokeLine(cx + cos * from, cy + sin * from, cx + cos * to, cy + sin * to, 0.012f * side, WeatherPalette.SUN_RAY);
        }
        painter.fillCircle(cx, cy, r, WeatherPalette.SUN);
    }
}
