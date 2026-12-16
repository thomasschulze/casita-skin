// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

/** ARGB color arithmetic. */
public final class Colors {
    private Colors() {}

    /** Mixes {@code from} toward {@code to} by {@code amount}, 0 to 1, channel by channel. */
    public static int mix(int from, int to, float amount) {
        float t = amount < 0 ? 0 : amount > 1 ? 1 : amount;
        int a = Math.round(((from >>> 24) & 0xFF) + (((to >>> 24) & 0xFF) - ((from >>> 24) & 0xFF)) * t);
        int r = Math.round(((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * t);
        int g = Math.round(((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * t);
        int b = Math.round((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /** The color with its alpha multiplied by {@code opacity}, 0 to 1. */
    public static int fade(int argb, float opacity) {
        float t = opacity < 0 ? 0 : opacity > 1 ? 1 : opacity;
        int alpha = Math.round(((argb >>> 24) & 0xFF) * t);
        return (alpha << 24) | (argb & 0xFFFFFF);
    }
}
