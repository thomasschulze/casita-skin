// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * The color a thing shows between its side toward the light and its far side, with a low sun's golden {@link Sheen} laid
 * over the lit end: from the point nearest the light the sheen fades along a wide curve that starts flat (see
 * {@link #sheenFade}), from its own color through a pale rose, so a blue under it passes through lilac rather than green.
 * Stateless.
 */
final class LitBlend {
    /**
     * How far the sheen reaches across the blend at its full, as a share of the way; a fainter one keeps nearer the light.
     * Its last stretch is so faint that it shows strongly on about a fifth of the house only (see {@link #sheenFade}).
     */
    static final float SHEEN_REACH = 0.5f;
    /** How much of a full sheen lies over a color that takes all of it, at the point nearest the light. */
    private static final float SHEEN_OPACITY = 0.8f;
    /** The pale rose the sheen's color turns to where it is faint, at its reach and while it comes and goes. */
    private static final int SHEEN_EDGE = 0xFFFFB4BA;

    private LitBlend() {}

    /**
     * The color {@code share} of the way from {@code near}, at the point nearest the light, to {@code far}, at the
     * farthest one, both as the light shows them, under as much of {@code sheen} as they take: {@code taken}, 0 to 1.
     */
    static int at(int near, int far, Sheen sheen, float taken, float share) {
        float full = sheen.strength(), opacity = SHEEN_OPACITY * taken;
        // The sheen withdraws toward the light as it fades, so a faint one is a small one and never a grey veil.
        float reach = SHEEN_REACH * Easing.mix(0.45f, 1, full), strength = full * sheenFade(Easing.clamp01(share / reach));
        int color = Colors.mix(SHEEN_EDGE, sheen.color(), strength * strength);
        return Colors.mix(Colors.mix(near, far, share), color, opacity * strength);
    }

    /**
     * How strong the sheen is {@code reached} of the way across its reach, from 1 at the point nearest the light to 0
     * at its end: flat at that point, then falling along a wide curve that comes in flatter still at its end, without
     * a bend, so the gold rises out of the thing's own color with no line where it starts.
     */
    private static float sheenFade(float reached) {
        float left = 1 - reached;
        return left * left * left * (1 + 3 * reached);
    }
}
