// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;
import io.github.thomasschulze.casita.animation.SnowCover;

/**
 * Snow on Pixelguy, his car and his parachute, in their cells: patches on the topmost ones that wax and wane slowly, and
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

    private final ShapeBatch light = new ShapeBatch(), shade = new ShapeBatch();
    private final Rounds rounds = new Rounds();
    private SpriteSurface sprite;
    /** Cells side by side at one height, which are one shape: from where to where, in which row, and whether two high. */
    private int from, to, row;
    private boolean high;

    /** Draws the snow on {@code sprite}, {@code share} of what it can carry, 0 to 1, {@code seconds} into the show, with flakes that settle while any are {@code falling}. */
    void draw(Painter painter, SpriteSurface sprite, float seconds, float share, SnowCover snow, boolean falling, SnowLook look) {
        this.sprite = sprite;
        light.start();
        shade.start();
        float slush = snow.amount() > 0 ? snow.mix(0, 1) / snow.amount() : 0;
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
            if (sprite.faceSide() > 0) patches(seconds, sprite.first() + 1, first - 1, lowest, first, 5, 0.3f + less, 7);
            else patches(seconds, last + 1, sprite.last() - 1, lowest, last, 5, 0.3f + less, 7);
        } else {
            boolean car = sprite.kind() == SpriteSurface.Kind.SPORTS_CAR;
            patches(seconds, sprite.first() + 1, sprite.last() - 1, lowest, sprite.first(), 4, (car ? 0.24f : 0.36f) + less, car ? 2 : 1);
        }
        if (falling) for (int i = 0; i < 2; i++) settle(seconds, i, lowest);
        shade.paint(painter, false, look.shade());
        light.paint(painter, false, look.lit(slush));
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
    private static float lying(double seconds, int column, int thing) {
        float across = column / PATCH + 50 * thing;
        int patch = (int) Math.floor(across);
        return Easing.mix(patch(seconds, patch), patch(seconds, patch + 1), Easing.smooth(across - patch));
    }

    private static float patch(double seconds, int patch) {
        double at = seconds / CHANGES_S + 0.37 * patch;
        int step = (int) Math.floor(at);
        return Easing.mix(Easing.noise(patch * 131 + step, Salt.SNOW_SPRITE), Easing.noise(patch * 131 + step + 1, Salt.SNOW_SPRITE), Easing.smooth((float) (at - step)));
    }

    /** A flake comes down on the topmost cell of a column. */
    private void settle(double seconds, int i, int lowest) {
        float period = 2.1f + 0.4f * i;
        rounds.at(seconds, period, 0.5 * i);
        int n = 20 * sprite.kind().ordinal() + rounds.seed(i);
        int column = sprite.first() + 2 + (int) (Easing.noise(n, Salt.SNOW_SPRITE, 1) * Math.max(0, sprite.last() - sprite.first() - 4)), top = sprite.topAt(column);
        float left = period - rounds.age();
        if (top < 0 || top > lowest || left > 1.3f || sprite.beforeFace(column, top)) return;
        int where = column + Math.round(3 * (float) Math.sin(3 * left + n) * Math.min(1, 2 * left)), row = top - 2 - Math.round(26 * left);
        // Not before a higher part of the sprite, such as his face.
        for (int beside = where; beside < where + 2; beside++) if (sprite.topAt(beside) >= 0 && row + 2 > sprite.topAt(beside)) return;
        sprite.addCells(light, where, row, 2);
    }
}
