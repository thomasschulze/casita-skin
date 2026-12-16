// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import io.github.thomasschulze.haeuschen.animation.Weather;

/**
 * Draws the weather around the house in three layers: in the sky behind the hill (clouds, wind, lightning), on the
 * hill behind the house (rain, snow, hail and fog) and a little in front of the house. Also says how much of the
 * night sky's stars and moon show through. Everything is worked out from the clock and allocates nothing per frame.
 * Immutable.
 */
final class WeatherLayers {
    /** How many rain streaks, snowflakes and hailstones each weather has. */
    static final int RAIN = 70, POURING = 150, STORM_RAIN = 110, SLEET_RAIN = 45;
    static final int SNOW = 90, SLEET_SNOW = 45, HAIL = 70;

    private final Clouds clouds = new Clouds();
    private final Precipitation rain = new Precipitation(1);
    private final Precipitation snow = new Precipitation(2);
    private final Precipitation hail = new Precipitation(3);
    private final FogBands fog = new FogBands();
    private final WindStreaks wind = new WindStreaks();
    private final LightningBolt lightning = new LightningBolt();

    /** How much of the stars and the moon shows through the weather, 0 to 1. */
    static float starlight(Weather weather) {
        switch (weather) {
            case PARTLY_CLOUDY: return 0.8f;
            case CLOUDY:
            case FOG:
            case SNOW:
            case SLEET:
            case HAIL:
            case RAIN: return 0.35f;
            case POURING:
            case STORM: return 0.2f;
            default: return 1;
        }
    }

    /** Clouds, wind and lightning in the sky, behind the hill. */
    void drawSky(Painter painter, Weather weather, float lightningFlash, float width, float height, float seconds) {
        switch (weather) {
            case PARTLY_CLOUDY: clouds.draw(painter, width, height, seconds, 3, 1, WeatherPalette.LIGHT_CLOUD); break;
            case CLOUDY: clouds.draw(painter, width, height, seconds, Clouds.MAX, 1, WeatherPalette.HEAVY_CLOUD); break;
            case WINDY:
                clouds.draw(painter, width, height, seconds, 2, 4, WeatherPalette.LIGHT_CLOUD);
                wind.draw(painter, width, height, seconds);
                break;
            case RAIN:
            case SLEET: clouds.draw(painter, width, height, seconds, 5, 1, WeatherPalette.HEAVY_CLOUD); break;
            case SNOW: clouds.draw(painter, width, height, seconds, 4, 1, WeatherPalette.LIGHT_CLOUD); break;
            case HAIL:
            case POURING: clouds.draw(painter, width, height, seconds, Clouds.MAX, 1, WeatherPalette.HEAVY_CLOUD); break;
            case STORM:
                lightning.drawSky(painter, width, height, seconds, lightningFlash);
                clouds.draw(painter, width, height, seconds, Clouds.MAX, 1.5f, WeatherPalette.STORM_CLOUD);
                break;
            default: break;
        }
    }

    /** What falls or drifts on the hill behind the house. */
    void drawBehindHouse(Painter painter, Weather weather, float width, float height, float seconds) {
        falling(painter, weather, width, height, seconds, false);
        if (weather == Weather.FOG) fog.draw(painter, width, height, seconds, false);
    }

    /** A little of what falls, and the lowest fog, in front of the house; a flash of lightning lights it too. */
    void drawInFront(Painter painter, Weather weather, float lightningFlash, float width, float height, float seconds) {
        falling(painter, weather, width, height, seconds, true);
        if (weather == Weather.FOG) fog.draw(painter, width, height, seconds, true);
        if (weather == Weather.STORM) lightning.drawFront(painter, width, height, lightningFlash);
    }

    private void falling(Painter painter, Weather weather, float width, float height, float seconds, boolean front) {
        switch (weather) {
            case RAIN: rain.drawRain(painter, width, height, seconds, RAIN, false, front); break;
            case POURING: rain.drawRain(painter, width, height, seconds, POURING, true, front); break;
            case STORM: rain.drawRain(painter, width, height, seconds, STORM_RAIN, true, front); break;
            case SLEET:
                rain.drawRain(painter, width, height, seconds, SLEET_RAIN, false, front);
                snow.drawSnow(painter, width, height, seconds, SLEET_SNOW, front);
                break;
            case SNOW: snow.drawSnow(painter, width, height, seconds, SNOW, front); break;
            case HAIL: hail.drawHail(painter, width, height, seconds, HAIL, front); break;
            default: break;
        }
    }
}
