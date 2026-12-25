// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;


/** How light falls on the ice and snow in the air, which {@link Snow}, {@link WetFlakes} and {@link Hail} share. Pure. */
final class IceLight {
    /** Where the light on flakes comes from, as seen from a flake's middle: the high sun's and the moon's corner. */
    static final float FLAKES_X = 0.45f, FLAKES_Y = -0.6f;
    /**
     * How much of its day strength fine ice far off, hail's pellets and sleet's specks, shows by night. Pale ice stands out
     * more from a dark sky, so with half of it it shows better than by day and still stays far behind the larger ice.
     */
    private static final float BY_NIGHT = 0.5f;

    private IceLight() {}

    /** The shaded side of a flake in {@code color}. */
    static int shadeOf(int color) { return Colors.mix(color, WeatherPalette.SNOW_SHADE, 0.6f); }

    /** How strong fine ice far off shows, {@code byDay} at full daylight, by {@code daylight} from 0 (night) to 1. */
    static float farOff(float byDay, float daylight) { return byDay * Easing.mix(BY_NIGHT, 1, daylight); }
}
