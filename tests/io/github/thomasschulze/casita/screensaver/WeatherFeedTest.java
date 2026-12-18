// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.Weather;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.jxl.kiosk.plugins.PluginHost;

public final class WeatherFeedTest {
    /** Records subscriptions; an older host refuses them. */
    static final class Host implements PluginHost {
        final List<String> calls = new ArrayList<>();
        final List<String> logs = new ArrayList<>();
        RuntimeException refusal;
        @Override public void subscribe(String event) {
            if (refusal != null) throw refusal;
            calls.add("+" + event);
        }
        @Override public void unsubscribe(String event) {
            if (refusal != null) throw refusal;
            calls.add("-" + event);
        }
        public void showWindow(String title, String message, String button) {}
        public void hideWindow() {}
        public void log(String message) { logs.add(message); }
    }

    public static void main(String[] args) {
        mapsHomeAssistantsConditions();
        unknownUnlessAvailable();
        subscribesToTheChosenEntity();
        switchesEntitiesAndIgnoresTheOldOne();
        followsNothingWithoutAnEntity();
        takesOnlyWeatherEntities();
        olderHostsShowNoWeather();
        triesAFailedSubscriptionAgain();
        stopLeavesTheSubscriptionToKioskSatellite();
        System.out.println("WeatherFeedTest passed");
    }

    static Map<String, Object> settings(Object entity) {
        Map<String, Object> settings = new HashMap<>();
        settings.put(WeatherFeed.ENTITY_KEY, entity);
        return settings;
    }

