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
    /** Thunderclouds, the darkest: their ceiling keeps its cold and hangs heavier. */
    STORM(0.15f, 0.55f);

    /** How much of the glow of the sky low down lies on the lit side of an overcast sky's ceiling, and how much light that side catches. */
    final float deckGlow, deckLight;

    /** Half the low sky's glow, and all the light. */
    CloudTone() { this(0.5f, 1); }

    CloudTone(float deckGlow, float deckLight) {
        this.deckGlow = deckGlow;
        this.deckLight = deckLight;
    }
}
