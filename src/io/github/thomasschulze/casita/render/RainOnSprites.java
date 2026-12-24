// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Pixelguy;
import io.github.thomasschulze.casita.animation.Rope;
import io.github.thomasschulze.casita.animation.Salt;
import io.github.thomasschulze.casita.animation.Wetness;

/**
 * The rain on Pixelguy and his things, in his cells: drops that burst on the topmost cells of a sprite, drops that gather
 * where it hangs free and fall, water that runs along his car to its nose, and drops that slip down his rope. It reads
 * all places off the {@link SpriteSurface}, so it knows nothing of what a frame shows. One fill for each thing. Main
 * thread only.
 */
final class RainOnSprites {
    /** How many cells wide and high a drop is. */
    private static final int DROP = 2;
    /** How long a burst lasts, how long each of its steps shows and how long before it the drop is seen to come down, in seconds. */
    private static final float SPLASH_S = 0.28f, STEP_S = 0.07f, FALL_S = 0.06f;
    /** How fast a drop falls from a sprite, in cells a second squared. */
    private static final float GRAVITY = 3.2f * Pixelguy.CELLS_PER_HOUSE;
    /** How far down Pixelguy the drops land, as a share of his height: his head and his shoulders take them, his feet none. */
    private static final float SHOULDERS = 0.55f;
    /** How far a drop falls at the most from what holds on to the house, in cells, so that none runs over its face, and how far from the rope. */
    private static final int FALLS_HELD = 14, FALLS_FROM_ROPE = 22;
    /** The least room under a cell for a drop to hang there, in cells. */
    private static final int ROOM = 9;
    /** How long it takes the water to run along the car, and in all until the next, in seconds. */
    private static final float RUNS_S = 2.3f, RUN_PERIOD_S = 2.8f;
    /** How long a drop takes down the rope, waits at its knot, and in all until the next, in seconds. */
    private static final float SLIPS_S = 1.7f, WAITS_S = 0.4f, ROPE_PERIOD_S = 2.6f;

    private final ShapeBatch drops = new ShapeBatch();
    private SpriteSurface sprite;
    private float lean;
    private int round;

    /** Draws the rain on {@code sprite}, from which it drips if it {@code drips}, {@code seconds} into the show, landing on it as long as any {@code rainfall} falls. */
    void draw(Painter painter, SpriteSurface sprite, boolean drips, float seconds, Wetness wet, Rainfall rainfall, WaterLook look) {
        this.sprite = sprite;
        lean = rainfall.lean;
        drops.start();
        int splashes, falling;
        switch (sprite.kind()) {
            case PIXELGUY:
                splashes = Math.round(wet.mix(1, 2, 5, 4));
                falling = Math.round(wet.mix(1, 1, 2, 2));
                break;
            case PARACHUTE:
                splashes = Math.round(wet.mix(2, 4, 8, 7));
                falling = Math.round(wet.mix(1, 3, 6, 5));
                break;
            default:
                splashes = Math.round(wet.mix(2, 5, 10, 9));
                falling = Math.round(wet.mix(1, 2, 4, 3));
                break;
        }
        int lanes = 20 * sprite.kind().ordinal();
        if (rainfall != Rainfall.NONE) for (int i = 0; i < splashes; i++) splash(seconds, i, lanes + i);
        for (int i = 0; drips && i < falling; i++) {
            if (sprite.kind() == SpriteSurface.Kind.SPORTS_CAR) runAlong(seconds, i, lanes + i);
            else drip(seconds, i, lanes + i);
        }
        paint(painter, look);
    }

    /** Draws the drops that slip down {@code rope} beside the house {@code fit} places, gather at its knot and fall. */
    void drawOnRope(Painter painter, Rope rope, FigureFit fit, float seconds, Wetness wet, WaterLook look) {
        drops.start();
        float cell = PixelguyGrid.cell(fit), floor = PixelguyGrid.floor(fit);
        int end = PixelguyGrid.cells(rope.end()), top = (int) Math.ceil(floor / cell), middle = PixelguyGrid.column(fit, 0);
        for (int i = 0; i < Math.round(wet.mix(1, 1, 2, 2)); i++) {
            float t = age(seconds, ROPE_PERIOD_S, 0.5 * i);
            int row, high = DROP + 1;
            if (t < SLIPS_S) {
                row = Math.round(Easing.mix(top, end + 5, t / SLIPS_S)) + high;
            } else {
                float fall = Math.max(0, t - SLIPS_S - WAITS_S), down = 0.5f * GRAVITY * fall * fall;
                row = end - Math.round(down);
                if (row <= 6 || down >= FALLS_FROM_ROPE) continue;
                if (t < SLIPS_S + WAITS_S / 2) high = 1;
            }
            int column = middle + RopeRenderer.swing(rope, Math.max(end, row));
            drops.box(column * cell, floor - row * cell, (column + DROP) * cell, floor - (row - high) * cell);
        }
        paint(painter, look);
    }

    private void paint(Painter painter, WaterLook look) { drops.paint(painter, false, look.light(0.88f)); }

    /** The time since the start of the {@link #round}th of what comes every {@code period} seconds, {@code offset} rounds ahead. */
    private float age(double seconds, float period, double offset) {
        double at = seconds / period + offset;
        round = (int) Math.floor(at);
        return (float) (at - round) * period;
    }

    private void add(int column, int row, int size) { sprite.addCells(drops, column, row, size); }

    /** A column between the sprite's first and last, {@code share} of the way across, 0 to 1. */
    private int columnAt(float share) { return sprite.first() + 1 + (int) (share * Math.max(0, sprite.last() - sprite.first() - 2)); }

