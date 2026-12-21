// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.awt.geom.AffineTransform;
import java.util.ArrayDeque;
import java.util.Deque;

/** Where a canvas stands after all the moves, turns and stretches a painter was asked for, for the painters that record what is drawn. */
final class MovedCanvas {
    private final Deque<AffineTransform> saved = new ArrayDeque<>();
    private AffineTransform canvas = new AffineTransform();

    /** From what is drawn now to the screen. */
    AffineTransform toScreen() { return canvas; }
    boolean isAllRestored() { return saved.isEmpty(); }

    void save() { saved.push(new AffineTransform(canvas)); }
    void restore() { canvas = saved.pop(); }
    void translate(float dx, float dy) { canvas.translate(dx, dy); }
    void rotate(float degrees) { canvas.rotate(Math.toRadians(degrees)); }
    void scale(float sx, float sy) { canvas.scale(sx, sy); }
}
