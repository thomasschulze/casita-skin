// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** How dark a weather's clouds are; {@link WeatherTint} colors them by day and at night. */
enum CloudTone {
    /** Thin clouds. */
    LIGHT(0.5f, 1),
    /** Snow clouds: pale and soft. */
    SNOW(0.5f, 1),
    /** A grey sky's. */
    HEAVY(0.5f, 1),
    /** Rain clouds, darker. */
    RAIN(0.5f, 1),
    /** Hail and sleet clouds: cold. */
    COLD(0.5f, 1),
    /** Thunderclouds, the darkest: their ceiling keeps its cold and hangs heavier. */
    STORM(0.15f, 0.55f);

    /** How much of the glow of the sky low down lies on the lit side of an overcast sky's ceiling, and how much light that side catches. */
    final float deckGlow, deckLight;

    CloudTone(float deckGlow, float deckLight) {
        this.deckGlow = deckGlow;
        this.deckLight = deckLight;
    }
}
