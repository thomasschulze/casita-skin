// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.android;

import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.View;
import io.github.thomasschulze.haeuschen.render.CasitaRenderer;
import io.github.thomasschulze.haeuschen.render.CasitaStyle;
import io.github.thomasschulze.haeuschen.render.FigureFit;
import io.github.thomasschulze.haeuschen.skin.LiveSkinState;
import io.github.thomasschulze.haeuschen.skin.Look;
import io.github.thomasschulze.haeuschen.skin.PoseSource;
import io.github.thomasschulze.haeuschen.skin.VoiceAppearance;
import me.jxl.kiosk.plugins.KsTheme;

/**
 * Draws one look of the skin and animates it every frame while it is on screen. Full screen it paints the backdrop
 * and the house with Voice Only's padding; docked it paints a small card with the house inside. No text.
 */
final class CasitaSkinView extends View {
    private static final float CARD_RADIUS_DP = 28;

    private final Look look;
    private final LiveSkinState state;
    private final PoseSource poses;
    private final CasitaRenderer renderer;
    private final CanvasPainter painter = new CanvasPainter();
    private final SkinBackground background = new SkinBackground();
    private KsTheme theme;
    private CasitaStyle style;

    CasitaSkinView(Context context, KsTheme theme, Look look, LiveSkinState state, PoseSource poses, CasitaRenderer renderer) {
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
        VoiceAppearance appearance = state.appearance();
        boolean dark = appearance.isDark(theme.isDark());
        float paddingFraction;
        if (look == Look.DOCKED) {
            background.drawCard(canvas, width, height, theme.px(CARD_RADIUS_DP), Math.max(1, theme.px(1) / 2f), dark);
            paddingFraction = FigureFit.DOCKED_PADDING;
        } else {
            background.drawBackdrop(canvas, width, height, dark, appearance.backdropOpacity());
            paddingFraction = FigureFit.FULL_SCREEN_PADDING;
        }
        renderer.draw(painter.on(canvas), poses.poseAt(SystemClock.uptimeMillis()), style(), FigureFit.within(0, 0, width, height, paddingFraction));
        // Draws again next frame while it is attached; KS removes the view when the overlay hides.
        if (isAttachedToWindow()) postInvalidateOnAnimation();
    }

    private CasitaStyle style() {
        int color = state.settings().houseColor().orElse(CasitaStyle.DEFAULT_BODY_COLOR);
        if (style == null || style.bodyColor() != color) style = CasitaStyle.withBodyColor(color);
        return style;
    }
}
