// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.CasitaGeometry.FLOOR_Y;

/**
 * The rain on Pixel Casita, in whole cells of its own grid ({@link PixelCasita}): what lies on it leans and squashes with it, what
 * falls from it keeps to the same cells beside it. Main thread only.
 */
final class PixelCasitaRain {
    private final WaterShapes water;
    private HouseSurface house;
    private float cell;

    /** Rain that adds its cells to {@code water}. */
    PixelCasitaRain(WaterShapes water) { this.water = water; }

    /** The rest adds to the rain on {@code house}. */
    void on(HouseSurface house) {
        this.house = house;
        cell = house.cell();
    }

    /** A drop that comes down over {@code x}, lands at age 0 and springs to both sides. */
    void addSplash(float x, float age) {
        int column = columnAt(x), rows = rowsIn(column);
        if (rows < 0) return;
        if (age < 0) {
            addCell(water.light, column, rows + 1 + (int) (-age * RainOnHouse.FALLS / cell));
        } else if (age < 0.1f) {
            addCell(water.light, column, rows);
        } else if (age < 0.2f) {
            for (int side = -1; side <= 1; side += 2) addCell(water.light, column + side, Math.max(rows, rowsIn(column + side)) + 1);
        }
    }

    /** A run whose foot is at {@code x}, {@code y}, with a darker track of three cells over it. */
    void addRun(float x, float y) {
        int column = columnAt(x), row = rowAt(y), most = rowsIn(column) - 2;
        if (row < 1 || row > most) return;
        addCell(water.light, column, row);
        for (int above = row + 1; above <= Math.min(most, row + 3); above++) addCell(water.shade, column, above);
    }

    /** A drop that hangs or falls beside the house, at {@code x}, {@code y} in the scene. */
    void addDrop(float x, float y) {
        float left = columnAt(x) * cell, bottom = FLOOR_Y - rowAt(y) * cell;
        water.light.box(house.px(left), house.py(bottom - cell), house.px(left + cell), house.py(bottom));
    }

    private int columnAt(float x) { return (int) Math.floor(x / cell); }
    private int rowAt(float y) { return (int) Math.floor((FLOOR_Y - y) / cell); }

    /** How many rows of cells the house has in {@code column}; -1 beside it. */
    private int rowsIn(int column) {
        float top = house.topOver((column + 0.5f) * cell);
        return top == Float.MAX_VALUE ? -1 : (int) Math.floor((FLOOR_Y - top) / cell + 0.5f);
    }

    /** Adds the body's cell in {@code column}, {@code row} rows over the floor, as it leans and is squashed. */
    private void addCell(ShapeBatch batch, int column, int row) {
        float left = column * cell, right = left + cell, bottom = FLOOR_Y - row * cell, top = bottom - cell;
        batch.quad(x(left, top), y(left, top), x(right, top), y(right, top), x(right, bottom), y(right, bottom), x(left, bottom), y(left, bottom));
    }

    private float x(float x, float y) { return house.px(house.drawnX(x, y)); }
    private float y(float x, float y) { return house.py(house.drawnY(x, y)); }
}
