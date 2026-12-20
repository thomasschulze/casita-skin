// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * Rain in three depths: a dense, pale veil of fine rain far off, drops between, and a few long soft ones near, before the
 * house. Each drop tapers toward its ends and leans the way it falls; gusts lean them all a little further and let go
 * again. Heavy rain comes in sheets that sweep across. Worked out from the clock alone. Immutable.
 */
final class Rain {
    private static final int X_SALT = 21, START_SALT = 22, PACE_SALT = 23, SIZE_SALT = 24;
    /** A drop's length and width as shares of the screen's shorter side, its pace next to the rain's and how strong it shows. */
    private static final float LENGTH = 0.066f, WIDTH = 0.0034f, STRENGTH = 0.62f;
    private static final float NEAR_LENGTH = 0.15f, NEAR_WIDTH = 0.0068f, NEAR_PACE = 1.5f, NEAR_STRENGTH = 0.42f;
    /** A near drop's heavy head: this much of its length. */
    private static final float HEAD_SHARE = 0.42f;

    private final RainVeil veil = new RainVeil();

    /** Of {@code rainfall} in {@code color}, what falls on {@code layer}'s side of the house. */
    void draw(Painter painter, float width, float height, float seconds, Rainfall rainfall, Layer layer, int color) {
        // Every drop leans alike, so all are drawn upright on a canvas turned that way.
        double turn = Math.atan(rainfall.lean + rainfall.gust * Gusts.at(seconds));
        float cos = (float) Math.cos(turn), sin = (float) Math.sin(turn);
        painter.save();
        painter.rotate((float) Math.toDegrees(turn));
        if (layer == Layer.IN_FRONT) {
            for (int i = 0; i < rainfall.near; i++) drawDrop(painter, width, height, seconds, rainfall, i, true, color, cos, sin);
        } else {
            if (rainfall.sheets > 0.5f) RainSheets.draw(painter, width, height, seconds, rainfall, color, cos, sin);
            veil.draw(painter, width, height, seconds, rainfall, color, cos, sin);
            for (int i = 0; i < rainfall.drops; i++) drawDrop(painter, width, height, seconds, rainfall, i, false, color, cos, sin);
        }
        painter.restore();
    }

    private static void drawDrop(Painter painter, float width, float height, double seconds, Rainfall rainfall, int i, boolean near, int color, float cos, float sin) {
        int drop = near ? -1 - i : i;
        float side = Math.min(width, height), size = 0.75f + 0.5f * Easing.noise(drop, SIZE_SALT);
        float length = (near ? NEAR_LENGTH : LENGTH) * rainfall.weight * size * side, wide = Math.max(1, (near ? NEAR_WIDTH : WIDTH) * rainfall.weight * size * side);
        double speed = rainfall.speed * (near ? NEAR_PACE : 1) * (0.85 + 0.3 * Easing.noise(drop, PACE_SALT)) * height, run = height + length;
        double falls = Easing.noise(drop, START_SALT) + seconds * speed / run;
        int fall = (int) Math.floor(falls);
        double fallen = (falls - fall) * run;
        // Round again only off the side; each fall starts somewhere else.
        double across = width + 2 * length, x = Easing.noise(drop * 7919 + fall, X_SALT) * across - rainfall.blown(speed, fallen / speed, seconds);
        x -= Math.floor(x / across) * across + length;
        float strength = (near ? NEAR_STRENGTH : STRENGTH) * (0.6f + 0.8f * Easing.noise(drop, SIZE_SALT)) * RainSheets.densityAt(x / width, seconds, rainfall.sheets);
        float footX = (float) (x * cos + fallen * sin), footY = (float) (fallen * cos - x * sin);
        float slim = near ? 0.36f * wide : wide / 2;
        painter.fillOval(footX - slim, footY - length, footX + slim, footY, Colors.fade(color, strength));
        if (near) painter.fillOval(footX - wide / 2, footY - HEAD_SHARE * length, footX + wide / 2, footY + 0.2f * wide, Colors.fade(color, 0.8f * strength));
    }
}
