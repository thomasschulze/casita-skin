// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import io.github.thomasschulze.casita.animation.Daylight;
import io.github.thomasschulze.casita.animation.SunPosition;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalLong;

/**
 * What Home Assistant's sun entity last said, and where the sun stands by it at any moment. The entity's state tells
 * whether the sun is above or below the horizon; its attributes tell the elevation, whether the sun is rising, and the
 * next dawn, sunrise, solar noon, sunset, dusk and solar midnight, the same values as the sensor.sun_next_*,
 * sensor.sun_solar_* and binary_sensor.sun_solar_rising entities. From those times {@link SolarCurve} works out the elevation through the day, so the
 * sun moves on smoothly between Home Assistant's updates, a few minutes apart; the elevation the entity last reported
 * corrects that curve. Immutable.
 */
public final class SunReading {
    /** Nothing known: no entity, before its first state or when it has none. */
    public static final SunReading UNKNOWN = new SunReading(Optional.<Daylight>empty(), OptionalDouble.empty(), OptionalLong.empty(),
            Optional.<Boolean>empty(), Optional.<SolarCurve>empty());
    /** The elevation at dawn and at dusk, the bounds of civil twilight, in degrees, as Home Assistant reckons them. */
    static final double CIVIL_TWILIGHT_DEGREES = -6;
    /** How far the reported elevation may stray from the curve, in degrees, before the curve is not trusted. */
    static final double MOST_CORRECTION_DEGREES = 5;

    private final Optional<Daylight> horizon;
    private final OptionalDouble elevation;
    private final OptionalLong elevationReadAtMillis;
    private final Optional<Boolean> rising;
    private final Optional<SolarCurve> curve;

    private SunReading(Optional<Daylight> horizon, OptionalDouble elevation, OptionalLong elevationReadAtMillis, Optional<Boolean> rising,
            Optional<SolarCurve> curve) {
        this.horizon = horizon;
        this.elevation = elevation;
        this.elevationReadAtMillis = elevationReadAtMillis;
        this.rising = rising;
        this.curve = curve;
    }

    /** What a state of the sun entity says, as Home Assistant names its state and attributes. */
    static SunReading of(EntityState state) {
        if (!state.isAvailable()) return UNKNOWN;
        Optional<Daylight> horizon = "above_horizon".equals(state.state()) ? Optional.of(Daylight.DAY)
                : "below_horizon".equals(state.state()) ? Optional.of(Daylight.NIGHT) : Optional.<Daylight>empty();
        OptionalDouble elevation = state.number("elevation");
        if (elevation.isPresent() && Math.abs(elevation.getAsDouble()) > 90) elevation = OptionalDouble.empty();
        return new SunReading(horizon, elevation, state.updatedAt(), state.flag("rising"), curveOf(state));
    }

    /** The day's curve from the next solar noon (or midnight) and sunrise and dawn, or else sunset and dusk. */
    private static Optional<SolarCurve> curveOf(EntityState state) {
        OptionalLong noon = state.instant("next_noon");
        if (!noon.isPresent()) {
            OptionalLong midnight = state.instant("next_midnight");
            if (!midnight.isPresent()) return Optional.empty();
            noon = OptionalLong.of(midnight.getAsLong() + SolarCurve.DAY_MS / 2);
        }
        Optional<SolarCurve> morning = curveThrough(noon.getAsLong(), state.instant("next_rising"), state.instant("next_dawn"));
        return morning.isPresent() ? morning : curveThrough(noon.getAsLong(), state.instant("next_setting"), state.instant("next_dusk"));
    }

    /**
     * The curve through solar noon, the moment the sun crosses the horizon ({@link SunPosition#SUNRISE_DEGREES}), as
     * at sunrise or sunset, and the moment it crosses {@link #CIVIL_TWILIGHT_DEGREES}, as at dawn or dusk.
     */
    private static Optional<SolarCurve> curveThrough(long noon, OptionalLong horizonCrossing, OptionalLong civilTwilightCrossing) {
        if (!horizonCrossing.isPresent() || !civilTwilightCrossing.isPresent()) return Optional.empty();
        return SolarCurve.fit(noon, horizonCrossing.getAsLong(), SunPosition.SUNRISE_DEGREES, civilTwilightCrossing.getAsLong(),
                CIVIL_TWILIGHT_DEGREES);
    }

    /**
     * Where the sun stands at {@code wallMillis}, milliseconds since 1970 UTC: by the day's curve, corrected by the
     * last elevation reported, with the day's noon elevation; by that elevation alone where there is no curve or it
     * strays too far, with the curve's noon if there is one; by the typical sun of a day or a night with
     * only the state; and empty when nothing is known. A course the entity does not tell, with no curve to read it
     * from, counts as setting, as the typical sun's does.
     */
    public Optional<SunPosition> positionAt(long wallMillis) {
        if (curve.isPresent()) {
            SolarCurve day = curve.get();
            double correction = elevation.isPresent() && elevationReadAtMillis.isPresent()
                    ? elevation.getAsDouble() - day.elevationAt(elevationReadAtMillis.getAsLong()) : 0;
            if (Math.abs(correction) <= MOST_CORRECTION_DEGREES) {
                double degrees = clampDegrees(day.elevationAt(wallMillis) + correction);
                double noon = clampDegrees(day.noonElevation() + correction);
                return Optional.of(SunPosition.of((float) degrees, day.risingAt(wallMillis)).withNoonElevation((float) noon));
            }
        }
        if (elevation.isPresent()) {
            SunPosition reported = SunPosition.of((float) elevation.getAsDouble(), rising.orElse(false));
            // A curve not trusted for the elevation still tells the day's noon near enough, so the sun keeps its height on screen.
            return Optional.of(curve.isPresent() ? reported.withNoonElevation((float) curve.get().noonElevation()) : reported);
        }
        return horizon.map(SunPosition::typical);
    }

    private static double clampDegrees(double degrees) { return Math.max(-90, Math.min(90, degrees)); }
}
