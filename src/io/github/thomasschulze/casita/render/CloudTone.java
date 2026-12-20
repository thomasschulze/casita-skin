// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** How dark a weather's clouds are; {@link WeatherTint} colors them by day and at night. */
enum CloudTone {
    /** Thin clouds. */
    LIGHT,
    /** Snow clouds: pale and soft. */
    SNOW,
    /** A grey sky's. */
    HEAVY,
    /** Rain clouds, darker. */
    RAIN,
    /** Hail and sleet clouds: cold. */
    COLD,
    /** Thunderclouds, the darkest. */
    STORM
}
