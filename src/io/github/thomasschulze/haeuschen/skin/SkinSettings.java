// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.skin;

import io.github.thomasschulze.haeuschen.render.CasitaStyle;
import java.util.Map;

/** The plugin's own settings, as the manifest declares them. Immutable. */
public final class SkinSettings {
    public static final SkinSettings DEFAULT = new SkinSettings(CasitaStyle.DEFAULT_BODY, true);

    private final int houseColor;
    private final boolean gestures;

    SkinSettings(int houseColor, boolean gestures) {
        this.houseColor = houseColor;
        this.gestures = gestures;
    }

    /** From the settings map KS passes to {@code start} and {@code configure}. Missing or bad values keep defaults. */
    public static SkinSettings from(Map<String, Object> settings) {
        return new SkinSettings(color(settings.get("houseColor"), DEFAULT.houseColor), !Boolean.FALSE.equals(settings.get("gestures")));
    }

    /** The house's color as opaque ARGB. */
    public int houseColor() { return houseColor; }

    /** Whether the house moves its body: hop, lean, sway, nod and breathing. The face always moves. */
    public boolean gestures() { return gestures; }

    private static int color(Object value, int fallback) {
        if (!(value instanceof String) || !((String) value).matches("#[0-9A-Fa-f]{6}")) return fallback;
        return 0xFF000000 | Integer.parseInt(((String) value).substring(1), 16);
    }
}
