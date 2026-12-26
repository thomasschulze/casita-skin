// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;

/**
 * Snow on Pixelguy, the sports cars and his parachute, in their cells: patches on the topmost ones that wax and wane slowly, and
 * a flake or two that settles. On him it lies on his hair, his shoulders and his hood, never on his arms, his hands or before his face.
 * It reads all places off the {@link SpriteSurface}. Two fills for each thing. Main thread only.
 */
final class SnowOnSprites {
    /** How many cells deep Pixelguy's hair catches snow, from its top. */
    private static final int HAIR = 11;
    /** How far down each thing the snow lies, as a share of its height. */
    private static final float DOWN_HIM = 0.5f, DOWN_THINGS = 0.75f;
    /** How many cells wide a patch is about, and how long it takes to change, in seconds. */
    private static final float PATCH = 3.4f, CHANGES_S = 5.5f;
    /** How much less lies, of 1, where no snow is left, and in slush. */
    private static final float NONE_LEFT = 0.7f, SLUSH = 0.14f;
    /** How many flakes settle in turn, and how long each is seen to come down, in seconds. */
    private static final int FLAKES = 2;
    private static final float SETTLES_S = 1.3f;

    private final ShapeBatch light = new ShapeBatch(), shade = new ShapeBatch();
    private final Rounds rounds = new Rounds();
    /** The flakes that were on their way down to a car as it flew: they do not turn up halfway once it has landed. */
    private final SpentRounds missed = new SpentRounds(FLAKES * SpriteSurface.Kind.values().length);
    private SpriteSurface sprite;
    /** Cells side by side at one height, which are one shape: from where to where, in which row, and whether two high. */
    private int from, to, row;
    private boolean high;

    /** Draws the snow on {@code sprite}, {@code share} of what it can carry, 0 to 1, {@code seconds} into the show, with flakes that settle while any are {@code falling}. */
    void draw(Painter painter, SpriteSurface sprite, float seconds, float share, float slush, boolean falling, SnowLook look) {
        this.sprite = sprite;
        light.start();
        shade.start();
        boolean him = sprite.kind() == SpriteSurface.Kind.PIXELGUY;
        int lowest = sprite.highest() + (int) ((him ? DOWN_HIM : DOWN_THINGS) * (sprite.lowest() - sprite.highest()));
        float less = NONE_LEFT * (1 - share) + SLUSH * slush;
        if (him) {
            int crown = crown();
            if (crown < 0) return;
            int first = crown, last = crown, deep = sprite.topAt(crown) + HAIR;
            while (hair(first - 1, deep)) first--;
            while (hair(last + 1, deep)) last++;
            patches(seconds, first, last, lowest, first, 4, 0.36f + less, 0);
            // Behind his head lie his shoulders and his hood.
            if (sprite.faceSide() > 0) patches(seconds, sprite.first(), first - 1, lowest, first, 5, 0.3f + less, 7);
            else patches(seconds, last + 1, sprite.last(), lowest, last, 5, 0.3f + less, 7);
        } else {
            boolean car = sprite.kind().isCar();
            patches(seconds, sprite.first(), sprite.last(), lowest, sprite.first(), 4, (car ? 0.24f : 0.36f) + less, sprite.kind().ordinal());
        }
        if (falling) for (int i = 0; i < FLAKES; i++) settle(seconds, i, lowest);
        shade.paint(painter, false, look.shade());
        light.paint(painter, false, look.lit(slush));
    }

    /** Ends the flakes that would be on their way down to {@code sprite}, {@code seconds} into the show, as it is {@link SpriteSurface#gone gone}. */
    void miss(SpriteSurface sprite, float seconds) {
        for (int i = 0; i < FLAKES; i++) if (untilItSettles(seconds, i) <= SETTLES_S) missed.spend(lane(sprite, i), rounds.number());
    }

