// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

/** The colors of the screensaver's weather: the sunny day, clouds, fog, rain, snow, hail, wind and lightning. */
final class WeatherPalette {
    static final int DAY_SKY = 0xFF7CC6EE;
    /** Laid over the lower day sky in a few steps, so it pales toward the horizon. */
    static final int DAY_HAZE = 0x0BFFFFFF;
    static final int SUN = 0xFFFFD54A;
    static final int SUN_GLOW = 0x40FFE07A;
    static final int SUN_RAY = 0xE6FFDF6E;
    static final int DAY_HILL = 0xFF62B65E;
    static final int DAY_HILL_RIM = 0x66E8FFD8;
    static final int DAY_SHADOW = 0x59000000;
    /** A hill under snow, by night. */
    static final int SNOW_HILL = 0xFF8C98B4;
    static final int SNOW_HILL_RIM = 0x80F2F6FF;
    /** Night clouds, lit faintly: thin ones lighter, heavy ones darker. */
    static final int LIGHT_CLOUD = 0xFF39445F;
    static final int HEAVY_CLOUD = 0xFF262E44;
    static final int STORM_CLOUD = 0xFF1E2436;
    static final int FOG = 0xFFA4ADBF;
    static final int RAIN = 0xA6A9C8F0;
    static final int SNOW = 0xF2F4F7FF;
    static final int HAIL = 0xFFDCE6F4;
    static final int WIND = 0xFFC9D5EE;
    static final int LIGHTNING_SKY = 0xFFC8D4FF;
    static final int BOLT = 0xFFFFF7D6;

    private WeatherPalette() {}
}