    /** The {@code i}th drop bursts on the topmost cell of a column, with the noise of {@code lane}. */
    private void splash(double seconds, int i, int lane) {
        float age = age(seconds, 0.62f + 0.4f * Easing.noise(lane, Salt.WET_SPRITE, 0), Easing.noise(lane, Salt.WET_SPRITE, 1)) - FALL_S;
        if (age > SPLASH_S) return;
        float spread = i * 0.618f + 0.5f * Easing.noise(lane * 7919 + round, Salt.WET_SPRITE, 2);
        int column = columnAt(spread - (float) Math.floor(spread)), row = sprite.topAt(column);
        float lowest = sprite.kind() == SpriteSurface.Kind.PIXELGUY ? SHOULDERS : 1;
        if (row < 0 || row > sprite.highest() + lowest * (sprite.lowest() - sprite.highest())) return;
        if (age < 0) {
            int up = 1 + (int) (-age * RainOnHouse.FALLS * Pixelguy.CELLS_PER_HOUSE);
            for (int k = 0; k < 3; k++) addClear(column + Math.round(lean * (up + 2 * k)), row - up - 2 * k - DROP, DROP);
            return;
        }
        // It springs up to both sides and falls apart.
        switch ((int) (age / STEP_S)) {
            case 0:
                addClear(column - 1, row - 1, 1);
                addClear(column, row - 2, DROP);
                addClear(column + 2, row - 1, 1);
                break;
            case 1:
                addClear(column - 3, row - 4, DROP);
                addClear(column + 3, row - 5, DROP);
                addClear(column, row - 7, 1);
                break;
            case 2:
                addClear(column - 5, row - 6, DROP);
                addClear(column + 5, row - 6, DROP);
                addClear(column + 1, row - 9, 1);
                break;
            default:
                addClear(column - 6, row - 5, 1);
                addClear(column + 7, row - 5, 1);
                break;
        }
    }

    /** Adds a drop in the air, unless it would hang before the sprite, as before his face. */
    private void addClear(int column, int row, int size) {
        for (int at = column; at < column + size; at++) if (sprite.topAt(at) >= 0 && row + size > sprite.topAt(at) + 1) return;
        add(column, row, size);
    }

    /** Water runs from the car's roof along its topmost cells, over the windscreen and the bonnet, and falls from its nose. */
    private void runAlong(double seconds, int i, int lane) {
        float t = age(seconds, RUN_PERIOD_S, 0.618 * i + 0.2 * Easing.noise(lane, Salt.WET_SPRITE, 5)), p = t / RUNS_S;
        int roof = sprite.first(), nose = sprite.last() - 3;
        while (sprite.topAt(roof) != sprite.highest()) roof++;
        if (p < 1) {
            float from = roof + 0.35f * (sprite.last() - roof) * Easing.noise(lane * 7919 + round, Salt.WET_SPRITE, 6);
            int column = Math.round(Easing.mix(from, nose, p * (0.4f + 0.6f * p)));
            for (int k = 0; k < 3; k++) if (column - k > roof && sprite.topAt(column - k) >= 0) add(column - k, sprite.topAt(column - k), k == 0 ? DROP : 1);
            return;
        }
        int row = sprite.underAt(nose) + Math.round(0.5f * GRAVITY * (t - RUNS_S) * (t - RUNS_S));
        if (row + DROP <= sprite.ground()) add(nose, row, DROP);
    }

    /** A drop gathers under a cell that hangs free, such as a hand's, a hem's or the canopy's rim, and falls to the floor. */
    private void drip(double seconds, int i, int lane) {
        boolean canopy = sprite.kind() == SpriteSurface.Kind.PARACHUTE;
        float t = age(seconds, canopy ? 1.5f : 2.1f, 0.618 * i + Easing.noise(lane, Salt.WET_SPRITE, 3)) - 0.25f;
        int column = freeColumn(lane * 7919 + round, canopy);
        if (t < 0 || column < 0) return;
        int from = sprite.underAt(column), ground = sprite.ground();
        if (t < 0.35f) {
            add(column, from, t < 0.15f ? 1 : DROP);
            return;
        }
        float fall = t - 0.35f, down = 0.5f * GRAVITY * fall * fall;
        if (sprite.held() && down > FALLS_HELD) return;
        int row = from + 1 + Math.round(down);
        if (row + DROP + 1 <= ground) {
            add(column, row, DROP);
            add(column, row + 1, DROP);
            return;
        }
        float landed = fall - (float) Math.sqrt(2 * (ground - from) / GRAVITY);
        if (landed < STEP_S) {
            add(column, ground - DROP, DROP);
        } else if (landed < 0.16f) {
            add(column - 3, ground - 3, DROP);
            add(column + 3, ground - 3, DROP);
        }
    }

    /** The first of a few columns, by the noise of {@code n}, that hangs free in this frame, near the edges of a {@code canopy}, and never before his face; -1 if none does. */
    private int freeColumn(int n, boolean canopy) {
        for (int k = 0; k < 6; k++) {
            float share = Easing.noise(n + 104_729 * k, Salt.WET_SPRITE, 4);
            if (canopy) share = share < 0.5f ? 0.36f * share : 1 - 0.36f * (1 - share);
            int column = columnAt(share);
            if (sprite.topAt(column) < 0) continue;
            int under = sprite.underAt(column);
            if (sprite.ground() - under > ROOM && !sprite.beforeFace(column, under) && !sprite.beforeFace(column + DROP - 1, under)) return column;
        }
        return -1;
    }
}
