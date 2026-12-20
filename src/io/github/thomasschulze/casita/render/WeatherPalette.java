// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** The colors of the screensaver's weather: the day sky, clouds, fog, rain, snow, hail, wind and lightning. */
final class WeatherPalette {
    /** The day sky, deep blue at the top and paling toward the bottom of the screen. */
    static final int DAY_SKY = 0xFF6FBFEC;
    static final int DAY_SKY_LOW = 0xFFC6E9F8;
    /** The overcast day sky the blue greys toward as clouds, fog or rain hide the sun. */
    static final int OVERCAST_SKY = 0xFF8C99AB;
    static final int OVERCAST_SKY_LOW = 0xFFC2CAD4;
    static final int SUN = 0xFFFFD54A;
    static final int SUN_GLOW = 0x40FFE07A;
    static final int SUN_RAY = 0xE6FFDF6E;
    /** By day: thin clouds white, rain clouds grey, thunderclouds dark; rain, hail and wind darker than at night to show on the light sky. */
    static final int DAY_LIGHT_CLOUD = 0xFFF7F9FC;
    static final int DAY_HEAVY_CLOUD = 0xFF8D97A6;
    static final int DAY_STORM_CLOUD = 0xFF5D6677;
    static final int DAY_RAIN = 0xF2F1F8FF;
    static final int DAY_SNOW = 0xFFFFFFFF;
    static final int DAY_HAIL = 0xFFEAF5FF;
    static final int DAY_FOG = 0xFFF4F6F9;
    static final int DAY_WIND = 0xFFFFFFFF;
    /** Night clouds, lit faintly: thin ones lighter, heavy ones darker. */
    static final int LIGHT_CLOUD = 0xFF39445F;
    static final int HEAVY_CLOUD = 0xFF262E44;
    static final int STORM_CLOUD = 0xFF1E2436;
    static final int FOG = 0xFFA4ADBF;
    static final int RAIN = 0xCCA9C8F0;
    static final int SNOW = 0xF2F4F7FF;
    /** The side of a snowflake away from the light, by day and at night. */
    static final int SNOW_SHADE = 0xFF7F9CCB;
    static final int HAIL = 0xFFDCE6F4;
    /** A hailstone's glassy far side and the bright spot on it, by day and at night. */
    static final int HAIL_SHADE = 0xFF6D93C8;
    static final int HAIL_HIGHLIGHT = 0xF2FFFFFF;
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
