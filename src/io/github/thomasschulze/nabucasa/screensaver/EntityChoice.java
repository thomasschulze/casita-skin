// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.screensaver;

import java.util.Map;
import java.util.regex.Pattern;

/**
 * An entity setting of the screensaver: its key, the Home Assistant domain whose entities it takes, such as weather,
 * and the entity it names until the user chooses. Immutable.
 */
final class EntityChoice {
    private final String settingKey;
    private final Pattern entityIds;
    private final String defaultEntityId;

    /** The setting {@code settingKey} for an entity of {@code domain}; {@code defaultEntityId} is empty for none. */
    EntityChoice(String settingKey, String domain, String defaultEntityId) {
        this.settingKey = settingKey;
        // Older Kiosk Satellite versions offer every entity in the picker, and a choice made there stays, so the
        // domain is checked here.
        this.entityIds = Pattern.compile(Pattern.quote(domain) + "\\.[a-z0-9_]+");
        this.defaultEntityId = defaultEntityId;
    }

    String settingKey() { return settingKey; }

    /**
     * The entity {@code settings} name: the default while they lack the setting, and empty when they name none or
     * something that is no entity of the domain.
     */
    String entityIdFrom(Map<String, Object> settings) {
        if (settings == null || !settings.containsKey(settingKey)) return defaultEntityId;
        Object value = settings.get(settingKey);
        if (!(value instanceof String)) return "";
        String id = ((String) value).trim();
        return entityIds.matcher(id).matches() ? id : "";
    }
}
