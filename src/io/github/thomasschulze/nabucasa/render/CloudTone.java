// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.render;

/** How dark a weather's clouds are; {@link WeatherTint} colors them by day and at night. */
enum CloudTone {
    /** Thin clouds. */
    LIGHT,
    /** Rain clouds. */
    HEAVY,
    /** Thunderclouds, the darkest. */
    STORM
}
