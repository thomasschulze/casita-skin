// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.screensaver;

import io.github.thomasschulze.haeuschen.animation.Weather;
import java.util.Map;
import java.util.regex.Pattern;
import me.jxl.kiosk.plugins.PluginHost;

/**
 * Follows the weather entity the user chose for the screensaver through Kiosk Satellite's entity events and keeps the
 * latest {@link Weather} for the screensaver to read. It reads that one entity's state and nothing else. Its calls
 * come on the plugin's worker; {@link #current()} may be read from any thread.
 */
public final class WeatherFeed {
    /** The setting that names the weather entity, such as weather.home; empty for none. */
    public static final String ENTITY_KEY = "weatherEntity";
    private static final String EVENT_PREFIX = "ha.entity.";
    /**
     * Weather entity ids, such as weather.home. Older Kiosk Satellite versions offer every entity in the picker, and a
     * choice made there stays, so the domain is checked here.
     */
    private static final Pattern ENTITY_ID = Pattern.compile("weather\\.[a-z0-9_]+");

    private PluginHost host;
    private String entityId = "";
    /** The entity subscribed to on the current host, or null for none. */
    private String subscribed;
    private volatile Weather weather = Weather.UNKNOWN;

    /** The weather to show now; {@link Weather#UNKNOWN} with no entity, before its first state or when it has none. */
    public Weather current() { return weather; }

    /** Starts following the chosen entity on {@code host}. Call it once the plugin starts, after {@link #configure}. */
    public synchronized void start(PluginHost host) {
        this.host = host;
        subscribed = null;
        follow();
    }

    /** Follows the entity the settings now name: drops the old one and subscribes to the new one if it changed. */
    public synchronized void configure(Map<String, Object> settings) {
        String chosen = entityIdFrom(settings);
        if (chosen.equals(entityId)) return;
        entityId = chosen;
        weather = Weather.UNKNOWN;
        follow();
    }

    /** Takes the chosen entity's states; events for any other entity, such as one chosen before, are ignored. */
    public synchronized void onEvent(String event, Map<String, Object> payload) {
        if (subscribed == null || payload == null || !event.equals("ks." + EVENT_PREFIX + subscribed)) return;
        weather = weatherOf(payload.get("status"), payload.get("state"));
    }

    /**
     * Forgets the host. Kiosk Satellite has already ended the subscription, so it is not ended here; the next
     * {@link #start} subscribes afresh.
     */
    public synchronized void stop() {
        host = null;
        subscribed = null;
        weather = Weather.UNKNOWN;
    }

    private void follow() {
        if (host == null) return;
        if (subscribed != null && !subscribed.equals(entityId)) {
            String old = subscribed;
            subscribed = null;
            try {
                host.unsubscribe(EVENT_PREFIX + old);
            } catch (RuntimeException ignored) {
                // Nothing to end where nothing could be followed; the weather must never stop the plugin.
            }
        }
        if (entityId.isEmpty() || entityId.equals(subscribed)) return;
        try {
            host.subscribe(EVENT_PREFIX + entityId);
            subscribed = entityId;
        } catch (RuntimeException refused) {
            // Older hosts refuse entity events; whatever else goes wrong, the screensaver shows no weather and the
            // rest of the plugin carries on.
            host.log("This Kiosk Satellite cannot follow the weather entity, so the screensaver shows no weather.");
        }
    }

    /** The weather entity the settings name, or empty when they name none or something that is no weather entity. */
    static String entityIdFrom(Map<String, Object> settings) {
        Object value = settings == null ? null : settings.get(ENTITY_KEY);
        if (!(value instanceof String)) return "";
        String id = ((String) value).trim();
        return ENTITY_ID.matcher(id).matches() ? id : "";
    }

    /** The weather of an entity event's status and state, as Home Assistant's weather entities name their conditions. */
    static Weather weatherOf(Object status, Object state) {
        if (!"available".equals(status) || !(state instanceof String)) return Weather.UNKNOWN;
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
