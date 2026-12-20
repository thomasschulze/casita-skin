// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** The colors of the screensaver's weather: clouds, fog, rain, snow, hail, wind and lightning. */
final class WeatherPalette {
    /** By day: thin clouds white, snow clouds pale, a grey sky's and rain clouds blue-grey, hail clouds a cold blue, thunderclouds a dark teal; what falls and blows white or nearly so, and bluer at night. */
    static final int DAY_LIGHT_CLOUD = 0xFFF7F9FC;
    static final int DAY_SNOW_CLOUD = 0xFFC6CEE0;
    static final int DAY_HEAVY_CLOUD = 0xFF93A3BC;
    static final int DAY_RAIN_CLOUD = 0xFF8291AE;
    static final int DAY_COLD_CLOUD = 0xFF8CA4CE;
    static final int DAY_STORM_CLOUD = 0xFF3A5A78;
    static final int DAY_RAIN = 0xF2F1F8FF;
    static final int DAY_SNOW = 0xFFFFFFFF;
    static final int DAY_HAIL = 0xFFEAF5FF;
    static final int DAY_FOG = 0xFFF4F6F9;
    static final int DAY_WIND = 0xFFFFFFFF;
    /** Night clouds, lit faintly: thin ones lighter, heavy ones darker. */
    static final int LIGHT_CLOUD = 0xFF3B4870;
    static final int SNOW_CLOUD = 0xFF333F68;
    static final int HEAVY_CLOUD = 0xFF283350;
    static final int RAIN_CLOUD = 0xFF222C47;
    static final int COLD_CLOUD = 0xFF22335C;
    static final int STORM_CLOUD = 0xFF1B2A40;
    static final int FOG = 0xFF47546F;
    static final int RAIN = 0xCCA9C8F0;
    static final int SNOW = 0xF2F4F7FF;
    /** What the rain turns to toward the horizon, where the day's sky is too light for it. */
    static final int RAIN_LOW = 0xFF7796C2;
    /** A snowflake's halo, and its side away from the light, by day and at night. */
    static final int SNOW_SHADE = 0xFF7F9CCB;
    static final int HAIL = 0xFFA9B8D6;
    static final int WIND = 0xFFC9D5EE;
    /** The leaves and the petal the wind carries, lit and in the shade, by daylight, and the light on them at night. */
    static final int[] LEAVES = {0xFFF2A93B, 0xFFA9C25B, 0xFFE0703F, 0xFFF7B7C5};
    static final int[] LEAF_SHADES = {0xFFC9702B, 0xFF6C9146, 0xFFB0463A, 0xFFDB7F9D};
    /** The petal among them. */
    static final int PETAL = 3;
    static final int NIGHT_LEAF_LIGHT = 0xFF6F7FAE;
    static final int LIGHTNING_SKY = 0xFFC8D4FF;
    /** A bolt's hot core and the cold glow around it. */
    static final int BOLT = 0xFFFFFDF2;
    static final int BOLT_GLOW = 0xFFA9B8FF;

    private WeatherPalette() {}
}
