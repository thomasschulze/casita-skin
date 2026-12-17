// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.screensaver;

import io.github.thomasschulze.nabucasa.animation.Daylight;
import java.util.Map;
import java.util.Optional;
import me.jxl.kiosk.plugins.PluginHost;

/**
 * Follows Home Assistant's sun entity, sun.sun unless the user chose another or none, through Kiosk Satellite's entity
 * events and keeps whether the sun is up for the screensaver's sky. It reads that one entity's state and nothing
 * else. Its calls come on the plugin's worker; {@link #current()} may be read from any thread.
 */
public final class SunFeed {
    /** The setting that names the sun entity; empty for none. */
    public static final String ENTITY_KEY = "sunEntity";
    /** The sun entity Home Assistant sets up by itself. */
    public static final String DEFAULT_ENTITY_ID = "sun.sun";
    private static final EntityChoice CHOICE = new EntityChoice(ENTITY_KEY, "sun", DEFAULT_ENTITY_ID);

    private final EntityFeed<Optional<Daylight>> feed = new EntityFeed<>(CHOICE, SunFeed::daylightOf, Optional.<Daylight>empty(),
            "This Kiosk Satellite cannot follow the sun entity, so the screensaver tells day from night by the clock.");

    /** Whether the sun is up now; empty with no entity, before its first state or when it has none. */
    public Optional<Daylight> current() { return feed.current(); }

    /** Starts following the chosen entity on {@code host}. Call it once the plugin starts, after {@link #configure}. */
    public void start(PluginHost host) { feed.start(host); }

    /** Follows the entity the settings now name: drops the old one and subscribes to the new one if it changed. */
    public void configure(Map<String, Object> settings) { feed.configure(settings); }

    /** Takes the chosen entity's states; events for any other entity are ignored. */
    public void onEvent(String event, Map<String, Object> payload) { feed.onEvent(event, payload); }

    /** Forgets the host, as {@link WeatherFeed#stop()} does. */
    public void stop() { feed.stop(); }

    /** The sun entity the settings name: sun.sun while they lack the setting, empty for none or no sun entity. */
    static String entityIdFrom(Map<String, Object> settings) { return CHOICE.entityIdFrom(settings); }

    /** Whether the sun is up by an entity event's status and state, as Home Assistant's sun entity names them. */
    static Optional<Daylight> daylightOf(Object status, Object state) {
        if (!"available".equals(status)) return Optional.empty();
        if ("above_horizon".equals(state)) return Optional.of(Daylight.DAY);
        if ("below_horizon".equals(state)) return Optional.of(Daylight.NIGHT);
        return Optional.empty();
    }
}
