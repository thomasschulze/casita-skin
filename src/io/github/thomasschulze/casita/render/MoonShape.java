// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.MoonPhase;

/**
 * What the moon's phase gives it: its lit side, half the disc and half an ellipse more or less, which way that side
 * faces, how it is shaded and which maria show. All of it is laid out with the middle of the lit limb to the right, for a
 * canvas turned by {@link #litDegrees}, on a disc of radius {@link #UNITS} around 0, 0.
 *
 * <p>From the north a waxing moon is lit at the lower right and a waning one at the lower left; from the south the other
 * way round. Around new moon the light turns through straight down, and a thin crescent always stays. It is made for the
 * phase rounded to a {@link #STEPS_PER_DEGREE quarter of a degree}, about half an hour, and kept that long. Immutable.
 */
final class MoonShape {
    /** The disc's radius in the outlines' own units, about its pixels on a tablet, as Android 7 smears a path it enlarges. */
    static final float UNITS = 60;
    /** How strong each layer of the lit side is, from the widest, where the light fades into the dark, to the bright one. */
    static final float[] LAYER_OPACITIES = {0.22f, 0.32f, 0.48f, 1};
    private static final double STEPS_PER_DEGREE = 4;
    /** The least of the disc that is lit, so the night keeps its moon at new moon. */
    private static final double LEAST_LIT = 0.04;
    /**
     * How far each layer's edge lies from the shadow's at a half moon, in disc radii, toward the light. Together, each as
     * strong as it shows, they are lit just as much as the phase says. Toward new and full moon they draw together.
     */
    private static final double[] LAYER_OFFSETS = {-0.048, -0.018, 0.012, 0.042};
    /** How far below level the lit side faces, in degrees, and how far from new moon it has turned there. */
    private static final double BELOW_LEVEL = 24, TURNED_BY = 30;
    /** Where the limb's light has turned to its shade, in disc radii from the middle, unless the shadow begins farther off. */
    private static final double SHADE_X = -0.1;
    /** The curves each half of an outline is made of: with fewer, the disc loses more than a quarter percent of its area. */
    private static final int PIECES = 32;
    /** The maria on the disc as the north sees it: x and y from its middle, y down, and radius, in disc radii. */
    private static final double[][] MARIA = {{-0.2, -0.42, 0.4}, {0.32, -0.18, 0.36}, {0.72, -0.14, 0.18}, {-0.68, 0.12, 0.2}, {-0.28, 0.46, 0.32}};
    /** How far past a mare the light must be for it to show in full, in disc radii: less than any mare's gap to the limb. */
    private static final double MARE_FADE = 0.07;

    /** The phase of its step. */
    private final MoonPhase phase;
    private final float litDegrees;
    private final Outline[] layers = new Outline[LAYER_OFFSETS.length];
    private final float shadeX;
    private final int shade;
    private final float fullness;
    private final float[][] maria = new float[MARIA.length][];

    private MoonShape(MoonPhase phase) {
        this.phase = phase;
        litDegrees = (float) litDegrees(phase);
        // Where the shadow begins on the line to the light: 1 at new moon, 0 at the quarters, -1 at full moon.
        double lit = Math.max(LEAST_LIT, phase.litFraction()), edge = 1 - 2 * lit, spread = Math.sqrt(1 - edge * edge);
        for (int i = 0; i < layers.length; i++) layers[i] = litSide(Math.max(-1, edge + spread * LAYER_OFFSETS[i]));
        shadeX = UNITS * (float) Math.min(SHADE_X, edge);
        fullness = Easing.smooth((float) (2 * lit - 1));
        // The shadow leaves a full moon, and its honey with it.
        shade = Colors.mix(NightPalette.MOON_SHADE, NightPalette.MOON, fullness);
        double brightEdge = edge + spread * LAYER_OFFSETS[LAYER_OFFSETS.length - 1];
        for (int i = 0; i < maria.length; i++) maria[i] = mare(MARIA[i], brightEdge);
    }

    /** {@code kept} itself, a shape or null, while {@code phase} is still at its step and seen from the same side, else the shape {@code phase} has come to. */
    static MoonShape follow(MoonShape kept, MoonPhase phase) {
        MoonPhase stepPhase = phase.atElongation(Math.round(phase.elongation() * STEPS_PER_DEGREE) / STEPS_PER_DEGREE);
        return kept != null && kept.phase.equals(stepPhase) ? kept : new MoonShape(stepPhase);
    }

    /** Which way the middle of the lit limb faces, in degrees clockwise from the right. */
    float litDegrees() { return litDegrees; }

    /** The lit side in as many layers as {@link #LAYER_OPACITIES}, the widest first. */
    Outline layer(int i) { return layers[i]; }

    /** Where the light, cream at the limb, has turned to {@link #shade}. */
    float shadeX() { return shadeX; }

    /** The color toward the shadow, of a full moon the limb's own. */
    int shade() { return shade; }

    /** How near the phase is to full moon: 0 up to a half moon, 1 at full moon. */
    float fullness() { return fullness; }

    /** The maria, each x, y, radius and how much of it shows, 0 to 1. */
    float[][] maria() { return maria; }

    private static double litDegrees(MoonPhase phase) {
        double sinceNew = phase.isWaxing() ? phase.elongation() : phase.elongation() - 360;
        double turned = (90 - BELOW_LEVEL) * Math.max(-1, Math.min(1, sinceNew / TURNED_BY));
        return phase.isFromSouth() ? 90 + turned : 90 - turned;
    }

    /** The disc's right half, and beyond it to the left or short of it the half ellipse that reaches to {@code edge}. */
    private static Outline litSide(double edge) {
        float[] points = new float[4 * PIECES], cuts = new float[2 * PIECES];
        for (int i = 0; i < PIECES; i++) {
            double angle = Math.PI * ((double) i / PIECES - 0.5);
            points[2 * i] = UNITS * (float) Math.cos(angle);
            points[2 * i + 1] = UNITS * (float) Math.sin(angle);
            points[2 * (PIECES + i)] = UNITS * (float) (edge * Math.cos(angle));
            points[2 * (PIECES + i) + 1] = UNITS * (float) -Math.sin(angle);
            // Rounded as far as the edges go, so the pieces join into one curve; the horns only a little.
            cuts[i] = cuts[PIECES + i] = i == 0 ? 0.02f * UNITS : UNITS;
        }
        return Outline.roundedPolygon(points, cuts);
    }

    /**
     * {@code mare} turned to where it lies from the light, upside down for the south. It shows once the light, which begins at {@code brightEdge}, has
     * passed all of it: nothing can cut it off at the shadow.
     */
    private float[] mare(double[] mare, double brightEdge) {
        double turn = Math.toRadians((phase.isFromSouth() ? 180 : 0) - litDegrees), radius = mare[2];
        double x = mare[0] * Math.cos(turn) - mare[1] * Math.sin(turn), y = mare[0] * Math.sin(turn) + mare[1] * Math.cos(turn);
        double clear = MARE_FADE;
        for (int i = 0; i < 24; i++) {
            double rimX = x + radius * Math.cos(Math.PI * i / 12), rimY = y + radius * Math.sin(Math.PI * i / 12);
            clear = Math.min(clear, rimX - brightEdge * Math.sqrt(1 - rimY * rimY));
        }
        return new float[] {UNITS * (float) x, UNITS * (float) y, UNITS * (float) radius, Easing.smooth((float) (clear / MARE_FADE))};
    }
}
