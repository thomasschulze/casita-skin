// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.Weather;

public final class WeatherConditionsTest {
    /** States of a weather entity and the weather each names; together they name every {@link Weather}. */
    static final String[][] CONDITIONS = {
            {"clear-night", "CLEAR_NIGHT"}, {"sunny", "SUNNY"}, {"partlycloudy", "PARTLY_CLOUDY"}, {"cloudy", "CLOUDY"},
            {"fog", "FOG"}, {"windy", "WINDY"}, {"windy-variant", "WINDY"}, {"rainy", "RAIN"}, {"pouring", "POURING"},
            {"lightning", "STORM"}, {"lightning-rainy", "STORM"}, {"hail", "HAIL"}, {"snowy-rainy", "SLEET"},
            {"snowy", "SNOW"}, {"exceptional", "UNKNOWN"}, {"unknown", "UNKNOWN"}, {"unavailable", "UNKNOWN"},
            {"Sunny", "UNKNOWN"}, {"", "UNKNOWN"}};

    public static void main(String[] args) {
        mapsHomeAssistantsConditions();
        unknownUnlessAvailable();
        System.out.println("WeatherConditionsTest passed");
    }

    /** The weather of an entity event with {@code status} and {@code state}. */
    static Weather weatherOf(String status, Object state) {
        return WeatherConditions.weatherOf(EntityState.of(EntityFeedTest.state(status, state)));
    }

    static void mapsHomeAssistantsConditions() {
        java.util.Set<Weather> named = java.util.EnumSet.noneOf(Weather.class);
        for (String[] row : CONDITIONS) {
            assert weatherOf("available", row[0]) == Weather.valueOf(row[1]) : row[0];
            named.add(Weather.valueOf(row[1]));
        }
        assert named.equals(java.util.EnumSet.allOf(Weather.class)) : "every weather has a condition: " + named;
    }

    static void unknownUnlessAvailable() {
        for (String status : EntityFeedTest.UNAVAILABLE) {
            assert weatherOf(status, "sunny") == Weather.UNKNOWN : status;
        }
        assert weatherOf("available", null) == Weather.UNKNOWN;
        assert weatherOf("available", 3) == Weather.UNKNOWN;
    }
}
