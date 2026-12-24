// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;
import io.github.thomasschulze.casita.animation.SnowCover;

/**
 * Snow on the glass of the screen: now and then a flake lands as a small star, melts to a bead from the ends of its arms
 * in, slips a little and dries. Sleet's melt and slip sooner. The house's face stays free of them. Main thread only.
 */
final class SnowOnGlass {
    /** How many flakes are on the glass in turn, in snow and in sleet. */
    private static final int IN_SNOW = 6, IN_SLEET = 4;
    /** The largest a bead gets, as a share of the shorter side: a plain ball still looks like water at that size. */
    private static final float BEAD = 0.0062f;

    private final ShapeBatch light = new ShapeBatch(), shade = new ShapeBatch();
    private final Rounds rounds = new Rounds();
    private Painter painter;
    private Screen screen;
    private FigureFit fit;
    private WaterLook water;

    /** Draws what {@code snow} leaves on the glass of {@code screen}, {@code seconds} into the show, clear of the face of the house {@code fit} places. */
    void draw(Painter painter, Screen screen, FigureFit fit, float seconds, SnowCover snow, SnowLook look, WaterLook water) {
        this.painter = painter;
        this.screen = screen;
        this.fit = fit;
        this.water = water;
        light.start();
        shade.start();
        float dry = snow.mix(IN_SNOW, 0), wet = snow.mix(0, IN_SLEET);
        for (int i = 0; i < dry; i++) flake(seconds, i, RainTraces.shown(dry, i), false);
        for (int i = 0; i < wet; i++) flake(seconds, IN_SNOW + i, RainTraces.shown(wet, i), true);
        shade.paint(painter, true, Colors.fade(look.shade(), 0.55f));
        light.paint(painter, true, Colors.fade(look.lit(0), 0.95f));
    }

    private void flake(double seconds, int i, float shown, boolean wet) {
        float period = (wet ? 8 : 12) + 5 * Easing.noise(i, Salt.SNOW_GLASS);
        rounds.at(seconds, period, 0.618 * i);
        int n = rounds.seed(i);
        float age = rounds.age(), side = screen.side, lies = wet ? 0.7f : 2.2f, melts = wet ? 1.4f : 2.6f;
        float x = screen.width * Easing.fraction(0.618f * i + 0.31f * rounds.number() + 0.2f * Easing.noise(n, Salt.SNOW_GLASS, 1)), y = screen.height * (0.06f + 0.82f * Easing.noise(n, Salt.SNOW_GLASS, 2));
        float r = side * (0.0085f + 0.006f * Easing.noise(n, Salt.SNOW_GLASS, 3)), far = side * (wet ? 1.6f : 1) * (0.03f + 0.06f * Easing.noise(n, Salt.SNOW_GLASS, 4));
        if (GlassDrops.nearFace(fit, x, y) || GlassDrops.nearFace(fit, x, y + far)) return;
        // The bead slips a little way, stops and dries.
        float melted = Easing.smooth((age - lies) / melts), down = far * Easing.smooth((age - lies - 0.8f * melts - 0.5f) / (wet ? 1.6f : 2.4f));
        float dries = Easing.smooth((period - age - 0.2f) / 2.5f), whole = 1 - melted;
        if (melted > 0.05f) {
            GlassDrops.bead(painter, x, y + 0.3f * r * melted + down, Math.min(BEAD * side, 0.62f * r) * (0.45f + 0.55f * melted) * Easing.mix(0.6f, 1, dries), shown * Easing.smooth(2 * melted) * dries, water);
        }
        // All flakes take one color, so one that comes or goes with the weather is smaller, not paler.
        if (whole > 0.03f) star(x, y + 0.25f * r * melted, r * (float) Math.sqrt(shown) * Easing.mix(1.25f, 1, Easing.smooth(age / 0.18f)) * Easing.smooth(age / 0.08f), whole, 6.28f * Easing.noise(n, Salt.SNOW_GLASS, 5));
    }

    /** Adds a star of six soft arms, {@code whole} of it not yet melted. */
    private void star(float x, float y, float r, float whole, float turn) {
        float arm = r * (0.35f + 0.65f * whole), thick = r * (0.13f + 0.1f * whole), core = 0.42f * r * (float) Math.sqrt(whole);
        for (int k = 0; k < 3; k++) {
            double angle = turn + Math.PI * k / 3;
            float dx = (float) Math.cos(angle), dy = (float) Math.sin(angle);
            shade.round(x + 0.08f * r, y + 0.12f * r, 1.06f * arm, 1.5f * thick, dx, dy);
            light.round(x, y, arm, thick, dx, dy);
        }
        light.circle(x, y, core);
    }
}
