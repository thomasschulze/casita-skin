// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Pixelguy;
import io.github.thomasschulze.casita.animation.Rope;
import io.github.thomasschulze.casita.animation.Salt;
import io.github.thomasschulze.casita.animation.Wetness;

/**
 * The rain on Pixelguy and what comes with him, in his cells: drops that burst on the topmost cells of a sprite, drops that gather
 * where it hangs free and fall, water that runs along a car to its nose, and drops that slip down his rope. It reads
 * all places on a sprite off the {@link SpriteSurface}, so it knows nothing of what its frame shows, and those on the
 * rope off the {@link Rope}. One fill for each thing. Main thread only.
 */
final class RainOnSprites {
    /** How many cells wide and high a drop is. */
    private static final int DROP = 2;
    /** How long a burst lasts, how long each of its steps shows and how long before it the drop is seen to come down, in seconds. */
    private static final float SPLASH_S = 0.28f, STEP_S = 0.07f, FALL_S = 0.06f;
    /** How fast a drop falls from a sprite, in cells a second squared. */
    private static final float GRAVITY = RainOnHouse.DROP_GRAVITY * Pixelguy.CELLS_PER_HOUSE;
    /** How far down Pixelguy the drops land, as a share of his height: his head and his shoulders take them, his feet none. */
    private static final float SHOULDERS = 0.55f;
    /** How far a drop falls at the most from what holds on to the house, in cells, so that none runs over its face, and how far from the rope. */
    private static final int FALLS_HELD = 14, FALLS_FROM_ROPE = 22;
    /** The least room under a cell for a drop to hang there, in cells. */
    private static final int ROOM = 9;
    /** How many drops of one kind each sprite has numbers for. */
    private static final int LANES = 20;
    /** How many runs of water a car has at the most, as many as the wettest rain gives it in {@link #draw}. */
    private static final int RUNS = 4;
    /** How often a drop falls from one place, in seconds: rarely enough that it reaches the floor from high up. */
    private static final float DRIP_S = 2.1f;
    /** How long it takes the water to run along the car, and in all until the next, in seconds. */
    private static final float RUNS_S = 2.3f, RUN_PERIOD_S = 2.8f;
    /** How long a drop takes down the rope, waits at its knot, and in all until the next, in seconds. */
    private static final float SLIPS_S = 1.7f, WAITS_S = 0.4f, ROPE_PERIOD_S = 2.6f;
    /** How many drops the rope has at the most. */
    private static final int ROPE_LANES = 2;

