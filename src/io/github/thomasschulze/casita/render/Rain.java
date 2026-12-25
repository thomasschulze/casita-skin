// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;

/**
 * Rain in three depths: a dense, pale veil of fine rain far off, drops between, and a few long soft ones near, before the
 * house. Each drop tapers toward its ends and leans the way it falls; gusts lean them all a little further and let go
 * again. Heavy rain comes in sheets that sweep across. Worked out from the clock alone. Main thread only.
 */
final class Rain {
    /** A drop's length and width as shares of the screen's shorter side, its pace next to the rain's and how strong it shows. */
    private static final float LENGTH = 0.066f, WIDTH = 0.0034f, STRENGTH = 0.62f;
    private static final float NEAR_LENGTH = 0.15f, NEAR_WIDTH = 0.0068f, NEAR_PACE = 1.5f, NEAR_STRENGTH = 0.42f;
    /** A near drop's heavy head: this much of its length. */
    private static final float HEAD_SHARE = 0.42f;

    private final RainSheets sheets = new RainSheets();
    private final RainVeil veil = new RainVeil();
    private final LeaningFall falls = new LeaningFall(Salt.RAIN_FALLS);

    /** Of {@code rainfall} in the colors of {@code tint}, what falls on {@code layer}'s side of the house. */
    void draw(Painter painter, Screen screen, float seconds, Rainfall rainfall, Layer layer, WeatherTint tint) {
        float side = screen.side;
        falls.enter(painter, screen, seconds, rainfall.lean, rainfall.gust);
        if (layer == Layer.IN_FRONT) {
            for (int i = 0; i < rainfall.near; i++) drawNearDrop(painter, side, seconds, rainfall, layer.numbered(i), tint);
        } else {
            if (rainfall.sheets > 0.5f) sheets.draw(painter, screen, seconds, rainfall, tint.rainSheet, falls);
            veil.draw(painter, rainfall, tint.rain, falls);
            for (int i = 0; i < rainfall.drops; i++) drawDrop(painter, side, seconds, rainfall, layer.numbered(i), tint);
        }
        painter.restore();
    }

    private void drawDrop(Painter painter, float side, double seconds, Rainfall rainfall, int i, WeatherTint tint) {
        float size = Easing.noise(i, Salt.RAIN_SIZE), scale = scale(size, rainfall, side);
        float length = LENGTH * scale, half = Math.max(1, WIDTH * scale) / 2;
        falls.place(i, rainfall.speed, length);
        float x = falls.footX(), y = falls.footY();
        painter.fillOval(x - half, y - length, x + half, y, Colors.fade(colorAt(tint), STRENGTH * strengthAt(size, seconds, rainfall)));
    }

    private void drawNearDrop(Painter painter, float side, double seconds, Rainfall rainfall, int i, WeatherTint tint) {
        float size = Easing.noise(i, Salt.RAIN_SIZE), scale = scale(size, rainfall, side);
        float length = NEAR_LENGTH * scale, half = NEAR_WIDTH * scale / 2;
        falls.place(i, rainfall.speed * NEAR_PACE, length);
        float x = falls.footX(), y = falls.footY(), strength = NEAR_STRENGTH * strengthAt(size, seconds, rainfall);
        int shown = colorAt(tint);
        painter.fillOval(x - 0.7f * half, y - length, x + 0.7f * half, y, Colors.fade(shown, strength));
        painter.fillOval(x - half, y - HEAD_SHARE * length, x + half, y + 0.4f * half, Colors.fade(shown, 0.8f * strength));
    }

    /** How large a drop of {@code size}, 0 to 1, falls in {@code rainfall} on a screen whose shorter side is {@code side}. */
    private static float scale(float size, Rainfall rainfall, float side) { return (0.75f + 0.5f * size) * rainfall.weight * side; }

    /** The color of the drop last placed: the rain's high up, toward the horizon ever more the bluer one it has low down. */
    private int colorAt(WeatherTint tint) { return Colors.mix(tint.rain, tint.rain & 0xFF000000 | tint.rainLow & 0xFFFFFF, 0.75f * Easing.smooth(1.6f * falls.down() - 0.6f)); }

    /** How strong the drop last placed shows, the larger the stronger, and stronger in a sheet of rain. */
    private float strengthAt(float size, double seconds, Rainfall rainfall) {
        return (0.6f + 0.8f * size) * RainSheets.densityAt(falls.across(), seconds, rainfall.sheets);
    }
}
