// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen;

import io.github.thomasschulze.haeuschen.android.CasitaOverlayLooks;
import io.github.thomasschulze.haeuschen.android.NapScreensaverFactory;
import io.github.thomasschulze.haeuschen.animation.CasitaAnimator;
import io.github.thomasschulze.haeuschen.animation.NapAnimator;
import io.github.thomasschulze.haeuschen.screensaver.NapFrameSource;
import io.github.thomasschulze.haeuschen.screensaver.NapScreensaver;
import io.github.thomasschulze.haeuschen.skin.LiveSkinState;
import io.github.thomasschulze.haeuschen.skin.PoseSource;
import io.github.thomasschulze.haeuschen.skin.SkinSettings;
import io.github.thomasschulze.haeuschen.skin.VoiceSkinSession;
import java.util.Map;
import java.util.Random;
import me.jxl.kiosk.plugins.KioskPlugin;
import me.jxl.kiosk.plugins.PluginHost;

/**
 * Häuschen: a voice skin with a little animated house in the style of the ESP32-S3-Box casita. It shows no text,
 * like Voice Only: the house listens, thinks, talks with its mouth moving to the answer and gestures as it goes.
 * It also offers a screensaver in which the house sleeps under the stars. This class only wires the parts together.
 */
public final class HaeuschenPlugin implements KioskPlugin {
    private final LiveSkinState state = new LiveSkinState();
    private final VoiceSkinSession session = new VoiceSkinSession(
            state, new CasitaOverlayLooks(state, new PoseSource(state, new CasitaAnimator(new Random()))));
    /** The screensaver has its own animation, so it sleeps on undisturbed while the voice skin draws a turn. */
    private final NapScreensaverFactory screensaver = new NapScreensaverFactory(
            new NapFrameSource(state::settings, new NapAnimator(new Random())), state::settings);

    @Override public void start(PluginHost host, Map<String, Object> settings) {
        configure(settings);
        session.start(host);
        NapScreensaver.publish(host, screensaver);
    }

    @Override public void configure(Map<String, Object> settings) {
        state.setSettings(SkinSettings.from(settings));
    }

    /** The plugin declares no commands. */
    @Override public void execute(String command, Map<String, Object> arguments) {}

    @Override public void onEvent(String event, Map<String, Object> payload) {
        session.onEvent(event, payload);
    }

    @Override public void stop() {
        session.stop();
    }
}
