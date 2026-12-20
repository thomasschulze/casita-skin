// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/** The finest snow far off: two {@link PatchField}s of specks, the farther one slower and paler, drifting on a faint breeze. Immutable. */
final class SnowDust {
    private static final int SPECKS = 46;
    /** A patch's side as a share of the screen's shorter side, farther and nearer. */
    private static final float FAR_PATCH = 0.62f, PATCH = 0.85f;
    /** A speck's radius in patches, and how fast the dust falls, in screens' shorter sides a second. */
    private static final float RADIUS = 0.0029f, FAR_SPEED = 0.022f, SPEED = 0.037f;
    /** A speck is round enough with eight corners. */
    private static final float[] SPECK = speck();

    private final PatchField far = new PatchField(FAR_PATCH, RADIUS, patch(51), patch(52)), near = new PatchField(PATCH, RADIUS, patch(53), patch(54));

    void draw(Painter painter, float width, float height, double seconds, int color) {
        float side = Math.min(width, height), breeze = breeze((float) seconds) * side;
        far.draw(painter, width, height, 0.5 * breeze, FAR_SPEED * side * seconds, 1, 0, 0, seconds, Colors.fade(color, 0.5f));
        near.draw(painter, width, height, breeze, SPEED * side * seconds, 1, 0, 0, seconds, Colors.fade(color, 0.75f));
    }

    /** How far a faint breeze carries all the snow to the right, to and fro, as a share of the screen's shorter side. */
    static float breeze(float seconds) { return 0.05f * Easing.wave(seconds, 23) + 0.025f * Easing.wave(seconds, 9.7f); }

    private static float[] speck() {
        // Around and back to the first corner, so the way in from the thread and out again leaves no notch.
        float[] corners = new float[18];
        for (int k = 0; k <= 8; k++) {
            corners[2 * k] = RADIUS * (float) Math.cos(Math.PI * k / 4);
            corners[2 * k + 1] = RADIUS * (float) Math.sin(Math.PI * k / 4);
        }
        return corners;
    }

    private static Outline patch(int salt) {
        float[] xy = new float[2 * SPECKS], scales = new float[SPECKS];
        for (int i = 0; i < SPECKS; i++) {
            xy[2 * i] = (i + Easing.noise(i, salt)) / SPECKS * PatchField.UNITS;
            xy[2 * i + 1] = Easing.fraction(i * 0.618f + 0.35f * Easing.noise(i, salt + 100)) * PatchField.UNITS;
            scales[i] = (0.5f + 0.9f * Easing.noise(i, salt + 200)) * PatchField.UNITS;
        }
        return PatchField.threaded(xy, scales, SPECK);
    }
}
