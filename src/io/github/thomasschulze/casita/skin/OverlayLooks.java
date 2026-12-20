// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.skin;

import me.jxl.kiosk.plugins.OverlayFactory;
import me.jxl.kiosk.plugins.OverlaySpec;

/** Where each {@link Look} sits on screen and how its view is built. Keeps the session free of Android views. */
public interface OverlayLooks {
    /** Where {@code look} sits; {@code opaque} when its backdrop hides all that is under it, which only the full look can. */
    OverlaySpec spec(Look look, boolean opaque);
    /** Builds the view; an {@code opaque} one keeps its backdrop opaque for life, as KS draws nothing under it. */
    OverlayFactory factory(Look look, boolean opaque);
}
