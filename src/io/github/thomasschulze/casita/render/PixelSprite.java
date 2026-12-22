// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Pose;

/**
 * The house as a pixel sprite, as in an old video game: square cells on a grid that lies in the body, so it leans,
 * bends, squashes and stretches with it, and a cell belongs to the house if its middle lies inside the house's outline.
 * It is shaded as pixel art is: a ramp of five tones of the house's color from a pale highlight toward the light to a
 * deep shade away from it, the highlights shifted warm and the shades toward indigo, a checkerboard dither where one
 * tone gives way to the next, a highlight along the edge that faces the light, and a dark edge one cell wide all
 * round. The face is drawn in cells too, through a {@link PixelGrid}. The grid's columns lie on the middle and the walls
 * and its rows on the floor, so the sprite stands where the house stood. Reused from frame to frame on the main thread.
 */
final class PixelSprite {
    /** How many cells across the house each step of pixelation has, from the first step to the coarsest. */
    private static final int[] CELLS_ACROSS = {64, 48, 32};
    /** How far a run of a solid sprite reaches into the row below where that row goes on in its color, as a share of a cell. */
    static final float ROW_OVERLAP = 0.25f;
    /** The ramp's tones, from the deepest shade to the highlight, as mixes of the house's color toward {@link #TOWARD}. */
    static final int TONES = 5;
    /** The house's own color is the tone in the middle of the ramp. */
    static final int OWN_TONE = 2;
    private static final int[] TOWARD = {0xFF2A1450, 0xFF2A1450, 0, 0xFFFFFFFF, 0xFFFFEFC8};
    private static final float[] MIXES = {0.66f, 0.36f, 0, 0.3f, 0.66f};
    /** The edge's color, a deep indigo, and how far the house's color mixes toward it. */
    private static final int EDGE_TOWARD = 0xFF180A2C;
    private static final float EDGE_MIX = 0.78f;
    /** How many tones the ramp climbs from the far side of the house to the near one. */
    private static final float RAMP = 4.6f;
    /** How many cells wide the dither is where one tone gives way to the next. */
    private static final float DITHER_CELLS = 2;
    /** The steps the light's direction is taken in, in degrees, so the tones hold still while the house breathes and sways. */
    private static final float LIGHT_STEP = 15;
    /** How squarely the edge must face the light for the cells inside it to take the next tone up. */
    private static final float FACING = 0.35f;
    /** The four sides of a cell, as row and column steps. */
    static final int[][] SIDES = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};
    /** The neighbours a sweep down the rows has passed already, and those a sweep back up has, as row and column steps. */
    private static final int[][] SWEPT_BEFORE = {{0, -1}, {-1, -1}, {-1, 0}, {-1, 1}}, SWEPT_AFTER = {{0, 1}, {1, -1}, {1, 0}, {1, 1}};

    private final PixelGrid face = new PixelGrid();
    private final int[] tones = new int[TONES];
    private int columns, rows, firstColumn;
    /** For each cell, how many cells in it lies from the outside: 0 outside, 1 the edge. */
    private int[] depth = new int[0];
    private int[] colors = new int[0];
    /** The shape and the step the depths and the underlay were found for, kept as they change only now and then. */
    private HouseShape measuredShape;
    private int measuredAcross;
    /** The cells of the house as one stepped outline, filled in its own color under the cells of a solid sprite. */
    private Outline underlay;

    /** How many cells across the house the sprite has at {@code pixelation}, or 0 while the house is smooth. */
    static int cellsAcross(float pixelation) {
        if (!(pixelation > 0)) return 0;
        return CELLS_ACROSS[Math.min(CELLS_ACROSS.length - 1, (int) (pixelation * CELLS_ACROSS.length))];
    }

    /** How strongly the sprite covers the smooth house at {@code pixelation}: it fades in over the first step, 0 to 1. */
    static float opacity(float pixelation) { return Easing.smooth(pixelation * CELLS_ACROSS.length); }

    /**
     * Draws the sprite of {@code pose} at {@code opacity} on {@code painter}, already in the body {@code frame} ({@link
     * BodyFrame#enter}), in tones of {@code body} lit by {@code light}, its face drawn by {@code faces} in {@code featureColor}.
     */
    void draw(Painter painter, BodyFrame frame, Pose pose, int body, HouseLight light, float opacity, FaceRenderer faces, int featureColor) {
        int across = cellsAcross(pose.pixelation());
        if (across == 0) return;
        float cell = 1f / across;
        if (frame.shape() != measuredShape || across != measuredAcross) measure(frame.shape(), across, cell);
        face.reset(columns, rows, firstColumn * cell, CasitaGeometry.FLOOR_Y - rows * cell, cell);
        faces.draw(face, pose, featureColor, frame);
        color(body, lightDegrees(light, pose), frame.shape().points(), cell);
        if (opacity >= 1) {
            painter.fillOutline(underlay, tones[OWN_TONE]);
            paintSolid(painter, cell);
        } else {
            paintFading(painter, cell, opacity);
        }
    }

    /**
     * Where {@code light} comes from in the body of {@code pose}, in degrees (0 is right, 90 down): turned back by the
     * lean, in steps of {@link #LIGHT_STEP}. The squash is left out, so a breath never moves a tone.
     */
    static int lightDegrees(HouseLight light, Pose pose) {
        double degrees = Math.toDegrees(Math.atan2(light.towardY(), light.towardX())) - pose.tilt();
        return (int) Math.floorMod(Math.round(degrees / LIGHT_STEP) * (long) LIGHT_STEP, 360L);
    }

    /** Sizes the grid around {@code shape}, finds each cell's depth and traces the underlay. */
    private void measure(HouseShape shape, int across, float cell) {
        float[] points = shape.points();
        float minX = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, minY = Float.MAX_VALUE;
        for (int i = 0; i < points.length; i += 2) {
            minX = Math.min(minX, points[i]);
            maxX = Math.max(maxX, points[i]);
            minY = Math.min(minY, points[i + 1]);
        }
        firstColumn = (int) Math.floor(minX / cell);
        columns = (int) Math.ceil(maxX / cell) - firstColumn;
        rows = (int) Math.ceil((CasitaGeometry.FLOOR_Y - minY) / cell - 1e-3f);
        if (depth.length < columns * rows) {
            depth = new int[columns * rows];
            colors = new int[columns * rows];
        }
        float left = firstColumn * cell, top = CasitaGeometry.FLOOR_Y - rows * cell;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                boolean in = PixelGrid.inside(points, left + (column + 0.5f) * cell, top + (row + 0.5f) * cell);
                depth[row * columns + column] = in ? Integer.MAX_VALUE : 0;
            }
        }
        // Two sweeps of the chamfer distance, with every step one cell, find each cell's distance from the outside.
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) relax(row, column, SWEPT_BEFORE);
        }
        for (int row = rows - 1; row >= 0; row--) {
            for (int column = columns - 1; column >= 0; column--) relax(row, column, SWEPT_AFTER);
        }
        underlay = trace(left, top, cell);
        measuredShape = shape;
        measuredAcross = across;
    }

    /** Lowers the cell's depth to one more than that of its neighbours already swept, the {@code swept} ones. */
    private void relax(int row, int column, int[][] swept) {
        int at = row * columns + column;
        if (depth[at] == 0) return;
        int least = depth[at];
        for (int[] step : swept) {
            int next = depthAt(row + step[0], column + step[1]);
            if (next != Integer.MAX_VALUE) least = Math.min(least, next + 1);
        }
        depth[at] = least;
    }

    /** The outline around the house's cells, down its right side and up its left, a row's cells being one run. */
    private Outline trace(float left, float top, float cell) {
        float[] right = new float[4 * rows], leftSide = new float[4 * rows];
        int count = 0;
        for (int row = 0; row < rows; row++) {
            int first = -1, last = -1;
            for (int column = 0; column < columns; column++) {
                if (depth[row * columns + column] == 0) continue;
                if (first < 0) first = column;
                last = column;
            }
            if (first < 0) continue;
            float y = top + row * cell;
            right[4 * count] = right[4 * count + 2] = left + (last + 1) * cell;
            right[4 * count + 1] = y;
            right[4 * count + 3] = y + cell;
            leftSide[4 * count] = leftSide[4 * count + 2] = left + first * cell;
            leftSide[4 * count + 1] = y + cell;
            leftSide[4 * count + 3] = y;
            count++;
        }
        float[] points = new float[8 * count];
        System.arraycopy(right, 0, points, 0, 4 * count);
        for (int i = 0; i < count; i++) System.arraycopy(leftSide, 4 * (count - 1 - i), points, 4 * (count + i), 4);
        return Outline.roundedPolygon(points, new float[4 * count]);
    }

    /**
     * Colors each cell: its tone on the ramp by how far it lies toward the light at {@code lightDegrees} across the
     * house's {@code points}, dithered between tones, a tone up inside an edge facing the light, the edge
     * itself dark, then the face over it.
     */
    private void color(int body, int lightDegrees, float[] points, float cell) {
        for (int i = 0; i < TONES; i++) tones[i] = Colors.mix(body, TOWARD[i], MIXES[i]);
        int edge = Colors.mix(body, EDGE_TOWARD, EDGE_MIX);
        double radians = Math.toRadians(lightDegrees);
        float lightX = (float) Math.cos(radians), lightY = (float) Math.sin(radians);
        // How far toward the light the house reaches either way from its middle.
        float reach = 0;
        for (int i = 0; i < points.length; i += 2) reach = Math.max(reach, Math.abs(points[i] * lightX + points[i + 1] * lightY));
        float perCell = reach > 0 ? RAMP * cell / reach / 2 : 0, dither = Math.min(0.5f, DITHER_CELLS * perCell / 2);
        float left = firstColumn * cell, top = CasitaGeometry.FLOOR_Y - rows * cell;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                int at = row * columns + column, deep = depth[at], tone = 0;
                if (deep == 1) {
                    tone = edge;
                } else if (deep > 1) {
                    float toward = reach > 0 ? ((left + (column + 0.5f) * cell) * lightX + (top + (row + 0.5f) * cell) * lightY) / reach : 0;
                    float level = OWN_TONE + RAMP / 2 * toward;
                    int step = (int) Math.floor(level);
                    float within = level - step;
                    // A checkerboard where one tone gives way to the next, the same cells on every frame.
                    if (within > 0.5f + dither || within > 0.5f - dither && (row + firstColumn + column) % 2 == 0) step++;
                    if (deep == 2 && facesTheLight(row, column, lightX, lightY)) step++;
                    tone = tones[Math.max(0, Math.min(TONES - 1, step))];
                }
                colors[at] = nub(row, column) ? tone : Colors.over(tone, face.color(column, row));
            }
        }
    }

    /** Whether the edge next to the cell faces the light: out is where the depth falls. */
    private boolean facesTheLight(int row, int column, float lightX, float lightY) {
        float outX = depthAt(row, column - 1) - depthAt(row, column + 1), outY = depthAt(row - 1, column) - depthAt(row + 1, column);
        float length = (float) Math.sqrt(outX * outX + outY * outY);
        return length > 0 && (outX * lightX + outY * lightY) / length > FACING;
    }

    /**
     * Whether the face's cell is a nub, as a round shape leaves one where its rim just passes a cell's middle: it hangs
     * by one side from a cell the face covers on all four. A line's end hangs from a cell of the line, which it is not.
     */
    private boolean nub(int row, int column) {
        if (!covered(row, column) || sides(row, column) != 1) return false;
        for (int[] side : SIDES) {
            if (covered(row + side[0], column + side[1])) return sides(row + side[0], column + side[1]) == 4;
        }
        return false;
    }

    /** How many of the cell's four sides the face covers. */
    private int sides(int row, int column) {
        int covered = 0;
        for (int[] side : SIDES) if (covered(row + side[0], column + side[1])) covered++;
        return covered;
    }

    private boolean covered(int row, int column) { return onGrid(row, column) && face.color(column, row) != 0; }

    private int depthAt(int row, int column) { return onGrid(row, column) ? depth[row * columns + column] : 0; }

    private boolean onGrid(int row, int column) { return row >= 0 && row < rows && column >= 0 && column < columns; }

    /**
     * Fills a solid sprite's cells, over the underlay in the house's own color, in runs of one color, each run reaching
     * into the row below where that row goes on in its color: wherever two cells meet, the seam between them shows the
     * color of one of them or the house's own, never the sky.
     */
    private void paintSolid(Painter painter, float cell) {
        int own = tones[OWN_TONE];
        for (int row = 0; row < rows; row++) {
            for (int column = 0, end; column < columns; column = end) {
                int color = colors[row * columns + column];
                if (color == 0 || color == own) {
                    end = runEnd(row, column);
                    continue;
                }
                boolean goesOn = goesOnBelow(row, column);
                end = column + 1;
                while (end < columns && colors[row * columns + end] == color && goesOnBelow(row, end) == goesOn) end++;
                fill(painter, row, column, end, cell, color, goesOn ? ROW_OVERLAP * cell : 0);
            }
        }
    }

    /** Fills a fading sprite's cells in single runs, as two fills over each other would show through each other. */
    private void paintFading(Painter painter, float cell, float opacity) {
        for (int row = 0; row < rows; row++) {
            for (int column = 0, end; column < columns; column = end) {
                end = runEnd(row, column);
                int color = colors[row * columns + column];
                if (color != 0) fill(painter, row, column, end, cell, Colors.fade(color, opacity), 0);
            }
        }
    }

    /** Whether the cell below the one at {@code row}, {@code column} has its color. */
    private boolean goesOnBelow(int row, int column) {
        return row + 1 < rows && colors[(row + 1) * columns + column] == colors[row * columns + column];
    }

    /** Fills the cells {@code from} to before {@code to} of {@code row} in {@code argb}, reaching {@code reach} into the row below. */
    private void fill(Painter painter, int row, int from, int to, float cell, int argb, float reach) {
        float left = firstColumn * cell, y = CasitaGeometry.FLOOR_Y - (rows - row) * cell;
        painter.fillRoundRect(left + from * cell, y, left + to * cell, y + cell + reach, 0, argb);
    }

    /** The end of the run of cells in {@code row} the color of the one at {@code from}. */
    private int runEnd(int row, int from) {
        int color = colors[row * columns + from], end = from + 1;
        while (end < columns && colors[row * columns + end] == color) end++;
        return end;
    }
}
