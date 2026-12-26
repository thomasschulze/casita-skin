// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * The light on the pixel sprites, Pixelguy and what comes with him, pixel Casita and the disguise: as it falls on the
 * house at rest, so the tones of a sprite's cells hold still while the house sways. Kept while the house's style, the
 * sky's colors, the layout and the lightning's flash stay, so most frames work it out no more, nor anything that is
 * kept for this very light. Main thread only.
 */
final class RestingLight {
    private CasitaStyle style;
    private SkyGradient sky;
    private ShowLayout layout;
    private float flash;
    private PropLight light;

    /** The light on a house in {@code style} under the sky of {@code colors}, on a screen laid out as {@code layout}, with a lightning flash of {@code flash}, 0 to 1. */
    PropLight at(CasitaStyle style, SteppedSky colors, ShowLayout layout, float flash) {
        // Whatever moves the sun or changes the look gives a new sky.
        if (light == null || style != this.style || colors.sky() != sky || layout != this.layout || flash != this.flash) {
            this.style = style;
            this.layout = layout;
            this.flash = flash;
            sky = colors.sky();
            light = PropLight.of(style, SkyLight.at(colors.sun(), layout, layout.houseAt(0), sky, colors.look().skyLight, flash));
        }
        return light;
    }
}
