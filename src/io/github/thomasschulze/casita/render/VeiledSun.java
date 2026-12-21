// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * How the sun of one frame shows: how low it stands, which turns it orange, how far the weather veils it and how far it
 * has melted into dense clouds, with the colors and strengths that gives its parts. Immutable.
 */
final class VeiledSun {
    /** The sun is fully orange at and below the first elevation, in degrees, and its plain gold from the second on. */
    private static final float ORANGE_DEGREES = 0f;
    static final float YELLOW_DEGREES = 10f;
    /** How much sunlight leaves the sun its rays and its hard edge, below how much it has lost both and from how much down it melts into the clouds, to a mere glow at the last. */
    private static final float CLEAR_LIGHT = 0.8f, VEILED_LIGHT = 0.4f, MELTS_FROM = 0.36f, DENSE_LIGHT = 0.2f;
    /** How the disc shows behind clouds: this many times the light they let through, less what the thickest keep to themselves. */
    private static final float DISC_SHOWS = 2, DISC_HIDDEN = 0.12f;

    /** How low the sun is, as {@link #lowness(float)} tells. */
    final float lowness;
    /** How far the weather has taken its rays and its hard edge, and how far it has melted into the clouds, 0 to 1. */
    final float veil, melted;
    /** How strong its disc shows, 0 to 1. */
    final float shown;

    private VeiledSun(float lowness, float veil, float melted, float shown) {
        this.lowness = lowness;
        this.veil = veil;
        this.melted = melted;
        this.shown = shown;
    }

    /** The sun {@code elevationDegrees} high, of which {@code sunlight} shows through the weather, 0 to 1. */
    static VeiledSun of(float elevationDegrees, float sunlight) {
        return new VeiledSun(lowness(elevationDegrees), 1 - Easing.smooth((sunlight - VEILED_LIGHT) / (CLEAR_LIGHT - VEILED_LIGHT)),
                Easing.smooth((MELTS_FROM - sunlight) / (MELTS_FROM - DENSE_LIGHT)), Easing.clamp01(DISC_SHOWS * sunlight - DISC_HIDDEN));
    }

    /** How orange the sun is at {@code elevationDegrees}: 1 on the horizon and below, 0 from {@link #YELLOW_DEGREES} up. */
    static float lowness(float elevationDegrees) {
        return Easing.clamp01((YELLOW_DEGREES - elevationDegrees) / (YELLOW_DEGREES - ORANGE_DEGREES));
    }

    /** The light of a sun as low as {@code lowness} behind clouds, which gathers on those that drift before it. */
    static int behindClouds(float lowness) { return new VeiledSun(lowness, 1, 0, 0).core(); }

    /** The clear sun's {@code clear}, mixed by the veil into its value behind clouds, which goes from {@code veiled} to {@code whenMelted} as it melts into them. */
    float strength(float clear, float veiled, float whenMelted) { return Easing.mix(clear, Easing.mix(veiled, whenMelted, melted), veil); }

    int core() { return color(SunPalette.CORE, SunPalette.LOW_CORE, SunPalette.VEILED_CORE, SunPalette.LOW_VEILED_CORE); }
    int rim() { return color(SunPalette.RIM, SunPalette.LOW_RIM, SunPalette.VEILED_CORE, SunPalette.LOW_VEILED_CORE); }
    int corona() { return color(SunPalette.CORONA, SunPalette.LOW_CORONA, SunPalette.VEILED_GLOW, SunPalette.LOW_VEILED_GLOW); }
    int bloom() { return meltedInto(color(SunPalette.BLOOM, SunPalette.LOW_BLOOM, SunPalette.VEILED_GLOW, SunPalette.LOW_VEILED_GLOW)); }
    /** Its light over the clouds before it: behind thicker ones it takes some of the corona's gold, behind dense ones their peach cream. */
    int overClouds() { return meltedInto(Colors.mix(core(), corona(), melted)); }

    /** {@code color} turned, as far as the sun has melted into dense clouds, to the peach cream of its light over them. */
    private int meltedInto(int color) {
        if (melted <= 0) return color;
        return Colors.mix(color, Colors.mix(SunPalette.MELTED_GLOW, SunPalette.LOW_MELTED_GLOW, lowness), melted);
    }

    /** The clear sun's color, high or low, mixed by the veil into the veiled sun's, as low. */
    private int color(int high, int low, int veiledHigh, int veiledLow) {
        return Colors.mix(Colors.mix(high, low, lowness), Colors.mix(veiledHigh, veiledLow, lowness), veil);
    }
}
