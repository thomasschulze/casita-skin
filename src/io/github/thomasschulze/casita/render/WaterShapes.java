// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * The water on the house in a frame, gathered from everywhere on it and painted in a fill for each layer: the shade under
 * its drops, films so thin that only where they lie over each other they look like water, and the light in it. Main
 * thread only.
 */
final class WaterShapes {
    static final int FILMS = 3;
    final ShapeBatch shade = new ShapeBatch(), light = new ShapeBatch();
    final ShapeBatch[] films = new ShapeBatch[FILMS];

    WaterShapes() { for (int i = 0; i < FILMS; i++) films[i] = new ShapeBatch(); }

    void start() {
        shade.start();
        for (ShapeBatch film : films) film.start();
        light.start();
    }

    /** Paints it as round drops or, on Pixel Casita, as cells. */
    void paint(Painter painter, boolean cells, WaterLook look) {
        shade.paint(painter, !cells, look.dark(cells ? 0.26f : 0.2f));
        for (ShapeBatch film : films) film.paint(painter, true, look.light(0.11f));
        light.paint(painter, !cells, look.light(cells ? 0.62f : 0.8f));
    }
}
