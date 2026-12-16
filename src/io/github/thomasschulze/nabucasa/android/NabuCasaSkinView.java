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
import io.github.thomasschulze.nabucasa.skin.VoiceAppearance;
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
        int width = getWidth(), height = getHeight();
        long now = SystemClock.uptimeMillis();
        VoiceAppearance appearance = state.appearance();
        boolean dark = appearance.isDark(theme.isDark());
        FigureFit fit;
        if (look == Look.DOCKED) {
            background.drawCard(canvas, width, height, theme.px(CARD_RADIUS_DP), Math.max(1, theme.px(1) / 2f), dark);
            fit = FigureFit.within(0, 0, width, height, FigureFit.DOCKED_PADDING);
        } else {
            background.drawBackdrop(canvas, width, height, dark, appearance.backdropOpacity());
            FigureFit centered = FigureFit.within(0, 0, width, height, FigureFit.FULL_SCREEN_PADDING);
            FigureFit aside = PanelClearance.besidePanel(width, height, theme.px(PanelClearance.GAP_DP), FigureFit.FULL_SCREEN_PADDING);
            fit = centered.towards(aside, stepAside.amountAt(now, state.resultPanel()));
        }
        renderer.draw(painter.on(canvas), poses.poseAt(now), houseStyle.of(state.settings()), fit);
        // Draws again next frame while it is attached; KS removes the view when the overlay hides.
        if (isAttachedToWindow()) postInvalidateOnAnimation();
    }
}