    static Map<String, Object> state(String status, Object state) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("status", status);
        payload.put("state", state);
        return payload;
    }

    /** The weather of an entity event with {@code status} and {@code state}. */
    static Weather weatherOf(String status, Object state) { return WeatherFeed.weatherOf(EntityState.of(state(status, state))); }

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

    static void subscribesToTheChosenEntity() {
        Host host = new Host();
        WeatherFeed feed = new WeatherFeed();
        feed.configure(settings("weather.home"));
        assert host.calls.isEmpty() && feed.current() == Weather.UNKNOWN : "nothing before start";
        feed.start(host);
        assert host.calls.equals(Collections.singletonList("+ha.entity.weather.home")) : host.calls;
        feed.onEvent("ks.ha.entity.weather.home", state("available", "rainy"));
        assert feed.current() == Weather.RAIN;
        feed.onEvent("ks.ha.entity.weather.home", state("disconnected", null));
        assert feed.current() == Weather.UNKNOWN : "no weather while HA is away";
        feed.onEvent("ks.voice.state", state("available", "sunny"));
        feed.configure(settings("weather.home"));
        assert feed.current() == Weather.UNKNOWN && host.calls.size() == 1 : "the same entity again changes nothing: " + host.calls;
    }

    static void switchesEntitiesAndIgnoresTheOldOne() {
        Host host = new Host();
        WeatherFeed feed = new WeatherFeed();
        feed.configure(settings("weather.home"));
        feed.start(host);
        feed.onEvent("ks.ha.entity.weather.home", state("available", "sunny"));
        feed.configure(settings(" weather.cabin "));
        assert host.calls.equals(java.util.Arrays.asList("+ha.entity.weather.home", "-ha.entity.weather.home", "+ha.entity.weather.cabin")) : host.calls;
        assert feed.current() == Weather.UNKNOWN : "the old entity's weather is gone";
        feed.onEvent("ks.ha.entity.weather.home", state("available", "sunny"));
        assert feed.current() == Weather.UNKNOWN : "a late event for the old entity is ignored";
        feed.onEvent("ks.ha.entity.weather.cabin", state("available", "snowy"));
        assert feed.current() == Weather.SNOW;
    }

    static void followsNothingWithoutAnEntity() {
        Host host = new Host();
        WeatherFeed feed = new WeatherFeed();
        feed.configure(settings(""));
        feed.start(host);
        assert host.calls.isEmpty();
        feed.configure(settings("weather.home"));
        feed.onEvent("ks.ha.entity.weather.home", state("available", "pouring"));
        feed.configure(settings(""));
        assert host.calls.equals(java.util.Arrays.asList("+ha.entity.weather.home", "-ha.entity.weather.home")) : host.calls;
        assert feed.current() == Weather.UNKNOWN;
        feed.onEvent("ks.ha.entity.weather.home", state("available", "pouring"));
        assert feed.current() == Weather.UNKNOWN;
        feed.configure(new HashMap<>());
        assert host.calls.size() == 2 : "a missing setting is none";
    }

    static void takesOnlyWeatherEntities() {
        for (Object value : new Object[] {"sensor.outside", "weather", "weather.", "Weather.Home", "weather.home; x", 42, null}) {
            assert WeatherFeed.entityIdFrom(settings(value)).isEmpty() : value;
        }
        assert WeatherFeed.entityIdFrom(settings("weather.forecast_home")).equals("weather.forecast_home");
        Host host = new Host();
        WeatherFeed feed = new WeatherFeed();
        feed.configure(settings("sensor.outside"));
        feed.start(host);
        assert host.calls.isEmpty() : "an entity of another domain, picked on an older Kiosk Satellite, is not followed";
    }

    static void olderHostsShowNoWeather() {
        for (RuntimeException refusal : new RuntimeException[] {new UnsupportedOperationException("SDK 1 required"), new IllegalArgumentException("Unknown event"), new IllegalStateException("Too many entities")}) {
            Host host = new Host();
            host.refusal = refusal;
            WeatherFeed feed = new WeatherFeed();
            feed.configure(settings("weather.home"));
            feed.start(host);
            assert host.logs.size() == 1 && feed.current() == Weather.UNKNOWN : host.logs;
            feed.onEvent("ks.ha.entity.weather.home", state("available", "sunny"));
            assert feed.current() == Weather.UNKNOWN : "nothing was subscribed";
            feed.configure(settings("weather.cabin"));
            assert host.logs.size() == 2 : "tries the new entity, and does not end what never began";
        }
    }

    static void triesAFailedSubscriptionAgain() {
        Host host = new Host();
        host.refusal = new IllegalStateException("Not connected yet");
        WeatherFeed feed = new WeatherFeed();
        feed.configure(settings("weather.home"));
        feed.start(host);
        assert host.calls.isEmpty() && host.logs.size() == 1;
        feed.configure(settings("weather.home"));
        feed.configure(settings("weather.home"));
        assert host.calls.isEmpty() && host.logs.size() == 1 : "tried again, but the log notes it once: " + host.logs;
        host.refusal = null;
        feed.configure(settings("weather.home"));
        assert host.calls.equals(Collections.singletonList("+ha.entity.weather.home")) : "the same entity, tried again: " + host.calls;
        feed.onEvent("ks.ha.entity.weather.home", state("available", "sunny"));
        assert feed.current() == Weather.SUNNY;
        feed.configure(settings("weather.home"));
        assert host.calls.size() == 1 : "once followed, not again: " + host.calls;
        feed.configure(settings("weather.cabin"));
        host.refusal = new IllegalStateException("Not connected");
        feed.configure(settings("weather.home"));
        assert host.logs.size() == 2 : "refused again after it once worked, so the log notes it again: " + host.logs;
    }

    static void stopLeavesTheSubscriptionToKioskSatellite() {
        Host host = new Host();
        WeatherFeed feed = new WeatherFeed();
        feed.configure(settings("weather.home"));
        feed.start(host);
        feed.onEvent("ks.ha.entity.weather.home", state("available", "sunny"));
        feed.stop();
        assert host.calls.size() == 1 : "KS has already revoked the host: " + host.calls;
        assert feed.current() == Weather.UNKNOWN;
        Host again = new Host();
        feed.start(again);
        assert again.calls.equals(Collections.singletonList("+ha.entity.weather.home")) : "subscribes afresh: " + again.calls;
    }
}
