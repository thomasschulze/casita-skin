// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/**
 * When lightning strikes in a storm, read off the screensaver's clock: a strike every 4 to 12 seconds, 8 on average, each a bright
 * flash with a fainter flicker after it. The house flinches at it and the sky lights up with it, so both ask here.
 */
public final class Lightning {
    static final float SLOT_SECONDS = 8f;
    static final float JITTER_SECONDS = 4f;
    /** How long a strike lights the sky, flicker included. */
    static final float FLASH_SECONDS = 0.5f;
    private static final int SALT = 7;

    private Lightning() {}

    /** How bright the lightning is at {@code seconds}, 0 (none) to 1. */
    public static float flashAt(float seconds) {
        float since = sinceStrikeAt(seconds);
        if (since < 0 || since >= FLASH_SECONDS) return 0;
        float first = pulse(since, 0, 0.12f), flicker = 0.65f * pulse(since, 0.2f, 0.25f);
        return Math.max(first, flicker);
    }

    /** Which strike the time belongs to, so each strike can draw a bolt of its own. */
    public static int strikeAt(float seconds) {
        return Beats.slotAt(seconds, SLOT_SECONDS);
    }

    /** Seconds since the latest strike in this slot, or negative while it is still to come. */
    static float sinceStrikeAt(float seconds) {
        return Beats.sinceBeat(seconds, SLOT_SECONDS, JITTER_SECONDS, SALT);
    }

    private static float pulse(float t, float from, float length) {
        return t < from || t > from + length ? 0 : Easing.bump((t - from) / length);
    }
}
