// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.skin;

/** The two looks a voice skin draws, one for each Overlay mode. */
public enum Look {
    /** Covers the kiosk, like Voice Only: backdrop and the house as large as the screen allows. */
    FULL,
    /** A small card at the bottom that leaves the dashboard in view and usable. */
    DOCKED;

    /** The look for KS's {@code overlay} value, or null for {@code hidden} and anything unknown. */
    static Look forOverlay(String overlay) {
        if ("full".equals(overlay)) return FULL;
        if ("docked".equals(overlay)) return DOCKED;
        return null;
    }
}
