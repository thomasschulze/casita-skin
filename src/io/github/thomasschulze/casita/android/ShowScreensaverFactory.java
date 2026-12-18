// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.android;

import android.content.Context;
import android.view.View;
import io.github.thomasschulze.casita.render.ShowScene;
import io.github.thomasschulze.casita.screensaver.ShowFrameSource;
import io.github.thomasschulze.casita.skin.SkinSettings;
import java.util.function.Supplier;
import me.jxl.kiosk.plugins.KsTheme;
import me.jxl.kiosk.plugins.OverlayFactory;

/**
 * Builds the screensaver's view each time KS shows it. The frames come from one {@link ShowFrameSource} that outlives
 * the views, so the show goes on where it was when KS builds the view again, such as after a rotation. The house's
 * color and look, flat or solid, come from the plugin's settings, the same as in the voice skin.
 */
public final class ShowScreensaverFactory implements OverlayFactory {
    private final ShowFrameSource frames;
    private final Supplier<SkinSettings> houseSettings;
    private final ShowScene scene = new ShowScene();

    public ShowScreensaverFactory(ShowFrameSource frames, Supplier<SkinSettings> houseSettings) {
        this.frames = frames;
        this.houseSettings = houseSettings;
    }

    @Override public View create(Context context, KsTheme theme) {
        return new ShowScreensaverView(context, frames, houseSettings, scene);
    }
}
