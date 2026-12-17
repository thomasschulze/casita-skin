// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.render;

import io.github.thomasschulze.nabucasa.animation.Daylight;
import io.github.thomasschulze.nabucasa.animation.Weather;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * How each weather looks in the screensaver's sky, by day and at night, in one table: how much of the sun, or of the
 * stars and the moon, shows through, the clouds, and what falls or drifts. Lightning comes from the frame, so the
 * house flinches at the same flash. Immutable.
 */
final class WeatherLook {
    /** How many of each falls: rain streaks by how hard it rains, snowflakes and hailstones. */
    static final int RAIN_STREAKS = 70, POURING_STREAKS = 150, STORM_STREAKS = 110, SLEET_STREAKS = 45;
    static final int SNOWFLAKES = 90, SLEET_SNOWFLAKES = 45, HAILSTONES = 70;

    /** Every weather's look by day and at night. Kept complete: the class does not load if a weather has none. */
    private static final Map<Weather, WeatherLook> DAY_LOOKS, NIGHT_LOOKS;
    static {
        Map<Weather, Builder> looks = new EnumMap<>(Weather.class);
        looks.put(Weather.UNKNOWN, sky());
        looks.put(Weather.CLEAR_NIGHT, sky());
        looks.put(Weather.SUNNY, sky());
        looks.put(Weather.PARTLY_CLOUDY, sky().skyLight(0.8f).clouds(3, 1, CloudTone.LIGHT));
        looks.put(Weather.CLOUDY, sky().skyLight(0.35f).clouds(Clouds.MAX, 1, CloudTone.HEAVY));
        looks.put(Weather.FOG, sky().skyLight(0.35f).fog());
        looks.put(Weather.WINDY, sky().clouds(2, 4, CloudTone.LIGHT).wind());
        looks.put(Weather.RAIN, sky().skyLight(0.35f).clouds(5, 1, CloudTone.HEAVY).rain(Rainfall.LIGHT, RAIN_STREAKS));
        looks.put(Weather.POURING, sky().skyLight(0.2f).clouds(Clouds.MAX, 1, CloudTone.HEAVY).rain(Rainfall.HEAVY, POURING_STREAKS));
        looks.put(Weather.STORM, sky().skyLight(0.2f).clouds(Clouds.MAX, 1.5f, CloudTone.STORM).rain(Rainfall.HEAVY, STORM_STREAKS));
        looks.put(Weather.HAIL, sky().skyLight(0.35f).clouds(Clouds.MAX, 1, CloudTone.HEAVY).hail(HAILSTONES));
        looks.put(Weather.SLEET, sky().skyLight(0.35f).clouds(5, 1, CloudTone.HEAVY).rain(Rainfall.LIGHT, SLEET_STREAKS).snow(SLEET_SNOWFLAKES));
        looks.put(Weather.SNOW, sky().skyLight(0.35f).clouds(4, 1, CloudTone.LIGHT).snow(SNOWFLAKES));
        if (looks.size() != Weather.values().length) throw new IllegalStateException("Every weather needs a look");
        DAY_LOOKS = lookUp(looks, true);
        NIGHT_LOOKS = lookUp(looks, false);
    }

    /** A blue day sky with the sun instead of the night with its stars and moon. */
    final boolean day;
    /** How much of the sun, or of the stars and the moon, shows through, 0 to 1; the day sky greys as it falls. */
    final float skyLight;
    /** The colors the weather is drawn in, by day or at night. */
    final WeatherTint tint;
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

    private WeatherLook(Builder b, boolean day) {
        this.day = day;
        tint = day ? WeatherTint.DAY : WeatherTint.NIGHT;
        skyLight = b.skyLight;
        clouds = b.clouds;
        cloudPace = b.cloudPace;
        cloudColor = tint.cloud(b.cloudTone);
        rainfall = b.rainfall;
        rainStreaks = b.rainStreaks;
        snowflakes = b.snowflakes;
        hailstones = b.hailstones;
        fog = b.fog;
        wind = b.wind;
    }

    /** How {@code weather} looks in the sky of {@code daylight}. */
    static WeatherLook of(Weather weather, Daylight daylight) {
        return (daylight.isDay() ? DAY_LOOKS : NIGHT_LOOKS).get(weather);
    }

    private static Map<Weather, WeatherLook> lookUp(Map<Weather, Builder> looks, boolean day) {
        Map<Weather, WeatherLook> table = new EnumMap<>(Weather.class);
        for (Map.Entry<Weather, Builder> look : looks.entrySet()) table.put(look.getKey(), new WeatherLook(look.getValue(), day));
        return Collections.unmodifiableMap(table);
    }

    private static Builder sky() { return new Builder(); }

    private static final class Builder {
        private float skyLight = 1;
        private int clouds;
        private float cloudPace = 1;
        private CloudTone cloudTone = CloudTone.LIGHT;
        private Rainfall rainfall = Rainfall.LIGHT;
        private int rainStreaks;
        private int snowflakes;
        private int hailstones;
        private boolean fog;
        private boolean wind;

        Builder skyLight(float amount) { skyLight = amount; return this; }
        Builder clouds(int count, float pace, CloudTone tone) { clouds = count; cloudPace = pace; cloudTone = tone; return this; }
        Builder rain(Rainfall how, int streaks) { rainfall = how; rainStreaks = streaks; return this; }
        Builder snow(int flakes) { snowflakes = flakes; return this; }
        Builder hail(int stones) { hailstones = stones; return this; }
        Builder fog() { fog = true; return this; }
        Builder wind() { wind = true; return this; }
    }
}
