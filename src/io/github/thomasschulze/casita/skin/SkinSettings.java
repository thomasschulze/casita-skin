// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.skin;

import java.util.Collections;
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
    /** The manifest key of the soft light switch: a rim of light and shading on the house in the voice skin and the screensaver. */
    public static final String SOFT_LIGHT_KEY = "softLight";
    /** No house color, so the drawing's own, body motion and the soft light on: what an empty settings map gives. */
    public static final SkinSettings DEFAULT = from(Collections.<String, Object>emptyMap());

    private final OptionalInt houseColor;
    private final boolean bodyMotionEnabled;
    private final boolean softLightEnabled;

    private SkinSettings(OptionalInt houseColor, boolean bodyMotionEnabled, boolean softLightEnabled) {
        this.houseColor = houseColor;
        this.bodyMotionEnabled = bodyMotionEnabled;
        this.softLightEnabled = softLightEnabled;
    }

    /**
     * From the settings map KS passes to {@code start} and {@code configure}. Missing or bad values keep defaults; no
     * map at all, {@code null}, gives {@link #DEFAULT}.
     */
    public static SkinSettings from(Map<String, Object> settings) {
        if (settings == null) return DEFAULT;
        return new SkinSettings(color(settings.get(HOUSE_COLOR_KEY)), !Boolean.FALSE.equals(settings.get(BODY_MOTION_KEY)),
                !Boolean.FALSE.equals(settings.get(SOFT_LIGHT_KEY)));
    }

    /** The house's color as opaque ARGB, or empty when none is set and the drawing's default applies. */
    public OptionalInt houseColor() { return houseColor; }

    /** Whether the house moves its body: hop, lean, sway, nod, breathing and the roof's drag. The face always moves. */
    public boolean isBodyMotionEnabled() { return bodyMotionEnabled; }

    /** Whether a soft light gives the house a rim of light and shading, in the voice skin and the screensaver; off is the flat look. */
    public boolean isSoftLightEnabled() { return softLightEnabled; }

    private static OptionalInt color(Object value) {
        if (!(value instanceof String) || !((String) value).matches("#[0-9A-Fa-f]{6}")) return OptionalInt.empty();
        return OptionalInt.of(0xFF000000 | Integer.parseInt(((String) value).substring(1), 16));
    }
}
