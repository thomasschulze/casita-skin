// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

/**
 * Whether the screensaver's sky is the day's or the night's, whatever the weather: by day a blue sky with the sun,
 * at night a dark one with stars, the moon and now and then a shooting star.
 */
public enum Daylight {
    DAY,
    NIGHT;

    /** Whether it is day. */
    public boolean isDay() { return this == DAY; }
}
