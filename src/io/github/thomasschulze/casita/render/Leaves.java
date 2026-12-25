// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;
import io.github.thomasschulze.casita.animation.Season;
import io.github.thomasschulze.casita.animation.TimeOfYear;

/**
 * What the wind carries across to the right, as {@link SeasonLeaf} has it for the time of year: each thing rises and dips along arcs, racing down and lingering at the
 * top, and tumbles as it goes, now showing its broad side and now its edge. Most fly behind the house, one or two larger
 * ones before it, below its face. In autumn more fly, in winter hardly any. Worked out from the clock and the time of year
 * alone. Immutable.
 */
final class Leaves {
    private static final int BEHIND = 7, BEFORE = 2;
    /** How many more fly behind the house in autumn, and the share of them all that still does in winter. */
    private static final int MORE_IN_AUTUMN = 4;
    private static final float LEFT_IN_WINTER = 0.35f;
    /** How long a leaf takes across, in seconds, for each of the screen's shorter sides. */
    private static final float SECONDS = 6.5f;
    /** A leaf's length, as a share of the screen's shorter side. */
    private static final float SMALLEST = 0.026f, LARGEST = 0.05f, NEAR = 0.066f;
    /** The lanes behind the house, and those before it: their middles, as shares of the screen's height. */
    private static final float HIGHEST = 0.14f, LOWEST = 0.86f, NEAR_HIGHEST = 0.88f, NEAR_LOWEST = 0.93f;
    /** How high the arcs are, as a share of the screen's shorter side. */
    private static final float ARC = 0.07f, NEAR_ARC = 0.018f;
    /** What flies on {@code layer}'s side of the house in {@code year}; {@code light} falls on it, white by day and dimmer at night. */
    void draw(Painter painter, Screen screen, float seconds, Layer layer, int light, TimeOfYear year) {
        boolean near = layer == Layer.IN_FRONT;
        float width = screen.width, height = screen.height, side = screen.side;
        for (int k = 0; k < (near ? BEFORE : BEHIND + MORE_IN_AUTUMN); k++) {
            int i = layer.numbered(k);
            float size = side * (near ? NEAR : Easing.mix(SMALLEST, LARGEST, Easing.noise(i, Salt.LEAF_SIZE))), run = width + 4 * size;
            // The larger, so the nearer, the faster.
            double trips = Easing.noise(i, Salt.LEAF_START) + k / (double) (near ? BEFORE : BEHIND) + seconds * size / (0.04 * SECONDS * run);
            int trip = (int) Math.floor(trips), flight = 7919 * i + trip;
            if (!flies(k, flight, year)) continue;
            float along = (float) (trips - trip), lane = Easing.noise(flight, Salt.LEAF_LANE);
            float swing = 6.28f * (along * run / (0.42f * side) + Easing.noise(i, Salt.LEAF_TUMBLE)), arc = side * (near ? NEAR_ARC : ARC);
            float x = along * run - 2 * size + 0.45f * ARC * side * (float) Math.sin(swing), y = height * (near ? Easing.mix(NEAR_HIGHEST, NEAR_LOWEST, lane) : Easing.mix(HIGHEST, LOWEST, lane));
            float turn = -34 * (float) Math.sin(swing) + 25 * (float) Math.sin(0.5f * swing), tumble = (float) Math.cos(0.5f * swing + 1.7f * seconds);
            SeasonLeaf.of(year, flight).draw(painter, x, y + arc * (float) Math.cos(swing), size, turn, tumble, light);
        }
    }

    /** Whether the {@code k}th thing on its side is in the air on this {@code flight}: the last ones only in autumn, and only a few in winter. */
    private static boolean flies(int k, int flight, TimeOfYear year) {
        float number = Easing.noise(flight, Salt.LEAF_FLIES);
        return k >= BEHIND ? number < year.share(Season.AUTUMN) : anyFlies(number, year);
    }

    /** Whether there is a thing to fly at all in {@code year} for a {@code number} from 0 to 1: always but in winter, when there is only now and then. */
    static boolean anyFlies(float number, TimeOfYear year) { return number >= year.share(Season.WINTER) * (1 - LEFT_IN_WINTER); }
}
