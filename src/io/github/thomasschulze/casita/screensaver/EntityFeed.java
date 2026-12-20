// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import java.util.Map;
import java.util.function.Function;
import me.jxl.kiosk.plugins.PluginHost;

/**
 * Follows the entity the user chose in one {@link EntityChoice} through Kiosk Satellite's entity events and keeps what
 * its latest state says, such as the weather. It reads that one entity's state and attributes and when they were last
 * updated, and nothing else. Its calls come on the plugin's worker; {@link #current()} may be read from any thread.
 *
 * @param <T> what a state says
 */
final class EntityFeed<T> {
    private static final String EVENT_PREFIX = "ha.entity.";

    private final EntityChoice choice;
    private final Function<EntityState, T> reading;
    private final T unknown;
    private final String refusedNote;
    private PluginHost host;
    private String entityId;
    /** The entity subscribed to on the current host, or null for none. */
    private String subscribed;
    /** The event that brings {@link #subscribed}'s states, or null for none. */
    private String subscribedEvent;
    /** The entity whose refusal the log already notes on the current host, so trying it again stays quiet. */
    private String refusedEntity;
    private volatile T current;

    /**
     * @param reading what the state of an available entity says, as an entity event brings it
     * @param unknown what to say with no entity, before its first state or when it has none
     * @param refusedNote what the plugin's log says when Kiosk Satellite cannot follow the entity
     */
    EntityFeed(EntityChoice choice, Function<EntityState, T> reading, T unknown, String refusedNote) {
        this.choice = choice;
        this.reading = reading;
        this.unknown = unknown;
        this.refusedNote = refusedNote;
        this.entityId = choice.entityIdFrom(null);
        this.current = unknown;
    }

    T current() { return current; }

    synchronized void start(PluginHost host) {
        this.host = host;
        unsubscribed();
        refusedEntity = null;
        follow();
    }

    /**
     * Follows the entity {@code settings} name. Another entity starts from unknown; the same one keeps its state, and
     * is subscribed to again only if that failed before.
     */
    synchronized void configure(Map<String, Object> settings) {
        String chosen = choice.entityIdFrom(settings);
        if (!chosen.equals(entityId)) {
            entityId = chosen;
            current = unknown;
        }
        follow();
    }

    synchronized void onEvent(String event, Map<String, Object> payload) {
        if (subscribedEvent == null || payload == null || !event.equals(subscribedEvent)) return;
        EntityState state = EntityState.of(payload);
        current = state.isAvailable() ? reading.apply(state) : unknown;
    }

    synchronized void stop() {
        host = null;
        unsubscribed();
        current = unknown;
    }

    private void follow() {
        if (host == null) return;
        if (subscribed != null && !subscribed.equals(entityId)) {
            String old = subscribed;
            unsubscribed();
            try {
                host.unsubscribe(EVENT_PREFIX + old);
            } catch (RuntimeException ignored) {
                // Nothing to end where nothing could be followed; an entity must never stop the plugin.
            }
        }
        if (entityId.isEmpty() || entityId.equals(subscribed)) return;
        try {
            host.subscribe(EVENT_PREFIX + entityId);
            subscribed = entityId;
            // A later refusal is news again, even of this same entity.
            refusedEntity = null;
            subscribedEvent = "ks." + EVENT_PREFIX + entityId;
        } catch (RuntimeException refused) {
            // Older hosts refuse entity events; whatever else goes wrong, the screensaver does without the entity and
            // the rest of the plugin carries on. The log notes it once while the same entity is tried again.
            if (!entityId.equals(refusedEntity)) host.log(refusedNote);
            refusedEntity = entityId;
        }
    }

    private void unsubscribed() {
        subscribed = null;
        subscribedEvent = null;
    }
}
