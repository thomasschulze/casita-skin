// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.Weather;

/** The conditions Home Assistant's weather entities report, and the {@link Weather} the screensaver shows for each. */
final class WeatherConditions {
    private WeatherConditions() {}

    /** The weather a weather entity's state names; {@link Weather#UNKNOWN} when it has none or names no known condition. */
    static Weather weatherOf(EntityState entity) {
        Object state = entity.state();
        if (!entity.isAvailable() || !(state instanceof String)) return Weather.UNKNOWN;
        switch ((String) state) {
            case "clear-night": return Weather.CLEAR_NIGHT;
            case "sunny": return Weather.SUNNY;
            case "partlycloudy": return Weather.PARTLY_CLOUDY;
            case "cloudy": return Weather.CLOUDY;
            case "fog": return Weather.FOG;
            case "windy":
            case "windy-variant": return Weather.WINDY;
            case "rainy": return Weather.RAIN;
            case "pouring": return Weather.POURING;
            case "lightning":
            case "lightning-rainy": return Weather.STORM;
            case "hail": return Weather.HAIL;
            case "snowy-rainy": return Weather.SLEET;
            case "snowy": return Weather.SNOW;
            default: return Weather.UNKNOWN;
        }
    }
}
