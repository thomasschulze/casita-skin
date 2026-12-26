// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Pose;
import java.util.Map;

/**
 * Pixel Casita, the house as a pixel sprite, as in an old video game: square cells on a grid that lies in the body, so it leans,
 * bends, squashes and stretches with it, and a cell belongs to the house if its middle lies inside the house's outline.
 * It is shaded as pixel art is: a ramp of five tones of the house's color from a pale highlight toward the light to a
 * deep shade away from it, the highlights shifted warm and the shades toward indigo, a checkerboard dither where one
 * tone gives way to the next, and a highlight one cell wide along the edge that faces the light. It has no outline. The
 * face is drawn in cells too, through a {@link PixelGrid}. The grid's columns lie on the middle and the walls and its
 * rows on the floor, so the sprite stands where the house stood. Reused from frame to frame on the main thread.
 */
final class PixelCasita {
    /** How many cells across the house each step of pixelation has, from the first step to the coarsest. */
    private static final int[] CELLS_ACROSS = {64, 48, 32};
    /** How squarely the edge must face the light for the cells on it to take the next tone up. */
    private static final float FACING = 0.35f;
    /** The eight cells round a cell, as row and column steps. */
    private static final int[][] AROUND = {{-1, -1}, {-1, 0}, {-1, 1}, {0, -1}, {0, 1}, {1, -1}, {1, 0}, {1, 1}};

    private final PixelGrid face = new PixelGrid();
    /** The tones of the house's color. */
    private final PixelRamp ramp = new PixelRamp();
    /**
     * Each shape's {@link Measured} at each step, found once and kept, as the house meets the same shapes again while it
     * leans back and forth: about fifty in the Pixel act.
     */
    private final Map<HouseShape, Measured[]> measured = new KeptMap<>(64);
    /** The cells of the shape being drawn. */
    private Measured cells;
    private int[] colors = new int[0];

    /** What a shape's cells are at one step. */
    private static final class Measured {
        /** The grid's size and its first column. */
        final int columns, rows, firstColumn;
        /** Whether each cell is the house's. */
        final boolean[] in;
        /** For each cell on the edge, the way out of the house, one long, as on the house at rest; 0, 0 for any other. */
        final float[] outX, outY;
        /** The cells of the house as one stepped outline, filled in its own color under the cells of a solid sprite. */
        final Outline underlay;

        /** Sizes the grid around {@code shape}, finds the house's cells and the way out at its edge, and traces the underlay. */
        Measured(HouseShape shape, float cell) {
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
            in = new boolean[columns * rows];
            outX = new float[columns * rows];
            outY = new float[columns * rows];
            float left = firstColumn * cell, top = CasitaGeometry.FLOOR_Y - rows * cell;
            for (int row = 0; row < rows; row++) {
                for (int column = 0; column < columns; column++) {
                    in[row * columns + column] = PixelGrid.inside(points, left + (column + 0.5f) * cell, top + (row + 0.5f) * cell);
                }
            }
            float[] resting = HouseShape.REST.points(), bent = bent(resting, shape.axis());
            for (int row = 0; row < rows; row++) {
                for (int column = 0; column < columns; column++) {
                    if (onEdge(row, column)) findWayOut(row * columns + column, resting, bent, left + (column + 0.5f) * cell, top + (row + 0.5f) * cell);
                }
            }
            underlay = trace(left, top, cell);
        }

        /** Whether the cell is the house's and one of the eight round it lies outside. */
        private boolean onEdge(int row, int column) {
            if (!inAt(row, column)) return false;
            for (int[] step : AROUND) if (!inAt(row + step[0], column + step[1])) return true;
            return false;
        }

        /** Where {@code axis} takes {@code points}. */
        private static float[] bent(float[] points, BentAxis axis) {
            float[] bent = new float[points.length];
            for (int i = 0; i < points.length; i += 2) {
                bent[i] = axis.x(points[i], points[i + 1]);
                bent[i + 1] = axis.y(points[i], points[i + 1]);
            }
            return bent;
        }

