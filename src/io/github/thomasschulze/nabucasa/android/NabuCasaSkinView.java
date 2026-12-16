// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.android;

import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.View;
import io.github.thomasschulze.nabucasa.animation.StepAside;
import io.github.thomasschulze.nabucasa.render.NabuCasaRenderer;
import io.github.thomasschulze.nabucasa.render.FigureFit;
import io.github.thomasschulze.nabucasa.render.PanelClearance;
import io.github.thomasschulze.nabucasa.skin.LiveSkinState;
import io.github.thomasschulze.nabucasa.skin.Look;
import io.github.thomasschulze.nabucasa.skin.PoseSource;
import me.jxl.kiosk.plugins.KsTheme;

/**
 * Draws one look of the skin and animates it every frame while it is on screen. Full screen it paints the backdrop
 * and the house with Voice Only's padding, stepping aside while KS shows a result panel over it; docked it paints a
 * small card with the house inside, where KS shows no panel. No text.
 */
final class NabuCasaSkinView extends View {
    private static final float CARD_RADIUS_DP = 28;

    private final Look look;
    private final LiveSkinState state;
    private final PoseSource poses;
    private final NabuCasaRenderer renderer;
    private final CanvasPainter painter = new CanvasPainter();
    private final SkinBackground background = new SkinBackground();
    private final HouseStyle houseStyle = new HouseStyle();
    /** Only the full screen look steps aside; the docked card keeps one unused, which costs a few bytes. */
    private final StepAside stepAside = new StepAside();
    private KsTheme theme;

    NabuCasaSkinView(Context context, KsTheme theme, Look look, LiveSkinState state, PoseSource poses, NabuCasaRenderer renderer) {
        super(context);
        this.theme = theme;
        this.look = look;
        this.state = state;
        this.poses = poses;
        this.renderer = renderer;
    }

    void setKsTheme(KsTheme theme) {
        this.theme = theme;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        long now = SystemClock.uptimeMillis();
        FigureFit fit = look == Look.DOCKED ? drawCard(canvas) : drawBackdrop(canvas, now);
        renderer.draw(painter.on(canvas), poses.poseAt(now), houseStyle.of(state.settings()), fit);
        // Draws again next frame while it is attached; KS removes the view when the overlay hides.
        if (isAttachedToWindow()) postInvalidateOnAnimation();
    }

    /** The docked card and where the house sits in it. KS shows no result panel docked. */
    private FigureFit drawCard(Canvas canvas) {
        int width = getWidth(), height = getHeight();
        background.drawCard(canvas, width, height, theme.px(CARD_RADIUS_DP), Math.max(1, theme.px(1) / 2f), isDark());
        return FigureFit.within(0, 0, width, height, FigureFit.DOCKED_PADDING);
    }

    /** The full screen backdrop and where the house sits, stepped aside as far as KS's result panel asks. */
    private FigureFit drawBackdrop(Canvas canvas, long now) {
        int width = getWidth(), height = getHeight();
        background.drawBackdrop(canvas, width, height, isDark(), state.appearance().backdropOpacity());
        // The context's density includes the kiosk's UI scale, as KS's own panel does.
        float pixelsPerDp = getResources().getDisplayMetrics().density;
        return PanelClearance.fullScreenFit(width, height, pixelsPerDp, stepAside.amountAt(now, state.isResultPanelExpected()));
    }

    private boolean isDark() { return state.appearance().isDark(theme.isDark()); }
}
