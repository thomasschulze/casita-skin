// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;

/** The finest snow far off: two {@link PatchField}s of specks, the farther one slower and paler, drifting on a faint breeze. Main thread only. */
final class SnowDust {
    private static final int SPECKS = 90;
    /** A patch's side as a share of the screen's shorter side, farther and nearer. */
    private static final float FAR_PATCH = 0.8f, PATCH = 1;
    /** A speck's radius in patches, and how fast the dust falls, in screens' shorter sides a second. */
    private static final float RADIUS = 0.0024f, FAR_SPEED = 0.022f, SPEED = 0.037f;

    private final PatchField far = PatchField.ofDots(FAR_PATCH, SPECKS, RADIUS, Salt.FAR_DUST), near = PatchField.ofDots(PATCH, SPECKS, RADIUS, Salt.NEAR_DUST);

    void draw(Painter painter, Screen screen, double seconds, int color) {
        float side = screen.side, breeze = breeze((float) seconds) * side;
        far.draw(painter, screen, 0.5 * breeze, FAR_SPEED * side * seconds, 1, 0, 0, seconds, Colors.fade(color, 0.5f));
        near.draw(painter, screen, breeze, SPEED * side * seconds, 1, 0, 0, seconds, Colors.fade(color, 0.75f));
    }

    /** How far a faint breeze carries all the snow to the right, to and fro, as a share of the screen's shorter side. */
    static float breeze(float seconds) { return 0.05f * Easing.wave(seconds, 23) + 0.025f * Easing.wave(seconds, 9.7f); }
}
