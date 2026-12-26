// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * The soft gold a low sun lays on what surrounds the house, its props, its accents and Pixelguy with
 * what comes with him: far slighter than the {@link Sheen}
 * {@link LitBlend} lays on the house itself. It is fullest at the point nearest the light and gone {@link #REACH} of the way
 * across, warms a color a little and mixes it a little toward the sheen's own. The darker a color, the less it takes, so
 * black cloth never turns brown. Stateless.
 */
final class Gilding {
    /** How far across a thing the gold reaches, as a share of the way from the point nearest the light to the farthest one. */
    static final float REACH = 0.75f;
    /** How much of its blue the gold takes from a color at the most; red gains half as much and green a tenth. */
    private static final float WARMTH = 0.1f;
    /** How far the gold mixes a color toward the sheen's at the most, and how much further one without red. */
    private static final float OPACITY = 0.17f, REDLESS_MORE = 0.5f;
    /** From this luminance up a color takes all of the gold. */
    private static final float BRIGHT = 0.5f;
    /** How far a color without red goes toward the sheen's pale rose instead of its gold, so a blue does not turn grey. */
    private static final float REDLESS_ROSE = 0.6f;

    private Gilding() {}

    /** {@code color}, {@code share} of the way across a thing, 0 at the point nearest the light, under {@code sheen}'s gold; its alpha stays. */
    static int at(int color, Sheen sheen, float share) {
        float gold = sheen.strength() * Easing.smooth(1 - share / REACH), bright = Math.min(1, Colors.luminance(color) / BRIGHT);
        float taken = gold * bright * bright, redless = LightTint.redless(color);
        if (taken <= 0) return color;
        float warmth = WARMTH * taken * (1 - redless);
        int warm = Colors.scaled(color, 1 + 0.5f * warmth, 1 + 0.1f * warmth, 1 - warmth);
        int toward = Colors.mix(sheen.color(), LitBlend.SHEEN_EDGE, REDLESS_ROSE * redless);
        return Colors.mix(warm, toward & 0xFFFFFF | color & 0xFF000000, OPACITY * taken * (1 + REDLESS_MORE * redless));
    }
}
