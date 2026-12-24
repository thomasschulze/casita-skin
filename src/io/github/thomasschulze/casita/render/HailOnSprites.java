// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Bouts;
import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;
import java.util.Arrays;

/**
 * Hailstones that hop off Pixelguy, his car and his parachute, in their cells. Off him they hop away from the side he looks
 * to, so none passes his face. It reads all places off the {@link SpriteSurface}. Two fills for each thing. Main thread only.
 */
final class HailOnSprites {
    private static final int ON_HIM = 2, ON_THINGS = 6;
    /** How many stones each sprite has numbers for. */
    private static final int LANES = 20;
    /** How long a stone shows before it hits and at most after it, in seconds. */
    private static final float FALL_S = 0.1f, GONE_S = 0.85f;
    /** How fast it comes, how fast it hops up again and what pulls it down, in cells and seconds. */
    private static final float SPEED = 450, HOPS = 58, GRAVITY = 540, LEAN = 0.07f;
    /** How far down a thing it still hits, as a share of its height, and how far below its floor it is gone, in cells. */
    private static final float DOWN = 0.45f, BELOW = 60;

    /** How far down before the sprite a stone may still hop, in cells. */
    private static final int DEEP = 5;

    private final ShapeBatch light = new ShapeBatch(), shade = new ShapeBatch();
    private final Rounds rounds = new Rounds();
    private final LooseDrops loose = new LooseDrops(LANES * SpriteSurface.Kind.values().length);
    /** To which side each hops, -1 or 1. */
    private final float[] ways = new float[LANES * SpriteSurface.Kind.values().length];
    /** The last round of each whose stone has none to hit or has ended. */
    private final int[] ended = new int[LANES * SpriteSurface.Kind.values().length];
    private SpriteSurface sprite;
    private boolean hit;

    HailOnSprites() { Arrays.fill(ended, Integer.MIN_VALUE); }

    /** Draws the stones on {@code sprite}, {@code seconds} into the show, that were thrown during {@code hail}; unless it can be {@code hit}, only those that have hit it before. */
    void draw(Painter painter, SpriteSurface sprite, boolean hit, float seconds, Bouts hail, HailLook look) {
        this.sprite = sprite;
        this.hit = hit;
        light.start();
        shade.start();
        boolean him = sprite.kind() == SpriteSurface.Kind.PIXELGUY;
        for (int i = 0; i < (him ? ON_HIM : ON_THINGS); i++) stone(seconds, i, him, hail);
        shade.paint(painter, false, look.shade());
        light.paint(painter, false, look.lit());
    }

    private void stone(float seconds, int i, boolean him, Bouts hail) {
        int lane = i + LANES * sprite.kind().ordinal();
        rounds.at(seconds, 0.95f + 0.5f * Easing.noise(lane, Salt.HAIL_SPRITE), Easing.noise(lane, Salt.HAIL_SPRITE, 1));
        float t = rounds.age() - FALL_S;
        if (t > GONE_S || ended[lane] == rounds.number() || !hail.during(seconds - rounds.age())) return;
        if (t < 0 ? !aim(seconds, i, lane, him) : !loose.falls(lane, rounds.number(), seconds, sprite)) {
            // Nor does it come later in its round.
            ended[lane] = rounds.number();
            return;
        }
        int column = sprite.columnAt(loose.x(lane)), row = sprite.rowAt(loose.y(lane));
        if (t < 0) {
            add(column - Math.round(LEAN * SPEED * t), row + Math.round(SPEED * t));
            return;
        }
        float down = -HOPS * t + 0.5f * GRAVITY * t * t;
        column += Math.round(ways[lane] * (30 + 24 * Easing.noise(rounds.seed(lane), Salt.HAIL_SPRITE, 4)) * t);
        row += Math.round(down);
        // Once it is lower than where it hit, or deep before what has moved under it, it falls behind what is there, and all the more behind his face. Holding on to the house, he has its front below him, where none falls.
        boolean behind = sprite.before(column - 2, row - 2, 4) && (down > 0 || sprite.before(column - 2, row - 2 - DEEP, 4) || sprite.beforeFace(column - 2, row) || sprite.beforeFace(column + 1, row));
        if (behind || sprite.held() && down > 14 || row > sprite.ground() + BELOW) ended[lane] = rounds.number();
        else add(column, row);
    }

    /** Takes the {@code i}th stone, on its way, to where it will hit the sprite as it is now, if anything is there for it. */
    private boolean aim(float seconds, int i, int lane, boolean him) {
        int n = rounds.seed(lane), column = sprite.first() + 2 + (int) (Easing.fraction(i * 0.618f + 0.5f * Easing.noise(n, Salt.HAIL_SPRITE, 2)) * (sprite.last() - sprite.first() - 4)), top = sprite.topAt(column);
        if (!hit || top < 0 || top > sprite.highest() + DOWN * (sprite.lowest() - sprite.highest()) || him && (sprite.skinAtTop(column) || sprite.beforeFace(column, top))) return false;
        loose.hang(lane, rounds.number(), seconds, sprite, column, top - 3);
        ways[lane] = him ? -sprite.faceSide() : Easing.noise(n, Salt.HAIL_SPRITE, 3) < 0.5f ? -1 : 1;
        return true;
    }

    /** Adds a stone of four by four cells without its corners, its middle at the upper left of {@code column} and {@code row}. */
    private void add(int column, int row) {
        sprite.addCells(shade, column - 1, row - 2, 2, 4);
        sprite.addCells(shade, column - 2, row - 1, 4, 2);
        sprite.addCells(light, column - 1, row - 2, 2, 3);
        sprite.addCells(light, column - 2, row - 1, 3, 1);
    }
}
