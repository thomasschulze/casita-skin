// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * Where on the screen the drops that fall from a sprite, or from the rope, have let go of it, and where hailstones are about to
 * hit a sprite. The next frame has other edges in other places, and only the drawing knows them, so nothing but the frame in which a
 * drop let go, or the last before a stone hit, tells where it goes on from: what the rain and the hail have to remember (ADR 0035, ADR 0036). It tells of each
 * whether it was seen to do so; what comes of one that was not is up to whoever draws it. Main thread only.
 */
final class LooseDrops {
    /** After a gap longer than this, in seconds, or for a cell of another size, what was remembered no longer counts. */
    private static final float LONGEST_STEP = 0.5f;

    private final int[] round;
    private final float[] x, y, cell, seen;

    /** Room for drops of the numbers from 0 to under {@code count}. */
    LooseDrops(int count) {
        round = new int[count];
        x = new float[count];
        y = new float[count];
        cell = new float[count];
        seen = new float[count];
    }

    /** Drop {@code i} of its {@code round} hangs, or lets go, at {@code column} and {@code row} of {@code sprite}, {@code seconds} into the show. */
    void hang(int i, int round, float seconds, SpriteSurface sprite, int column, int row) { hang(i, round, seconds, sprite.cell(), sprite.x(column), sprite.y(row)); }

    /** The same at {@code x}, {@code y} on the screen, in cells {@code cell} wide. */
    void hang(int i, int round, float seconds, float cell, float x, float y) {
        this.round[i] = round;
        seen[i] = seconds;
        this.cell[i] = cell;
        this.x[i] = x;
        this.y[i] = y;
    }

    /** Drop {@code i} is no longer drawn in this round: it does not fall unless it hangs again. */
    void forget(int i) { seen[i] = Float.NEGATIVE_INFINITY; }

    /** Whether drop {@code i} of its {@code round} was seen just before {@code seconds}, and so has let go at {@link #x}, {@link #y}. */
    boolean falls(int i, int round, float seconds, SpriteSurface sprite) { return falls(i, round, seconds, sprite.cell()); }

    /** The same of one that hung in cells {@code cell} wide. */
    boolean falls(int i, int round, float seconds, float cell) {
        if (this.round[i] != round || this.cell[i] != cell || !(seconds >= seen[i] && seconds - seen[i] < LONGEST_STEP)) return false;
        seen[i] = seconds;
        return true;
    }

    /** Where on the screen the corner of the cell lies at which it let go. */
    float x(int i) { return x[i]; }
    float y(int i) { return y[i]; }
}
