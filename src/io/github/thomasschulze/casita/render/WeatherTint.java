// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * The colors weather is drawn in under one sky: its clouds, rain, snow, hail, fog and wind. By day they stand out
 * against the light sky, at night they are lit faintly against the dark, and through twilight they blend from one to
 * the other ({@link #blended}). Immutable.
 */
final class WeatherTint {
    static final WeatherTint DAY = new WeatherTint(new int[] {WeatherPalette.DAY_LIGHT_CLOUD, WeatherPalette.DAY_SNOW_CLOUD, WeatherPalette.DAY_HEAVY_CLOUD,
        WeatherPalette.DAY_RAIN_CLOUD, WeatherPalette.DAY_COLD_CLOUD, WeatherPalette.DAY_STORM_CLOUD},
            WeatherPalette.DAY_RAIN, WeatherPalette.DAY_RAIN_LOW, WeatherPalette.DAY_RAIN, WeatherPalette.DAY_SNOW, WeatherPalette.DAY_HAIL, WeatherPalette.DAY_FOG, WeatherPalette.DAY_WIND,
            0xFFFFFFFF);
    static final WeatherTint NIGHT = new WeatherTint(new int[] {WeatherPalette.LIGHT_CLOUD, WeatherPalette.SNOW_CLOUD, WeatherPalette.HEAVY_CLOUD,
        WeatherPalette.RAIN_CLOUD, WeatherPalette.COLD_CLOUD, WeatherPalette.STORM_CLOUD},
            WeatherPalette.RAIN, WeatherPalette.RAIN_LOW, WeatherPalette.RAIN_SHEET, WeatherPalette.SNOW, WeatherPalette.HAIL, WeatherPalette.FOG, WeatherPalette.WIND,
            WeatherPalette.NIGHT_LEAF_LIGHT);

    /** The clouds' colors, by {@link CloudTone}. Nobody writes to it. */
    private final int[] clouds;
    final int rain, snow, hail, fog, wind;
    /** What the rain turns to toward the horizon, and the color of the sheets it comes in. */
    final int rainLow, rainSheet;
    /** The light on what the wind carries and on the {@link LoneLeaf}. */
    final int leafLight;

    private WeatherTint(int[] clouds, int rain, int rainLow, int rainSheet, int snow, int hail, int fog, int wind,
            int leafLight) {
        if (clouds.length != CloudTone.values().length) throw new IllegalArgumentException("a color for every tone of cloud");
        this.clouds = clouds;
        this.rain = rain;
        this.rainLow = rainLow;
        this.rainSheet = rainSheet;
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
        int[] clouds = new int[DAY.clouds.length];
        for (int i = 0; i < clouds.length; i++) clouds[i] = Colors.mix(NIGHT.clouds[i], DAY.clouds[i], dayness);
        return new WeatherTint(clouds, Colors.mix(NIGHT.rain, DAY.rain, dayness), Colors.mix(NIGHT.rainLow, DAY.rainLow, dayness),
                Colors.mix(NIGHT.rainSheet, DAY.rainSheet, dayness), Colors.mix(NIGHT.snow, DAY.snow, dayness),
                Colors.mix(NIGHT.hail, DAY.hail, dayness), Colors.mix(NIGHT.fog, DAY.fog, dayness), Colors.mix(NIGHT.wind, DAY.wind, dayness),
                Colors.mix(NIGHT.leafLight, DAY.leafLight, dayness));
    }

    /** The color of clouds of {@code tone}. */
    int cloud(CloudTone tone) { return clouds[tone.ordinal()]; }
}
