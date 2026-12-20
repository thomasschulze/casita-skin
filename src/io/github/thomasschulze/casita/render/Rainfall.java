// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * How it rains: how strong the fine rain far off is, how many drops fall before it and how many of them near, how fast and how long they
 * are, how far they lean and how the gusts pull at them. Heavier rain is not only more of it: it falls faster in longer
 * drops, and comes in sheets that sweep across.
 */
enum Rainfall {
    /** No rain. */
    NONE(0, 0, 0, 1, 1, 0, 0, 0),
    /** The rain in sleet, thin between the wet flakes. */
    THIN(0.4f, 12, 4, 0.8f, 0.85f, 0.12f, 0.08f, 0),
    LIGHT(0.65f, 34, 9, 0.8f, 1, 0.13f, 0.09f, 0.3f),
    HEAVY(1, 54, 14, 1.15f, 1.35f, 0.15f, 0.09f, 0.8f),
    /** A storm's rain, pulled hardest by the gusts. */
    DRIVEN(1, 50, 13, 1.25f, 1.35f, 0.27f, 0.16f, 0.8f);

    /** How strong the rain far off shows, 0 to 1. */
    final float far;
    /** How many drops fall between it and the house, and how many near, before the house. */
    final int drops, near;
    /** How fast the drops between fall, in screen heights a second, and how long they are next to light rain's. */
    final float speed, weight;
    /** How far it leans to the left for every step down, and how much more or less of that a gust makes it. */
    final float lean, gust;
    /** How much the rain thins out between two sheets of it, 0 (even rain) to 1. */
    final float sheets;

    Rainfall(float far, int drops, int near, float speed, float weight, float lean, float gust, float sheets) {
        this.far = far;
        this.drops = drops;
        this.near = near;
        this.speed = speed;
        this.weight = weight;
        this.lean = lean;
        this.gust = gust;
        this.sheets = sheets;
    }

    /** How far rain falling at {@code speed} has blown to the left in the {@code since} seconds before {@code seconds}, in the unit of {@code speed}. */
    double blown(double speed, double since, double seconds) { return speed * (lean * since + gust * Gusts.blownOver(since, seconds)); }

    /** How dense the rain is {@code across} the screen, 0 (left) to 1: 1 in a sheet, thinner between two. */
    float densityAt(double across, double seconds) {
        double wave = 0.5 - 0.5 * Math.cos(2 * Math.PI * (across * RainSheets.ACROSS + seconds * RainSheets.A_SECOND));
        return 1 - sheets * (1 - (float) wave);
    }
}
