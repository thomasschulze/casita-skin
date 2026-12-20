// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Weather;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * How each weather looks in the screensaver's sky, in one table: how much of the sun, or of the stars and the moon,
 * shows through, the clouds, and what falls or drifts. Its colors are the day's or the night's, and through twilight a
 * blend of both by the sun's {@link SunPosition#dayness() dayness}, the same that lightens the overcast sky. Lightning
 * comes from the frame, so the house flinches at the same flash. Immutable.
 */
final class WeatherLook {
    /** How many of each falls: rain streaks by how hard it rains, snowflakes and hailstones. */
    static final int RAIN_STREAKS = 70, POURING_STREAKS = 150, STORM_STREAKS = 110, SLEET_STREAKS = 45;
    static final int SNOWFLAKES = 90, SLEET_SNOWFLAKES = 45, HAILSTONES = 70;

    /** How high the far cloud bank stands under a clear sky and under one that lets no light through. */
    private static final float LOWEST_BANK = 0.1f, HIGHEST_BANK = 0.14f;

    /**
     * Every weather's look by day and at night, and what makes each, for the blends of twilight. Kept complete: the
     * class does not load if a weather has none. The recipes are not changed after they are made.
     */
    private static final Map<Weather, WeatherLook> DAY_LOOKS, NIGHT_LOOKS;
    private static final Map<Weather, Builder> RECIPES;
    static {
        Map<Weather, Builder> looks = new EnumMap<>(Weather.class);
        looks.put(Weather.UNKNOWN, sky());
        looks.put(Weather.CLEAR_NIGHT, sky());
        looks.put(Weather.SUNNY, sky());
        looks.put(Weather.PARTLY_CLOUDY, sky().skyLight(0.8f).clouds(Clouds.FAIR_MAX, 1, CloudTone.LIGHT));
        looks.put(Weather.CLOUDY, sky().skyLight(0.35f).clouds(Clouds.COVER_MAX, 1, CloudTone.HEAVY));
        looks.put(Weather.FOG, sky().skyLight(0.35f).fog());
        looks.put(Weather.WINDY, sky().clouds(4, 4, CloudTone.LIGHT).wind());
        looks.put(Weather.RAIN, sky().skyLight(0.35f).clouds(6, 1, CloudTone.HEAVY).rain(Rainfall.LIGHT, RAIN_STREAKS));
        looks.put(Weather.POURING, sky().skyLight(0.2f).clouds(Clouds.COVER_MAX, 1, CloudTone.HEAVY).rain(Rainfall.HEAVY, POURING_STREAKS));
        looks.put(Weather.STORM, sky().skyLight(0.2f).clouds(Clouds.STORM_MAX, 1.5f, CloudTone.STORM).rain(Rainfall.HEAVY, STORM_STREAKS));
        looks.put(Weather.HAIL, sky().skyLight(0.35f).clouds(Clouds.COVER_MAX, 1, CloudTone.HEAVY).hail(HAILSTONES));
        looks.put(Weather.SLEET, sky().skyLight(0.35f).clouds(6, 1, CloudTone.HEAVY).rain(Rainfall.LIGHT, SLEET_STREAKS).snow(SLEET_SNOWFLAKES));
        looks.put(Weather.SNOW, sky().skyLight(0.35f).clouds(Clouds.COVER_MAX, 1, CloudTone.LIGHT).snow(SNOWFLAKES));
        if (looks.size() != Weather.values().length) throw new IllegalStateException("Every weather needs a look");
        RECIPES = Collections.unmodifiableMap(looks);
        DAY_LOOKS = lookUp(looks, WeatherTint.DAY);
        NIGHT_LOOKS = lookUp(looks, WeatherTint.NIGHT);
    }

    /** How much of the sun, or of the stars and the moon, shows through, 0 to 1; the day sky greys as it falls. */
    final float skyLight;
    /** The colors the weather is drawn in: the day's, the night's or a blend of both. */
    final WeatherTint tint;
    /** How many clouds drift by, how fast they and the cloud bank do relative to their own pace, and how dark they are. */
    final int clouds;
    final float cloudPace;
    final CloudTone cloudTone;
    /** How high the far cloud bank on the horizon stands, as a share of the screen's height: the higher the less light comes through. */
    final float cloudBank;
    final Rainfall rainfall;
    final int rainStreaks;
    final int snowflakes;
    final int hailstones;
    final boolean fog;
    final boolean wind;
    /** Whether the sky behind the clouds is a storm's rather than an overcast one. */
    final boolean storm;

    private WeatherLook(Builder b, WeatherTint tint) {
        this.tint = tint;
        skyLight = b.skyLight;
        clouds = b.clouds;
        cloudPace = b.cloudPace;
        cloudTone = b.cloudTone;
        cloudBank = Easing.mix(HIGHEST_BANK, LOWEST_BANK, skyLight);
        rainfall = b.rainfall;
        rainStreaks = b.rainStreaks;
        snowflakes = b.snowflakes;
        hailstones = b.hailstones;
        fog = b.fog;
        wind = b.wind;
        storm = b.cloudTone == CloudTone.STORM;
    }

    /**
     * How {@code weather} looks with the sun at {@code sun}: in the day's colors from {@link
     * SunPosition#FULL_DAY_DEGREES} up, the night's from {@link SunPosition#DARK_DEGREES} down, and a blend between.
     */
    static WeatherLook of(Weather weather, SunPosition sun) {
        float dayness = sun.dayness();
        if (dayness >= 1) return DAY_LOOKS.get(weather);
        if (dayness <= 0) return NIGHT_LOOKS.get(weather);
        return new WeatherLook(RECIPES.get(weather), WeatherTint.blended(dayness));
    }

    /** Whether the clouds close the sky rather than leave it open. */
    boolean overcast() { return skyLight < 0.5f; }

    private static Map<Weather, WeatherLook> lookUp(Map<Weather, Builder> looks, WeatherTint tint) {
        Map<Weather, WeatherLook> table = new EnumMap<>(Weather.class);
        for (Map.Entry<Weather, Builder> look : looks.entrySet()) table.put(look.getKey(), new WeatherLook(look.getValue(), tint));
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
