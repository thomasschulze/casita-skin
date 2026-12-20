// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita;

import io.github.thomasschulze.casita.android.CasitaOverlayLooks;
import io.github.thomasschulze.casita.android.ShowScreensaverFactory;
import io.github.thomasschulze.casita.animation.CasitaAnimator;
import io.github.thomasschulze.casita.animation.ShowAnimator;
import io.github.thomasschulze.casita.screensaver.DeviceClock;
import io.github.thomasschulze.casita.screensaver.MusicFeed;
import io.github.thomasschulze.casita.screensaver.ShowFrameSource;
import io.github.thomasschulze.casita.screensaver.ShowScreensaver;
import io.github.thomasschulze.casita.screensaver.ShowSettings;
import io.github.thomasschulze.casita.screensaver.SunFeed;
import io.github.thomasschulze.casita.screensaver.SunPositionSource;
import io.github.thomasschulze.casita.screensaver.WeatherFeed;
import io.github.thomasschulze.casita.skin.LiveSkinState;
import io.github.thomasschulze.casita.skin.SkinFrameSource;
import io.github.thomasschulze.casita.skin.SkinSettings;
import io.github.thomasschulze.casita.skin.VoiceSkinSession;
import java.util.Map;
import java.util.Random;
import me.jxl.kiosk.plugins.KioskPlugin;
import me.jxl.kiosk.plugins.PluginHost;

/**
 * Casita: a voice skin with a little animated house in the style of the ESP32-S3-Box casita. It shows no text, like
 * Voice Only: the house listens, thinks, talks with its mouth moving to the answer and gestures as it goes. It also
 * offers a screensaver in which the house floats in a sky that follows the sun through the day, now and then plays a
 * little act and, if the user picks a weather entity, shows the weather and feels it; while the chosen media player
 * plays it dances, and at night it mostly sleeps. This class only wires the parts together.
 */
public final class CasitaPlugin implements KioskPlugin {
    private final LiveSkinState state = new LiveSkinState();
    /** Written by configure on the plugin's worker, read by the screensaver on the main thread. */
    private volatile ShowSettings showSettings = ShowSettings.DEFAULT;
    private final WeatherFeed weatherFeed = new WeatherFeed();
    private final SunFeed sunFeed = new SunFeed();
    private final MusicFeed musicFeed = new MusicFeed();
    private final DeviceClock clock = new DeviceClock();
    /** One sun for both: it colors the screensaver's sky and lights the house in the voice skin. */
    private final SunPositionSource sun = new SunPositionSource(sunFeed::current, weatherFeed::current, clock, System::currentTimeMillis);
    private final VoiceSkinSession session = new VoiceSkinSession(
            state, new CasitaOverlayLooks(state, new SkinFrameSource(state, sun, new CasitaAnimator(new Random()))));
    /** The screensaver has its own animation, so its show goes on undisturbed while the voice skin draws a turn. */
    private final ShowScreensaverFactory screensaver = new ShowScreensaverFactory(
            new ShowFrameSource(() -> showSettings, weatherFeed::current, sun, musicFeed::isPlaying, clock, new ShowAnimator(new Random())), state::settings);

    @Override public void start(PluginHost host, Map<String, Object> settings) {
        configure(settings);
        session.start(host);
        ShowScreensaver.publish(host, screensaver);
        weatherFeed.start(host);
        sunFeed.start(host);
        musicFeed.start(host);
    }

    @Override public void configure(Map<String, Object> settings) {
        state.setSettings(SkinSettings.from(settings));
        showSettings = ShowSettings.from(settings);
        weatherFeed.configure(settings);
        sunFeed.configure(settings);
        musicFeed.configure(settings);
    }

    /** The plugin declares no commands. */
    @Override public void execute(String command, Map<String, Object> arguments) {}

    @Override public void onEvent(String event, Map<String, Object> payload) {
        session.onEvent(event, payload);
        weatherFeed.onEvent(event, payload);
        sunFeed.onEvent(event, payload);
        musicFeed.onEvent(event, payload);
    }

    @Override public void stop() {
        session.stop();
        weatherFeed.stop();
        sunFeed.stop();
        musicFeed.stop();
    }
}
