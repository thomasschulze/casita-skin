// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen;

import io.github.thomasschulze.haeuschen.android.CasitaOverlayLooks;
import io.github.thomasschulze.haeuschen.android.ShowScreensaverFactory;
import io.github.thomasschulze.haeuschen.animation.CasitaAnimator;
import io.github.thomasschulze.haeuschen.animation.ShowAnimator;
import io.github.thomasschulze.haeuschen.screensaver.DeviceClock;
import io.github.thomasschulze.haeuschen.screensaver.ShowFrameSource;
import io.github.thomasschulze.haeuschen.screensaver.ShowScreensaver;
import io.github.thomasschulze.haeuschen.screensaver.ShowSettings;
import io.github.thomasschulze.haeuschen.screensaver.WeatherFeed;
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
 * It also offers a screensaver in which the house stands under the stars, now and then plays a little act and, if
 * the user picks a weather entity, shows the weather and feels it; at night it mostly sleeps. This class only wires
 * the parts together.
 */
public final class HaeuschenPlugin implements KioskPlugin {
    private final LiveSkinState state = new LiveSkinState();
    private final VoiceSkinSession session = new VoiceSkinSession(
            state, new CasitaOverlayLooks(state, new PoseSource(state, new CasitaAnimator(new Random()))));
    /** Written by configure on the plugin's worker, read by the screensaver on the main thread. */
    private volatile ShowSettings showSettings = ShowSettings.DEFAULT;
    private final WeatherFeed weatherFeed = new WeatherFeed();
    /** The screensaver has its own animation, so its show goes on undisturbed while the voice skin draws a turn. */
    private final ShowScreensaverFactory screensaver = new ShowScreensaverFactory(
            new ShowFrameSource(() -> showSettings, weatherFeed::current, new DeviceClock(), new ShowAnimator(new Random())), state::settings);

    @Override public void start(PluginHost host, Map<String, Object> settings) {
        configure(settings);
        session.start(host);
        ShowScreensaver.publish(host, screensaver);
        weatherFeed.start(host);
    }

    @Override public void configure(Map<String, Object> settings) {
        state.setSettings(SkinSettings.from(settings));
        showSettings = ShowSettings.from(settings);
        weatherFeed.configure(settings);
    }

    /** The plugin declares no commands. */
    @Override public void execute(String command, Map<String, Object> arguments) {}

    @Override public void onEvent(String event, Map<String, Object> payload) {
        session.onEvent(event, payload);
        weatherFeed.onEvent(event, payload);
    }

    @Override public void stop() {
        session.stop();
        weatherFeed.stop();
    }
}
