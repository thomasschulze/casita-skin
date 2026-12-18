// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * The colors of the sky between night and day, top and bottom of the screen at each step of the sun's elevation: the
 * morning's cooler rose and peach, the evening's warmer ember and orange; the deeper blue of a high noon sun; and the
 * low sun's orange. The plain day sky is {@link WeatherPalette}'s, the night sky {@link NightPalette}'s.
 */
final class TwilightPalette {
    /** At -12 degrees, the end of nautical twilight: a deep blue, barely lighter at the bottom. */
    static final int NAUTICAL_SKY = 0xFF0E1733;
    static final int NAUTICAL_LOW_MORNING = 0xFF2A2F5C;
    static final int NAUTICAL_LOW_EVENING = 0xFF2E2550;
    /** At -6 degrees, dawn and dusk: blue above, rose at the bottom in the morning and ember in the evening. */
    static final int CIVIL_SKY = 0xFF22386B;
    static final int CIVIL_LOW_MORNING = 0xFFC98FA6;
    static final int CIVIL_LOW_EVENING = 0xFFD9795E;
    /** At 0 degrees, sunrise and sunset: peach in the morning and orange in the evening below a brightening blue. */
    static final int HORIZON_SKY = 0xFF4A7FBF;
    static final int HORIZON_LOW_MORNING = 0xFFFFBFA3;
    static final int HORIZON_LOW_EVENING = 0xFFFFA15E;
    /** At 6 degrees, the golden hour: nearly the day's blue, still warm at the bottom. */
    static final int GOLDEN_SKY = 0xFF62A9DE;
    static final int GOLDEN_LOW_MORNING = 0xFFFFE3C2;
    static final int GOLDEN_LOW_EVENING = 0xFFFFD39A;
    /** From 50 degrees, a high noon sun: a deeper blue than the plain day sky. */
    static final int NOON_SKY = 0xFF4FA9E3;
    static final int NOON_SKY_LOW = 0xFFC0E6F9;
    /** The sun on the horizon: its disc, glow and rays turn from {@link WeatherPalette#SUN}'s yellow to these. */
    static final int SUN_LOW = 0xFFFF8A3D;
    static final int SUN_LOW_GLOW = 0x55FF9A50;
    static final int SUN_LOW_RAY = 0xE6FFA060;

    private TwilightPalette() {}
}