        /**
         * Finds the way out of the cell {@code at} with its middle at {@code x}, {@code y}: square to the stretch of the
         * {@code resting} house's outline that lies nearest once {@code bent} as the house is, as that stretch runs at rest. So a
         * whole wall or slope faces one way and keeps its highlight, or goes without, however the house bends, bows its walls or
         * dips its tip; bow and dip are too small to bring another wall or slope nearer. Only the cell at its end, where a round
         * corner begins, may switch, as a bend can bring the corner's stretch nearer. The cells round a cell do not tell the
         * way: on a bent slope's longer steps they lie outside above alone, as on a level roof.
         */
        private void findWayOut(int at, float[] resting, float[] bent, float x, float y) {
            float nearest = Float.MAX_VALUE, outwardX = 0, outwardY = 0;
            for (int i = 0, n = bent.length / 2, j = n - 1; i < n; j = i++) {
                float dx = bent[2 * i] - bent[2 * j], dy = bent[2 * i + 1] - bent[2 * j + 1], squared = dx * dx + dy * dy;
                float toX = x - bent[2 * j], toY = y - bent[2 * j + 1], along = Easing.clamp01((toX * dx + toY * dy) / squared);
                float awayX = toX - along * dx, awayY = toY - along * dy, distance = awayX * awayX + awayY * awayY;
                if (distance >= nearest) continue;
                nearest = distance;
                // The outline runs clockwise on screen, so out lies to its left.
                outwardX = resting[2 * i + 1] - resting[2 * j + 1];
                outwardY = resting[2 * j] - resting[2 * i];
            }
            float length = (float) Math.sqrt(outwardX * outwardX + outwardY * outwardY);
            outX[at] = outwardX / length;
            outY[at] = outwardY / length;
        }

