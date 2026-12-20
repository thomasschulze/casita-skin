// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** The colors of the screensaver's weather: clouds, fog, rain, snow, hail, wind and lightning. */
final class WeatherPalette {
    /** By day: thin clouds white, rain clouds blue-grey, thunderclouds a dark teal; rain, hail and wind darker than at night to show on the light sky. */
    static final int DAY_LIGHT_CLOUD = 0xFFF7F9FC;
    static final int DAY_HEAVY_CLOUD = 0xFF93A3BC;
    static final int DAY_STORM_CLOUD = 0xFF3A5A78;
    static final int DAY_RAIN = 0xCC3F5F86;
    static final int DAY_SNOW = 0xFFFFFFFF;
    static final int DAY_HAIL = 0xFF52698A;
    static final int DAY_FOG = 0xFFF4F6F9;
    static final int DAY_WIND = 0xFF3F7CB8;
    /** Night clouds, lit faintly: thin ones lighter, heavy ones darker. */
    static final int LIGHT_CLOUD = 0xFF3B4870;
    static final int HEAVY_CLOUD = 0xFF283350;
    static final int STORM_CLOUD = 0xFF1B2A40;
    static final int FOG = 0xFF47546F;
    static final int RAIN = 0xA6A9C8F0;
    static final int SNOW = 0xF2F4F7FF;
    static final int HAIL = 0xFFDCE6F4;
    static final int WIND = 0xFFC9D5EE;
    static final int LIGHTNING_SKY = 0xFFC8D4FF;
    static final int BOLT = 0xFFFFF7D6;

    private WeatherPalette() {}
}
