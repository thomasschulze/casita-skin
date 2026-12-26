// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * The scene's light across a pixel sprite whose shading is drawn in: a few flat bands of whole cells, square to the light,
 * from a lighter one toward it to a dimmer one away from it, with a low sun's gold in them ({@link Gilding}). They lie
 * where the sprite is and not on its parts, so nothing it is put together from shows a step, and stay as its parts move.
 * Reused from frame to frame on the main thread.
 */
final class LightBands {
    /** How far across each band but the last ends, and how far across the place lies whose color it shows: three for a small sprite and seven for a large one, whose few wide bands would show as stripes. */
    private static final float[] FEW_ENDS = {0.36f, 0.62f}, FEW_SHARES = {0.17f, 0.42f, 0.8f};
    private static final float[] MANY_ENDS = {0.16f, 0.27f, 0.38f, 0.49f, 0.6f, 0.75f}, MANY_SHARES = {0.1f, 0.215f, 0.325f, 0.435f, 0.545f, 0.675f, 0.85f};

    private final int[] palette;
    private final boolean atAnyHour;
    private final float[] ends;
    private final float[] shares;
    /** Each band's color of each palette entry. */
    private final int[][] tones;
    /** The light the tones are worked out for. */
    private PropLight toned;
    /** The colors of the cells being painted. */
    private int[] colors = new int[0];
    private float middleX;
    private float middleY;
    /** How much of the way across a cell to the right and one down go toward the light. */
    private float perColumn;
    private float perRow;

    private LightBands(int[] palette, boolean atAnyHour, float[] ends, float[] shares) {
        this.palette = palette;
        this.atAnyHour = atAnyHour;
        this.ends = ends;
        this.shares = shares;
        tones = new int[shares.length][palette.length];
    }

    /** Three bands of the colors of {@code palette}, from index 1, which a soft light shades by day and by night too. */
    static LightBands atAnyHour(int[] palette) { return new LightBands(palette, true, FEW_ENDS, FEW_SHARES); }

    /** Seven bands of them, all alike but under a low sun. */
    static LightBands underALowSun(int[] palette) { return new LightBands(palette, false, MANY_ENDS, MANY_SHARES); }

    /** Lays the bands in {@code light} across a sprite that reaches {@code halfX}, {@code halfY} cells from {@code middleX}, {@code middleY} on its canvas. */
    void lay(PropLight light, float middleX, float middleY, float halfX, float halfY) {
        if (light != toned) {
            toned = light;
            for (int band = 0; band < shares.length; band++) {
                for (int i = 1; i < palette.length; i++) tones[band][i] = atAnyHour ? light.shaded(palette[i], shares[band]) : light.across(palette[i], shares[band]);
            }
        }
        this.middleX = middleX;
        this.middleY = middleY;
        perColumn = light.towardX() / halfX / 2;
        perRow = light.towardY() / halfY / 2;
    }

    /**
     * Paints {@code cells}, color indices row after row, 0 for none, {@code columns} by {@code rows} of them, the first one
     * in the canvas's column {@code left} and row {@code top}, the canvas's corner at {@code x}, {@code y}, each cell
     * {@code cell} wide.
     */
    void paint(Painter painter, int[] cells, int columns, int rows, int left, int top, float x, float y, float cell) {
        if (colors.length < columns * rows) colors = new int[columns * rows];
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                int index = cells[row * columns + column];
                colors[row * columns + column] = index == 0 ? 0 : tones[bandAt(left + column + 0.5f, top + row + 0.5f)][index];
            }
        }
        PixelRuns.fill(painter, cells, colors, columns, rows, x + left * cell, y + top * cell, cell, Edges.NONE);
    }

    private int bandAt(float column, float row) {
        float share = 0.5f - (column - middleX) * perColumn - (row - middleY) * perRow;
        int band = 0;
        while (band < ends.length && share > ends[band]) band++;
        return band;
    }
}
