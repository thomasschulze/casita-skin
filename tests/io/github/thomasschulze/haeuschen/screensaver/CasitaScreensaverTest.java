// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.screensaver;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import me.jxl.kiosk.plugins.OverlayFactory;
import me.jxl.kiosk.plugins.PluginHost;

public final class CasitaScreensaverTest {
    static final class Host implements PluginHost {
        final List<String> logs = new ArrayList<>();
        String key, title;
        OverlayFactory factory;
        boolean older;
        @Override public void publishScreensaverView(String key, String title, OverlayFactory factory) {
            if (older) throw new UnsupportedOperationException("Native screensavers are unavailable");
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
        System.out.println("CasitaScreensaverTest passed");
    }

    static void publishesTheView() {
        Host host = new Host();
        OverlayFactory views = (context, theme) -> null;
        CasitaScreensaver.publish(host, views);
        assert host.key.matches("[a-z][a-z0-9_]{0,39}") : "a valid screensaver key: " + host.key;
        assert !host.title.trim().isEmpty() && host.title.length() <= 80 : host.title;
        assert host.title.getBytes(StandardCharsets.UTF_8).length > 0;
        assert host.factory == views && host.logs.isEmpty();
    }

    static void olderHostsOnlyLogIt() {
        Host host = new Host();
        host.older = true;
        CasitaScreensaver.publish(host, (context, theme) -> null);
        assert host.key == null && host.logs.size() == 1 : host.logs;
    }
}
