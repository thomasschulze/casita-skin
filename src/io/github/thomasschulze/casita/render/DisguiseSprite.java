// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * The disguise as a pixel sprite, shaded as the house's pixel sprite is: its parts are sampled into a {@link PixelGrid}
 * that lies in the body, each by its number, and each cell then takes a tone of its part's material on a
 * {@link PixelRamp}, by how far the cell lies toward the light across its part, dithered between tones, a tone up
 * inside the edge that faces the light, and a dark edge one cell wide where a part meets the face or a part behind it.
 * The lenses instead mirror a landscape in bands down them, the sky, the horizon and the ground, and the glints are
 * the brightest tone. Reused from frame to frame on the main thread.
 */
final class DisguiseSprite {
    /** A cell's width in house widths: 48 across the house. */
    static final float CELL = 1f / 48;
    /** The grid: its columns on the house's middle and walls, its rows up from the floor, with room for the bend. */
    static final int COLUMNS = 60, ROWS = 41;
    static final float LEFT = -COLUMNS / 2f * CELL, TOP = CasitaGeometry.FLOOR_Y - ROWS * CELL;

    /** The parts' numbers, in the order they are drawn: each covers those before it. */
    static final int BROW_LEFT = 1, BROW_RIGHT = 2, MOUSTACHE = 3, WING_LEFT = 4, WING_RIGHT = 5, NOSE = 6, FRAME = 7,
            LENS_LEFT = 8, LENS_RIGHT = 9, LENS_GLINT = 10, NOSE_GLINT = 11;
    /**
     * Which part each part belongs to for its extent and its edge: a glint on the nose is a part of the nose, and one
     * on a lens of neither lens, as each lens has its own.
     */
    private static final int[] OWNER = {0, BROW_LEFT, BROW_RIGHT, MOUSTACHE, WING_LEFT, WING_RIGHT, NOSE, FRAME, LENS_LEFT, LENS_RIGHT, 0, NOSE};
    /** The layer each part lies in, from the back: a part gets an edge where it meets the face or a layer behind it. */
    private static final int[] LAYER = {0, 1, 1, 1, 2, 2, 3, 4, 5, 5, 5, 3};
    /** How each part is colored: on the ramp of one of {@link #MATERIALS}, as a lens's landscape, or as a lens's glint. */
    private static final int HAIR = 0, WING = 1, SKIN = 2, RIM = 3, LENS = -1, GLINT = -2;
    private static final int[] MATERIAL = {0, HAIR, HAIR, HAIR, WING, WING, SKIN, RIM, LENS, LENS, GLINT, SKIN};
    private static final int[] MATERIALS = {CasitaStyle.DISGUISE_HAIR, CasitaStyle.DISGUISE_NOSE_WING, CasitaStyle.DISGUISE_NOSE, CasitaStyle.DISGUISE_FRAME};
    private static final int PARTS = OWNER.length;
    /** The landscape the lenses mirror, from the top down: deep sky, pale sky, the horizon, the ground, deep ground. */
    static final int[] LANDSCAPE = {CasitaStyle.DISGUISE_LENS, CasitaStyle.DISGUISE_LENS_PALE, CasitaStyle.DISGUISE_LENS_HORIZON,
        CasitaStyle.DISGUISE_LENS_GROUND, CasitaStyle.DISGUISE_LENS_GROUND_DEEP};
    /** Where down a lens each band of {@link #LANDSCAPE} lies. */
    private static final float[] BANDS = {0.12f, 0.36f, 0.5f, 0.6f, 0.9f};

    /** How many tones the ramp climbs from the far side of a part to the near one, and how many cells wide the dither is. */
    private static final float RAMP = 4.6f, DITHER_CELLS = 2;
    /** How far the light must lean along a row or a column for the cells inside the edge on that side to take a tone more. */
    private static final float LEANS = 0.38f;
    /** How far a run of cells reaches under the next one, as a share of a cell, so no seam shows between them. */
    private static final float OVERLAP = 0.25f;
    /** The four sides of a cell, as row and column steps. */
    private static final int[][] SIDES = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

    private final PixelGrid grid = new PixelGrid();
    private final PixelRamp[] ramps = {new PixelRamp(), new PixelRamp(), new PixelRamp(), new PixelRamp()};
    private final int[] landscape = new int[LANDSCAPE.length];
    private final int[] colors = new int[COLUMNS * ROWS], part = new int[COLUMNS * ROWS];
    private final boolean[] edge = new boolean[COLUMNS * ROWS];
    /** Each part's cells' extent: first and last column and row. */
    private final int[] fromColumn = new int[PARTS], toColumn = new int[PARTS], fromRow = new int[PARTS], toRow = new int[PARTS];
    private float lightX, lightY;

    /** The part's number as the color it is sampled in. */
    static int sampled(int part) { return 0xFF000000 | part; }

    /** An empty grid to sample this frame's parts into, each in {@link #sampled} of its number. */
    PixelGrid start() {
        grid.reset(COLUMNS, ROWS, LEFT, TOP, CELL);
        return grid;
    }

    /** The color of the cell at {@code column}, {@code row} as last painted, 0 where the disguise is not. */
    int color(int column, int row) { return colors[row * COLUMNS + column]; }

