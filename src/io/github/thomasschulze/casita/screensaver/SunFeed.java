// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import java.util.Map;
import me.jxl.kiosk.plugins.PluginHost;

/**
 * Follows Home Assistant's sun entity, sun.sun unless the user chose another or none, through Kiosk Satellite's entity
 * events and keeps what it says for the screensaver's sky and the voice skin's light (see {@link SunReading}): whether the sun is up, its
 * elevation and the day's times of dawn, sunrise, noon, sunset, dusk and midnight. It reads that one entity's state
 * and attributes and nothing else. Its calls come on the plugin's worker; {@link #current()} may be read from any thread.
 */
public final class SunFeed {
    /** The setting that names the sun entity; empty for none. */
    public static final String ENTITY_KEY = "sunEntity";
    /** The sun entity Home Assistant sets up by itself. */
    public static final String DEFAULT_ENTITY_ID = "sun.sun";
    private static final EntityChoice CHOICE = new EntityChoice(ENTITY_KEY, "sun", DEFAULT_ENTITY_ID);

    private final EntityFeed<SunReading> feed = new EntityFeed<>(CHOICE, SunReading::of, SunReading.UNKNOWN,
            "This Kiosk Satellite cannot follow the sun entity, so the screensaver and the voice skin's light tell day from night by the weather or the clock.");

    /** What the sun entity last said; {@link SunReading#UNKNOWN} with no entity, before its first state or when it has none. */
    public SunReading current() { return feed.current(); }

    /** Starts following the chosen entity on {@code host}. Call it once the plugin starts, after {@link #configure}. */
    public void start(PluginHost host) { feed.start(host); }

    /** Follows the entity the settings now name: drops the old one and subscribes to the new one if it changed. */
    public void configure(Map<String, Object> settings) { feed.configure(settings); }

    /** Takes the chosen entity's states; events for any other entity are ignored. */
    public void onEvent(String event, Map<String, Object> payload) { feed.onEvent(event, payload); }

    /**
     * Forgets the host and what the entity said. Kiosk Satellite has already ended the subscription, so it is not
     * ended here; the next {@link #start} subscribes afresh.
     */
    public void stop() { feed.stop(); }

    /** The sun entity the settings name: sun.sun while they lack the setting, empty for none or no sun entity. */
    static String entityIdFrom(Map<String, Object> settings) { return CHOICE.entityIdFrom(settings); }
}
