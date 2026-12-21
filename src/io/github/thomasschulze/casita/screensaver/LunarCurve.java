// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.MoonPhase;

/**
 * The moon's phase by the time alone: how far the moon has gone round from the sun on average, and the six largest swings
 * around that, as the moon and the earth run on ellipses and the sun pulls at the moon. After Meeus, Astronomical
 * Algorithms, chapter 48, without its smallest terms: within an hour of the true phases from 2000 to 2050
 * (docs/research/moon-phase.md).
 */
final class LunarCurve {
    private static final double DAYS_PER_CENTURY = 36_525;
    /** Noon on 1 January 2000, in days since 1970 UTC, from which the terms count. */
    private static final double EPOCH_DAYS = 10_957.5;

    private LunarCurve() {}

    /** The phase at {@code millis}, any time in milliseconds since 1970 UTC, as the north sees it. */
    static MoonPhase phaseAt(long millis) {
        double centuries = (millis / (double) SolarCurve.DAY_MS - EPOCH_DAYS) / DAYS_PER_CENTURY;
        // In degrees: the moon's mean distance from the sun, and how far the sun and the moon are past their nearest to the earth.
        double mean = 297.8501921 + 445267.1114034 * centuries;
        double sun = 357.5291092 + 35999.0502909 * centuries;
        double moon = 134.9633964 + 477198.8675055 * centuries;
        return MoonPhase.at(mean + 6.289 * sine(moon) - 2.100 * sine(sun) + 1.274 * sine(2 * mean - moon)
                + 0.658 * sine(2 * mean) + 0.214 * sine(2 * moon) + 0.110 * sine(mean));
    }

    private static double sine(double degrees) { return Math.sin(Math.toRadians(degrees)); }
}
