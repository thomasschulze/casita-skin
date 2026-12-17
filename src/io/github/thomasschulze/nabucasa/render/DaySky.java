// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.render;

/**
 * The day's sky: light blue, paling smoothly toward the bottom; as clouds, fog or rain hide the sun it greys toward
 * an overcast sky. The sun itself is the {@link Sun}'s. Immutable.
 */
final class DaySky {
    /** Draws the sky; {@code sunlight}, 0 to 1, is how much of the sun shows through. */
    void draw(Painter painter, float width, float height, float sunlight) {
        float overcast = 1 - sunlight;
        painter.fillVerticalGradient(0, 0, width, height, Colors.mix(WeatherPalette.DAY_SKY, WeatherPalette.OVERCAST_SKY, overcast),
                Colors.mix(WeatherPalette.DAY_SKY_LOW, WeatherPalette.OVERCAST_SKY_LOW, overcast));
    }
}
