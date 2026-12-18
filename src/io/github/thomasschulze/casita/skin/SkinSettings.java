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
    /** The manifest key of the 3D look switch: the house drawn solid rather than flat. */
    public static final String SOLID_KEY = "solid";
    /** No house color, so the drawing's own, body motion on and the flat look: what an empty settings map gives. */
    public static final SkinSettings DEFAULT = from(Collections.<String, Object>emptyMap());

    private final OptionalInt houseColor;
    private final boolean bodyMotionEnabled;
    private final boolean solid;

    private SkinSettings(OptionalInt houseColor, boolean bodyMotionEnabled, boolean solid) {
        this.houseColor = houseColor;
        this.bodyMotionEnabled = bodyMotionEnabled;
        this.solid = solid;
    }

    /**
     * From the settings map KS passes to {@code start} and {@code configure}. Missing or bad values keep defaults; no
     * map at all, {@code null}, gives {@link #DEFAULT}.
     */
    public static SkinSettings from(Map<String, Object> settings) {
        if (settings == null) return DEFAULT;
        return new SkinSettings(color(settings.get(HOUSE_COLOR_KEY)), !Boolean.FALSE.equals(settings.get(BODY_MOTION_KEY)),
                Boolean.TRUE.equals(settings.get(SOLID_KEY)));
    }

    /** The house's color as opaque ARGB, or empty when none is set and the drawing's default applies. */
    public OptionalInt houseColor() { return houseColor; }

    /** Whether the house moves its body: hop, lean, sway, nod and breathing. The face always moves. */
    public boolean isBodyMotionEnabled() { return bodyMotionEnabled; }

    /** Whether the house is drawn solid, lit and turned a little to show its side, in the voice skin and the screensaver; off by default. */
    public boolean isSolid() { return solid; }

    private static OptionalInt color(Object value) {
        if (!(value instanceof String) || !((String) value).matches("#[0-9A-Fa-f]{6}")) return OptionalInt.empty();
        return OptionalInt.of(0xFF000000 | Integer.parseInt(((String) value).substring(1), 16));
    }
}
