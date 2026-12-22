// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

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

    /** {@code a} lit by {@code b}: each color channel the product of the two, as a fraction of full; {@code a}'s alpha. */
    static int multiply(int a, int b) {
        int argb = a & 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            argb |= Math.round(((a >>> shift) & 0xFF) * ((b >>> shift) & 0xFF) / 255f) << shift;
        }
        return argb;
    }

    /** {@code argb} made as bright as it goes without changing its hue: its brightest channel full. Black stays black. */
    static int normalized(int argb) {
        int brightest = Math.max((argb >>> 16) & 0xFF, Math.max((argb >>> 8) & 0xFF, argb & 0xFF));
        return brightest == 0 ? argb : scaled(argb, 255f / brightest);
    }

    /** {@code argb} with each color channel times {@code factor}, full at most; its alpha. */
    static int scaled(int argb, float factor) { return scaled(argb, factor, factor, factor); }

    /** {@code argb} with its red, green and blue times {@code red}, {@code green} and {@code blue}, full at most; its alpha. */
    static int scaled(int argb, float red, float green, float blue) {
        int scaled = argb & 0xFF000000;
        scaled |= Math.min(255, Math.round(((argb >>> 16) & 0xFF) * red)) << 16;
        scaled |= Math.min(255, Math.round(((argb >>> 8) & 0xFF) * green)) << 8;
        scaled |= Math.min(255, Math.round((argb & 0xFF) * blue));
        return scaled;
    }

    /** How bright {@code argb} looks, 0 to 1, by the usual weights of its channels. */
    static float luminance(int argb) {
        return (0.299f * ((argb >>> 16) & 0xFF) + 0.587f * ((argb >>> 8) & 0xFF) + 0.114f * (argb & 0xFF)) / 255f;
    }

    /** {@code top} painted over {@code below}, as a translucent paint covers what is under it. Neither is premultiplied. */
    static int over(int below, int top) {
        float topAlpha = (top >>> 24) / 255f, belowAlpha = (below >>> 24) / 255f * (1 - topAlpha), alpha = topAlpha + belowAlpha;
        if (topAlpha <= 0) return below;
        int argb = Math.round(alpha * 255) << 24;
        for (int shift = 0; shift <= 16; shift += 8) {
            argb |= Math.round((((top >>> shift) & 0xFF) * topAlpha + ((below >>> shift) & 0xFF) * belowAlpha) / alpha) << shift;
        }
        return argb;
    }

    /** The color with its alpha multiplied by {@code opacity}, 0 to 1. */
    public static int fade(int argb, float opacity) {
        int alpha = Math.round(((argb >>> 24) & 0xFF) * Easing.clamp01(opacity));
        return (alpha << 24) | (argb & 0xFFFFFF);
    }
}
