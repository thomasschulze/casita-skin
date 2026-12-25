// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;

/** Cells of dew that glint on the upper part of Pixelguy, his car and his parachute, and fade again. One fill for each thing. Main thread only. */
final class DewOnSprites {
    private static final int ON_HIM = 6, ON_THINGS = 14;
    /** How far down it lies, as a share of the thing's height, and for which share of its round a cell shows. */
    private static final float DOWN = 0.4f, SHOWS = 0.75f;

    private final ShapeBatch drops = new ShapeBatch();
    private final Rounds rounds = new Rounds();

    /** Draws the dew on {@code sprite}, {@code seconds} into the show, with {@code mist} of all there can be. */
    void draw(Painter painter, SpriteSurface sprite, float seconds, float mist, WaterLook look) {
        drops.start();
        boolean him = sprite.kind() == SpriteSurface.Kind.PIXELGUY;
        int most = him ? ON_HIM : ON_THINGS;
        for (int i = 0; i < Math.round(mist * most); i++) {
            rounds.at(seconds, 3.5f + 2 * Easing.noise(i, Salt.DEW, 4), 0.618 * i);
            if (rounds.share() > SHOWS) continue;
            int n = rounds.seed(i) + 40 * sprite.kind().ordinal();
            int column = sprite.first() + 2 + (int) (Easing.fraction(0.618f * i + 0.3f * Easing.noise(n, Salt.DEW, 5)) * (sprite.last() - sprite.first() - 4)), top = sprite.topAt(column), row = top + 1 + (n & 1);
            if (top < 0 || top > sprite.highest() + DOWN * (sprite.lowest() - sprite.highest()) || row >= sprite.underAt(column) || him && (sprite.skinAtTop(column) || sprite.beforeFace(column, row))) continue;
            sprite.addCells(drops, column, row, 1);
        }
        drops.paint(painter, false, look.light(0.88f));
    }
}
