// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.screensaver;

import me.jxl.kiosk.plugins.OverlayFactory;
import me.jxl.kiosk.plugins.PluginHost;

/**
 * Offers the sleeping house as a screensaver mode. KS lists it as "Schlafendes Häuschen (Häuschen)", owns when it
 * shows and removes it when the plugin stops. Throughout, Nap names what the house does and Night what is drawn.
 */
public final class NapScreensaver {
    /** The renderer's key. KS stores the mode as plugin:haeuschen-voice-skin:haeuschen, so it stays. */
    static final String KEY = "haeuschen";
    static final String TITLE = "Schlafendes Häuschen";

    private NapScreensaver() {}

    /**
     * Publishes the screensaver whose views {@code factory} builds. Kiosk Satellite versions without native screensavers only
     * hear about it in the plugin's log; the voice skin works there all the same.
     */
    public static void publish(PluginHost host, OverlayFactory factory) {
        try {
            host.publishScreensaverView(KEY, TITLE, factory);
        } catch (UnsupportedOperationException | LinkageError olderHost) {
            host.log("This Kiosk Satellite has no native screensavers, so the sleeping house screensaver is not offered.");
        }
    }
}
