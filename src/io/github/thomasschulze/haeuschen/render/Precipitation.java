// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import io.github.thomasschulze.haeuschen.animation.Easing;
import java.util.Random;

/**
 * What falls from the sky: rain streaks, snowflakes drifting from side to side and hailstones. Each falls from above
 * the top to below the bottom and comes round again, worked out from the clock alone. Every fourth falls in front of
 * the house, the rest behind it, so the house stays easy to see. The same pattern every time for a seed. Immutable.
 */
final class Precipitation {
    static final int MAX = 160;
    /** Of every this many, one falls in front of the house. */
    static final int FRONT_EVERY = 4;
    /** How fast each kind falls, in screen heights a second. */
    private static final float RAIN_SPEED = 1.3f, SNOW_SPEED = 0.075f, HAIL_SPEED = 1.7f;
    /** Rain falls slanting a little to the left: this far sideways for every step down. */
    private static final float RAIN_SLANT = 0.22f;

    /** Where each starts as shares of the screen, how fast it falls relative to the rest, its size and its sway's phase. */
    private final float[] x = new float[MAX], y = new float[MAX], pace = new float[MAX], size = new float[MAX], phase = new float[MAX];

    Precipitation(long seed) {
        Random random = new Random(seed);
        for (int i = 0; i < MAX; i++) {
            x[i] = random.nextFloat();
            y[i] = random.nextFloat();
            pace[i] = 0.8f + 0.4f * random.nextFloat();
            size[i] = random.nextFloat();
            phase[i] = random.nextFloat();
        }
    }

    /** Whether the {@code i}th falls in front of the house. */
    static boolean inFront(int i) { return i % FRONT_EVERY == 0; }

    /** {@code count} rain streaks; {@code heavy} rain falls longer and thicker. Only those in front, or only those behind. */
    void drawRain(Painter painter, float width, float height, float seconds, int count, boolean heavy, boolean front) {
        float side = Math.min(width, height);
        float length = (heavy ? 0.065f : 0.045f) * side, stroke = Math.max(1, (heavy ? 0.0034f : 0.0026f) * side);
        for (int i = 0; i < Math.min(count, MAX); i++) {
            if (inFront(i) != front) continue;
            float fall = Easing.fraction(y[i] + seconds * RAIN_SPEED * pace[i]);
            float headY = fall * (height + length);
            float headX = Easing.fraction(x[i] - RAIN_SLANT * fall * height / width) * width;
            int color = Colors.fade(WeatherPalette.RAIN, (0.55f + 0.45f * size[i]) * (front ? 0.8f : 1));
            painter.strokeLine(headX, headY, headX + RAIN_SLANT * length, headY - length, stroke, color);
        }
    }

    /** {@code count} snowflakes; the larger ones fall in front of the house. */
    void drawSnow(Painter painter, float width, float height, float seconds, int count, boolean front) {
        float side = Math.min(width, height);
        for (int i = 0; i < Math.min(count, MAX); i++) {
            if (inFront(i) != front) continue;
            float radius = (0.003f + 0.0045f * size[i] + (front ? 0.002f : 0)) * side;
            float fall = Easing.fraction(y[i] + seconds * SNOW_SPEED * pace[i]);
            float sway = 0.025f * Easing.wave(seconds + phase[i] * 6, 4 + 3 * phase[i]);
            float cx = Easing.fraction(x[i] + sway + seconds * 0.004f) * width;
            float cy = fall * (height + 2 * radius) - radius;
            painter.fillCircle(cx, cy, radius, WeatherPalette.SNOW);
        }
    }

    /** {@code count} hailstones, falling fast and nearly straight, each with a short streak behind it. */
    void drawHail(Painter painter, float width, float height, float seconds, int count, boolean front) {
        float side = Math.min(width, height);
        for (int i = 0; i < Math.min(count, MAX); i++) {
            if (inFront(i) != front) continue;
            float radius = (0.0028f + 0.0022f * size[i]) * side;
            float fall = Easing.fraction(y[i] + seconds * HAIL_SPEED * pace[i]);
            float cx = Easing.fraction(x[i] - 0.06f * fall * height / width) * width;
            float cy = fall * (height + 2 * radius) - radius;
            painter.strokeLine(cx, cy, cx + 0.06f * 5 * radius, cy - 5 * radius, radius, Colors.fade(WeatherPalette.HAIL, 0.35f));
            painter.fillCircle(cx, cy, radius, WeatherPalette.HAIL);
        }
    }
}
