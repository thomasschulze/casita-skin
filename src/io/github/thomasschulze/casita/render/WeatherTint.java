// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * The colors weather is drawn in under one sky: its clouds, rain, snow, hail, fog and wind. By day they stand out
 * against the light sky, at night they are lit faintly against the dark, and through twilight they blend from one to
 * the other ({@link #blended}). Immutable.
 */
final class WeatherTint {
    static final WeatherTint DAY = new WeatherTint(WeatherPalette.DAY_LIGHT_CLOUD, WeatherPalette.DAY_HEAVY_CLOUD, WeatherPalette.DAY_STORM_CLOUD,
            WeatherPalette.DAY_RAIN, WeatherPalette.DAY_SNOW, WeatherPalette.DAY_HAIL, WeatherPalette.DAY_FOG, WeatherPalette.DAY_WIND,
            0xFFFFFFFF);
    static final WeatherTint NIGHT = new WeatherTint(WeatherPalette.LIGHT_CLOUD, WeatherPalette.HEAVY_CLOUD, WeatherPalette.STORM_CLOUD,
            WeatherPalette.RAIN, WeatherPalette.SNOW, WeatherPalette.HAIL, WeatherPalette.FOG, WeatherPalette.WIND,
            WeatherPalette.NIGHT_LEAF_LIGHT);

    private final int lightCloud, heavyCloud, stormCloud;
    final int rain, snow, hail, fog, wind;
    /** The light on the leaves the wind carries. */
    final int leafLight;

    private WeatherTint(int lightCloud, int heavyCloud, int stormCloud, int rain, int snow, int hail, int fog, int wind,
            int leafLight) {
        this.lightCloud = lightCloud;
        this.heavyCloud = heavyCloud;
        this.stormCloud = stormCloud;
        this.rain = rain;
        this.snow = snow;
        this.hail = hail;
        this.fog = fog;
        this.wind = wind;
        this.leafLight = leafLight;
    }

    /** The colors {@code dayness} of the way from the night's, at 0, to the day's, at 1: exactly those at either end. */
    static WeatherTint blended(float dayness) {
        if (dayness >= 1) return DAY;
        if (dayness <= 0) return NIGHT;
        return new WeatherTint(Colors.mix(NIGHT.lightCloud, DAY.lightCloud, dayness), Colors.mix(NIGHT.heavyCloud, DAY.heavyCloud, dayness),
                Colors.mix(NIGHT.stormCloud, DAY.stormCloud, dayness), Colors.mix(NIGHT.rain, DAY.rain, dayness), Colors.mix(NIGHT.snow, DAY.snow, dayness),
                Colors.mix(NIGHT.hail, DAY.hail, dayness), Colors.mix(NIGHT.fog, DAY.fog, dayness), Colors.mix(NIGHT.wind, DAY.wind, dayness),
                Colors.mix(NIGHT.leafLight, DAY.leafLight, dayness));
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
