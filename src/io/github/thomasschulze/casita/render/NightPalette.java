// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** The colors of what shines in the screensaver's night: the stars, the milky band, the moon and a shooting star. */
final class NightPalette {
    /** Stars of three temperatures. */
    static final int WHITE_STAR = 0xFFF1F4FF, BLUE_STAR = 0xFFB9CFFF, WARM_STAR = 0xFFFFE3C2;
    /** The faint light of the milky band. */
    static final int MILKY_BAND = 0xFF8E8FE6;
    /** The moon's sunlit limb, a light warm cream from its edge to a deeper honey cream at the shadow of all but a full moon, and its maria. */
    static final int MOON = 0xFFF6EBC6, MOON_SHADE = 0xFFD8BE8C, MOON_MARIA = 0xFFA89A84;
    /** Earthshine on the moon's dark part, and where it ends in the shade. */
    static final int EARTHSHINE = 0xFF33437A, EARTHSHINE_SHADE = 0xFF1E2A5A;
    /** The moon's faint cream glow, with a blush of rose so the blue around it turns violet, not grey. */
    static final int MOON_HALO = 0xFFF4DDCB;
    static final int SHOOTING_STAR = 0xFFFFFBEA, SHOOTING_STAR_TAIL = 0xFFA9C4FF, SPARK = 0xFFFFD68A;

    private NightPalette() {}
}
