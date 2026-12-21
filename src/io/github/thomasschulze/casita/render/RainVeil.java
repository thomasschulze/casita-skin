// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Salt;

/** The fine rain far off: a {@link PatchField} of many pale streaks, sliding down together. Main thread only. */
final class RainVeil {
    /** A patch's side as a share of the screen's shorter side, and how many streaks it holds. */
    private static final float PATCH = 0.95f;
    private static final int STREAKS = 150;
    /** A streak's length and width in patches, and how much shorter and longer some are. */
    private static final float LENGTH = 0.08f, WIDTH = 0.0024f, SHORTEST = 0.6f, LONGEST = 1.4f;
    /** A streak hangs from its top and is widest near its foot. */
    private static final float[] STREAK = {WIDTH / 2, 0.75f * LENGTH, 0, LENGTH, -WIDTH / 2, 0.75f * LENGTH};
    /** How fast it falls next to the drops nearer by, and how strong it shows. */
    private static final float PACE = 0.6f, STRENGTH = 0.42f;

    private final PatchField field = new PatchField(PATCH, STREAKS, STREAK, SHORTEST, LONGEST, Salt.RAIN_VEIL);

    /** Draws the veil on a canvas turned as the rain falls. */
    void draw(Painter painter, Rainfall rainfall, int color, LeaningFall falls) {
        falls.drawField(painter, field, rainfall.speed * PACE, rainfall.sheets, Colors.fade(color, STRENGTH * rainfall.far));
    }
}
