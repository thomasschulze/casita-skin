// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * Where a canvas stands while things are drawn one after another, each around 0, 0: it moves on from the last thing to the
 * next, which takes one move, and a stretch if they differ in size, for each instead of a save and a restore around them. Main thread only.
 */
final class Standpoint {
    private float x, y, stretchX, stretchY;

    /**
     * Starts at the canvas's own 0, 0. {@code stretchX} and {@code stretchY} are how far it is stretched already, by which the
     * positions still have to be divided: 1 if the caller divides them itself.
     */
    void start(float stretchX, float stretchY) {
        x = 0;
        y = 0;
        this.stretchX = stretchX;
        this.stretchY = stretchY;
    }

    /** Moves the canvas on to {@code toX}, {@code toY}, measured before the stretch this was started with and any since. */
    void moveTo(Painter painter, float toX, float toY) {
        painter.translate((toX - x) / stretchX, (toY - y) / stretchY);
        x = toX;
        y = toY;
    }

    /** Stretches the canvas where it stands to {@code toX} and {@code toY} times its size before any stretch, mirrored where negative. */
    void stretchTo(Painter painter, float toX, float toY) {
        if (toX != stretchX || toY != stretchY) painter.scale(toX / stretchX, toY / stretchY);
        stretchX = toX;
        stretchY = toY;
    }
}
