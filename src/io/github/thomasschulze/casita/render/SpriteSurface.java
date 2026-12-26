// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.Arrays;

/**
 * Where weather meets a pixel sprite as it was just painted: in each column of its cells the topmost one, and where those
 * under it end. Its renderer gives it the cells it painted, so it needs to know nothing of frames, hair or mirroring; it
 * looks at them only when asked. Main thread only.
 */
final class SpriteSurface {
    /** What the sprite is of. Each may show once in a frame, as what the weather remembers of its drops, flakes, stones and leaves goes by this. */
    enum Kind {
        PIXELGUY, PARACHUTE, SPORTS_CAR, OTHER_CAR;

        boolean isCar() { return this == SPORTS_CAR || this == OTHER_CAR; }
    }

    private final Kind kind;
    private int[] cells;
    /** Where to read the cells once something asks for them, if they are not there yet. */
    private PixelLayers layers;
    private int frame;
    /** Whether the cells were painted mirrored left to right. */
    private boolean mirrored;
    /** The cells last read, and whether as mirrored ones. */
    private int[] lastRead;
    private boolean lastMirrored;
    private int columns, rows;
    private float left, top, cell, floor;
    private boolean placed, read;
    /** Whether the sprite has left the place its cells are counted from. */
    private boolean gone;
    private int[] topAt = new int[0], underAt = new int[0];
    private int first, last, highest, lowest;
    /** From which column on, to which side, the sprite's face looks out. */
    private int faceColumn, faceSide;
    private boolean held;
    private float carries;

    SpriteSurface(Kind kind) { this.kind = kind; }

    /** Forgets the last frame's, as nothing of the sprite shows until it is {@link #place placed}. */
    void clear() { placed = false; }

    /**
     * Takes the sprite's {@code cells} as painted, 0 where it has none and for Pixelguy his palette's indices, {@code columns} by {@code rows} of them row after row, the first
     * one's corner at {@code left}, {@code top} on the screen, each {@code cell} wide. They are read before the next frame.
     */
    void place(int[] cells, int columns, int rows, float left, float top, float cell) {
        this.cells = cells;
        layers = null;
        mirrored = false;
        this.columns = columns;
        this.rows = rows;
        this.left = left;
        this.top = top;
        this.cell = cell;
        placed = true;
        read = gone = false;
        faceSide = 0;
        held = false;
        carries = 1;
        floor = top + rows * cell;
    }

    /** Takes {@code frame} of {@code layers}, painted there and {@code mirrored} left to right or not, as {@link #place(int[], int, int, float, float, float)} does its cells. */
    void place(PixelLayers layers, int frame, boolean mirrored, int columns, int rows, float left, float top, float cell) {
        place(null, columns, rows, left, top, cell);
        this.layers = layers;
        this.frame = frame;
        this.mirrored = mirrored;
    }

    /**
     * Takes the sprite as gone from where it stood, as a car that is thrown: it has no cell for the weather there, only what has let go of it before still
     * falls, by the grid whose corner is at {@code left}, {@code top} on the screen, each cell {@code cell} wide.
     */
    void leave(float left, float top, float cell) {
        place(null, 0, 0, left, top, cell);
        gone = true;
    }

    /** Puts the floor under it there on the screen. */
    void on(float floor) { this.floor = floor; }

    /** It carries only {@code share} of what the weather leaves on it, 0 to 1, as it has just lost all of it; without a word it carries all. */
    void carry(float share) { carries = share; }

    /** Its face looks to the right of {@code x} on the screen, or to the left of it, and {@code held} as it holds on to the house. */
    void faces(float x, boolean toTheLeft, boolean held) {
        faceColumn = Math.round((x - left) / cell);
        faceSide = toTheLeft ? -1 : 1;
        this.held = held;
    }

    Kind kind() { return kind; }
    /** Whether it was painted mirrored: a car then faces left. */
    boolean mirrored() { return mirrored; }
    /** Whether it holds on to the house, with the house's front beside and under it. */
    boolean held() { return held; }
    /** How much it carries of what the weather leaves on such a sprite, 0 to 1. */
    float carries() { return carries; }

    /** Whether it has {@link #leave left} its place in this frame, so that nothing new lands on it. */
    boolean gone() { return placed && gone; }

