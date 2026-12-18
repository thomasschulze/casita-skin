// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalLong;

/**
 * One state of a Home Assistant entity as a Kiosk Satellite entity event brings it: whether it is available, its
 * state, such as above_horizon or rainy, its attributes, such as the sun's elevation, and when Home Assistant last
 * updated it. It only reads the event's payload and tolerates any shape of it. Immutable.
 */
final class EntityState {
    private final boolean available;
    private final Object state;
    private final Map<?, ?> attributes;
    private final OptionalLong updatedAt;

    private EntityState(boolean available, Object state, Map<?, ?> attributes, OptionalLong updatedAt) {
        this.available = available;
        this.state = state;
        this.attributes = attributes;
        this.updatedAt = updatedAt;
    }

    /**
     * The state an entity event's payload holds: whether its status is available, its state and attributes, and its
     * time from lastUpdated, else from the time Kiosk Satellite sent it.
     */
    static EntityState of(Map<String, Object> payload) {
        Object attributes = payload.get("attributes");
        OptionalLong updatedAt = IsoInstant.parse(payload.get("lastUpdated"));
        if (!updatedAt.isPresent()) updatedAt = IsoInstant.parse(payload.get("time"));
        return new EntityState("available".equals(payload.get("status")), payload.get("state"),
                attributes instanceof Map ? (Map<?, ?>) attributes : Collections.emptyMap(), updatedAt);
    }

    /** Whether Home Assistant has a state for the entity. */
    boolean isAvailable() { return available; }

    /** The entity's state as Home Assistant names it, such as above_horizon; null without one. */
    Object state() { return state; }

    /** When Home Assistant last updated the entity, in milliseconds since 1970 UTC, if the event says. */
    OptionalLong updatedAt() { return updatedAt; }

    /** The attribute {@code name} as a finite number, if it is one. */
    OptionalDouble number(String name) {
        Object value = attributes.get(name);
        if (!(value instanceof Number)) return OptionalDouble.empty();
        double number = ((Number) value).doubleValue();
        return Double.isNaN(number) || Double.isInfinite(number) ? OptionalDouble.empty() : OptionalDouble.of(number);
    }

    /** The attribute {@code name} as true or false, if it is one. */
    Optional<Boolean> flag(String name) {
        Object value = attributes.get(name);
        return value instanceof Boolean ? Optional.of((Boolean) value) : Optional.<Boolean>empty();
    }

    /** The attribute {@code name} as a moment, in milliseconds since 1970 UTC, if it is an ISO 8601 time. */
    OptionalLong instant(String name) { return IsoInstant.parse(attributes.get(name)); }
}
