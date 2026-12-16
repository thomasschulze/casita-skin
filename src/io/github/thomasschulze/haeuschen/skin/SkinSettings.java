// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.skin;

import java.util.Map;
import java.util.OptionalInt;

/** The plugin's own settings, as the manifest declares them. Immutable. */
public final class SkinSettings {
    /** The manifest key of the house's color, a {@code #RRGGBB} string. */
    public static final String HOUSE_COLOR_KEY = "houseColor";
    /**
     * The manifest key of the body motion switch. It is called "gestures" in the settings the user sees, which were
     * published under that key, so the key stays.
     */
    public static final String BODY_MOTION_KEY = "gestures";
    public static final SkinSettings DEFAULT = new SkinSettings(OptionalInt.empty(), true);

    private final OptionalInt houseColor;
    private final boolean bodyMotionEnabled;

    private SkinSettings(OptionalInt houseColor, boolean bodyMotionEnabled) {
        this.houseColor = houseColor;
        this.bodyMotionEnabled = bodyMotionEnabled;
    }

    /** From the settings map KS passes to {@code start} and {@code configure}. Missing or bad values keep defaults. */
    public static SkinSettings from(Map<String, Object> settings) {
        return new SkinSettings(color(settings.get(HOUSE_COLOR_KEY)), !Boolean.FALSE.equals(settings.get(BODY_MOTION_KEY)));
    }

    /** The house's color as opaque ARGB, or empty when none is set and the drawing's default applies. */
    public OptionalInt houseColor() { return houseColor; }

    /** Whether the house moves its body: hop, lean, sway, nod and breathing. The face always moves. */
    public boolean isBodyMotionEnabled() { return bodyMotionEnabled; }

    private static OptionalInt color(Object value) {
        if (!(value instanceof String) || !((String) value).matches("#[0-9A-Fa-f]{6}")) return OptionalInt.empty();
        return OptionalInt.of(0xFF000000 | Integer.parseInt(((String) value).substring(1), 16));
    }
}
