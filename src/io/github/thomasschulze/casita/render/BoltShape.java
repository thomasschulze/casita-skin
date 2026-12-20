// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * The shape of one lightning strike on one screen, grown from the strike's number: a jagged trunk down from the clouds,
 * left or right of the house, with branches forking off it, each tapering to its tip. Immutable.
 */
final class BoltShape {
    static final int BRANCHES = 4;
    /** Corners along the trunk and along a branch. */
    private static final int TRUNK = 17, BRANCH = 7;
    /** Where the trunk starts, just off the top, as a share of the screen's height, and how far down it ends at most and at least. */
    private static final float TOP = -0.03f, SHORTEST = 0.76f, LONGEST = 0.94f;
    /** The trunk's and a branch's width where they start, as shares of the screen's shorter side, and how much wider their halo is. */
    private static final float WIDTH = 0.0115f, BRANCH_WIDTH = 0.0062f, HALO = 2.3f;
    /** How far the corners stand out to either side, as a share of the length. */
    private static final float JAG = 0.085f;
    private static final int SIDE_SALT = 11, PLACE_SALT = 12, JAG_SALT = 13, LEAN_SALT = 14, LENGTH_SALT = 15, FORK_SALT = 16;

    private final int strike;
    private final float width, height;
    /** The trunk's corners as x, y pairs from its top. */
    private final float[] trunk;
    private final Outline core, halo;
    private final Outline[] branches = new Outline[BRANCHES];

    BoltShape(int strike, float width, float height) {
        this.strike = strike;
        this.width = width;
        this.height = height;
        float side = Math.min(width, height), place = noise(0, PLACE_SALT);
        boolean left = noise(0, SIDE_SALT) < 0.5f;
        float x = (left ? 0.07f + 0.16f * place : 0.77f + 0.16f * place) * width, y = TOP * height;
        // It leans away from the house as often as toward it, but never in front of it.
        float reach = Easing.mix(SHORTEST, LONGEST, noise(0, LENGTH_SALT)) * height, lean = (noise(0, LEAN_SALT) - 0.5f) * 0.12f * width;
        trunk = jagged(x, y, lean, reach, TRUNK, 100);
        core = tapered(trunk, WIDTH * side);
        halo = tapered(trunk, HALO * WIDTH * side);
        for (int i = 0; i < BRANCHES; i++) {
            // Forks in the trunk's upper two thirds, to alternating sides, the higher the longer.
            // One draw places the fork and sets the branch's length and steepness with it.
            float fork = noise(i, FORK_SALT);
            int at = 3 + (int) ((i + fork) * (TRUNK * 0.6f / BRANCHES));
            float away = (i % 2 == 0 ? 1 : -1) * (noise(1, FORK_SALT) < 0.5f ? 1 : -1), length = (0.3f - 0.045f * i) * (0.7f + 0.6f * fork) * height;
            float steep = 0.55f + 0.5f * fork;
            float[] branch = jagged(trunk[2 * at], trunk[2 * at + 1], away * length * (float) Math.cos(steep), length * (float) Math.sin(steep), BRANCH, 200 + 50 * i);
            branches[i] = tapered(branch, BRANCH_WIDTH * side);
        }
    }

    /** Whether this is the bolt of {@code strike} on a screen {@code width} by {@code height}. */
    boolean isFor(int strike, float width, float height) { return this.strike == strike && this.width == width && this.height == height; }

    /** The trunk, and the same one broader for the light around it. */
    Outline core() { return core; }
    Outline halo() { return halo; }
    Outline branch(int i) { return branches[i]; }

    /** Where the trunk is {@code share} of the way down it, 0 to 1. */
    float x(float share) { return trunk[2 * corner(share)]; }
    float y(float share) { return trunk[2 * corner(share) + 1]; }

    private static int corner(float share) { return Math.round(share * (TRUNK - 1)); }

    private float noise(int n, int salt) { return Easing.noise(strike * 61 + n, salt); }

    /** A path from {@code x}, {@code y} by {@code dx}, {@code dy} in uneven steps that stand out to one side and the other in turn. */
    private float[] jagged(float x, float y, float dx, float dy, int corners, int seed) {
        float[] path = new float[2 * corners];
        for (int i = 0; i < corners; i++) {
            float share = i == 0 || i == corners - 1 ? i / (corners - 1f) : (i + 0.8f * (noise(seed + i, JAG_SALT) - 0.5f)) / (corners - 1f);
            // Small zigzags on one slow wander, so it runs like a river and not like a saw.
            float jag = i == 0 ? 0 : JAG * (((i % 2 == 0 ? 0.24f : -0.24f) + 0.55f * (noise(seed + i, JAG_SALT + 10) - 0.5f)) * 17 / (corners + 10f)
                    + 0.75f * (float) Math.sin(3.1f * share + 6.28f * noise(seed, JAG_SALT + 20)) * share * (1.6f - share));
            path[2 * i] = x + dx * share - dy * jag;
            path[2 * i + 1] = y + dy * share + dx * jag;
        }
        return path;
    }

    /** {@code path} as a ribbon {@code wide} where it starts and narrowing to nothing at its end. */
    private static Outline tapered(float[] path, float wide) {
        int corners = path.length / 2;
        float[] points = new float[4 * corners], cuts = new float[2 * corners];
        for (int i = 0; i < corners; i++) {
            int before = Math.max(0, i - 1), after = Math.min(corners - 1, i + 1);
            float dx = path[2 * after] - path[2 * before], dy = path[2 * after + 1] - path[2 * before + 1], length = (float) Math.hypot(dx, dy);
            float share = i / (corners - 1f), half = 0.5f * wide * (float) Math.pow(1 - share, 0.7);
            int back = 2 * corners - 1 - i;
            points[2 * i] = path[2 * i] + half * dy / length;
            points[2 * i + 1] = path[2 * i + 1] - half * dx / length;
            points[2 * back] = path[2 * i] - half * dy / length;
            points[2 * back + 1] = path[2 * i + 1] + half * dx / length;
            cuts[i] = cuts[back] = 0.6f * half;
        }
        return Outline.roundedPolygon(points, cuts);
    }
}
