// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;

/**
 * The way one drop runs down the glass: it waits, lets go, is caught again a little further down and to the side, creeps
 * and lets go again, until it runs off the bottom edge for good. All of it follows from its number and the time, so any
 * earlier moment of it can be looked up for its trail. Its lengths are in shares of the screen's shorter side. Main thread only.
 */
final class GlassRunner {
    /** How often it is caught, and how far it creeps while it waits. */
    static final int STOPS = 7;
    private static final float CREEPS = 0.006f;
    /** How long before the end of its round it lets go for good, in seconds, so that it never vanishes on the glass. */
    private static final float LAST_RUN_S = 2.6f;
    /** How long a round is where the glass is as high as it is wide, in seconds: more on a high one. */
    private static final float ROUND_S = 19;

    private float height;
    private int n;
    private float x, y, joined;

    /** How long a round is on glass {@code height} high. */
    static float roundSeconds(float height) { return ROUND_S * (float) Math.sqrt(Math.max(1, height)); }

    /** Looks at the drop of number {@code n} on glass {@code height} high. */
    void on(int n, float height) {
        this.n = n;
        this.height = height;
    }

    /** Finds {@link #x} to {@link #joined} at {@code age} seconds into its round. */
    void at(float age) {
        x = y = joined = 0;
        float t = age - 1.6f - 2.4f * Easing.noise(n, Salt.GLASS_RUN, 3);
        for (int k = 0; k < STOPS && t > 0; k++) {
            float slip = 0.55f + 2.6f * far(k), wait = 0.25f + 1.5f * Easing.noise(n * 31 + k, Salt.GLASS_STOP, 1);
            // It creeps first, lets go, and is caught again.
            float p = Easing.clamp01(t / slip);
            y += far(k) * p * p * (2.2f - 1.2f * p) + CREEPS * Easing.clamp01((t - slip) / wait);
            x = Easing.mix(aside(k - 1), aside(k), Easing.smooth(p));
            joined += p;
            t -= slip + wait;
        }
        if (t > 0) y += 0.10f * t + 0.16f * t * t;
        float late = Math.max(0, age - roundSeconds(height) + LAST_RUN_S) / LAST_RUN_S;
        y += 1.15f * height * late * late;
    }

    /** How far it has come to the side and down from where it landed. */
    float x() { return x; }
    float y() { return y; }
    /** How many of the beads on its way it has joined. */
    float joined() { return joined; }

    /** How far to the side of its lane it is caught the {@code k}th time, from 0 on, and how far below the time before. */
    float aside(int k) { return k < 0 ? 0 : (Easing.noise(n * 31 + k, Salt.GLASS_STOP, 2) - 0.5f) * 0.032f; }
    float far(int k) { return 0.05f + 0.12f * Easing.noise(n * 31 + k, Salt.GLASS_STOP, 0); }
    /** How far below where it landed it leaves the {@code k}th stop. */
    float leaves(int k) {
        float down = 0;
        for (int i = 0; i <= k; i++) down += far(i) + CREEPS;
        return down;
    }
}
