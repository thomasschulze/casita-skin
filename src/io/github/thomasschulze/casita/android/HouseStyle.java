// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.android;

import io.github.thomasschulze.casita.render.CasitaStyle;
import io.github.thomasschulze.casita.skin.SkinSettings;

/**
 * The house's colors and soft light for the current settings, made anew only when one of them changes. One per view;
 * main thread only.
 */
final class HouseStyle {
    private CasitaStyle style;

    CasitaStyle of(SkinSettings settings) {
        int color = settings.houseColor().orElse(CasitaStyle.DEFAULT_BODY_COLOR);
        boolean softLight = settings.isSoftLightEnabled();
        if (style == null || style.bodyColor() != color || style.hasSoftLight() != softLight) {
            style = CasitaStyle.of(color).withSoftLight(softLight);
        }
        return style;
    }
}
