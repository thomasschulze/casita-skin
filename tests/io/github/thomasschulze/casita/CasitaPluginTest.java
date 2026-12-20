// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.jxl.kiosk.plugins.OverlayFactory;
import me.jxl.kiosk.plugins.PluginHost;

/** How the plugin wires its parts to Kiosk Satellite: what it asks of the host, and in which order. It draws no view. */
public final class CasitaPluginTest {
    /** Records what the plugin asks for, in order, and answers no read. */
    static final class Host implements PluginHost {
        final List<String> calls = new ArrayList<>();
        final List<String> logs = new ArrayList<>();
        /** The only event this host refuses, or null for none. */
        String refusedEvent;
        @Override public void executeCommand(String command, Map<String, Object> arguments, CommandCallback callback) {}
        @Override public void subscribe(String event) {
            if (event.equals(refusedEvent)) throw new IllegalStateException("Too many entities");
            calls.add("+" + event);
        }
        @Override public void unsubscribe(String event) { calls.add("-" + event); }
        @Override public void publishScreensaverView(String key, String title, OverlayFactory factory) { calls.add("screensaver " + key); }
        @Override public void showWindow(String title, String message, String button) {}
        @Override public void hideWindow() {}
        @Override public void log(String message) { logs.add(message); }
    }

    public static void main(String[] args) {
        startsTheSkinThenTheScreensaverThenItsEntities();
        aChangedSettingSwitchesOnlyItsEntity();
        aRefusedEntityLeavesTheOthersFollowed();
        startsAfreshAfterAStop();
        System.out.println("CasitaPluginTest passed");
    }

    /** Settings that choose an entity of each kind. */
    static Map<String, Object> settings() {
        Map<String, Object> settings = new HashMap<>();
        settings.put("weatherEntity", "weather.home");
        settings.put("sunEntity", "sun.sun");
        settings.put("musicEntity", "media_player.kitchen");
        return settings;
    }

    static final List<String> STARTED = Arrays.asList("+voice.skin", "screensaver casita",
            "+ha.entity.weather.home", "+ha.entity.sun.sun", "+ha.entity.media_player.kitchen");

    static void startsTheSkinThenTheScreensaverThenItsEntities() {
        Host host = new Host();
        new CasitaPlugin().start(host, settings());
        assert host.calls.equals(STARTED) && host.logs.isEmpty() : host.calls + " " + host.logs;
    }

    static void aChangedSettingSwitchesOnlyItsEntity() {
        Host host = new Host();
        CasitaPlugin plugin = new CasitaPlugin();
        Map<String, Object> settings = settings();
        plugin.start(host, settings);
        host.calls.clear();
        plugin.configure(settings);
        assert host.calls.isEmpty() : "the same settings change nothing: " + host.calls;
        settings.put("weatherEntity", "weather.cabin");
        plugin.configure(settings);
        assert host.calls.equals(Arrays.asList("-ha.entity.weather.home", "+ha.entity.weather.cabin")) : host.calls;
        host.calls.clear();
        settings.put("sunEntity", "");
        plugin.configure(settings);
        assert host.calls.equals(Collections.singletonList("-ha.entity.sun.sun")) : host.calls;
        host.calls.clear();
        settings.put("musicEntity", "media_player.bath");
        plugin.configure(settings);
        assert host.calls.equals(Arrays.asList("-ha.entity.media_player.kitchen", "+ha.entity.media_player.bath")) : host.calls;
    }

    static void aRefusedEntityLeavesTheOthersFollowed() {
        for (String refused : new String[] {"ha.entity.weather.home", "ha.entity.sun.sun", "ha.entity.media_player.kitchen"}) {
            Host host = new Host();
            host.refusedEvent = refused;
            new CasitaPlugin().start(host, settings());
            List<String> others = new ArrayList<>(STARTED);
            others.remove("+" + refused);
            assert host.calls.equals(others) && host.logs.size() == 1 : refused + ": " + host.calls + " " + host.logs;
        }
    }

    static void startsAfreshAfterAStop() {
        Host host = new Host();
        CasitaPlugin plugin = new CasitaPlugin();
        plugin.start(host, settings());
        plugin.stop();
        assert host.calls.equals(STARTED) : "Kiosk Satellite ends the subscriptions itself: " + host.calls;
        plugin.configure(new HashMap<>());
        assert host.calls.equals(STARTED) : "a stopped plugin asks nothing more of its old host: " + host.calls;
        Host again = new Host();
        plugin.start(again, settings());
        assert again.calls.equals(STARTED) : again.calls;
    }
}
