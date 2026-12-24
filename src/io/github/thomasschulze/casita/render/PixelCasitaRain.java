// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** The rain on Pixel Casita, in whole cells of its own grid ({@link HouseCells}). Main thread only. */
final class PixelCasitaRain {
    private final WaterShapes water;
    private final HouseCells cells = new HouseCells();

    /** Rain that adds its cells to {@code water}. */
    PixelCasitaRain(WaterShapes water) { this.water = water; }

    /** The rest adds to the rain on {@code house}. */
    void on(HouseSurface house) { cells.on(house); }

    /** A drop that comes down over {@code x}, lands at age 0 and springs to both sides. */
    void addSplash(float x, float age) {
        int column = cells.columnAt(x), rows = cells.rowsIn(column);
        if (rows < 0) return;
        if (age < 0) {
            cells.add(water.light, column, rows + 1 + (int) (-age * RainOnHouse.FALLS / cells.size()));
        } else if (age < 0.1f) {
            cells.add(water.light, column, rows);
        } else if (age < 0.2f) {
            for (int side = -1; side <= 1; side += 2) cells.add(water.light, column + side, Math.max(rows, cells.rowsIn(column + side)) + 1);
        }
    }

    /** A run whose foot is at {@code x}, {@code y}, with a darker track of three cells over it. */
    void addRun(float x, float y) {
        int column = cells.columnAt(x), row = cells.rowAt(y), most = cells.rowsIn(column) - 2;
        if (row < 1 || row > most) return;
        cells.add(water.light, column, row);
        for (int above = row + 1; above <= Math.min(most, row + 3); above++) cells.add(water.shade, column, above);
    }

    /** A drop that hangs or falls beside the house, at {@code x}, {@code y} in the scene. */
    void addDrop(float x, float y) { cells.addLoose(water.light, x, y); }
}
