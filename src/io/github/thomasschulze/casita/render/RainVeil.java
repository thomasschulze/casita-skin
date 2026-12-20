// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * The fine rain far off: patches of many pale streaks, side by side over the whole screen, sliding down together. All the
 * streaks of a patch are one outline, so hundreds of them cost a few dozen calls.
 */
final class RainVeil {
    /** A patch's side as a share of the screen's shorter side, and how many streaks it holds. */
    private static final float PATCH = 0.6f;
    private static final int STREAKS = 64;
    /** A streak's length and width in patches, and how much shorter and longer some are. A long one hangs out below its patch. */
    private static final float LENGTH = 0.125f, WIDTH = 0.0038f, SHORTEST = 0.6f, LONGEST = 1.4f;
    /** How fast it falls next to the drops nearer by, and how strong it shows. */
    private static final float PACE = 0.6f, STRENGTH = 0.42f;
    /** An outline's units across a patch, about a tablet's pixels, so a painter that makes it an image makes a sharp one. */
    private static final float UNITS = 480;
    /** The patches take turns, so no two next to each other are alike. */
    private static final Outline[] PATCHES = {patch(31), patch(32), patch(33)};

    private RainVeil() {}

    /** Draws the veil on a canvas turned as the rain falls, by the angle of {@code cos} and {@code sin}. */
    static void draw(Painter painter, float width, float height, double seconds, Rainfall rainfall, int color, float cos, float sin) {
        float size = PATCH * Math.min(width, height);
        // How far the whole veil has come since the clock began. The patches stand in rows on the screen and each leans by itself.
        double speed = rainfall.speed * PACE * height, down = speed * seconds, left = rainfall.blown(speed, seconds, seconds);
        float reach = 1 + LONGEST * LENGTH;
        int firstColumn = (int) Math.floor(left / size - 1), lastColumn = (int) Math.floor((left + width) / size + reach * Math.max(0, sin));
        int firstRow = (int) Math.floor(-down / size - reach - Math.max(0, sin)), lastRow = (int) Math.floor((height - down) / size);
        float unit = size / UNITS, lastX = 0, lastY = 0;
        painter.save();
        painter.scale(unit, unit);
        for (int column = firstColumn; column <= lastColumn; column++) {
            for (int row = firstRow; row <= lastRow; row++) {
                float x = (float) (column * (double) size - left), y = (float) (row * (double) size + down);
                float turnedX = (x * cos + y * sin) / unit, turnedY = (y * cos - x * sin) / unit;
                painter.translate(turnedX - lastX, turnedY - lastY);
                painter.fillOutline(PATCHES[Math.floorMod(column + 2 * row, PATCHES.length)],
                        Colors.fade(color, STRENGTH * rainfall.far * rainfall.densityAt((x + size / 2) / width, seconds)));
                lastX = turnedX;
                lastY = turnedY;
            }
        }
        painter.restore();
    }

    /** A patch of streaks hung on one thread: it runs along their tops and back the same way, so it has no width itself. */
    private static Outline patch(int salt) {
        float[] points = new float[2 * 6 * STREAKS];
        int at = 0;
        for (int i = 0; i < STREAKS; i++) at = add(points, at, x(i, salt), y(i, salt));
        for (int i = STREAKS - 1; i >= 0; i--) {
            float x = x(i, salt), y = y(i, salt), size = SHORTEST + (LONGEST - SHORTEST) * Easing.noise(i, salt + 200);
            float length = size * LENGTH * UNITS, wide = size * WIDTH * UNITS;
            at = add(points, at, x, y);
            at = add(points, at, x + wide / 2, y + 0.75f * length);
            at = add(points, at, x, y + length);
            at = add(points, at, x - wide / 2, y + 0.75f * length);
            at = add(points, at, x, y);
        }
        return Outline.roundedPolygon(points, new float[points.length / 2]);
    }

    private static int add(float[] points, int at, float x, float y) {
        points[at] = x;
        points[at + 1] = y;
        return at + 2;
    }

    /** Where the {@code i}th streak hangs: spread unevenly, but with no large gaps. */
    private static float x(int i, int salt) { return (i + Easing.noise(i, salt)) / STREAKS * UNITS; }

    private static float y(int i, int salt) { return Easing.fraction(i * 0.618f + 0.35f * Easing.noise(i, salt + 100)) * UNITS; }
}
