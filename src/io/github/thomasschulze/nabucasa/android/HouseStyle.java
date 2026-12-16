// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.android;

import io.github.thomasschulze.nabucasa.render.NabuCasaStyle;
import io.github.thomasschulze.nabucasa.skin.SkinSettings;

/** The house's colors for the current settings, made anew only when the color changes. One per view; main thread only. */
final class HouseStyle {
    private NabuCasaStyle style;

    NabuCasaStyle of(SkinSettings settings) {
        int color = settings.houseColor().orElse(NabuCasaStyle.DEFAULT_BODY_COLOR);
        if (style == null || style.bodyColor() != color) style = NabuCasaStyle.withBodyColor(color);
        return style;
    }
}
