// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * The tones of one material as pixel art shades it: a ramp of five from a deep shade, shifted toward indigo, through the
 * material's own color to a highlight shifted warm, and a dark edge, the color mixed far toward a deeper indigo. Where
 * one tone gives way to the next, a checkerboard dithers between them, the same cells on every frame. The house's pixel
 * sprite and the disguise share it. Reused from frame to frame on the main thread.
 */
final class PixelRamp {
    /** How many tones the ramp has, and which of them is the material's own color. */
    static final int TONES = 5, OWN_TONE = 2;
    private static final int[] TOWARD = {0xFF2A1450, 0xFF2A1450, 0, 0xFFFFFFFF, 0xFFFFEFC8};
    private static final float[] MIXES = {0.66f, 0.36f, 0, 0.3f, 0.66f};
    private static final int EDGE_TOWARD = 0xFF180A2C;
    private static final float EDGE_MIX = 0.78f;

    private final int[] tones = new int[TONES];
    private int edge;

    /** Sets the ramp to that of {@code material}, as the light has lit it. */
    PixelRamp of(int material) {
        for (int i = 0; i < TONES; i++) tones[i] = Colors.mix(material, TOWARD[i], MIXES[i]);
        edge = Colors.mix(material, EDGE_TOWARD, EDGE_MIX);
        return this;
    }

    /** The tone {@code step} up the ramp, held within it. */
    int tone(int step) { return tones[Math.max(0, Math.min(TONES - 1, step))]; }

    /** The edge's color. */
    int edge() { return edge; }

    /**
     * The step on a ramp at {@code level}, the cell at {@code row}, {@code column}: the level's whole tone, or the next,
     * past its middle; within {@code dither} of the middle, the next on every other cell, as on a checkerboard.
     */
    static int step(float level, float dither, int row, int column) {
        int step = (int) Math.floor(level);
        float within = level - step;
        if (within > 0.5f + dither || within > 0.5f - dither && Math.floorMod(row + column, 2) == 0) step++;
        return step;
    }
}