    private final ShapeBatch drops = new ShapeBatch();
    private final Rounds rounds = new Rounds();
    private final LooseDrops loose = new LooseDrops(LANES * SpriteSurface.Kind.values().length);
    private final LooseDrops fromRope = new LooseDrops(ROPE_LANES);
    /**
     * The runs along a car that began while there was too little water for them, that had not let go of it as it was thrown, or that began in its
     * flight: nothing comes of them once there is more or it is down, and the next begins on its roof or windscreen.
     */
    private final SpentRounds ended = new SpentRounds(LANES * SpriteSurface.Kind.values().length);
    /** The bursts that a car did not carry yet, as it gathers them anew after its flight: each begins with its next drop, never halfway. */
    private final SpentRounds missed = new SpentRounds(LANES * SpriteSurface.Kind.values().length);
    /** The drops that would have come down the rope, had there been water enough for them as they began: the next begins at its top. */
    private final SpentRounds notOnRope = new SpentRounds(ROPE_LANES);
    private SpriteSurface sprite;
    private float lean;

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
        int lanes = LANES * sprite.kind().ordinal(), bursting = Math.round(splashes * sprite.carries());
        for (int i = 0; rainfall != Rainfall.NONE && i < splashes; i++) {
            bursts(seconds, lanes + i);
            if (i >= bursting) missed.spend(lanes + i, rounds.number());
            else if (!missed.isSpent(lanes + i, rounds.number())) splash(i, lanes + i);
        }
        boolean car = sprite.kind().isCar();
        for (int i = 0; drips && i < (car ? RUNS : falling); i++) {
            if (car) runAlong(seconds, i, lanes + i, i < falling);
            else drip(seconds, i, lanes + i);
        }
        paint(painter, look);
    }

    /** Draws the drops that fell from the nose of a car that is {@link SpriteSurface#gone gone} and have not reached the floor yet, {@code seconds} into the show. All other water on it ends its run. */
    void drawFalling(Painter painter, SpriteSurface sprite, float seconds, WaterLook look) {
        this.sprite = sprite;
        drops.start();
        for (int i = 0; i < RUNS; i++) {
            int lane = LANES * sprite.kind().ordinal() + i;
            runsAlong(seconds, i, lane);
            if (loose.falls(lane, rounds.number(), seconds, sprite)) fallFromNose(lane, rounds.age() - RUNS_S);
            else ended.spend(lane, rounds.number());
        }
        paint(painter, look);
    }

    /** Draws the drops that slip down {@code rope} over the house {@code fit} places, gather at its knot and fall, each straight down from where the knot was as it was last seen to hang there. */
    void drawOnRope(Painter painter, Rope rope, FigureFit fit, float seconds, Wetness wet, WaterLook look) {
        drops.start();
        float cell = PixelguyGrid.cell(fit), floor = PixelguyGrid.floor(fit);
        int end = PixelguyGrid.cells(rope.end()), top = (int) Math.ceil(floor / cell), middle = PixelguyGrid.column(fit, 0);
        int count = Math.round(wet.mix(1, 1, 2, 2));
        for (int i = 0; i < ROPE_LANES; i++) {
            rounds.at(seconds, ROPE_PERIOD_S, 0.5 * i);
            if (i >= count) notOnRope.spend(i, rounds.number());
            if (notOnRope.isSpent(i, rounds.number())) continue;
            float t = rounds.age(), fall = t - SLIPS_S - WAITS_S;
            int column, row, high = DROP + 1;
            if (t < SLIPS_S) {
                row = Math.round(Easing.mix(top, end + RopeRenderer.KNOT - 1, t / SLIPS_S)) + high;
                column = middle + RopeRenderer.swing(rope, Math.max(end, row));
            } else if (fall < 0) {
                row = end;
                column = middle + RopeRenderer.swing(rope, end);
                fromRope.hang(i, rounds.number(), seconds, cell, column * cell, floor - row * cell);
                if (t < SLIPS_S + WAITS_S / 2) high = 1;
            } else {
                float down = 0.5f * GRAVITY * fall * fall;
                if (down >= FALLS_FROM_ROPE || !fromRope.falls(i, rounds.number(), seconds, cell)) continue;
                row = Math.round((floor - fromRope.y(i)) / cell) - Math.round(down);
                if (row <= 6) continue;
                // The knot comes down faster than the drop, as the rope rushes in or bounces, and has passed it.
                if (row > end + RopeRenderer.KNOT) {
                    fromRope.forget(i);
                    continue;
                }
                column = Math.round(fromRope.x(i) / cell);
            }
            drops.box(column * cell, floor - row * cell, (column + DROP) * cell, floor - (row - high) * cell);
        }
        paint(painter, look);
    }

    private void paint(Painter painter, WaterLook look) { drops.paint(painter, false, look.light(0.88f)); }

    private void add(int column, int row, int size) { sprite.addCells(drops, column, row, size); }

    /** A column between the sprite's first and last, {@code share} of the way across, 0 to 1. */
    private int columnAt(float share) { return sprite.first() + 1 + (int) (share * Math.max(0, sprite.last() - sprite.first() - 2)); }

    /** Takes {@link #rounds} to where the drop of that {@code lane} that comes down and bursts is. */
    private void bursts(double seconds, int lane) { rounds.at(seconds, 0.62f + 0.4f * Easing.noise(lane, Salt.WET_SPRITE, 0), Easing.noise(lane, Salt.WET_SPRITE, 1)); }

    /** The {@code i}th drop bursts on the topmost cell of a column, where {@link #rounds} has it, with the noise of {@code lane}. */
    private void splash(int i, int lane) {
        float age = rounds.age() - FALL_S;
        if (age > SPLASH_S) return;
        int column = columnAt(Easing.fraction(i * 0.618f + 0.5f * Easing.noise(rounds.seed(lane), Salt.WET_SPRITE, 2))), row = sprite.topAt(column);
        float lowest = sprite.kind() == SpriteSurface.Kind.PIXELGUY ? SHOULDERS : 1;
        if (!sprite.topWithin(column, lowest)) return;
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
        if (!sprite.before(column, row - 1, size)) add(column, row, size);
    }

    /** Water runs from the car's roof or windscreen along its topmost cells, over the bonnet, and falls from its nose, if there is {@code enough} of it for this run. */
    private void runAlong(float seconds, int i, int lane, boolean enough) {
        runsAlong(seconds, i, lane);
        if (!enough) ended.spend(lane, rounds.number());
        if (ended.isSpent(lane, rounds.number())) return;
        float t = rounds.age(), p = t / RUNS_S;
        int ahead = sprite.mirrored() ? -1 : 1, roof = ahead > 0 ? sprite.first() : sprite.last(), front = ahead > 0 ? sprite.last() : sprite.first(), nose = front - 3 * ahead;
        while (sprite.topAt(roof) != sprite.highest()) roof += ahead;
        if (p < 1) {
            float from = roof + 0.35f * (front - roof) * Easing.noise(rounds.seed(lane), Salt.WET_SPRITE, 6);
            int column = Math.round(Easing.mix(from, nose, p * (0.4f + 0.6f * p)));
            for (int k = 0; k < 3; k++) {
                int at = column - k * ahead;
                if ((at - roof) * ahead > 0 && sprite.topAt(at) >= 0) add(at, sprite.topAt(at), k == 0 ? DROP : 1);
            }
            return;
        }
        if (!loose.falls(lane, rounds.number(), seconds, sprite)) loose.hang(lane, rounds.number(), seconds, sprite, nose, sprite.underAt(nose));
        fallFromNose(lane, t - RUNS_S);
    }

    /** Takes {@link #rounds} to where the water of the {@code i}th run along a car is. */
    private void runsAlong(float seconds, int i, int lane) { rounds.at(seconds, RUN_PERIOD_S, 0.618 * i + 0.2 * Easing.noise(lane, Salt.WET_SPRITE, 5)); }

    /** The drop of that {@code lane} falls, {@code t} seconds after it let go of the nose, and is gone at the floor. */
    private void fallFromNose(int lane, float t) {
        int row = sprite.rowAt(loose.y(lane)) + Math.round(0.5f * GRAVITY * t * t);
        if (row + DROP <= sprite.ground()) add(sprite.columnAt(loose.x(lane)), row, DROP);
    }

    /**
     * A drop gathers under a cell that hangs free, such as a hand's, a hem's or the canopy's rim, and falls to the floor. It falls only if it was
     * seen to hang until it let go, and once it is out of sight nothing more comes of it in its round.
     */
    private void drip(float seconds, int i, int lane) {
        rounds.at(seconds, DRIP_S, 0.618 * i + Easing.noise(lane, Salt.WET_SPRITE, 3));
        float t = rounds.age() - 0.25f;
        if (t < 0) return;
        int round = rounds.number();
        if (t < 0.35f) {
            int free = freeColumn(rounds.seed(lane), sprite.kind() == SpriteSurface.Kind.PARACHUTE);
            if (free < 0) {
                loose.forget(lane);
                return;
            }
            loose.hang(lane, round, seconds, sprite, free, sprite.underAt(free));
            add(free, sprite.underAt(free), t < 0.15f ? 1 : DROP);
            return;
        }
        if (!loose.falls(lane, round, seconds, sprite)) return;
        int column = sprite.columnAt(loose.x(lane)), from = sprite.rowAt(loose.y(lane)), ground = sprite.ground();
        float fall = t - 0.35f, down = 0.5f * GRAVITY * fall * fall;
        if (sprite.held() && down > FALLS_HELD) {
            loose.forget(lane);
            return;
        }
        int row = from + 1 + Math.round(down);
        if (row + DROP + 1 <= ground) {
            // He may have turned his face to where it falls.
            if (overFace(column, row) || overFace(column + DROP - 1, row)) {
                loose.forget(lane);
                return;
            }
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

    private boolean overFace(int column, int row) { return sprite.topAt(column) >= 0 && row + DROP > sprite.topAt(column) && sprite.beforeFace(column, row); }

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
