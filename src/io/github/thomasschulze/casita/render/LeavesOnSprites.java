// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.ShowFrame;

/**
 * A leaf in Pixelguy's own cells that blows against his hair or his open parachute from the left, sticks for a moment and is
 * torn off over it. It sets out and ends in the middle of the scene, so it fades in and out. Where he tumbles it lets go at once, and it never lies on his face. Two fills for each. Main thread only.
 */
final class LeavesOnSprites {
    /** How it looks as it tumbles: its lit cells are 1, its shaded ones 2. */
    private static final String[][] VIEWS = {{"..111..", ".11112.", "2222222", ".22222.", "..222.."}, {".......", ".1111..", "2211111", "..2222.", "......."}, {"...1...", "..111..", "..112..", ".1122..", ".22...."}};
    private static final int WIDE = 7, HIGH = 5;
    /** How long from one to the next, how long it takes in, when it is torn off and when it is gone, in seconds. */
    private static final float EVERY_S = 3.9f, COMES_S = 0.6f, TORN_S = 2.5f, GOES_S = 0.9f;
    /** How long it takes to fade in as it sets out and to fade out before it is gone, in seconds. */
    private static final float FADES_IN_S = 0.2f, FADES_OUT_S = 0.4f;
    /** How far down from its highest cell the parachute still catches one, in cells. */
    private static final int DOWN = 12;

    private final ShapeBatch lit = new ShapeBatch(), shaded = new ShapeBatch();
    private final Rounds rounds = new Rounds();
    private final Stuck[] stuck = new Stuck[SpriteSurface.Kind.values().length];

    /** What it remembers of the leaf on one sprite: which it is, what kind, when it was torn off and where, and whether its place has let it go. */
    private static final class Stuck {
        int number = Integer.MIN_VALUE;
        SeasonLeaf kind;
        float torn, x, y;
        boolean placed, off;
    }

    LeavesOnSprites() { for (int i = 0; i < stuck.length; i++) stuck[i] = new Stuck(); }

    /** Draws the one on {@code sprite} in {@code frame}, in {@code light}. */
    void draw(Painter painter, SpriteSurface sprite, ShowFrame frame, int light) {
        boolean him = sprite.kind() == SpriteSurface.Kind.PIXELGUY;
        if (sprite.kind() == SpriteSurface.Kind.SPORTS_CAR) return;
        rounds.at(frame.seconds(), EVERY_S, 0.45 * sprite.kind().ordinal());
        float t = rounds.age();
        if (!rounds.beganIn(frame.blowing(), frame.seconds())) return;
        Stuck leaf = stuck[sprite.kind().ordinal()];
        int n = 5 * rounds.number() + 3 + sprite.kind().ordinal();
        if (leaf.number != n) {
            leaf.number = n;
            // Where he or his parachute shows only later in the round, it would pop up on it.
            leaf.kind = t < FADES_IN_S ? StuckLeaf.kindOf(n, frame.timeOfYear()) : null;
            leaf.torn = TORN_S;
            leaf.placed = leaf.off = false;
        }
        if (leaf.kind == null) return;
        if (t < leaf.torn && !leaf.off) {
            int column = him && frame.pixelguy().move().shakesOff() || !him && !frame.parachute().sheltering() ? -1 : catches(sprite, him);
            if (column >= 0) {
                leaf.x = sprite.x(column - WIDE / 2);
                leaf.y = sprite.y(sprite.topAt(column) - 2);
                leaf.placed = true;
            } else if (leaf.placed) {
                leaf.torn = Math.max(COMES_S, t);
                leaf.off = true;
            } else {
                leaf.kind = null;
                return;
            }
        }
        float gone = t - leaf.torn, right = 0, up = 0;
        if (gone > GOES_S) return;
        int view;
        if (t < COMES_S) {
            float far = 1 - t / COMES_S;
            right = -85 * far;
            up = 22 * Easing.bump(far) + 6 * far;
            view = (int) (t / 0.09f) % VIEWS.length;
        } else if (gone < 0) {
            view = gone < -0.9f ? (int) (t / 0.35f) % 4 == 3 ? 1 : 0 : (int) (t / 0.1f) % 2;
        } else {
            right = 40 * gone + 190 * gone * gone;
            up = 46 * gone - 20 * gone * gone;
            view = (int) (gone / 0.08f) % VIEWS.length;
        }
        paint(painter, sprite, sprite.columnAt(leaf.x) + Math.round(right), sprite.rowAt(leaf.y) - Math.round(up), VIEWS[view], leaf.kind, light, Math.min(1, Math.min(t / FADES_IN_S, (GOES_S - gone) / FADES_OUT_S)));
    }

    /** The first column from the left where one can lie, on hair or on the canopy; -1 if there is none. */
    private static int catches(SpriteSurface sprite, boolean him) {
        for (int column = sprite.first(); column <= sprite.last(); column++) {
            int top = sprite.topAt(column);
            if (top < 0 || !him && top > sprite.highest() + DOWN || him && !sprite.hairAtTop(column)) continue;
            if (!him || clearOfFace(sprite, column - WIDE / 2, top - 2)) return column;
        }
        return -1;
    }

    /** The face lies on one side from some column on, so the leaf's ends tell for all of it. */
    private static boolean clearOfFace(SpriteSurface sprite, int left, int top) { return !sprite.beforeFace(left, top) && !sprite.beforeFace(left + WIDE - 1, top); }

    /** On its way in or off, it goes behind his face. */
    private static boolean behindFace(SpriteSurface sprite, int column, int row) { return sprite.topAt(column) >= 0 && row > sprite.topAt(column) + 2 && sprite.beforeFace(column, row); }

    private void paint(Painter painter, SpriteSurface sprite, int left, int top, String[] cells, SeasonLeaf kind, int light, float opacity) {
        lit.start();
        shaded.start();
        for (int row = 0; row < HIGH; row++) {
            for (int column = 0; column < WIDE; column++) {
                char cell = cells[row].charAt(column);
                if (cell != '.' && !behindFace(sprite, left + column, top + row)) sprite.addCells(cell == '1' ? lit : shaded, left + column, top + row, 1);
            }
        }
        shaded.paint(painter, false, Colors.fade(Colors.multiply(kind.shade, light), opacity));
        lit.paint(painter, false, Colors.fade(Colors.multiply(kind.lit, light), opacity));
    }
}
