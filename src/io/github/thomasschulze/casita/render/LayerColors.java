// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * The colors the rectangles of a {@link PixelLayers} sprite take in a light. By day and by night the light tints each
 * palette color as a whole. A low sun also lays its gold across the sprite ({@link PropLight#across}), from the side toward
 * it to the far one: a small rectangle takes the one color of its middle, a large one a blend, so no rectangle's edge
 * shows in the gold and none is painted twice. Those beside the screen's {@link Edges} are left out. Immutable.
 */
final class LayerColors {
    /** From how much of the way across the sprite a rectangle is a blend; the flat color of a smaller one is a few steps off at its ends. */
    private static final float BLENDS_FROM = 0.18f;
    /** The least difference in brightness, 0 to 1, between a color's two ends for which it is worth a blend. */
    private static final float LEAST_SEEN = 0.02f;
    /** The places across the sprite a blend is given its colors at. */
    private static final float[] SHARES = {0, 0.125f, 0.25f, 0.375f, 0.5f, 0.625f, 0.75f, 0.875f, 1};
    private static final float[] SQUARE_CORNERS = new float[4];

    /** Each palette color as the light tints it. */
    private final int[] lit;
    /** Each palette color at the {@link #SHARES}, or null where no low sun gilds. */
    private final int[][] across;
    /** Which palette colors differ enough from side to side to show it: the darkest hardly take any light. */
    private final boolean[] blends;
    /** The sprite's middle, in cells of its canvas, and how much of the way across a cell to the right and one down go toward the light. */
    private final float middleX, middleY, perColumn, perRow;
    private final Edges edges;

    private LayerColors(int[] lit, int[][] across, boolean[] blends, float middleX, float middleY, float perColumn, float perRow, Edges edges) {
        this.lit = lit;
        this.across = across;
        this.blends = blends;
        this.middleX = middleX;
        this.middleY = middleY;
        this.perColumn = perColumn;
        this.perRow = perRow;
        this.edges = edges;
    }

    /** {@code palette}, from index 1, in {@code light}, which crosses a sprite that reaches {@code halfX}, {@code halfY} cells from {@code middleX}, {@code middleY}. */
    static LayerColors of(int[] palette, PropLight light, float middleX, float middleY, float halfX, float halfY) {
        int[] lit = new int[palette.length];
        int[][] across = light.gilds() ? new int[palette.length][SHARES.length] : null;
        boolean[] blends = new boolean[palette.length];
        for (int i = 1; i < palette.length; i++) {
            lit[i] = light.lit(palette[i]);
            if (across == null) continue;
            for (int k = 0; k < SHARES.length; k++) across[i][k] = light.across(palette[i], SHARES[k]);
            blends[i] = Math.abs(Colors.luminance(across[i][0]) - Colors.luminance(across[i][SHARES.length - 1])) > LEAST_SEEN;
        }
        return new LayerColors(lit, across, blends, middleX, middleY, light.towardX() / halfX / 2, light.towardY() / halfY / 2, Edges.NONE);
    }

    /** The same on a screen with these {@code edges}. */
    LayerColors within(Edges edges) { return new LayerColors(lit, across, blends, middleX, middleY, perColumn, perRow, edges); }

    /** The same colors, laid as {@link #of} does across a sprite of that middle and reach: {@code light} is the one they were worked out in, or that one turned. */
    LayerColors laid(PropLight light, float middleX, float middleY, float halfX, float halfY) {
        return new LayerColors(lit, across, blends, middleX, middleY, light.towardX() / halfX / 2, light.towardY() / halfY / 2, edges);
    }

    /** The same for a part of the sprite whose own canvas lies {@code columns} to the right of the sprite's. */
    LayerColors forPartAt(float columns) { return new LayerColors(lit, across, blends, middleX - columns, middleY, perColumn, perRow, edges); }

    /** The same for a sprite painted turned by {@code degrees} counterclockwise about the place its cells are counted from: the light is laid across it as across the upright one. */
    LayerColors turned(float degrees) {
        double turn = Math.toRadians(degrees);
        float cos = (float) Math.cos(turn), sin = (float) Math.sin(turn);
        return new LayerColors(lit, across, blends, middleX * cos + middleY * sin, middleY * cos - middleX * sin, perColumn * cos + perRow * sin, perRow * cos - perColumn * sin, edges);
    }

    /**
     * Paints a rectangle in the palette's color {@code index}, its sides given in cells of a canvas whose top left corner is
     * at {@code x}, {@code y}, each cell {@code cell} wide.
     */
    void fill(Painter painter, int index, float left, float top, float right, float bottom, float x, float y, float cell) {
        float x0 = x + left * cell, y0 = y + top * cell, x1 = x + right * cell, y1 = y + bottom * cell;
        if (edges.hide(x0, x1)) return;
        if (!blends[index] || (right - left) * Math.abs(perColumn) + (bottom - top) * Math.abs(perRow) < BLENDS_FROM) {
            painter.fillRoundRect(x0, y0, x1, y1, 0, across != null ? at(index, (left + right) / 2, (top + bottom) / 2) : lit[index]);
            return;
        }
        // Half the way across, from the middle to the point nearest the light, along the light.
        float squared = perColumn * perColumn + perRow * perRow, dx = perColumn / squared / 2, dy = perRow / squared / 2;
        painter.fillRoundedPolygonGradient(new float[] {x0, y0, x1, y0, x1, y1, x0, y1}, SQUARE_CORNERS,
                x + (middleX + dx) * cell, y + (middleY + dy) * cell, x + (middleX - dx) * cell, y + (middleY - dy) * cell, across[index], SHARES);
    }

    /** How far across the light a place on the canvas lies, 0 at the point nearest it. */
    float shareAt(float column, float row) { return Easing.clamp01(0.5f - (column - middleX) * perColumn - (row - middleY) * perRow); }

    /** What a blend in the color {@code index} shows at a place on the canvas. */
    private int at(int index, float column, float row) {
        float place = shareAt(column, row) * (SHARES.length - 1);
        int before = Math.min((int) place, SHARES.length - 2);
        return Colors.mix(across[index][before], across[index][before + 1], place - before);
    }
}
