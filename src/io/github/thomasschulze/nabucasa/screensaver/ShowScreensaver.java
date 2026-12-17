// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.screensaver;

import me.jxl.kiosk.plugins.OverlayFactory;
import me.jxl.kiosk.plugins.PluginHost;

/**
 * Offers the house's show as a screensaver mode. KS lists it as "Nabu-Casa-Show (Nabu Casa)", owns when it shows and
 * removes it when the plugin stops. Throughout, Show names the screensaver: what the house does (ShowAnimator,
 * ShowFrame) and the picture of it (ShowScene).
 */
public final class ShowScreensaver {
    /** The renderer's key. KS stores the mode as plugin:nabu-casa-voice-skin:nabucasa. */
    static final String KEY = "nabucasa";
    static final String TITLE = "Nabu-Casa-Show";

    private ShowScreensaver() {}

    /**
     * Publishes the screensaver whose views {@code factory} builds. Kiosk Satellite versions without native
     * screensavers only note it in the plugin's log, and so does a host that refuses it for any other reason; the
     * voice skin and the rest of the plugin work there all the same.
     */
    public static void publish(PluginHost host, OverlayFactory factory) {
        if (factory == null) throw new IllegalArgumentException("factory is required");
        try {
            host.publishScreensaverView(KEY, TITLE, factory);
        } catch (UnsupportedOperationException | LinkageError olderHost) {
            host.log("This Kiosk Satellite has no native screensavers, so the house's screensaver is not offered.");
        } catch (RuntimeException refused) {
            host.log("Kiosk Satellite refused the house's screensaver, so it is not offered: " + refused);
        }
    }
}
