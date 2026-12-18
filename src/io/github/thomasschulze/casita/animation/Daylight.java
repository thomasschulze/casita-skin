// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Whether the sun is above the horizon ({@link SunPosition#SUNRISE_DEGREES}): day or night, whatever the weather.
 * The sky's colors, the stars, the moon and the shooting star follow the sun's elevation instead (see
 * {@link SunPosition}).
 */
public enum Daylight {
    DAY,
    NIGHT;

    /** Whether it is day. */
    public boolean isDay() { return this == DAY; }
}
