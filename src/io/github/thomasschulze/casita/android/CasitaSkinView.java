// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.android;

import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.View;
import io.github.thomasschulze.casita.render.CasitaRenderer;
import io.github.thomasschulze.casita.render.FigureFit;
import io.github.thomasschulze.casita.render.PanelClearance;
import io.github.thomasschulze.casita.skin.LiveSkinState;
import io.github.thomasschulze.casita.skin.Look;
import io.github.thomasschulze.casita.skin.SkinFrame;
import io.github.thomasschulze.casita.skin.SkinFrameSource;
import me.jxl.kiosk.plugins.KsTheme;

/**
 * Draws one look of the skin and animates it every frame while it is on screen. Full screen it paints the backdrop
 * and the house with Voice Only's padding, stepping aside while KS shows a result panel over it; docked it paints a
 * small card with the house inside, where KS shows no panel. No text.
 */
final class CasitaSkinView extends View {
    private static final float CARD_RADIUS_DP = 28;

    private final Look look;
    /** KS draws nothing under an opaque overlay, so its backdrop stays opaque until another view takes over. */
    private final boolean opaque;
    private final LiveSkinState state;
    private final SkinFrameSource frames;
    private final CasitaRenderer renderer;
    private final CanvasPainter painter = new CanvasPainter();
    private final SkinBackground background = new SkinBackground();
    private final HouseStyle houseStyle = new HouseStyle();
    private KsTheme theme;
    /** The size and density the step aside below was last worked out for. */
    private int asideForWidth = -1, asideForHeight = -1;
    private float asideForDensity = Float.NaN;
    /** How far the full screen house's middle moves once fully aside, in house widths (see PanelClearance). */
    private float asideX, asideY;

    CasitaSkinView(Context context, KsTheme theme, Look look, boolean opaque, LiveSkinState state, SkinFrameSource frames,
            CasitaRenderer renderer) {
        super(context);
        this.theme = theme;
        this.look = look;
        this.opaque = opaque;
        this.state = state;
        this.frames = frames;
        this.renderer = renderer;
    }

    void setKsTheme(KsTheme theme) {
        this.theme = theme;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        long now = SystemClock.uptimeMillis();
        FigureFit fit;
        SkinFrame frame;
        if (look == Look.DOCKED) {
            frame = frames.frameAt(now);
            fit = drawCard(canvas);
        } else {
            measureAside();
            frame = frames.frameAt(now, asideX, asideY);
            fit = drawBackdrop(canvas, frame.amountAside());
        }
        renderer.draw(painter.on(canvas), frame.pose(), houseStyle.of(state.settings()), fit);
        // Draws again next frame while it is attached; KS removes the view when the overlay hides.
        if (isAttachedToWindow()) postInvalidateOnAnimation();
    }

    /** The docked card and where the house sits in it. KS shows no result panel docked. */
    private FigureFit drawCard(Canvas canvas) {
        int width = getWidth(), height = getHeight();
        background.drawCard(canvas, width, height, theme.px(CARD_RADIUS_DP), Math.max(1, theme.px(1) / 2f), isDark());
        return FigureFit.within(0, 0, width, height, FigureFit.DOCKED_PADDING);
    }

    /** The full screen backdrop and where the house sits, stepped aside as far as the frame says. */
    private FigureFit drawBackdrop(Canvas canvas, float amountAside) {
        int width = getWidth(), height = getHeight();
        background.drawBackdrop(canvas, width, height, isDark(), opaque ? 1 : state.appearance().backdropOpacity());
        // The context's density includes the kiosk's UI scale, as KS's own panel does.
        float pixelsPerDp = getResources().getDisplayMetrics().density;
        return PanelClearance.fullScreenFit(width, height, pixelsPerDp, amountAside);
    }

    /** Works out how far the full screen house steps aside, once for each size and density of the view. */
    private void measureAside() {
        int width = getWidth(), height = getHeight();
        float pixelsPerDp = getResources().getDisplayMetrics().density;
        if (width == asideForWidth && height == asideForHeight && pixelsPerDp == asideForDensity) return;
        asideX = PanelClearance.asideAcross(width, height, pixelsPerDp);
        asideY = PanelClearance.asideDown(width, height, pixelsPerDp);
        asideForWidth = width;
        asideForHeight = height;
        asideForDensity = pixelsPerDp;
    }

    private boolean isDark() { return state.appearance().isDark(theme.isDark()); }
}
