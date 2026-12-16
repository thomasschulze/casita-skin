// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.android;

import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.View;
import io.github.thomasschulze.haeuschen.render.NightScene;
import io.github.thomasschulze.haeuschen.screensaver.ShowFrameSource;
import io.github.thomasschulze.haeuschen.skin.SkinSettings;
import java.util.function.Supplier;

/**
 * Draws the screensaver and animates it every frame while it is on screen. It stops while its window is hidden,
 * such as with the screen off, and goes on when it shows again.
 */
final class ShowScreensaverView extends View {
    private final ShowFrameSource frames;
    private final Supplier<SkinSettings> houseSettings;
    private final NightScene scene;
    private final CanvasPainter painter = new CanvasPainter();
    private final HouseStyle houseStyle = new HouseStyle();

    ShowScreensaverView(Context context, ShowFrameSource frames, Supplier<SkinSettings> houseSettings, NightScene scene) {
        super(context);
        this.frames = frames;
        this.houseSettings = houseSettings;
        this.scene = scene;
    }

    @Override protected void onDraw(Canvas canvas) {
        scene.draw(painter.on(canvas), frames.frameAt(SystemClock.uptimeMillis()), houseStyle.of(houseSettings.get()), getWidth(), getHeight());
        if (isAttachedToWindow() && getWindowVisibility() == VISIBLE) postInvalidateOnAnimation();
    }

    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE) postInvalidateOnAnimation();
    }
}
