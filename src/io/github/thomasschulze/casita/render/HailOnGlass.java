// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Bouts;
import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;

/** Hailstones that tick against the glass of the screen: one comes close, hits, throws chips around and drops off. None hits it before the house's face or above it. Two fills. Main thread only. */
final class HailOnGlass {
    private static final int STONES = 3, CHIPS = 6;
    /** How long a stone comes near before it hits, how long its chips fly and when it has dropped out of sight, in seconds. */
    private static final float NEARS_S = 0.09f, CHIPS_S = 0.3f, GONE_S = 0.75f;

    private final ShapeBatch light = new ShapeBatch(), shade = new ShapeBatch();
    private final Rounds rounds = new Rounds();
    private HailLook look;

    /** Draws the stones on the glass of {@code screen}, {@code seconds} into the show, that were thrown during {@code hail}, clear of the face of the house {@code fit} places. */
    void draw(Painter painter, Screen screen, FigureFit fit, float seconds, Bouts hail, HailLook look) {
        this.look = look;
        light.start();
        shade.start();
        for (int i = 0; i < STONES; i++) {
            rounds.at(seconds, 2.3f + 0.9f * Easing.noise(i, Salt.HAIL_GLASS), 0.37 * i);
            if (rounds.age() < NEARS_S + GONE_S && hail.during(seconds - rounds.age())) stone(screen, fit, rounds.seed(i), i + rounds.number(), rounds.age() - NEARS_S);
        }
        shade.paint(painter, true, look.shade());
        light.paint(painter, true, look.lit());
    }

    /** The {@code n}th stone, {@code place} of them on their way across the screen, {@code t} seconds after its hit. */
    private void stone(Screen screen, FigureFit fit, int n, int place, float t) {
        float side = screen.side, x = screen.width * Easing.fraction(0.618f * place + 0.3f * Easing.noise(n, Salt.HAIL_GLASS, 1)), y = screen.height * (0.08f + 0.78f * Easing.noise(n, Salt.HAIL_GLASS, 2));
        if (FaceClearance.nearOrAbove(fit, x, y)) return;
        float r = side * (0.0095f + 0.004f * Easing.noise(n, Salt.HAIL_GLASS, 3));
        if (t < 0) {
            float away = -t / NEARS_S;
            ball(x + 0.5f * r * away, y - 4 * r * away, r * (1 - 0.35f * away));
            return;
        }
        // Off the glass it gets smaller, as it falls away from it.
        float aside = 0.21f * side * t * (0.5f - Easing.noise(n, Salt.HAIL_GLASS, 4)), small = (1 - 0.55f * Easing.smooth(t / 0.45f)) * (1 - Easing.smooth((t - 0.45f) / 0.3f));
        ball(x + aside, y + side * (0.12f * t + 1.5f * t * t), r * small);
        float left = 1 - t / CHIPS_S;
        for (int k = 0; k < CHIPS && left > 0; k++) {
            double angle = 2 * Math.PI * (k + 0.35 * Easing.noise(n + k, Salt.HAIL_GLASS, 4)) / CHIPS + n;
            float out = r * (1.1f + 2.3f * (1 - left * left)), dx = (float) Math.cos(angle), dy = (float) Math.sin(angle);
            light.round(x + out * dx, y + out * dy + 0.45f * side * t * t, 0.32f * r * left, 0.13f * r * (float) Math.sqrt(left), dx, dy);
        }
    }

    private void ball(float x, float y, float r) {
        shade.circle(x, y, r);
        light.circle(x + 0.2f * r * look.towardX(), y + 0.2f * r * look.towardY(), 0.78f * r);
    }
}
