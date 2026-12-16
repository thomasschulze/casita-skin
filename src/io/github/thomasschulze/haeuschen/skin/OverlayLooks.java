// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.skin;

import me.jxl.kiosk.plugins.OverlayFactory;
import me.jxl.kiosk.plugins.OverlaySpec;

/** Where each {@link Look} sits on screen and how its view is built. Keeps the session free of Android views. */
public interface OverlayLooks {
    OverlaySpec spec(Look look);
    OverlayFactory factory(Look look);
}
