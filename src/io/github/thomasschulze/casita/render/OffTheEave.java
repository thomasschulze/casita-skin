// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.Arrays;

/**
 * Where in the scene the things that fall off the roof have left the house, and to which side. From there each is on its
 * own, whatever the house does next, so nothing but the frame in which it left tells where it falls, as with a sprite's
 * {@link LooseDrops}. Main thread only.
 */
final class OffTheEave {
    /** After a gap longer than this, in seconds, what was remembered no longer counts. */
    private static final float LONGEST_STEP = 0.5f;
    /** How far out on the roof they leave it, in house widths. */
    private static final float EAVE = 0.485f;

    private final int[] round;
    private final float[] x, y, way, outX, outY, seen;
    private int last;

    /** Room for things of the numbers from 0 to under {@code count}. */
    OffTheEave(int count) {
        round = new int[count];
        x = new float[count];
        y = new float[count];
        way = new float[count];
        outX = new float[count];
        outY = new float[count];
        seen = new float[count];
        Arrays.fill(seen, Float.POSITIVE_INFINITY);
    }

    /** Looks at thing {@code i} of its {@code round}, which has left {@code house} on {@code side}, -1 or 1, {@code seconds} into the show. */
    void left(int i, int round, float seconds, HouseSurface house, int side) {
        last = i;
        boolean known = this.round[i] == round && seconds >= seen[i] && seconds - seen[i] < LONGEST_STEP;
        seen[i] = seconds;
        if (known) return;
        this.round[i] = round;
        house.overRoof(side * EAVE);
        x[i] = house.edgeX();
        y[i] = house.edgeY();
        // Upside down its right eave is on the left.
        way[i] = house.catches() ? side : -side;
        outX[i] = house.alongY();
        outY[i] = -house.alongX();
    }

    /** Where it left the house, and which way is out from there, -1 or 1. */
    float x() { return x[last]; }
    float y() { return y[last]; }
    float way() { return way[last]; }
    /** The unit vector straight out of the roof there. */
    float outX() { return outX[last]; }
    float outY() { return outY[last]; }
}
