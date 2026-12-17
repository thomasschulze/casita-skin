// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.render;

import io.github.thomasschulze.nabucasa.animation.Easing;
import java.util.Random;

/** Wind: thin, wavy streaks that blow across the sky from left to right, fading in and out. Immutable. */
final class WindStreaks {
    static final int STREAKS = 6;
    static final int PIECES = 6;
    private static final long SEED = 20261219L;
    /** How fast a streak crosses, in screen widths a second. */
    private static final float SPEED = 0.22f;

    private final float[] start = new float[STREAKS], y = new float[STREAKS], length = new float[STREAKS], pace = new float[STREAKS];

    WindStreaks() {
        Random random = new Random(SEED);
        for (int i = 0; i < STREAKS; i++) {
            start[i] = random.nextFloat();
            y[i] = 0.1f + 0.5f * (i + random.nextFloat()) / STREAKS;
            length[i] = 0.12f + 0.08f * random.nextFloat();
            pace[i] = 0.8f + 0.4f * random.nextFloat();
        }
    }

    /** Draws the streaks in {@code windColor}. */
    void draw(Painter painter, float width, float height, float seconds, int windColor) {
        float side = Math.min(width, height), stroke = Math.max(1, 0.004f * side), wave = 0.012f * side;
        for (int i = 0; i < STREAKS; i++) {
            // Each crosses from just off the left to just off the right, then comes round again.
            float trip = Easing.fraction(start[i] + seconds * SPEED * pace[i] / (1 + length[i]));
            float left = (trip * (1 + length[i]) - length[i]) * width, run = length[i] * width;
            int color = Colors.fade(windColor, 0.55f * Easing.bump(trip));
            float px = left, py = y[i] * height;
            for (int k = 1; k <= PIECES; k++) {
                float nx = left + run * k / PIECES;
                float ny = y[i] * height + wave * Easing.wave(k / (float) PIECES + trip * 3, 1);
                painter.strokeLine(px, py, nx, ny, stroke, color);
                px = nx;
                py = ny;
            }
        }
    }
}
