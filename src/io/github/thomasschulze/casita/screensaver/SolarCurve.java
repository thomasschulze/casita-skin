// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import java.util.Optional;

/**
 * The sun's elevation through one day, worked out from the times Home Assistant's sun entity names: solar noon and two
 * moments whose elevation is fixed, such as sunrise (-0.833 degrees) and dawn (-6 degrees). Over a day the sine of the
 * elevation follows a cosine of the hour angle, the time from solar noon as a share of the day: sin(elevation) = a +
 * b cos(hour angle). Two moments give a and b, and with them the elevation at any time of the day, today's and, near
 * enough, the next days'. Immutable.
 */
final class SolarCurve {
    static final long DAY_MS = 86_400_000L;
    /** Two moments closer than this in their cosine of the hour angle, such as the same moment twice, tell nothing. */
    private static final double LEAST_SPREAD = 1e-4;

    private final long noonMillis;
    private final double a;
    private final double b;

    private SolarCurve(long noonMillis, double a, double b) {
        this.noonMillis = noonMillis;
        this.a = a;
        this.b = b;
    }

    /**
     * The curve through solar noon at {@code noonMillis} and the elevations {@code firstDegrees} at {@code firstMillis}
     * and {@code secondDegrees} at {@code secondMillis}, all in milliseconds since 1970 UTC and from any day; empty if
     * the moments tell no curve, as where they lie at the same time of day or the sun would sink toward noon.
     */
    static Optional<SolarCurve> fit(long noonMillis, long firstMillis, double firstDegrees, long secondMillis, double secondDegrees) {
        double firstCos = Math.cos(hourAngle(firstMillis, noonMillis)), secondCos = Math.cos(hourAngle(secondMillis, noonMillis));
        if (Math.abs(firstCos - secondCos) < LEAST_SPREAD) return Optional.empty();
        double firstSin = Math.sin(Math.toRadians(firstDegrees)), secondSin = Math.sin(Math.toRadians(secondDegrees));
        double b = (firstSin - secondSin) / (firstCos - secondCos);
        if (!(b > 0)) return Optional.empty();
        return Optional.of(new SolarCurve(noonMillis, firstSin - b * firstCos, b));
    }

    /** The elevation at {@code millis}, in degrees, -90 to 90. */
    double elevationAt(long millis) {
        double sine = a + b * Math.cos(hourAngle(millis, noonMillis));
        return Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, sine))));
    }

    /** The elevation at solar noon, the day's highest, in degrees, -90 to 90. */
    double noonElevation() { return elevationAt(noonMillis); }

    /** Whether the sun climbs at {@code millis}: in the half day before solar noon. */
    boolean risingAt(long millis) { return fromNoon(millis, noonMillis) < 0; }

    /** The time from the nearest solar noon, -12 hours (just after midnight) to just under 12 hours, in milliseconds. */
    private static long fromNoon(long millis, long noonMillis) {
        long since = Math.floorMod(millis - noonMillis, DAY_MS);
        return since >= DAY_MS / 2 ? since - DAY_MS : since;
    }

    private static double hourAngle(long millis, long noonMillis) {
        return 2 * Math.PI * fromNoon(millis, noonMillis) / DAY_MS;
    }
}
