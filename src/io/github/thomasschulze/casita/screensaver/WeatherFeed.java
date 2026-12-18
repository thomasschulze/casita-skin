// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.Weather;
import java.util.Map;
import me.jxl.kiosk.plugins.PluginHost;

/**
 * Follows the weather entity the user chose for the screensaver through Kiosk Satellite's entity events and keeps the
 * latest {@link Weather} for the screensaver to read. It reads that one entity's state and nothing else. Its calls
 * come on the plugin's worker; {@link #current()} may be read from any thread.
 */
public final class WeatherFeed {
    /** The setting that names the weather entity, such as weather.home; empty for none. */
    public static final String ENTITY_KEY = "weatherEntity";
    private static final EntityChoice CHOICE = new EntityChoice(ENTITY_KEY, "weather", "");

    private final EntityFeed<Weather> feed = new EntityFeed<>(CHOICE, WeatherFeed::weatherOf, Weather.UNKNOWN,
            "This Kiosk Satellite cannot follow the weather entity, so the screensaver shows no weather.");

    /** The weather to show now; {@link Weather#UNKNOWN} with no entity, before its first state or when it has none. */
    public Weather current() { return feed.current(); }

    /** Starts following the chosen entity on {@code host}. Call it once the plugin starts, after {@link #configure}. */
    public void start(PluginHost host) { feed.start(host); }

    /** Follows the entity the settings now name: drops the old one and subscribes to the new one if it changed. */
    public void configure(Map<String, Object> settings) { feed.configure(settings); }

    /** Takes the chosen entity's states; events for any other entity, such as one chosen before, are ignored. */
    public void onEvent(String event, Map<String, Object> payload) { feed.onEvent(event, payload); }

    /**
     * Forgets the host. Kiosk Satellite has already ended the subscription, so it is not ended here; the next
     * {@link #start} subscribes afresh.
     */
    public void stop() { feed.stop(); }

    /** The weather entity the settings name, or empty when they name none or something that is no weather entity. */
    static String entityIdFrom(Map<String, Object> settings) { return CHOICE.entityIdFrom(settings); }

    /** The weather an entity's state names, as Home Assistant's weather entities name their conditions. */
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
