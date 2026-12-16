// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.android;

import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.View;
import io.github.thomasschulze.haeuschen.animation.NapAnimator;
import io.github.thomasschulze.haeuschen.render.CasitaStyle;
import io.github.thomasschulze.haeuschen.render.NightScene;
import io.github.thomasschulze.haeuschen.skin.SkinSettings;
import java.util.function.Supplier;

/**
 * Draws the screensaver and animates it every frame while it is on screen. It stops while its window is hidden,
 * such as with the screen off, and goes on when it shows again.
 */
final class NapScreensaverView extends View {
    private final NapAnimator animator;
    private final Supplier<SkinSettings> settings;
    private final NightScene scene;
    private final CanvasPainter painter = new CanvasPainter();
    private CasitaStyle style;

    NapScreensaverView(Context context, NapAnimator animator, Supplier<SkinSettings> settings, NightScene scene) {
        super(context);
        this.animator = animator;
        this.settings = settings;
        this.scene = scene;
    }

    @Override protected void onDraw(Canvas canvas) {
        SkinSettings current = settings.get();
        animator.setBodyMotionEnabled(current.isBodyMotionEnabled());
        scene.draw(painter.on(canvas), getWidth(), getHeight(), animator.frameAt(SystemClock.uptimeMillis()), style(current));
        if (isAttachedToWindow() && getWindowVisibility() == VISIBLE) postInvalidateOnAnimation();
    }

    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE) postInvalidateOnAnimation();
    }

    private CasitaStyle style(SkinSettings current) {
        int color = current.houseColor().orElse(CasitaStyle.DEFAULT_BODY_COLOR);
        if (style == null || style.bodyColor() != color) style = CasitaStyle.withBodyColor(color);
        return style;
    }
}
