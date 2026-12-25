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
    static final int LIGHT_CLOUD = 0xFF414F78;
    static final int SNOW_CLOUD = 0xFF38456F;
    static final int HEAVY_CLOUD = 0xFF2C3858;
    static final int RAIN_CLOUD = 0xFF26314E;
    static final int COLD_CLOUD = 0xFF263864;
    static final int STORM_CLOUD = 0xFF1E2F47;
    static final int FOG = 0xFF4B5873;
    static final int RAIN = 0xE0B6D1F4;
    static final int SNOW = 0xFFF6F9FF;
    /** What the rain turns to toward the horizon, as strong as the rain itself: by day, where the sky is too light for it, and at night. */
    static final int DAY_RAIN_LOW = 0xF27796C2;
    static final int RAIN_LOW = 0xE08FADD6;
    /** The sheets of heavy rain at night: dimmer than the drops, as they cover much of the screen. */
    static final int RAIN_SHEET = 0xCCA9C8F0;
    /** A snowflake's halo, and its side away from the light, by day and at night. */
    static final int SNOW_SHADE = 0xFF7F9CCB;
    static final int HAIL = 0xFFBECBE4;
    static final int WIND = 0xFFD6E0F4;
    /**
     * The light at night on what the wind carries and on the {@link LoneLeaf}: about as dim as the moonlight on the house,
     * but nearly without color, as a blue one would turn petals violet, seeds blue and red leaves nearly black, so that no
     * season could be told.
     */
    static final int NIGHT_LEAF_LIGHT = 0xFFB2AFB4;
    static final int LIGHTNING_SKY = 0xFFC8D4FF;
    /** A bolt's hot core and the cold glow around it. */
    static final int BOLT = 0xFFFFFDF2;
    static final int BOLT_GLOW = 0xFFA9B8FF;

    private WeatherPalette() {}
}
