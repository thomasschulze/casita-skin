// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * Where the things of one kind are that fall fast and lean with the wind, such as raindrops: each falls from above the
 * top to below the bottom and comes round again somewhere else, its path bending as the gusts pull. All lean alike at any
 * moment, so they are drawn upright on a canvas turned that way. Holds the thing last {@link #place placed}, so a frame
 * allocates nothing. Main thread only.
 */
final class LeaningFall {
    private static final int X_SALT = 21, START_SALT = 22, PACE_SALT = 23;
    /** Of things that keep apart, how much of each one's share of the width is left free, and how far the shares travel in a second, in shares. */
    private static final float APART_GAP = 0.4f, APART_DRIFT = 0.024f;

    private float width, height, lean, gust, cos, sin, x, footX, footY, down, standX, standY, standStretch;
    private double seconds, blownBy;

    /** Turns the canvas as things fall that lean {@code lean} to the left for every step down, and up to {@code gust} more or less as the wind pulls. */
    void enter(Painter painter, float width, float height, double seconds, float lean, float gust) {
        this.width = width;
        this.height = height;
        this.seconds = seconds;
        this.lean = lean;
        this.gust = gust;
        blownBy = Gusts.blown(seconds);
        double turn = Math.atan(lean + gust * Gusts.at(seconds));
        cos = (float) Math.cos(turn);
        sin = (float) Math.sin(turn);
        standX = 0;
        standY = 0;
        standStretch = 1;
        painter.save();
        painter.rotate((float) Math.toDegrees(turn));
    }

    /** Places the {@code i}th thing, {@code length} long with its trail and falling about {@code pace} screen heights a second. */
    void place(int i, float pace, float length) { place(i, 0, 1, 0, 0, pace, length); }

    /**
     * Places the {@code k}th of {@code few} things that keep apart, numbered {@code i} as in {@link #place(int, float, float)}:
     * each comes in within its own share of the width, with a gap to the next share, and the shares slowly travel across
     * the screen, so that over time all come in everywhere but never two side by side.
     */
    void placeApart(int i, int k, int few, float pace, float length) { place(i, k, few, APART_GAP, APART_DRIFT, pace, length); }

    /** Places the {@code i}th thing within the middle of the {@code k}th of {@code few} shares of the width, leaving {@code gap} of it free, the shares travelling {@code drift} shares a second. */
    private void place(int i, int k, int few, float gap, float drift, float pace, float length) {
        double speed = pace * (0.85 + 0.3 * Easing.noise(i, PACE_SALT)) * height, run = height + length, start = Easing.noise(i, START_SALT);
        double falls = start + seconds * speed / run;
        int fall = (int) Math.floor(falls);
        double fallen = (falls - fall) * run, cameAt = (fall - start) * run / speed;
        // Where it comes in, as a share of the way across: in the middle of its share, as far along as the shares had
        // travelled when it came in. Round again only off the side.
        double share = (k + gap / 2 + (1 - gap) * Easing.noise(i * 7919 + fall, X_SALT) + drift * cameAt) / few;
        double across = width + 2 * length, at = share * across - blown(speed, fallen / speed);
        x = (float) (at - Math.floor(at / across) * across - length);
        down = (float) (fallen / height);
        footX = (float) (x * cos + fallen * sin);
        footY = (float) (fallen * cos - x * sin);
    }

    /**
     * Moves the turned canvas so that the thing last placed is drawn around 0, 0, {@code up} above its foot and
     * {@code stretch} times as long along its path as across, from wherever the canvas stood for the thing before: that
     * takes no save and restore for each, and things alike take one move each.
     */
    void standAtThing(Painter painter, float up, float stretch) {
        float toX = footX, toY = footY - up;
        painter.translate(toX - standX, (toY - standY) / standStretch);
        if (stretch != standStretch) painter.scale(1, stretch / standStretch);
        standX = toX;
        standY = toY;
        standStretch = stretch;
    }

    /** How far a thing falling at {@code speed} has blown to the left in the last {@code since} seconds, in {@code speed}'s unit. */
    private double blown(double speed, double since) { return speed * (lean * since + gust * (float) (blownBy - Gusts.blown(seconds - since))); }

    /** Draws {@code field} falling about {@code pace} screen heights a second, leaning as all here do, and thinned out by {@code sheets} between two {@link RainSheets}. */
    void drawField(Painter painter, PatchField field, float pace, float sheets, int color) {
        double speed = pace * height;
        field.draw(painter, width, height, -blown(speed, seconds), speed * seconds, cos, sin, sheets, seconds, color);
    }

    /** Where the thing is across the screen, 0 (left) to 1. */
    float across() { return x / width; }
    /** How far down the screen the thing's foot is, 0 (top) to 1. */
    float down() { return down; }
    /** The thing's foot on the turned canvas. */
    float footX() { return footX; }
    float footY() { return footY; }
    /** The angle the canvas is turned by. */
    float cos() { return cos; }
    float sin() { return sin; }
}
