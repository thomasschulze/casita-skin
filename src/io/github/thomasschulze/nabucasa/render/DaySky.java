// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.render;

/**
 * The day's sky: light blue, paling smoothly toward the bottom, with the sun; as clouds, fog or rain hide the sun it
 * greys toward an overcast sky and the sun fades. Like the moon, the sun and its rays
 * stay still, high on the right, clear of the house's roof on landscape and portrait screens. Immutable.
 */
final class DaySky {
    /** The sun's fixed place in the sky, as a share of the width and height, and its radius as a share of the shorter side. */
    static final float SUN_X = 0.8f, SUN_Y = 0.13f, SUN_RADIUS = 0.055f;
    static final int RAYS = 12;

    /** Draws the sky and the sun; {@code sunlight}, 0 to 1, is how much of the sun shows through. */
    void draw(Painter painter, float width, float height, float sunlight) {
        float overcast = 1 - sunlight;
        painter.fillVerticalGradient(0, 0, width, height, Colors.mix(WeatherPalette.DAY_SKY, WeatherPalette.OVERCAST_SKY, overcast),
                Colors.mix(WeatherPalette.DAY_SKY_LOW, WeatherPalette.OVERCAST_SKY_LOW, overcast));
        float side = Math.min(width, height);
        float r = SUN_RADIUS * side;
        float cx = SUN_X * width, cy = SUN_Y * height;
        painter.fillCircle(cx, cy, r * 1.7f, Colors.fade(WeatherPalette.SUN_GLOW, sunlight));
        int ray = Colors.fade(WeatherPalette.SUN_RAY, sunlight);
        for (int i = 0; i < RAYS; i++) {
            double angle = 2 * Math.PI * i / RAYS;
            float from = r * 1.35f, to = r * (i % 2 == 0 ? 1.95f : 1.7f);
            float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle);
            painter.strokeLine(cx + cos * from, cy + sin * from, cx + cos * to, cy + sin * to, 0.012f * side, ray);
        }
        painter.fillCircle(cx, cy, r, Colors.fade(WeatherPalette.SUN, sunlight));
    }
}
