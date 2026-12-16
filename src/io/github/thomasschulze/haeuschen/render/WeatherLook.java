// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import io.github.thomasschulze.haeuschen.animation.Weather;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * How each weather looks in the screensaver's sky, in one table: day or night, how much starlight shows through,
 * the clouds, and what falls or drifts. Lightning comes from the frame, so the house flinches at the same flash.
 * Immutable.
 */
final class WeatherLook {
    /** How many of each falls: rain streaks by how hard it rains, snowflakes and hailstones. */
    static final int RAIN_STREAKS = 70, POURING_STREAKS = 150, STORM_STREAKS = 110, SLEET_STREAKS = 45;
    static final int SNOWFLAKES = 90, SLEET_SNOWFLAKES = 45, HAILSTONES = 70;

    /** Every weather's look. Kept complete: the class does not load if a weather has none. */
    private static final Map<Weather, WeatherLook> LOOKS;
    static {
        Map<Weather, WeatherLook> looks = new EnumMap<>(Weather.class);
        put(looks, Weather.UNKNOWN, sky());
        put(looks, Weather.CLEAR_NIGHT, sky());
        put(looks, Weather.SUNNY, sky());
        put(looks, Weather.PARTLY_CLOUDY, sky().starlight(0.8f).clouds(3, 1, WeatherPalette.LIGHT_CLOUD));
        put(looks, Weather.CLOUDY, sky().starlight(0.35f).clouds(Clouds.MAX, 1, WeatherPalette.HEAVY_CLOUD));
        put(looks, Weather.FOG, sky().starlight(0.35f).fog());
        put(looks, Weather.WINDY, sky().clouds(2, 4, WeatherPalette.LIGHT_CLOUD).wind());
        put(looks, Weather.RAIN, sky().starlight(0.35f).clouds(5, 1, WeatherPalette.HEAVY_CLOUD).rain(Rainfall.LIGHT, RAIN_STREAKS));
        put(looks, Weather.POURING, sky().starlight(0.2f).clouds(Clouds.MAX, 1, WeatherPalette.HEAVY_CLOUD).rain(Rainfall.HEAVY, POURING_STREAKS));
        put(looks, Weather.STORM, sky().starlight(0.2f).clouds(Clouds.MAX, 1.5f, WeatherPalette.STORM_CLOUD).rain(Rainfall.HEAVY, STORM_STREAKS));
        put(looks, Weather.HAIL, sky().starlight(0.35f).clouds(Clouds.MAX, 1, WeatherPalette.HEAVY_CLOUD).hail(HAILSTONES));
        put(looks, Weather.SLEET, sky().starlight(0.35f).clouds(5, 1, WeatherPalette.HEAVY_CLOUD)
                .rain(Rainfall.LIGHT, SLEET_STREAKS).snow(SLEET_SNOWFLAKES));
        put(looks, Weather.SNOW, sky().starlight(0.35f).clouds(4, 1, WeatherPalette.LIGHT_CLOUD).snow(SNOWFLAKES));
        if (looks.size() != Weather.values().length) throw new IllegalStateException("Every weather needs a look");
        LOOKS = Collections.unmodifiableMap(looks);
    }

    /** A blue day sky with the sun instead of the night with its stars and moon, as {@link Weather#daytime()} says. */
    final boolean day;
    /** How much of the stars and the moon shows through, 0 to 1. */
    final float starlight;
    /** How many clouds drift by, how fast relative to their own pace, and their color. */
    final int clouds;
    final float cloudPace;
    final int cloudColor;
    final Rainfall rainfall;
    final int rainStreaks;
    final int snowflakes;
    final int hailstones;
    final boolean fog;
    final boolean wind;

    private WeatherLook(Weather weather, Builder b) {
        day = weather.daytime();
        starlight = b.starlight;
        clouds = b.clouds;
        cloudPace = b.cloudPace;
        cloudColor = b.cloudColor;
        rainfall = b.rainfall;
        rainStreaks = b.rainStreaks;
        snowflakes = b.snowflakes;
        hailstones = b.hailstones;
        fog = b.fog;
        wind = b.wind;
    }

    static WeatherLook of(Weather weather) { return LOOKS.get(weather); }

    /** Puts {@code weather}'s look in the table; whether it is day comes from the weather itself. */
    private static void put(Map<Weather, WeatherLook> looks, Weather weather, Builder look) {
        looks.put(weather, new WeatherLook(weather, look));
    }

    private static Builder sky() { return new Builder(); }

    private static final class Builder {
        private float starlight = 1;
        private int clouds;
        private float cloudPace = 1;
        private int cloudColor;
        private Rainfall rainfall = Rainfall.LIGHT;
        private int rainStreaks;
        private int snowflakes;
        private int hailstones;
        private boolean fog;
        private boolean wind;

        Builder starlight(float amount) { starlight = amount; return this; }
        Builder clouds(int count, float pace, int color) { clouds = count; cloudPace = pace; cloudColor = color; return this; }
        Builder rain(Rainfall how, int streaks) { rainfall = how; rainStreaks = streaks; return this; }
        Builder snow(int flakes) { snowflakes = flakes; return this; }
        Builder hail(int stones) { hailstones = stones; return this; }
        Builder fog() { fog = true; return this; }
        Builder wind() { wind = true; return this; }

    }
}
