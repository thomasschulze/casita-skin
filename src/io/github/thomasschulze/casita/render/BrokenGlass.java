// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.CarCrash;

/**
 * The glass that bursts out of the sports car's windscreen: square pieces in Pixelguy's cells that fly up and ahead, fall
 * and are gone at the floor, the fastest just above it. Each keeps to a parabola of its own that follows from the time alone. One fill for each.
 */
final class BrokenGlass {
    /** How long after the crash any of it shows, in milliseconds. */
    private static final long LASTS_MS = 900;
    private static final int PIECES = 18;
    /** The smallest piece, in cells, and how many sizes there are. */
    private static final int SMALLEST = 3, SIZES = 3;
    /** Where they leave the windscreen: cells ahead of the car's middle, how many places there are, how far apart, and how high. */
    private static final int AHEAD = 20, PLACES = 6, APART = 3, UP = 50;
    /** The least speed ahead and up, and from one piece to the next faster one, in cells a second. */
    private static final int LEAST_AHEAD = -30, MORE_AHEAD = 14, LEAST_UP = 90, MORE_UP = 17;
    /** What pulls them down, in cells a second squared: the gravity of Pixelguy's jumps. */
    private static final float GRAVITY = 957;

    private BrokenGlass() {}

    /** Whether any of the glass that burst in {@code crash} may still be in the air. */
    static boolean flies(CarCrash crash) { return crash.hasGlass() && crash.glassMillis() <= LASTS_MS; }

    /** Draws what is still in the air of the glass that burst in {@code crash}, beside the house that {@code fit} places. */
    static void draw(Painter painter, CarCrash crash, FigureFit fit, PropLight light) {
        if (!flies(crash)) return;
        float cell = PixelguyGrid.cell(fit), floor = PixelguyGrid.floor(fit), seconds = crash.glassMillis() / 1000f;
        int from = PixelguyGrid.column(fit, crash.glassX());
        int[] tones = new int[SportsCarFrames.GLASS.length];
        for (int i = 0; i < tones.length; i++) tones[i] = light.gildedWhole(light.lit(SportsCarFrames.PALETTE[SportsCarFrames.GLASS[i]]));
        for (int i = 0; i < PIECES; i++) {
            // Two orders that mix the fast and the slow ones, each number once.
            float ahead = LEAST_AHEAD + MORE_AHEAD * (i * 7 % PIECES), up = LEAST_UP + MORE_UP * (i * 5 % PIECES);
            float height = UP + up * seconds - GRAVITY / 2 * seconds * seconds;
            if (height < 0) continue;
            int size = SMALLEST + i % SIZES, column = from + Math.round(AHEAD + APART * (i % PLACES) + ahead * seconds), row = Math.round(height);
            painter.fillRoundRect(column * cell, floor - (row + size) * cell, (column + size) * cell, floor - row * cell, 0, tones[i % tones.length]);
        }
    }
}
