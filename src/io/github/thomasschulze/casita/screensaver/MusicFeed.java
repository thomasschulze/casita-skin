// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import java.util.Map;
import me.jxl.kiosk.plugins.PluginHost;

/**
 * Follows the media player the user chose for the screensaver through Kiosk Satellite's entity events and keeps
 * whether it plays, so the house can dance to the music. It reads that one entity's state and nothing else. Its calls
 * come on the plugin's worker; {@link #isPlaying()} may be read from any thread.
 */
public final class MusicFeed {
    /** The setting that names the media player, such as media_player.living_room; empty for none. */
    public static final String ENTITY_KEY = "musicEntity";
    private static final EntityChoice CHOICE = new EntityChoice(ENTITY_KEY, "media_player", "");

    private final EntityFeed<Boolean> feed = new EntityFeed<>(CHOICE, MusicFeed::playingOf, Boolean.FALSE,
            "This Kiosk Satellite cannot follow the media player, so the screensaver does not dance to music.");

    /** Whether the media player plays now; false with no entity, before its first state or when it has none. */
    public boolean isPlaying() { return feed.current(); }

    /** Starts following the chosen entity on {@code host}. Call it once the plugin starts, after {@link #configure}. */
    public void start(PluginHost host) { feed.start(host); }

    /** Follows the entity the settings now name: drops the old one and subscribes to the new one if it changed. */
    public void configure(Map<String, Object> settings) { feed.configure(settings); }

    /** Takes the chosen entity's states; events for any other entity are ignored. */
    public void onEvent(String event, Map<String, Object> payload) { feed.onEvent(event, payload); }

    /**
     * Forgets the host. Kiosk Satellite has already ended the subscription, so it is not ended here; the next
     * {@link #start} subscribes afresh.
     */
    public void stop() { feed.stop(); }

    /** The media player the settings name, or empty when they name none or something that is no media player. */
    static String entityIdFrom(Map<String, Object> settings) { return CHOICE.entityIdFrom(settings); }

    /**
     * Whether an entity event says the media player plays: only an available entity in Home Assistant's "playing" state
     * does; paused, idle, buffering, off and every other state do not.
     */
    static Boolean playingOf(EntityState entity) {
        return entity.isAvailable() && "playing".equals(entity.state());
    }
}
