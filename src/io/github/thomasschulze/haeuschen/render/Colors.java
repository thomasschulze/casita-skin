// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import io.github.thomasschulze.haeuschen.animation.Easing;

/** ARGB color arithmetic. */
public final class Colors {
    private Colors() {}

    /** Mixes {@code from} toward {@code to} by {@code amount}, 0 to 1, channel by channel. */
    public static int mix(int from, int to, float amount) {
        float t = Easing.clamp01(amount);
        int argb = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int a = (from >>> shift) & 0xFF, b = (to >>> shift) & 0xFF;
            argb |= Math.round(a + (b - a) * t) << shift;
        }
        return argb;
    }

    /** The color with its alpha multiplied by {@code opacity}, 0 to 1. */
    public static int fade(int argb, float opacity) {
        int alpha = Math.round(((argb >>> 24) & 0xFF) * Easing.clamp01(opacity));
        return (alpha << 24) | (argb & 0xFFFFFF);
    }
}
