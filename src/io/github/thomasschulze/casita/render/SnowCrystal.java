// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** A simple snow crystal: six rounded arms, each with a pair of twigs, in a soft halo. */
final class SnowCrystal {
    /** The outline's radius in its own units, about the pixels of the largest on a tablet. */
    private static final float UNITS = 40;
    /** Half an arm's width, where its twigs start and reach to, out along the arm and to its side, all in radii. */
    private static final float ARM = 0.07f, TWIG_FROM = 0.42f, TWIG_TO_ALONG = 0.74f, TWIG_TO_ASIDE = 0.27f, TWIG = 0.13f;
    private static final Outline CRYSTAL = crystal();

    private SnowCrystal() {}

    /** Draws a crystal of {@code radius} around {@code cx}, {@code cy}, turned by {@code degrees}, in a halo of snow's shade that sets it off from a light sky and glows in a dark one. */
    static void draw(Painter painter, float cx, float cy, float radius, float degrees, int color) {
        painter.save();
        painter.translate(cx, cy);
        painter.rotate(degrees);
        painter.scale(radius / UNITS, radius / UNITS);
        painter.fillGlow(0, 0, 1.35f * UNITS, Colors.fade(WeatherPalette.SNOW_SHADE, 0.5f));
        painter.fillOutline(CRYSTAL, color);
        painter.restore();
    }

    private static Outline crystal() {
        // One arm, up its left side and down its right, along (out) and aside, then the notch before the next.
        float[] arm = {0.17f, -ARM, TWIG_FROM, -ARM, TWIG_TO_ALONG, -TWIG_TO_ASIDE, TWIG_TO_ALONG + 0.03f, -TWIG_TO_ASIDE + TWIG, TWIG_FROM + 0.2f, -ARM, 1, -ARM,
                1, ARM, TWIG_FROM + 0.2f, ARM, TWIG_TO_ALONG + 0.03f, TWIG_TO_ASIDE - TWIG, TWIG_TO_ALONG, TWIG_TO_ASIDE, TWIG_FROM, ARM, 0.17f, ARM};
        float[] points = new float[6 * arm.length], cuts = new float[3 * arm.length];
        for (int k = 0; k < 6; k++) {
            double turn = Math.PI * k / 3;
            for (int i = 0; i < arm.length; i += 2) {
                int at = k * arm.length + i;
                points[at] = UNITS * (float) (arm[i] * Math.cos(turn) - arm[i + 1] * Math.sin(turn));
                points[at + 1] = UNITS * (float) (arm[i] * Math.sin(turn) + arm[i + 1] * Math.cos(turn));
                cuts[at / 2] = ARM * UNITS * 0.9f;
            }
        }
        return Outline.roundedPolygon(points, cuts);
    }
}
