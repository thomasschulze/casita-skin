// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * The sky's color script: five colors for every step of the sun's elevation, from the top of the screen down to the
 * horizon at its bottom edge, where {@link SkyGradient} lays them. The hue turns on the way down and not only the
 * brightness, and the richest color lies in the band above the horizon. Where blue meets the glow it passes through
 * violet and rose, by day through turquoise and cream, never through grey. Nobody writes to the arrays.
 */
final class SkyPalette {
    /** From -18 degrees down: deep indigo into a blue violet. Dim, as it lights a bedroom for hours, and never black. */
    static final int[] NIGHT = {0xFF070C24, 0xFF0B1233, 0xFF121A48, 0xFF1E255C, 0xFF2C2E66};
    /** At -12 degrees, the end of nautical twilight: the first rose of the morning, the last plum of the evening. */
    static final int[] NAUTICAL_MORNING = {0xFF0B1434, 0xFF152050, 0xFF29306C, 0xFF4F428A, 0xFF785A9C};
    static final int[] NAUTICAL_EVENING = {0xFF0B1434, 0xFF171C4C, 0xFF2F2764, 0xFF573472, 0xFF7C4272};
    /** At -6 degrees: dawn, violet into rose and peach, hushed; and dusk, plum under an ember afterglow. */
    static final int[] DAWN = {0xFF1E2C63, 0xFF3A4385, 0xFF75619F, 0xFFC487AC, 0xFFF0AFA6};
    static final int[] DUSK = {0xFF1E2C63, 0xFF3A3478, 0xFF6F3F86, 0xFFC4587A, 0xFFF08A5E};
    /** At 0 degrees: sunrise in coral and gold, sunset in violet, magenta, ember and gold. */
    static final int[] SUNRISE = {0xFF4268B2, 0xFF7786CB, 0xFFC09AC8, 0xFFF7A09C, 0xFFFFD39C};
    static final int[] SUNSET = {0xFF4268B2, 0xFF7168B4, 0xFFBE68A2, 0xFFF9835F, 0xFFFFBC54};
    /** At 6 degrees: a fresh peach by morning, the honey of the golden hour by evening. */
    static final int[] EARLY_DAY = {0xFF4C90DC, 0xFF86B0EA, 0xFFD2C0E6, 0xFFFDC8BA, 0xFFFFE4B8};
    static final int[] GOLDEN_HOUR = {0xFF4C90DC, 0xFF93A6E4, 0xFFEBB2C0, 0xFFFFC67C, 0xFFFFDD90};
    /** At 9 degrees: the last peach, the first gold, high in a sky that is blue already. */
    static final int[] MORNING = {0xFF4B9AE4, 0xFF7CB7EE, 0xFFBCD6F2, 0xFFF6DED6, 0xFFFFEFCF};
    static final int[] AFTERNOON = {0xFF4B9AE4, 0xFF80B4EC, 0xFFC6D0EC, 0xFFFDDFAE, 0xFFFFEBB4};
    /** From 12 to 30 degrees: clean cerulean into a pale turquoise and cream. */
    static final int[] DAY = {0xFF49A3EA, 0xFF74BDF0, 0xFFA6DAF5, 0xFFCDEDF2, 0xFFF3F7E7};
    /** From 50 degrees, a high noon sun: deeper and crisper. */
    static final int[] NOON = {0xFF2488DE, 0xFF4FA6EA, 0xFF85CBF3, 0xFFB4E4F3, 0xFFDDF3EC};

    /** What clouds, fog or rain make of the sky by day, blue-grey with a little warmth low down, and by night. */
    static final int[] OVERCAST_DAY = {0xFF7C86A4, 0xFF9CA2B9, 0xFFB7BAC8, 0xFFD6D0D0, 0xFFEEDCC6};
    static final int[] OVERCAST_NIGHT = {0xFF0A1029, 0xFF0F1734, 0xFF172041, 0xFF20294E, 0xFF2B3158};
    /** What a storm makes of it: teal and indigo under a pale, uneasy light far off, rose-grey rather than olive. */
    static final int[] STORM_DAY = {0xFF27365A, 0xFF33506E, 0xFF4A6F82, 0xFF7889A8, 0xFFC9B2A8};
    static final int[] STORM_NIGHT = {0xFF070D22, 0xFF0A1830, 0xFF0F2440, 0xFF18324E, 0xFF23405A};

    /** The light a low sun spreads along the horizon, the belt and its core: with the sun up, and after it has set or before it rises. */
    static final int SUNRISE_BELT = 0xFFFFB09C, SUNRISE_CORE = 0xFFFFC994, DAWN_BELT = 0xFFF2A0B4, DAWN_CORE = 0xFFFFC8AE;
    static final int SUNSET_BELT = 0xFFFF8C50, SUNSET_CORE = 0xFFFFB24E, DUSK_BELT = 0xFFE8586A, DUSK_CORE = 0xFFFF9F5A;

    private SkyPalette() {}
}