        /** The outline around the house's cells, down its right side and up its left, a row's cells being one run. */
        private Outline trace(float left, float top, float cell) {
            float[] right = new float[4 * rows], leftSide = new float[4 * rows];
            int count = 0;
            for (int row = 0; row < rows; row++) {
                int first = -1, last = -1;
                for (int column = 0; column < columns; column++) {
                    if (!in[row * columns + column]) continue;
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

        private boolean inAt(int row, int column) { return onGrid(row, column) && in[row * columns + column]; }

        boolean onGrid(int row, int column) { return row >= 0 && row < rows && column >= 0 && column < columns; }
    }

    /** How many cells across the house the sprite has at {@code pixelation}, or 0 while the house is smooth. */
    static int cellsAcross(float pixelation) { return pixelation > 0 ? CELLS_ACROSS[step(pixelation)] : 0; }

    /** Which step of {@link #CELLS_ACROSS} a sprite takes at {@code pixelation}, above 0. */
    private static int step(float pixelation) { return Math.min(CELLS_ACROSS.length - 1, (int) (pixelation * CELLS_ACROSS.length)); }

    /** How strongly the sprite covers the smooth house at {@code pixelation}: it fades in over the first step, 0 to 1. */
    static float opacity(float pixelation) { return Easing.smooth(pixelation * CELLS_ACROSS.length); }

    /**
     * Draws the sprite of {@code pose} at {@code opacity} on {@code painter}, already in the body {@code frame} ({@link
     * BodyFrame#enter}), in tones of {@code body} lit by {@code light}, its face drawn by {@code faces} in {@code featureColor}.
     */
    void draw(Painter painter, BodyFrame frame, Pose pose, int body, PropLight light, float opacity, FaceRenderer faces, int featureColor) {
        if (!(pose.pixelation() > 0)) return;
        int step = step(pose.pixelation());
        float cell = 1f / CELLS_ACROSS[step];
        cells = measured(frame.shape(), step, cell);
        if (colors.length < cells.columns * cells.rows) colors = new int[cells.columns * cells.rows];
        face.reset(cells.columns, cells.rows, cells.firstColumn * cell, CasitaGeometry.FLOOR_Y - cells.rows * cell, cell);
        faces.draw(face, pose, featureColor, frame);
        color(body, light.inBody(pose), frame.shape().points(), cell);
        if (opacity >= 1) {
            painter.fillOutline(cells.underlay, ramp.tone(PixelRamp.OWN_TONE));
            paintSolid(painter, cell);
        } else {
            paintFading(painter, cell, opacity);
        }
    }

    /** The cells of {@code shape} at {@code step}, {@code cell} wide: as kept, or found now. */
    private Measured measured(HouseShape shape, int step, float cell) {
        Measured[] steps = measured.get(shape);
        if (steps == null) {
            steps = new Measured[CELLS_ACROSS.length];
            measured.put(shape, steps);
        }
        if (steps[step] == null) steps[step] = new Measured(shape, cell);
        return steps[step];
    }

    /**
     * Colors each cell: its tone on the ramp by how far it lies toward {@code light}, as the body sees it, across the
     * house's {@code points}, dithered between tones, a tone up on an edge facing the light, then the face over it.
     * The squash is left out, so a breath never moves a tone.
     */
    private void color(int body, PropLight light, float[] points, float cell) {
        ramp.of(body);
        float lightX = light.towardX(), lightY = light.towardY();
        // How far toward the light the house reaches either way from its middle.
        float reach = 0;
        for (int i = 0; i < points.length; i += 2) reach = Math.max(reach, Math.abs(points[i] * lightX + points[i + 1] * lightY));
        float dither = reach > 0 ? PixelRamp.dither(reach / cell) : 0;
        float left = cells.firstColumn * cell, top = CasitaGeometry.FLOOR_Y - cells.rows * cell;
        for (int row = 0; row < cells.rows; row++) {
            for (int column = 0; column < cells.columns; column++) {
                int at = row * cells.columns + column, tone = 0;
                if (cells.in[at]) {
                    float toward = reach > 0 ? ((left + (column + 0.5f) * cell) * lightX + (top + (row + 0.5f) * cell) * lightY) / reach : 0;
                    // Dithered on a checkerboard of the house's columns, the same cells on every frame.
                    int step = PixelRamp.shaded(toward, dither, row, cells.firstColumn + column);
                    if (cells.outX[at] * lightX + cells.outY[at] * lightY > FACING) step++;
                    tone = ramp.tone(step);
                }
                colors[at] = nub(row, column) ? tone : Colors.over(tone, face.color(column, row));
            }
        }
    }

    /**
     * Whether the face's cell is a nub, as a round shape leaves one where its rim just passes a cell's middle: it hangs
     * by one side from a cell the face covers on all four. A line's end hangs from a cell of the line, which it is not.
     */
    private boolean nub(int row, int column) {
        if (!covered(row, column) || sides(row, column) != 1) return false;
        for (int[] side : PixelGrid.SIDES) {
            if (covered(row + side[0], column + side[1])) return sides(row + side[0], column + side[1]) == 4;
        }
        return false;
    }

    /** How many of the cell's four sides the face covers. */
    private int sides(int row, int column) {
        int covered = 0;
        for (int[] side : PixelGrid.SIDES) if (covered(row + side[0], column + side[1])) covered++;
        return covered;
    }

    private boolean covered(int row, int column) { return cells.onGrid(row, column) && face.color(column, row) != 0; }

    /**
     * Fills a solid sprite's cells, over the underlay in the house's own color, in runs of one color, each run reaching
     * into the row below where that row goes on in its color: wherever two cells meet, the seam between them shows the
     * color of one of them or the house's own, never the sky.
     */
    private void paintSolid(Painter painter, float cell) {
        int own = ramp.tone(PixelRamp.OWN_TONE);
        for (int row = 0; row < cells.rows; row++) {
            for (int column = 0, end; column < cells.columns; column = end) {
                int color = colors[row * cells.columns + column];
                if (color == 0 || color == own) {
                    end = runEnd(row, column);
                    continue;
                }
                boolean goesOn = goesOnBelow(row, column);
                end = column + 1;
                while (end < cells.columns && colors[row * cells.columns + end] == color && goesOnBelow(row, end) == goesOn) end++;
                fill(painter, row, column, end, cell, color, goesOn ? PixelGrid.RUN_OVERLAP * cell : 0);
            }
        }
    }

    /** Fills a fading sprite's cells in single runs, as two fills over each other would show through each other. */
    private void paintFading(Painter painter, float cell, float opacity) {
        for (int row = 0; row < cells.rows; row++) {
            for (int column = 0, end; column < cells.columns; column = end) {
                end = runEnd(row, column);
                int color = colors[row * cells.columns + column];
                if (color != 0) fill(painter, row, column, end, cell, Colors.fade(color, opacity), 0);
            }
        }
    }

    /** Whether the cell below the one at {@code row}, {@code column} has its color. */
    private boolean goesOnBelow(int row, int column) {
        return row + 1 < cells.rows && colors[(row + 1) * cells.columns + column] == colors[row * cells.columns + column];
    }

    /** Fills the cells {@code from} to before {@code to} of {@code row} in {@code argb}, reaching {@code reach} into the row below. */
    private void fill(Painter painter, int row, int from, int to, float cell, int argb, float reach) {
        float left = cells.firstColumn * cell, y = CasitaGeometry.FLOOR_Y - (cells.rows - row) * cell;
        painter.fillRoundRect(left + from * cell, y, left + to * cell, y + cell + reach, 0, argb);
    }

    /** The end of the run of cells in {@code row} the color of the one at {@code from}. */
    private int runEnd(int row, int from) {
        int color = colors[row * cells.columns + from], end = from + 1;
        while (end < cells.columns && colors[row * cells.columns + end] == color) end++;
        return end;
    }
}
