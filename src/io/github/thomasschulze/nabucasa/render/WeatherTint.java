// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.render;

/**
 * The colors weather is drawn in under one sky: its clouds, rain, snow, hail, fog and wind. By day they stand out
 * against the light sky, at night they are lit faintly against the dark. Immutable.
 */
final class WeatherTint {
    static final WeatherTint DAY = new WeatherTint(WeatherPalette.DAY_LIGHT_CLOUD, WeatherPalette.DAY_HEAVY_CLOUD, WeatherPalette.DAY_STORM_CLOUD,
            WeatherPalette.DAY_RAIN, WeatherPalette.DAY_SNOW, WeatherPalette.DAY_HAIL, WeatherPalette.DAY_FOG, WeatherPalette.DAY_WIND);
    static final WeatherTint NIGHT = new WeatherTint(WeatherPalette.LIGHT_CLOUD, WeatherPalette.HEAVY_CLOUD, WeatherPalette.STORM_CLOUD,
            WeatherPalette.RAIN, WeatherPalette.SNOW, WeatherPalette.HAIL, WeatherPalette.FOG, WeatherPalette.WIND);

    private final int lightCloud, heavyCloud, stormCloud;
    final int rain, snow, hail, fog, wind;

    private WeatherTint(int lightCloud, int heavyCloud, int stormCloud, int rain, int snow, int hail, int fog, int wind) {
        this.lightCloud = lightCloud;
        this.heavyCloud = heavyCloud;
        this.stormCloud = stormCloud;
        this.rain = rain;
        this.snow = snow;
        this.hail = hail;
        this.fog = fog;
        this.wind = wind;
    }

    /** The color of clouds of {@code tone}. */
    int cloud(CloudTone tone) {
        switch (tone) {
            case HEAVY: return heavyCloud;
            case STORM: return stormCloud;
            default: return lightCloud;
        }
    }
}
