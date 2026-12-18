// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.Weather;
import java.util.HashMap;
import java.util.Map;

public final class WeatherFeedTest {
    public static void main(String[] args) {
        mapsHomeAssistantsConditions();
        unknownUnlessAvailable();
        takesOnlyWeatherEntities();
        followsTheChosenWeatherEntity();
        olderHostsShowNoWeather();
        System.out.println("WeatherFeedTest passed");
    }

    static Map<String, Object> settings(Object entity) {
        Map<String, Object> settings = new HashMap<>();
        settings.put(WeatherFeed.ENTITY_KEY, entity);
        return settings;
    }

    /** The weather of an entity event with {@code status} and {@code state}. */
    static Weather weatherOf(String status, Object state) { return WeatherFeed.weatherOf(EntityState.of(EntityFeedTest.state(status, state))); }

    static void mapsHomeAssistantsConditions() {
        String[][] table = {
                {"clear-night", "CLEAR_NIGHT"}, {"sunny", "SUNNY"}, {"partlycloudy", "PARTLY_CLOUDY"}, {"cloudy", "CLOUDY"},
                {"fog", "FOG"}, {"windy", "WINDY"}, {"windy-variant", "WINDY"}, {"rainy", "RAIN"}, {"pouring", "POURING"},
                {"lightning", "STORM"}, {"lightning-rainy", "STORM"}, {"hail", "HAIL"}, {"snowy-rainy", "SLEET"},
                {"snowy", "SNOW"}, {"exceptional", "UNKNOWN"}, {"unknown", "UNKNOWN"}, {"unavailable", "UNKNOWN"},
                {"Sunny", "UNKNOWN"}, {"", "UNKNOWN"}};
        for (String[] row : table) {
            assert weatherOf("available", row[0]) == Weather.valueOf(row[1]) : row[0];
        }
    }

    static void unknownUnlessAvailable() {
        for (String status : new String[] {"unknown", "unavailable", "missing", "not_configured", "connecting", "disconnected", "too_large", null}) {
            assert weatherOf(status, "sunny") == Weather.UNKNOWN : status;
        }
        assert weatherOf("available", null) == Weather.UNKNOWN;
        assert weatherOf("available", 3) == Weather.UNKNOWN;
    }

    static void takesOnlyWeatherEntities() {
        for (Object value : new Object[] {"sensor.outside", "weather", "weather.", "Weather.Home", "weather.home; x", 42, null}) {
            assert WeatherFeed.entityIdFrom(settings(value)).isEmpty() : value;
        }
        assert WeatherFeed.entityIdFrom(settings("weather.forecast_home")).equals("weather.forecast_home");
        EntityFeedTest.Host host = new EntityFeedTest.Host();
        WeatherFeed feed = new WeatherFeed();
        feed.configure(settings("sensor.outside"));
        feed.start(host);
        assert host.calls.isEmpty() : "an entity of another domain, picked on an older Kiosk Satellite, is not followed";
    }

    /** The feed reads its entity's states as weather and forgets them on stop; with the setting missing it follows none. */
    static void followsTheChosenWeatherEntity() {
        assert WeatherFeed.entityIdFrom(new HashMap<>()).isEmpty() && WeatherFeed.entityIdFrom(null).isEmpty() : "no weather entity by default";
        EntityFeedTest.Host host = new EntityFeedTest.Host();
        WeatherFeed feed = new WeatherFeed();
        feed.configure(settings("weather.home"));
        feed.start(host);
        feed.onEvent("ks.ha.entity.weather.home", EntityFeedTest.state("available", "rainy"));
        assert feed.current() == Weather.RAIN : feed.current();
        feed.stop();
        assert feed.current() == Weather.UNKNOWN : "stop forgets the weather";
    }

    static void olderHostsShowNoWeather() {
        EntityFeedTest.Host host = new EntityFeedTest.Host();
        host.refusal = new UnsupportedOperationException("SDK 1 required");
        WeatherFeed feed = new WeatherFeed();
        feed.configure(settings("weather.home"));
        feed.start(host);
        assert host.logs.size() == 1 && host.logs.get(0).contains("weather entity") && feed.current() == Weather.UNKNOWN : host.logs;
    }
}
