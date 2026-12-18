// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.android;

import io.github.thomasschulze.casita.render.CasitaRenderer;
import io.github.thomasschulze.casita.render.FigureRenderer;
import io.github.thomasschulze.casita.render.SolidCasitaRenderer;
import io.github.thomasschulze.casita.skin.SkinSettings;

/**
 * The house's drawing for the current settings: flat, or solid with the 3D look on. Both are made once and picked
 * every frame, so switching the setting shows at once. One per view; main thread only.
 */
final class HouseFigure {
    private final FigureRenderer flat = new CasitaRenderer();
    private final FigureRenderer solid = new SolidCasitaRenderer();

    FigureRenderer of(SkinSettings settings) {
        return settings.isSolid() ? solid : flat;
    }
}
