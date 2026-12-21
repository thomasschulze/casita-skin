// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.OptionalDouble;

/**
 * Where the sun stands, for the screensaver's sky and the light on the house: its elevation above the horizon in degrees, as Home Assistant's sun
 * entity gives it, whether it is climbing (morning) or sinking (afternoon and evening) and, where known, how high it
 * stands at the day's solar noon ({@link #noonElevation()}), so the sun can climb to its spot by noon in winter too. Everything the sky does by
 * the sun follows from it: whether it is day ({@link #daylight()}), how much of the day's light there is ({@link
 * #dayness()}), how brightly stars and moon shine ({@link #starlight()}) and whether the night sky is out for the acts
 * that need it ({@link #hasNightSky()}). Immutable.
 */
public final class SunPosition {
    /**
     * The elevation of sunrise and sunset, in degrees: the sun's upper edge meets the horizon, refraction included.
     * Home Assistant calls the sun above_horizon from here on.
     */
    public static final float SUNRISE_DEGREES = -0.833f;
    /** The day's light is gone at and below the first elevation, in degrees, and full from the second on, linear between. */
    public static final float DARK_DEGREES = -12f, FULL_DAY_DEGREES = 6f;
    /** Stars and moon start to show below the first elevation, in degrees, and shine fully from the second on, smoothly between. */
    public static final float STARS_FROM_DEGREES = -2f, STARS_FULL_DEGREES = -10f;
    /**
     * How brightly the stars must shine for the night sky to be out, so acts that need it, such as the shooting star,
     * may play: half their full light, which they reach at -6 degrees, at dusk.
     */
    public static final float NIGHT_SKY_STARLIGHT = 0.5f;
    /** The sun of a day whose elevation is unknown: high enough that the sky is the plain day's and the sun in its corner. */
    public static final SunPosition TYPICAL_DAY = new SunPosition(30f, false, Float.NaN);
    /** The sun of a night whose elevation is unknown: deep enough below the horizon that the sky is fully dark. */
    public static final SunPosition TYPICAL_NIGHT = new SunPosition(-30f, false, Float.NaN);

    private final float elevation;
    private final boolean rising;
    /** The elevation at solar noon, in degrees; NaN where it is unknown. */
    private final float noonElevation;

    private SunPosition(float elevation, boolean rising, float noonElevation) {
        this.elevation = elevation;
        this.rising = rising;
        this.noonElevation = noonElevation;
    }

    /** The climbing sun of a morning at {@code elevationDegrees}, -90 (straight below) to 90 (straight above). */
    public static SunPosition rising(float elevationDegrees) { return of(elevationDegrees, true); }

    /** The sinking sun of an afternoon or evening at {@code elevationDegrees}, -90 to 90. */
    public static SunPosition setting(float elevationDegrees) { return of(elevationDegrees, false); }

    /**
     * The sun at {@code elevationDegrees}, -90 to 90, climbing if {@code rising}: for a course worked out elsewhere;
     * where it is known which, {@link #rising(float)} and {@link #setting(float)} read better.
     */
    public static SunPosition of(float elevationDegrees, boolean rising) {
        return new SunPosition(checked(elevationDegrees, "elevation"), rising, Float.NaN);
    }

    /** The same sun on a day whose solar noon stands at {@code noonElevationDegrees}, -90 to 90. */
    public SunPosition withNoonElevation(float noonElevationDegrees) {
        return new SunPosition(elevation, rising, checked(noonElevationDegrees, "noon elevation"));
    }

    private static float checked(float degrees, String what) {
        if (!(degrees >= -90 && degrees <= 90)) throw new IllegalArgumentException(what + " must be -90 to 90 degrees, was " + degrees);
        return degrees;
    }

    /** The sun of a day or a night whose elevation is unknown: {@link #TYPICAL_DAY} or {@link #TYPICAL_NIGHT}. */
    public static SunPosition typical(Daylight daylight) {
        if (daylight == null) throw new IllegalArgumentException("daylight is required");
        return daylight.isDay() ? TYPICAL_DAY : TYPICAL_NIGHT;
    }

    /** Degrees above the horizon, -90 to 90; negative below it. */
    public float elevation() { return elevation; }

    /** Whether the sun is climbing, before noon, rather than sinking. */
    public boolean isRising() { return rising; }

    /** How high the sun stands at the day's solar noon, -90 to 90 degrees, its highest that day; empty where unknown. */
    public OptionalDouble noonElevation() { return Float.isNaN(noonElevation) ? OptionalDouble.empty() : OptionalDouble.of(noonElevation); }

    /** Day while the sun is above the horizon ({@link #SUNRISE_DEGREES}), else night. */
    public Daylight daylight() { return elevation > SUNRISE_DEGREES ? Daylight.DAY : Daylight.NIGHT; }

    /**
     * How much of the day's light there is, 0 (none, from {@link #DARK_DEGREES} down) to 1 (all of it, from {@link
     * #FULL_DAY_DEGREES} up): the overcast sky lightens and the weather's colors turn from the night's to the day's by it.
     */
    public float dayness() { return Easing.clamp01((elevation - DARK_DEGREES) / (FULL_DAY_DEGREES - DARK_DEGREES)); }

    /** How brightly stars and moon may shine, 0 (not at all, from {@link #STARS_FROM_DEGREES} up) to 1 (fully, from {@link #STARS_FULL_DEGREES} down). */
    public float starlight() {
        float share = Easing.clamp01((STARS_FROM_DEGREES - elevation) / (STARS_FROM_DEGREES - STARS_FULL_DEGREES));
        return share * share * (3 - 2 * share);
    }

    /** Whether the night sky is out: the stars shine at least at {@link #NIGHT_SKY_STARLIGHT}, so acts that need it may play. */
    public boolean hasNightSky() { return starlight() >= NIGHT_SKY_STARLIGHT; }

    /** The same course and noon at another elevation, -90 to 90. */
    public SunPosition atElevation(float elevationDegrees) { return new SunPosition(checked(elevationDegrees, "elevation"), rising, noonElevation); }

    /** Whether {@code other} climbs or sinks as this sun does on a day with the same noon, or as unknown a noon; at any elevation. */
    public boolean onSameCourse(SunPosition other) {
        return rising == other.rising && Float.compare(noonElevation, other.noonElevation) == 0;
    }

    @Override public boolean equals(Object other) {
        if (!(other instanceof SunPosition)) return false;
        SunPosition that = (SunPosition) other;
        return Float.compare(elevation, that.elevation) == 0 && rising == that.rising && Float.compare(noonElevation, that.noonElevation) == 0;
    }

    @Override public int hashCode() { return 31 * (31 * Float.hashCode(elevation) + (rising ? 1 : 0)) + Float.hashCode(noonElevation); }

    @Override public String toString() {
        return "SunPosition(" + elevation + " degrees, " + (rising ? "rising" : "setting")
                + (Float.isNaN(noonElevation) ? "" : ", " + noonElevation + " at noon") + ")";
    }
}
