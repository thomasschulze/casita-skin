// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * Where a canvas stands while things are drawn one after another, each around 0, 0: it moves on from the last thing to the
 * next, which takes one move for each instead of a save, a move and a restore. Main thread only.
 */
final class Standpoint {
    private float x, y, stretchX, stretchY;

    /** Starts at the canvas's own 0, 0, on a canvas already stretched by {@code stretchX} and {@code stretchY}. */
    void start(float stretchX, float stretchY) {
        x = 0;
        y = 0;
        this.stretchX = stretchX;
        this.stretchY = stretchY;
    }

    /** Moves the canvas on to {@code toX}, {@code toY}, measured before it was stretched. */
    void moveTo(Painter painter, float toX, float toY) {
        painter.translate((toX - x) / stretchX, (toY - y) / stretchY);
        x = toX;
        y = toY;
    }

    /** Stretches the canvas where it stands to {@code stretch} times as tall as it was at first. */
    void stretchDown(Painter painter, float stretch) {
        if (stretch != stretchY) painter.scale(1, stretch / stretchY);
        stretchY = stretch;
    }
}
