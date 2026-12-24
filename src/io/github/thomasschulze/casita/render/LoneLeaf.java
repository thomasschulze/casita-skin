// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;
import io.github.thomasschulze.casita.animation.Season;
import io.github.thomasschulze.casita.animation.TimeOfYear;

/**
 * The single thing that goes by now and then on a calm, dry day, one of the season's own: a petal in spring or a leaf in
 * autumn, which rocks down, or a dandelion seed in summer, which floats across. None in winter. Worked out from the clock
 * and the time of year alone. Immutable.
 */
final class LoneLeaf {
    /** How long from one to the next, how long a leaf falls and how long a seed floats, in seconds. */
    private static final float EVERY = 40, FALLS = 13, FLOATS = 20;
    /** How long a petal, a leaf and a seed are and how far a petal and a leaf rock to either side, in screens' shorter sides. */
    private static final float PETAL = 0.042f, LEAF = 0.052f, SEED = 0.052f, PETAL_ROCKS = 0.05f, LEAF_ROCKS = 0.075f;
    /** How fast a falling one rocks and how fast a seed bobs, in radians a second. */
    private static final float ROCKING = 1.9f, BOBBING = 1.1f;

    /** What goes by in {@code year}, as visible as there is daylight, {@code dayness}, 0 to 1; {@code light} falls on it. */
    void draw(Painter painter, Screen screen, float seconds, TimeOfYear year, float dayness, int light) {
        if (dayness <= 0) return;
        int n = (int) Math.floor(seconds / EVERY);
        Season season = year.seasonAt(Easing.noise(n, Salt.LONE_LEAF, 0));
        if (season == null || season == Season.WINTER) return;
        float into = seconds - n * EVERY, place = Easing.fraction(0.618f * n + 0.25f * Easing.noise(n, Salt.LONE_LEAF, 1));
        if (season == Season.SUMMER) {
            if (into < FLOATS) floating(painter, screen, into, place, dayness, light);
        } else if (into < FALLS) falling(painter, screen, into, place, SeasonLeaf.of(season, n), season == Season.SPRING, dayness, light);
    }

    /** A seed on its way to the right, hanging from its hairs, rising a little as it bobs. */
    private static void floating(Painter painter, Screen screen, float into, float place, float opacity, int light) {
        float side = screen.side, length = SEED * side, through = into / FLOATS, bob = BOBBING * into;
        float x = Easing.mix(-length, screen.width + length, through);
        float y = screen.height * (0.44f - 0.2f * place) + side * (-0.1f * through + 0.03f * (float) Math.sin(bob) + 0.012f * (float) Math.sin(2.7f * into));
        SeasonLeaf.DANDELION.draw(painter, x, y, length, -90 + 14 * (float) Math.sin(bob + 0.9f), 1, light, opacity);
    }

    /** A petal or a leaf on its way down, a little to the right: quick through the middle of each swing and slow at its ends, where it lifts. */
    private static void falling(Painter painter, Screen screen, float into, float place, SeasonLeaf leaf, boolean petal, float opacity, int light) {
        float side = screen.side, length = (petal ? PETAL : LEAF) * side, rocks = (petal ? PETAL_ROCKS : LEAF_ROCKS) * side, through = into / FALLS, swing = ROCKING * into;
        float x = screen.width * (0.02f + 0.72f * place + 0.2f * through) + rocks * (float) Math.sin(swing);
        float y = Easing.mix(-length, screen.height + length, through) - 0.35f * rocks * (float) Math.cos(2 * swing);
        leaf.draw(painter, x, y, length, 30 - 38 * (float) Math.cos(swing), (float) Math.cos(0.5f * swing + 0.4f), light, opacity);
    }
}
