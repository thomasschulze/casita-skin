// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.render;

import io.github.thomasschulze.nabucasa.animation.Easing;
import java.util.Random;

/**
 * Fog: wide, translucent bands drifting slowly sideways over the lower half of the sky. The lowest drifts in front
 * of the house, faint enough to keep it easy to see. The same bands every time. Immutable.
 */
final class FogBands {
    static final int BANDS = 7;
    /** Each band is this many pills, each thinner than the last, so it is thickest in the middle and soft at its edges. */
    static final int PILLS = 3;
    private static final long SEED = 20261218L;
    private static final float OPACITY = 0.09f, FRONT_OPACITY = 0.05f;

    /** Each band's start on its track, height, thickness and length as shares of the screen, and its pace. */
    private final float[] start = new float[BANDS], y = new float[BANDS], thickness = new float[BANDS], length = new float[BANDS], laps = new float[BANDS];

    FogBands() {
        Random random = new Random(SEED);
        for (int i = 0; i < BANDS; i++) {
            start[i] = random.nextFloat();
            // From the middle of the sky down to the bottom; the first is the lowest.
            y[i] = 0.9f - 0.5f * i / (BANDS - 1) + 0.04f * random.nextFloat();
            thickness[i] = 0.09f + 0.06f * random.nextFloat();
            length[i] = 1.0f + 0.6f * random.nextFloat();
            laps[i] = (i % 2 == 0 ? 1 : -1) / (140 + 60 * random.nextFloat());
        }
    }

    /** The bands in {@code fogColor} behind the house, or only the lowest one, in front of it. */
    void draw(Painter painter, float width, float height, float seconds, Layer layer, int fogColor) {
        boolean front = layer == Layer.IN_FRONT;
        for (int i = front ? 0 : 1; i < (front ? 1 : BANDS); i++) {
            float bandWidth = length[i] * width, half = thickness[i] * height / 2;
            float left = Easing.fraction(start[i] + seconds * laps[i]) * (width + bandWidth) - bandWidth;
            float cy = y[i] * height;
            int color = Colors.fade(fogColor, front ? FRONT_OPACITY : OPACITY);
            for (int pill = 0; pill < PILLS; pill++) {
                float shrink = pill / (float) PILLS, h = half * (1 - shrink), inset = bandWidth * 0.12f * shrink;
                painter.fillRoundRect(left + inset, cy - h, left + bandWidth - inset, cy + h, h, color);
            }
        }
    }
}
