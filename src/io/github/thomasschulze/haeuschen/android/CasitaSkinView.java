// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.android;

import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.View;
import io.github.thomasschulze.haeuschen.animation.Pose;
import io.github.thomasschulze.haeuschen.render.CasitaGeometry;
import io.github.thomasschulze.haeuschen.render.CasitaRenderer;
import io.github.thomasschulze.haeuschen.render.CasitaStyle;
import io.github.thomasschulze.haeuschen.skin.LiveSkinState;
import io.github.thomasschulze.haeuschen.skin.PoseSource;
import io.github.thomasschulze.haeuschen.skin.VoiceAppearance;
import me.jxl.kiosk.plugins.KsTheme;

/**
 * Draws one look of the skin and animates it every frame while it is on screen. Full screen it paints the backdrop
 * and the house with 8% padding, as Voice Only does; docked it paints a small card with the house inside. No text.
 */
final class CasitaSkinView extends View {
    /** Voice Only's padding around the mark, as a share of the screen's shorter side. */
    private static final float FULL_PADDING = 0.08f;
    private static final float DOCKED_PADDING = 0.1f;
    private static final float CARD_RADIUS_DP = 28;

    private final boolean docked;
    private final LiveSkinState state;
    private final PoseSource poses;
    private final CasitaRenderer renderer;
    private final CanvasPainter painter = new CanvasPainter();
    private final SkinBackground background = new SkinBackground();
    private KsTheme theme;
    private CasitaStyle style;

    CasitaSkinView(Context context, KsTheme theme, boolean docked, LiveSkinState state, PoseSource poses, CasitaRenderer renderer) {
        super(context);
        this.theme = theme;
        this.docked = docked;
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
        float padding;
        if (docked) {
            background.drawCard(canvas, width, height, theme.px(CARD_RADIUS_DP), Math.max(1, theme.px(1) / 2f), dark);
            padding = Math.min(width, height) * DOCKED_PADDING;
        } else {
            background.drawBackdrop(canvas, width, height, dark, appearance.backdropOpacity());
            padding = Math.min(width, height) * FULL_PADDING;
        }
        float house = CasitaGeometry.houseWidthToFit(width - 2 * padding, height - 2 * padding);
        Pose pose = poses.poseAt(SystemClock.uptimeMillis());
        renderer.draw(painter.on(canvas), pose, style(), width / 2f, height / 2f + CasitaGeometry.centerDrop() * house, house);
        // Draws again next frame while it is attached; KS removes the view when the overlay hides.
        if (isAttachedToWindow()) postInvalidateOnAnimation();
    }

    private CasitaStyle style() {
        int color = state.settings().houseColor();
        if (style == null || style.body() != color) style = CasitaStyle.withBody(color);
        return style;
    }
}
