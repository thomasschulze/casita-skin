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
    /** How it thins out from the side in, how it thickens downward, and the corners it lies thicker in: where, as shares of the screen, and how far. */
    private static final float[] INWARD = {0, 0.4f, 1}, DOWNWARD = {0, 0.6f, 1}, CORNERS = {0, 0, 0.3f, 1, 0, 0.26f, 0, 1, 0.42f, 1, 1, 0.42f};
    private static final float[] SHARP = new float[4];

    private final GlassDrops drops = new GlassDrops();
    private final float[] box = new float[8];
    private final int[] thins = new int[3];

    /** Draws it on {@code screen}, {@code seconds} into the show, {@code mist} of all there can be, clear of the face of the house that {@code fit} places. */
    void draw(Painter painter, Screen screen, FigureFit fit, float seconds, float mist, SteppedSky sky, WaterLook look) {
        CloudLight clouds = sky.cloudLight();
        float lies = Easing.smooth(mist);
        int color = Colors.mix(clouds.fog(1), 0xFFFFFFFF, 0.35f * clouds.daylight());
        side(painter, screen, 0, WIDE * screen.side * (1 + 0.08f * Easing.wave(seconds, 17)), color, 0.5f * lies);
        side(painter, screen, screen.width, -WIDE * screen.side * (1 + 0.08f * Easing.wave(seconds, 21)), color, 0.5f * lies);
        thins[0] = Colors.fade(color, 0);
        thins[1] = Colors.fade(color, 0.18f * lies);
        thins[2] = Colors.fade(color, 0.45f * lies);
        painter.fillVerticalGradient(0, screen.height - HIGH * screen.side, screen.width, screen.height, thins, DOWNWARD);
        for (int k = 0; k < CORNERS.length; k += 3) {
            float breath = 1 + 0.07f * Easing.wave(seconds + 7 * k, 13 + k);
            painter.fillGlow(CORNERS[k] * screen.width, CORNERS[k + 1] * screen.height, CORNERS[k + 2] * screen.side * breath, Colors.fade(color, 0.5f * lies));
        }
        drops.drawInMist(painter, screen, fit, seconds, lies, look, Colors.mix(sky.sky().colorAt(0.6f), 0xFF3C5878, 0.25f * clouds.daylight() + 0.1f));
    }

    /** A strip along the side at {@code edge}, reaching {@code deep} into the screen. */
    private void side(Painter painter, Screen screen, float edge, float deep, int color, float strength) {
        box[0] = box[6] = edge;
        box[2] = box[4] = edge + deep;
        box[5] = box[7] = screen.height;
        thins[0] = Colors.fade(color, strength);
        thins[1] = Colors.fade(color, 0.45f * strength);
        thins[2] = Colors.fade(color, 0);
        painter.fillRoundedPolygonGradient(box, SHARP, edge, 0, edge + deep, 0, thins, INWARD);
    }
}
