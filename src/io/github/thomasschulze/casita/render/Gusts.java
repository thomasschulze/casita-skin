// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * The gusts that pull at what falls: a slow, uneven swell of the wind, read off the clock, with how far it has blown in all,
 * so a drop's path bends exactly as its lean does.
 */
final class Gusts {
    /** Two swells, the second half as strong, whose periods in seconds never line up for long. */
    private static final double LONG = 2 * Math.PI / 13, SHORT = 2 * Math.PI / 5.3;
    private static final double SHORT_SHARE = 0.5;

    private Gusts() {}

    /** How the wind pulls at {@code seconds}, -1 (slack) to 1 (a gust). */
    static float at(double seconds) {
        return (float) ((Math.sin(LONG * seconds) + SHORT_SHARE * Math.sin(SHORT * seconds)) / (1 + SHORT_SHARE));
    }

    /** How far a wind of {@link #at} has blown in the {@code since} seconds before {@code seconds}, in seconds of a full gust. */
    static float blownOver(double since, double seconds) { return (float) (blown(seconds) - blown(seconds - since)); }

    private static double blown(double seconds) {
        return -(Math.cos(LONG * seconds) / LONG + SHORT_SHARE * Math.cos(SHORT * seconds) / SHORT) / (1 + SHORT_SHARE);
    }
}
