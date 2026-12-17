// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.screensaver;

import java.util.ArrayList;
import java.util.List;
import me.jxl.kiosk.plugins.OverlayFactory;
import me.jxl.kiosk.plugins.PluginHost;

public final class ShowScreensaverTest {
    static final class Host implements PluginHost {
        final List<String> logs = new ArrayList<>();
        String key, title;
        OverlayFactory factory;
        boolean older;
        RuntimeException refusal;
        @Override public void publishScreensaverView(String key, String title, OverlayFactory factory) {
            if (older) throw new UnsupportedOperationException("Native screensavers are unavailable");
            if (refusal != null) throw refusal;
            this.key = key;
            this.title = title;
            this.factory = factory;
        }
        public void showWindow(String title, String message, String button) {}
        public void hideWindow() {}
        public void log(String message) { logs.add(message); }
    }

    public static void main(String[] args) {
        publishesTheView();
        olderHostsOnlyLogIt();
        anyRefusalOnlyLogsIt();
        System.out.println("ShowScreensaverTest passed");
    }

    static void publishesTheView() {
        Host host = new Host();
        OverlayFactory views = (context, theme) -> null;
        ShowScreensaver.publish(host, views);
        assert host.key.equals("nabucasa") : "the key users' choices are stored under: " + host.key;
        assert host.key.matches("[a-z][a-z0-9_]{0,39}") : "a valid screensaver key: " + host.key;
        assert !host.title.trim().isEmpty() && host.title.length() <= 80 : host.title;
        assert host.factory == views && host.logs.isEmpty();
    }

    static void olderHostsOnlyLogIt() {
        Host host = new Host();
        host.older = true;
        ShowScreensaver.publish(host, (context, theme) -> null);
        assert host.key == null && host.logs.size() == 1 : host.logs;
    }

    static void anyRefusalOnlyLogsIt() {
        Host host = new Host();
        host.refusal = new IllegalStateException("Screensaver key taken");
        ShowScreensaver.publish(host, (context, theme) -> null);
        assert host.key == null && host.logs.size() == 1 && host.logs.get(0).contains("Screensaver key taken") : host.logs;

        try {
            ShowScreensaver.publish(new Host(), null);
            assert false : "no views, no screensaver";
        } catch (IllegalArgumentException expected) {
            // fine
        }
    }
}