    private static int lane(SpriteSurface sprite, int i) { return FLAKES * sprite.kind().ordinal() + i; }

    /** Takes {@link #rounds} to where the {@code i}th flake is, and says in how many seconds it settles. */
    private float untilItSettles(double seconds, int i) {
        float period = 2.1f + 0.4f * i;
        rounds.at(seconds, period, 0.5 * i);
        return period - rounds.age();
    }

    /** The column where his hair reaches highest, or -1 if all of it is under his arms or he is upside down. */
    private int crown() {
        int crown = -1;
        for (int column = sprite.first(); column <= sprite.last(); column++) {
            if (sprite.hairAtTop(column) && (crown < 0 || sprite.topAt(column) < sprite.topAt(crown))) crown = column;
        }
        return crown;
    }

    /** Whether the hair goes on in {@code column}, no deeper than {@code deep}. */
    private boolean hair(int column, int deep) { return sprite.hairAtTop(column) && sprite.topAt(column) < deep; }

    /** Adds the patches in the columns from {@code first} to {@code last}, down to {@code lowest}, where it is no skin, the slope is at most {@code steep} and more lies than {@code least}; {@code thing} tells its patches from others', counted from {@code origin}. */
    private void patches(double seconds, int first, int last, int lowest, int origin, int steep, float least, int thing) {
        to = Integer.MIN_VALUE;
        for (int column = Math.max(first, sprite.first() + 1); column <= Math.min(last, sprite.last() - 1); column++) {
            int top = sprite.topAt(column), before = sprite.topAt(column - 2), after = sprite.topAt(column + 2);
            if (top < 0 || top > lowest || sprite.skinAtTop(column) || before < 0 || after < 0 || Math.abs(before - after) > steep) continue;
            float lies = lying(seconds, Math.abs(column - origin), thing);
            if (lies < least) continue;
            boolean thick = lies - least > 0.26f;
            if (column == to + 1 && top == row && thick == high) {
                to = column;
                continue;
            }
            endRun();
            from = to = column;
            row = top;
            high = thick;
        }
        endRun();
    }

    private void endRun() {
        if (to == Integer.MIN_VALUE) return;
        int wide = to - from + 1, over = high ? 2 : 1;
        sprite.addCells(shade, from, row, wide, 1);
        sprite.addCells(light, from, row - over, wide, over);
        to = Integer.MIN_VALUE;
    }

    /** How much snow lies {@code column} cells along, 0 to 1. */
    private float lying(double seconds, int column, int thing) {
        float across = column / PATCH + 50 * thing;
        int patch = (int) Math.floor(across);
        return Easing.mix(patch(seconds, patch), patch(seconds, patch + 1), Easing.smooth(across - patch));
    }

    private float patch(double seconds, int patch) {
        rounds.at(seconds, CHANGES_S, 0.37 * patch);
        return Easing.smoothNoise(patch * 131 + rounds.number(), rounds.share(), Salt.SNOW_SPRITE, 0);
    }

    /** A flake comes down on the topmost cell of a column. */
    private void settle(double seconds, int i, int lowest) {
        float left = untilItSettles(seconds, i);
        if (left > SETTLES_S || missed.isSpent(lane(sprite, i), rounds.number())) return;
        int n = 20 * sprite.kind().ordinal() + rounds.seed(i);
        int column = sprite.first() + 2 + (int) (Easing.noise(n, Salt.SNOW_SPRITE, 1) * Math.max(0, sprite.last() - sprite.first() - 4)), top = sprite.topAt(column);
        if (top < 0 || top > lowest || sprite.beforeFace(column, top)) return;
        int where = column + Math.round(3 * (float) Math.sin(3 * left + n) * Math.min(1, 2 * left)), row = top - 2 - Math.round(26 * left);
        // Not before a higher part of the sprite, such as his face.
        if (!sprite.before(where, row, 2)) sprite.addCells(light, where, row, 2);
    }
}
