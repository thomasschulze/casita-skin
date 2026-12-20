// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** The colors of the sun: the plain day's gold, the low sun's red gold and the pale disc behind clouds. */
final class SunPalette {
    /** The disc, from its hot core to its rim. */
    static final int CORE = 0xFFFFFBE3, RIM = 0xFFFFD24F;
    static final int LOW_CORE = 0xFFFFF0B6, LOW_RIM = 0xFFFF8C38;
    /** Behind clouds: the soft core, by day and low. */
    static final int VEILED_CORE = 0xFFFFF7E0, LOW_VEILED_CORE = 0xFFFFE6B0;
    /** The light around it: the tight corona and the wide bloom. */
    static final int CORONA = 0xFFFFF9E2, BLOOM = 0xFFFFFCF0;
    static final int LOW_CORONA = 0xFFFFB656, LOW_BLOOM = 0xFFFF9C4E;
    /** Behind clouds: the light around it, by day and low. */
    static final int VEILED_GLOW = 0xFFFFE9B8, LOW_VEILED_GLOW = 0xFFFFB86A;
    /** Behind dense clouds, by day and low: a peach cream, which stays warm over their teal and blue-grey where a yellow would turn olive. */
    static final int MELTED_GLOW = 0xFFFFDDC8, LOW_MELTED_GLOW = 0xFFFFC59E;
    /** The rays. */
    static final int RAY = 0xFFFFE58A, LOW_RAY = 0xFFFFDC8C;

    private SunPalette() {}
}
