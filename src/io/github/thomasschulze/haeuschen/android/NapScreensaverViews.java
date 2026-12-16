// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.android;

import android.content.Context;
import android.view.View;
import io.github.thomasschulze.haeuschen.animation.NapAnimator;
import io.github.thomasschulze.haeuschen.render.NightScene;
import io.github.thomasschulze.haeuschen.skin.SkinSettings;
import java.util.function.Supplier;
import me.jxl.kiosk.plugins.KsTheme;
import me.jxl.kiosk.plugins.OverlayFactory;

/**
 * Builds the screensaver's view each time KS shows it. The animation lives here, not in the view, so the house
 * sleeps on where it was when KS builds the view again, such as after a rotation.
 */
public final class NapScreensaverViews implements OverlayFactory {
    private final NapAnimator animator;
    private final Supplier<SkinSettings> settings;
    private final NightScene scene = new NightScene();

    public NapScreensaverViews(NapAnimator animator, Supplier<SkinSettings> settings) {
        this.animator = animator;
        this.settings = settings;
    }

    @Override public View create(Context context, KsTheme theme) {
        return new NapScreensaverView(context, animator, settings, scene);
    }
}
