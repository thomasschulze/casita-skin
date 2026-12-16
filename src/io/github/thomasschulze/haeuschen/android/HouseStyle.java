// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.android;

import io.github.thomasschulze.haeuschen.render.CasitaStyle;
import io.github.thomasschulze.haeuschen.skin.SkinSettings;

/** The house's colors for the current settings, made anew only when the color changes. One per view; main thread only. */
final class HouseStyle {
    private CasitaStyle style;

    CasitaStyle of(SkinSettings settings) {
        int color = settings.houseColor().orElse(CasitaStyle.DEFAULT_BODY_COLOR);
        if (style == null || style.bodyColor() != color) style = CasitaStyle.withBodyColor(color);
        return style;
    }
}
