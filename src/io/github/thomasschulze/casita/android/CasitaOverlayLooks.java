// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.android;

import android.content.Context;
import android.view.View;
import io.github.thomasschulze.casita.render.CasitaRenderer;
import io.github.thomasschulze.casita.skin.LiveSkinState;
import io.github.thomasschulze.casita.skin.Look;
import io.github.thomasschulze.casita.skin.OverlayLooks;
import io.github.thomasschulze.casita.skin.SkinFrameSource;
import me.jxl.kiosk.plugins.KsTheme;
import me.jxl.kiosk.plugins.OverlayFactory;
import me.jxl.kiosk.plugins.OverlaySpec;

/**
 * The house's two looks as KS overlays. Both draw over the screensaver and camera views like the built-in skins,
 * let every touch through, so a double tap still dismisses the turn, and ignore Back.
 */
public final class CasitaOverlayLooks implements OverlayLooks {
    /** The docked card's side, in dp. */
    static final int DOCKED_SIZE = 112;
    /** How far the docked card sits above the bottom edge, in dp. */
    static final int DOCKED_INSET = 24;

    private final LiveSkinState state;
    private final SkinFrameSource frames;
    private final CasitaRenderer renderer = new CasitaRenderer();

    public CasitaOverlayLooks(LiveSkinState state, SkinFrameSource frames) {
        this.state = state;
        this.frames = frames;
    }

    @Override public OverlaySpec spec(Look look, boolean opaque) {
        if (look == Look.DOCKED) {
            OverlaySpec spec = OverlaySpec.at(OverlaySpec.BOTTOM).inset(DOCKED_INSET).size(DOCKED_SIZE, DOCKED_SIZE)
                    .onTop(true).touchable(false).closeOnBack(false);
            return animated(spec, OverlaySpec.SLIDE, 250);
        }
        OverlaySpec spec = OverlaySpec.fullScreen().onTop(true).touchable(false).closeOnBack(false);
        return animated(hiding(spec, opaque), OverlaySpec.FADE, 300);
    }

    @Override public OverlayFactory factory(Look look) {
        return new OverlayFactory() {
            @Override public View create(Context context, KsTheme theme) {
                return new CasitaSkinView(context, theme, look, state, frames, renderer);
            }

            @Override public void onThemeChanged(View view, KsTheme theme) {
                ((CasitaSkinView) view).setKsTheme(theme);
            }
        };
    }

    /**
     * An opaque look lets KS stop drawing the dashboard under it, which can keep the animation smoother on a slow
     * tablet. That came with Kiosk Satellite 2026.12.27; older hosts go on drawing the dashboard.
     */
    private static OverlaySpec hiding(OverlaySpec spec, boolean opaque) {
        try {
            return spec.opaque(opaque);
        } catch (LinkageError olderHost) {
            return spec;
        }
    }

    /** Transitions came with native overlays' later releases; older hosts show and hide at once. */
    private static OverlaySpec animated(OverlaySpec spec, String transition, int ms) {
        try {
            return spec.enter(transition).exit(transition).transitionDuration(ms);
        } catch (LinkageError olderHost) {
            return spec;
        }
    }
}
