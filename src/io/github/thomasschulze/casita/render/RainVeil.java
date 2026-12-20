// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/** The fine rain far off: a {@link PatchField} of many pale streaks, sliding down together. Immutable. */
final class RainVeil {
    /** A patch's side as a share of the screen's shorter side, and how many streaks it holds. */
    private static final float PATCH = 0.6f;
    private static final int STREAKS = 64;
    /** A streak's length and width in patches, and how much shorter and longer some are. */
    private static final float LENGTH = 0.125f, WIDTH = 0.0038f, SHORTEST = 0.6f, LONGEST = 1.4f;
    /** A streak hangs from its top and is widest near its foot. */
    private static final float[] STREAK = {WIDTH / 2, 0.75f * LENGTH, 0, LENGTH, -WIDTH / 2, 0.75f * LENGTH};
    /** How fast it falls next to the drops nearer by, and how strong it shows. */
    private static final float PACE = 0.6f, STRENGTH = 0.42f;

    private final PatchField field = new PatchField(PATCH, LONGEST * LENGTH, patch(31), patch(32), patch(33));

    /** Draws the veil on a canvas turned as the rain falls, by the angle of {@code cos} and {@code sin}. */
    void draw(Painter painter, float width, float height, double seconds, Rainfall rainfall, int color, float cos, float sin) {
        double speed = rainfall.speed * PACE * height;
        field.draw(painter, width, height, -rainfall.blown(speed, seconds, seconds), speed * seconds, cos, sin, rainfall.sheets, seconds,
                Colors.fade(color, STRENGTH * rainfall.far));
    }

    private static Outline patch(int salt) {
        float[] xy = new float[2 * STREAKS], scales = new float[STREAKS];
        for (int i = 0; i < STREAKS; i++) {
            // Spread unevenly, but with no large gaps.
            xy[2 * i] = (i + Easing.noise(i, salt)) / STREAKS * PatchField.UNITS;
            xy[2 * i + 1] = Easing.fraction(i * 0.618f + 0.35f * Easing.noise(i, salt + 100)) * PatchField.UNITS;
            scales[i] = Easing.mix(SHORTEST, LONGEST, Easing.noise(i, salt + 200)) * PatchField.UNITS;
        }
        return PatchField.threaded(xy, scales, STREAK);
    }
}
