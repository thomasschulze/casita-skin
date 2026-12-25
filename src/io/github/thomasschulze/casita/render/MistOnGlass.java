// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * The mist that fog leaves on the glass of the screen, before all else: it lies along the left, the right and the lower edge
 * and thicker in the corners, breathes slowly and leaves the middle clear. {@link GlassDrops} wipe their way through it.
 * Main thread only.
 */
final class MistOnGlass {
    /** How deep it reaches in from the sides and from below, as shares of the shorter side. */
    static final float WIDE = 0.21f, HIGH = 0.15f;
    /** How it thins out from the left side in, how it thickens toward the right and the lower one, and the corners it lies thicker in: where, as shares of the screen, and how far. */
    private static final float[] THINNING = {0, 0.4f, 1}, THICKENING = {0, 0.6f, 1}, CORNERS = {0, 0, 0.3f, 1, 0, 0.26f, 0, 1, 0.42f, 1, 1, 0.42f};

    private final GlassDrops drops = new GlassDrops();
    private final int[] thins = new int[3];

    /** Draws it on {@code screen}, {@code seconds} into the show, {@code mist} of all there can be, clear of the face of the house that {@code fit} places. */
    void draw(Painter painter, Screen screen, FigureFit fit, float seconds, float mist, SteppedSky sky, WaterLook look) {
        CloudLight clouds = sky.cloudLight();
        float lies = Easing.smooth(mist);
        int color = Colors.mix(clouds.fog(1), 0xFFFFFFFF, 0.35f * clouds.daylight());
        // Both sides lie as boxes on a screen turned on its side, which costs less than two outlines.
        painter.save();
        painter.translate(0, screen.height);
        painter.rotate(-90);
        thins(color, 0.5f * lies, 0.225f * lies, 0);
        painter.fillVerticalGradient(0, 0, screen.height, WIDE * screen.side * (1 + 0.08f * Easing.wave(seconds, 17)), thins, THINNING);
        thins(color, 0, 0.225f * lies, 0.5f * lies);
        painter.fillVerticalGradient(0, screen.width - WIDE * screen.side * (1 + 0.08f * Easing.wave(seconds, 21)), screen.height, screen.width, thins, THICKENING);
        painter.restore();
        thins(color, 0, 0.18f * lies, 0.45f * lies);
        painter.fillVerticalGradient(0, screen.height - HIGH * screen.side, screen.width, screen.height, thins, THICKENING);
        for (int k = 0; k < CORNERS.length; k += 3) {
            float breath = 1 + 0.07f * Easing.wave(seconds + 7 * k, 13 + k);
            painter.fillGlow(CORNERS[k] * screen.width, CORNERS[k + 1] * screen.height, CORNERS[k + 2] * screen.side * breath, Colors.fade(color, 0.5f * lies));
        }
        drops.drawInMist(painter, screen, fit, seconds, lies, look, Colors.mix(sky.sky().colorAt(0.6f), 0xFF3C5878, 0.25f * clouds.daylight() + 0.1f));
    }

    /** Takes that much of {@code color} for the three stops of the next strip. */
    private void thins(int color, float first, float middle, float last) {
        thins[0] = Colors.fade(color, first);
        thins[1] = Colors.fade(color, middle);
        thins[2] = Colors.fade(color, last);
    }
}