    /** Colors the sampled cells in {@code light}, already seen in the body, and paints them on {@code painter}, in the body. */
    void paint(Painter painter, PropLight light) {
        lightX = light.towardX();
        lightY = light.towardY();
        for (int i = 0; i < MATERIALS.length; i++) ramps[i].of(light.lit(MATERIALS[i]));
        for (int i = 0; i < LANDSCAPE.length; i++) landscape[i] = light.lit(LANDSCAPE[i]);
        measure();
        for (int at = 0; at < part.length; at++) edge[at] = isEdge(at / COLUMNS, at % COLUMNS);
        int stepX = lightX > LEANS ? 1 : lightX < -LEANS ? -1 : 0, stepY = lightY > LEANS ? 1 : lightY < -LEANS ? -1 : 0;
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) colors[row * COLUMNS + column] = colorOf(row, column, stepX, stepY);
        }
        fillRuns(painter);
    }

    /** Reads each cell's part off the grid, and finds each part's extent. */
    private void measure() {
        for (int i = 0; i < PARTS; i++) {
            fromColumn[i] = fromRow[i] = Integer.MAX_VALUE;
            toColumn[i] = toRow[i] = -1;
        }
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                int number = grid.color(column, row) & 0xFF, owner = OWNER[number];
                part[row * COLUMNS + column] = number;
                if (owner == 0) continue;
                fromColumn[owner] = Math.min(fromColumn[owner], column);
                toColumn[owner] = Math.max(toColumn[owner], column);
                fromRow[owner] = Math.min(fromRow[owner], row);
                toRow[owner] = Math.max(toRow[owner], row);
            }
        }
    }

    /** The cell's color; {@code stepX}, {@code stepY} lead from it toward the light, where the light leans that way. */
    private int colorOf(int row, int column, int stepX, int stepY) {
        int number = part[row * COLUMNS + column];
        if (number == 0) return 0;
        int material = MATERIAL[number], owner = OWNER[number];
        if (material == GLINT) return CasitaStyle.BULB_CORE;
        if (material == LENS) return landscapeAt(owner, row, column);
        PixelRamp ramp = ramps[material];
        if (number == NOSE_GLINT) return ramp.tone(PixelRamp.TONES - 1);
        if (edge[row * COLUMNS + column]) return ramp.edge();
        // How far toward the light the cell lies across its part, -1 to 1.
        float halfX = (toColumn[owner] - fromColumn[owner] + 1) / 2f, halfY = (toRow[owner] - fromRow[owner] + 1) / 2f;
        float reach = halfX * Math.abs(lightX) + halfY * Math.abs(lightY);
        float x = column + 0.5f - (fromColumn[owner] + halfX), y = row + 0.5f - (fromRow[owner] + halfY);
        float toward = Math.max(-1, Math.min(1, (x * lightX + y * lightY) / reach));
        float dither = Math.min(0.5f, DITHER_CELLS * RAMP / reach / 4);
        int step = PixelRamp.step(PixelRamp.OWN_TONE + RAMP / 2 * toward, dither, row, column);
        // A tone up just inside the edge on the side the light falls on.
        if (stepX != 0 && edgeOf(owner, row, column + stepX) || stepY != 0 && edgeOf(owner, row + stepY, column)) step++;
        return ramp.tone(step);
    }

    /** The lens's landscape at the cell: its band by how far down the lens it lies, dithered where one gives way to the next. */
    private int landscapeAt(int lens, int row, int column) {
        float down = (row + 0.5f - fromRow[lens]) / (toRow[lens] - fromRow[lens] + 1);
        int band = 0;
        while (band < BANDS.length - 1 && BANDS[band + 1] <= down) band++;
        float level = band;
        if (band < BANDS.length - 1) level += Math.max(0, (down - BANDS[band]) / (BANDS[band + 1] - BANDS[band]));
        return landscape[Math.min(BANDS.length - 1, PixelRamp.step(level, 0.2f, row, column))];
    }

    /** Whether the cell lies on its part's edge: next to the face or to a part in a layer behind it. */
    private boolean isEdge(int row, int column) {
        int layer = LAYER[part[row * COLUMNS + column]];
        for (int[] side : SIDES) if (layerAt(row + side[0], column + side[1]) < layer) return true;
        return false;
    }

    private boolean edgeOf(int owner, int row, int column) {
        return onGrid(row, column) && OWNER[part[row * COLUMNS + column]] == owner && edge[row * COLUMNS + column];
    }

    private int layerAt(int row, int column) { return onGrid(row, column) ? LAYER[part[row * COLUMNS + column]] : 0; }

    private static boolean onGrid(int row, int column) { return row >= 0 && row < ROWS && column >= 0 && column < COLUMNS; }

    /**
     * Fills the cells in runs of one color along each row. A run reaches a quarter cell under the next run in its row
     * and under the row below where the disguise goes on there, both drawn after it, so no seam shows the face between
     * cells. Where the cell below the next run is bare, the reach under the next run is a strip of its own, one row high,
     * so no corner of the run lies on the face.
     */
    private void fillRuns(Painter painter) {
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0, end; column < COLUMNS; column = end) {
                int color = colors[row * COLUMNS + column];
                boolean goesOn = goesOnBelow(row, column);
                end = column + 1;
                while (end < COLUMNS && colors[row * COLUMNS + end] == color && goesOnBelow(row, end) == goesOn) end++;
                if (color == 0) continue;
                float right = end < COLUMNS && colors[row * COLUMNS + end] != 0 ? OVERLAP : 0, down = goesOn ? OVERLAP : 0;
                float y = TOP + row * CELL, x = LEFT + end * CELL;
                if (right > 0 && down > 0 && !goesOnBelow(row, end)) {
                    painter.fillRoundRect(LEFT + column * CELL, y, x, y + (1 + down) * CELL, 0, color);
                    painter.fillRoundRect(x - right * CELL, y, x + right * CELL, y + CELL, 0, color);
                } else {
                    painter.fillRoundRect(LEFT + column * CELL, y, x + right * CELL, y + (1 + down) * CELL, 0, color);
                }
            }
        }
    }

    private boolean goesOnBelow(int row, int column) { return row + 1 < ROWS && colors[(row + 1) * COLUMNS + column] != 0; }
}
