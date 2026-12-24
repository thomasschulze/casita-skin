// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.CasitaGeometry.FLOOR_Y;

/**
 * The cells of Pixel Casita's own grid ({@link PixelCasita}) for weather to lie in: those on it lean and squash with it, those that
 * fall from it keep to the same grid beside it. Main thread only.
 */
final class HouseCells {
    private HouseSurface house;
    private float cell;

    /** The rest is on {@code house}. */
    void on(HouseSurface house) {
        this.house = house;
        cell = house.cell();
    }

    float size() { return cell; }

    int columnAt(float x) { return (int) Math.floor(x / cell); }
    int rowAt(float y) { return (int) Math.floor((FLOOR_Y - y) / cell); }
    /** The middle of a column. */
    float middleOf(int column) { return (column + 0.5f) * cell; }

    /** How many rows of cells the house has in {@code column}; -1 beside it. */
    int rowsIn(int column) {
        float top = house.topOver(middleOf(column));
        return top == Float.MAX_VALUE ? -1 : (int) Math.floor((FLOOR_Y - top) / cell + 0.5f);
    }

    /** Adds the body's cell in {@code column}, {@code row} rows over the floor, to {@code batch} as it leans and is squashed. */
    void add(ShapeBatch batch, int column, int row) {
        float left = column * cell, right = left + cell, bottom = FLOOR_Y - row * cell, top = bottom - cell;
        batch.quad(x(left, top), y(left, top), x(right, top), y(right, top), x(right, bottom), y(right, bottom), x(left, bottom), y(left, bottom));
    }

    /** Adds the cell beside the house that holds {@code x}, {@code y} in the scene. */
    void addLoose(ShapeBatch batch, float x, float y) {
        float left = columnAt(x) * cell, bottom = FLOOR_Y - rowAt(y) * cell;
        batch.box(house.px(left), house.py(bottom - cell), house.px(left + cell), house.py(bottom));
    }

    private float x(float x, float y) { return house.px(house.drawnX(x, y)); }
    private float y(float x, float y) { return house.py(house.drawnY(x, y)); }
}
