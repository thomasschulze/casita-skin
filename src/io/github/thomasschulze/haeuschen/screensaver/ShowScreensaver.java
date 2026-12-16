// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.screensaver;

import me.jxl.kiosk.plugins.OverlayFactory;
import me.jxl.kiosk.plugins.PluginHost;

/**
 * Offers the house's show under the stars as a screensaver mode. KS lists it as "Häuschen unter Sternen (Häuschen)",
 * owns when it shows and removes it when the plugin stops. Throughout, Show names what the house does and Night what
 * is drawn.
 */
public final class ShowScreensaver {
    /** The renderer's key. KS stores the mode as plugin:haeuschen-voice-skin:haeuschen, so it stays. */
    static final String KEY = "haeuschen";
    static final String TITLE = "Häuschen unter Sternen";

    private ShowScreensaver() {}

    /**
     * Publishes the screensaver whose views {@code factory} builds. Kiosk Satellite versions without native
     * screensavers only hear about it in the plugin's log; the voice skin works there all the same.
     */
    public static void publish(PluginHost host, OverlayFactory factory) {
        try {
            host.publishScreensaverView(KEY, TITLE, factory);
        } catch (UnsupportedOperationException | LinkageError olderHost) {
            host.log("This Kiosk Satellite has no native screensavers, so the house's screensaver is not offered.");
        }
    }
}