    /** Whether any of it was painted in this frame. */
    boolean showing() {
        if (placed && !read) read();
        return placed && last >= first;
    }

    private void read() {
        read = true;
        if (layers != null) {
            cells = layers.cells(frame, columns, rows);
            // The layers' cells never change, so what was found in them still holds.
            if (cells == lastRead && mirrored == lastMirrored) return;
        }
        lastRead = cells;
        lastMirrored = mirrored;
        if (topAt.length < columns) {
            topAt = new int[columns];
            underAt = new int[columns];
        }
        first = highest = Integer.MAX_VALUE;
        last = lowest = -1;
        Arrays.fill(topAt, -1);
        for (int column = 0; column < columns; column++) {
            int row = 0;
            while (row < rows && !filled(column, row)) row++;
            if (row == rows) continue;
            topAt[column] = row;
            first = Math.min(first, column);
            last = column;
            highest = Math.min(highest, row);
            while (row < rows && filled(column, row)) row++;
            underAt[column] = row;
            int bottom = rows - 1;
            while (!filled(column, bottom)) bottom--;
            lowest = Math.max(lowest, bottom);
        }
    }

    private boolean filled(int column, int row) { return cells[row * columns + (mirrored ? columns - 1 - column : column)] != 0; }

    /** The first and the last column with a cell. */
    int first() { return first; }
    int last() { return last; }
    /** The rows of its highest and its lowest cell. */
    int highest() { return highest; }
    int lowest() { return lowest; }
    /** The row of a column's topmost cell, or -1 if it has none. */
    int topAt(int column) { return column < 0 || column >= columns ? -1 : topAt[column]; }
    /** Whether a column has a topmost cell and it lies in the upper {@code share} of the sprite. */
    boolean topWithin(int column, float share) { return topAt(column) >= 0 && topAt(column) <= highest + share * (lowest - highest); }
    /** Whether a column's topmost cell is Pixelguy's hair, or his skin, which the dummy's outline stands for; false for any other sprite. */
    boolean hairAtTop(int column) { return PixelguyFigure.isHair(hisAtTop(column)); }
    boolean skinAtTop(int column) { return PixelguyFigure.isSkin(hisAtTop(column)); }
    private int hisAtTop(int column) { return kind == Kind.PIXELGUY && topAt(column) >= 0 ? cells[topAt[column] * columns + column] : 0; }
    /** Whether {@code size} by {@code size} cells from {@code column} and {@code row} on would reach down before the sprite. */
    boolean before(int column, int row, int size) {
        for (int at = column; at < column + size; at++) if (topAt(at) >= 0 && row + size > topAt(at)) return true;
        return false;
    }
    /** The first bare row under that cell, where a drop can hang. */
    int underAt(int column) { return underAt[column]; }
    /** Where a column's left edge and a row's top lie on the screen, and the column and the row nearest to a place there. */
    float x(int column) { return left + column * cell; }
    float y(int row) { return top + row * cell; }
    int columnAt(float x) { return Math.round((x - left) / cell); }
    int rowAt(float y) { return Math.round((y - top) / cell); }
    /** How wide a cell is on the screen. */
    float cell() { return cell; }
    /** The row of the floor. */
    int ground() { return Math.round((floor - top) / cell); }

    /** Whether what leaves the column at {@code row} would run down before its face. */
    boolean beforeFace(int column, int row) { return faceSide != 0 && (column - faceColumn) * faceSide >= 0 && row < highest + 0.4f * (lowest - highest); }

    /** The side its face looks to, -1 or 1; 0 if it has none. */
    int faceSide() { return faceSide; }

    /** Adds {@code wide} by {@code high} cells from {@code column} and {@code row} on to {@code batch}. */
    void addCells(ShapeBatch batch, int column, int row, int wide, int high) {
        batch.box(left + column * cell, top + row * cell, left + (column + wide) * cell, top + (row + high) * cell);
    }

    /** Adds {@code size} by {@code size} cells from {@code column} and {@code row} on to {@code batch}. */
    void addCells(ShapeBatch batch, int column, int row, int size) {
        addCells(batch, column, row, size, size);
    }
}
