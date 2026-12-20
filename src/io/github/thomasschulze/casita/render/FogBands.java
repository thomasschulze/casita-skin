// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * Fog: deep, soft banks rolling slowly to either side, thickening toward the bottom of the screen until they swallow
 * the horizon. Each breathes, rising and sinking a little as it goes, and comes round again off the screen. The sun or
 * the moon glows in them, and a faint veil rolls before the house's feet and leaves its face clear. The same banks
 * every time. Keeps its colors' array from frame to frame: main thread only.
 */
final class FogBands {
    /** One bank, or one wisp of the veil: an oval glow. */
    private static final class Bank {
        /** Where its middle starts on its track, and how far down the screen it lies, or below the house's floor. */
        final float start, y;
        /** Half its length and half its depth, as shares of the screen. */
        final float length, depth;
        /** Seconds for its track, negative to the left. */
        final float lapSeconds;
        final float opacity;

        Bank(float start, float y, float length, float depth, float lapSeconds, float opacity) {
            this.start = start;
            this.y = y;
            this.length = length;
            this.depth = depth;
            this.lapSeconds = lapSeconds;
            this.opacity = opacity;
        }
    }

    /** From the farthest, high up, to the nearest, low down. */
    private static final Bank[] BANKS = {
        new Bank(0.10f, 0.50f, 0.55f, 0.08f, 260, 0.5f), new Bank(0.62f, 0.56f, 0.56f, 0.09f, -310, 0.5f),
        new Bank(0.36f, 0.68f, 0.56f, 0.11f, 210, 0.6f), new Bank(0.85f, 0.74f, 0.55f, 0.10f, -190, 0.6f),
        new Bank(0.20f, 0.88f, 0.64f, 0.13f, -150, 0.75f), new Bank(0.70f, 0.94f, 0.60f, 0.12f, 130, 0.75f)};
    /** The veil before the house. */
    private static final Bank[] VEIL = {new Bank(0.15f, 0.02f, 0.55f, 0.085f, 120, 0.55f), new Bank(0.65f, 0.05f, 0.6f, 0.10f, -140, 0.55f)};
    /** Where the fog begins, as a share of the way down the screen, and how thick it is on its way to the bottom edge. */
    private static final float TOP = 0.36f;
    private static final float[] THICKENS_AT = {0, 0.55f, 1}, THICKNESS = {0, 0.6f, 0.9f};
    /** How far a bank breathes, as a share of its depth, and floats up and down, as a share of the screen. */
    private static final float BREATH = 0.12f, FLOAT = 0.012f;

    private final int[] colors = new int[THICKENS_AT.length];

    /** Draws the banks behind the house, or only the veil in front of its feet, which stand on {@code floorY}. */
    void draw(Painter painter, float width, float height, float seconds, Layer layer, CloudLight light, float floorY) {
        if (layer == Layer.IN_FRONT) {
            for (Bank wisp : VEIL) drawBank(painter, wisp, floorY + wisp.y * height, width, height, seconds, light.fog(1));
            return;
        }
        for (int i = 0; i < colors.length; i++) colors[i] = Colors.fade(light.fog(THICKENS_AT[i]), THICKNESS[i]);
        painter.fillVerticalGradient(0, TOP * height, width, height, colors, THICKENS_AT);
        for (int i = 0; i < BANKS.length; i++) {
            drawBank(painter, BANKS[i], BANKS[i].y * height, width, height, seconds, light.fog(i / (BANKS.length - 1f)));
        }
        light.shineThroughFog(painter);
    }

    private static void drawBank(Painter painter, Bank bank, float y, float width, float height, float seconds, int color) {
        float half = bank.length * width, breath = 1 + BREATH * Easing.wave(seconds + 40 * bank.start, 17 + 9 * bank.length);
        painter.save();
        painter.translate(Easing.fraction(bank.start + seconds / bank.lapSeconds) * (width + 2 * half) - half,
                y + FLOAT * height * Easing.wave(seconds, 29 + 10 * bank.start));
        painter.scale(half, bank.depth * height * breath);
        painter.fillGlow(0, 0, 1, Colors.fade(color, bank.opacity));
        painter.restore();
    }
}
