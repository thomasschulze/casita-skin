// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import io.github.thomasschulze.haeuschen.animation.Easing;
import java.util.Random;

/**
 * Soft clouds drifting slowly across the upper sky and coming round again, each a few overlapping puffs on a flat
 * base. The clouds are opaque, so where the puffs overlap no seams show. The same clouds every time. Immutable.
 */
final class Clouds {
    static final int MAX = 7;
    /** Each cloud's puffs: x, y and radius in units of the cloud's size, around its middle. */
    private static final float[][] PUFFS = {{-0.55f, 0.08f, 0.32f}, {-0.2f, -0.12f, 0.44f}, {0.2f, -0.2f, 0.48f}, {0.55f, 0.04f, 0.34f}};
    /** The flat base under the puffs, in the same units. */
    private static final float BASE_LEFT = -0.8f, BASE_RIGHT = 0.85f, BASE_TOP = -0.05f, BASE_BOTTOM = 0.32f;
    private static final long SEED = 20261217L;

    /** Where each cloud starts as a share of its track, its height as a share of the screen, its size and how fast it drifts. */
    private final float[] start = new float[MAX], y = new float[MAX], size = new float[MAX], laps = new float[MAX];

    Clouds() {
        Random random = new Random(SEED);
        for (int i = 0; i < MAX; i++) {
            // Spread over the track, so few clouds still cover the sky evenly.
            start[i] = (i + 0.6f * random.nextFloat()) / MAX;
            y[i] = 0.07f + 0.24f * random.nextFloat();
            size[i] = 0.075f + 0.05f * random.nextFloat();
            laps[i] = 1f / (110 + 80 * random.nextFloat());
        }
    }

    /** Draws the first {@code count} clouds, drifting {@code speed} times their own pace. */
    void draw(Painter painter, float width, float height, float seconds, int count, float speed, int color) {
        float side = Math.min(width, height);
        for (int i = 0; i < Math.min(count, MAX); i++) {
            float unit = size[i] * side, margin = unit;
            float x = Easing.fraction(start[i] + seconds * laps[i] * speed) * (width + 2 * margin) - margin;
            float cy = y[i] * height;
            for (float[] puff : PUFFS) painter.fillCircle(x + puff[0] * unit, cy + puff[1] * unit, puff[2] * unit, color);
            painter.fillRoundRect(x + BASE_LEFT * unit, cy + BASE_TOP * unit, x + BASE_RIGHT * unit, cy + BASE_BOTTOM * unit,
                    (BASE_BOTTOM - BASE_TOP) * unit / 2, color);
        }
    }
}
