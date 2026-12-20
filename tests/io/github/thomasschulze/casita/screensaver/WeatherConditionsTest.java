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
        unknownWithoutANamedCondition();
        System.out.println("WeatherConditionsTest passed");
    }

    /** The weather of an available entity's event with {@code state}. */
    static Weather weatherOf(Object state) {
        return WeatherConditions.weatherOf(EntityState.of(EntityFeedTest.state("available", state)));
    }

    static void mapsHomeAssistantsConditions() {
        java.util.Set<Weather> named = java.util.EnumSet.noneOf(Weather.class);
        for (String[] row : CONDITIONS) {
            assert weatherOf(row[0]) == Weather.valueOf(row[1]) : row[0];
            named.add(Weather.valueOf(row[1]));
        }
        assert named.equals(java.util.EnumSet.allOf(Weather.class)) : "every weather has a condition: " + named;
    }

    static void unknownWithoutANamedCondition() {
        assert weatherOf(null) == Weather.UNKNOWN;
        assert weatherOf(3) == Weather.UNKNOWN;
    }
}
