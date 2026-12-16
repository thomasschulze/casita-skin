// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.android;

import android.content.Context;
import android.view.View;
import io.github.thomasschulze.haeuschen.render.CasitaRenderer;
import io.github.thomasschulze.haeuschen.skin.LiveSkinState;
import io.github.thomasschulze.haeuschen.skin.Look;
import io.github.thomasschulze.haeuschen.skin.OverlayLooks;
import io.github.thomasschulze.haeuschen.skin.PoseSource;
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
    private final PoseSource poses;
    private final CasitaRenderer renderer = new CasitaRenderer();

    public CasitaOverlayLooks(LiveSkinState state, PoseSource poses) {
        this.state = state;
        this.poses = poses;
    }

    @Override public OverlaySpec spec(Look look) {
        if (look == Look.DOCKED) {
            OverlaySpec spec = OverlaySpec.at(OverlaySpec.BOTTOM).inset(DOCKED_INSET).size(DOCKED_SIZE, DOCKED_SIZE)
                    .onTop(true).touchable(false).closeOnBack(false);
            return animated(spec, OverlaySpec.SLIDE, 250);
        }
        return animated(OverlaySpec.fullScreen().onTop(true).touchable(false).closeOnBack(false), OverlaySpec.FADE, 300);
    }

    @Override public OverlayFactory factory(Look look) {
        boolean docked = look == Look.DOCKED;
        return new OverlayFactory() {
            @Override public View create(Context context, KsTheme theme) {
                return new CasitaSkinView(context, theme, docked, state, poses, renderer);
            }

            @Override public void onThemeChanged(View view, KsTheme theme) {
                ((CasitaSkinView) view).setKsTheme(theme);
            }
        };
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
