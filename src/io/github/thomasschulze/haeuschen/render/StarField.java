// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import io.github.thomasschulze.haeuschen.animation.Easing;
import java.util.Random;

/**
 * The stars and the moon of the screensaver's sky. The stars scroll slowly to the left and come round again, so no
 * star stays on one spot, and each twinkles at its own pace. The moon stays still, high on the right, clear of the
 * house's roof on landscape and portrait screens. The same sky every time. Immutable.
 */
final class StarField {
    static final int STAR_COUNT = 70;
    /** One trip across the screen, in seconds. */
    private static final float SCROLL_SECONDS = 600f;
    private static final long SEED = 20261216L;
    /** The moon's fixed place in the sky, as a share of the width and height, and its radius as a share of the shorter side. */
    static final float MOON_X = 0.84f, MOON_Y = 0.17f, MOON_RADIUS = 0.04f;

    /** x and y as shares of the screen, radius as a share of its shorter side, twinkle period in seconds and phase as a share of it. */
    private final float[] x = new float[STAR_COUNT], y = new float[STAR_COUNT], radius = new float[STAR_COUNT];
    private final float[] period = new float[STAR_COUNT], phase = new float[STAR_COUNT];

    StarField() {
        Random random = new Random(SEED);
        for (int i = 0; i < STAR_COUNT; i++) {
            x[i] = random.nextFloat();
            y[i] = random.nextFloat();
            // Mostly tiny stars, a few bright ones.
            float size = random.nextFloat();
            radius[i] = 0.0012f + 0.0028f * size * size * size;
            period[i] = 2.5f + 4f * random.nextFloat();
            phase[i] = random.nextFloat();
        }
    }

    /** Draws the stars and the moon; {@code starlight}, 0 to 1, dims them behind clouds, fog or rain. */
    void draw(Painter painter, float width, float height, float seconds, float starlight) {
        float side = Math.min(width, height);
        float scroll = seconds / SCROLL_SECONDS;
        for (int i = 0; i < STAR_COUNT; i++) {
            float twinkle = 0.5f + 0.5f * Easing.wave(seconds + phase[i] * period[i], period[i]);
            int color = Colors.fade(NightPalette.STAR, (0.3f + 0.7f * twinkle) * starlight);
            painter.fillCircle(Easing.fraction(x[i] - scroll) * width, y[i] * height, radius[i] * side, color);
        }
        drawMoon(painter, MOON_X * width, MOON_Y * height, MOON_RADIUS * side, starlight);
    }

    /**
     * A crescent: the moon, then the sky over most of it. The sky is one solid color, so the cut does not show, also
     * with the moon dimmed.
     */
    private static void drawMoon(Painter painter, float cx, float cy, float r, float starlight) {
        painter.fillCircle(cx, cy, r, Colors.fade(NightPalette.MOON, starlight));
        painter.fillCircle(cx + r * 0.45f, cy - r * 0.2f, r * 0.9f, NightPalette.SKY);
    }
}
