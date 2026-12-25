// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;

/**
 * Sleet's wet snow: heavy, clotted flakes over many small ones far off, those at half strength by night,
 * that drop in the rain rather than drift, leaning with it.
 * Worked out from the clock alone. Main thread only.
 */
final class WetFlakes {
    /** The flakes behind the house, and a few large ones before it. */
    private static final Swarm FLAKES = new Swarm(11, 0.3f, 0.005f, 0.0108f, 1), NEAR_FLAKES = new Swarm(4, 0.42f, 0.0115f, 0.016f, 1);
    /** How fast the specks far off fall, in screen heights a second. */
    private static final float SPECK_PACE = 0.2f;
    /** How strong the far specks show by day. */
    private static final float SPECKS = 0.6f;

    private final PatchField specks = PatchField.ofDots(1.35f, 120, 0.0029f, Salt.WET_SPECKS);
    private final LeaningFall falls = new LeaningFall(Salt.WET_FLAKE_FALLS);

    /** The wet flakes in {@code rainfall} on {@code layer}'s side of the house, in {@code color}, by {@code daylight} from 0 (night) to 1. */
    void draw(Painter painter, Screen screen, float seconds, Rainfall rainfall, Layer layer, int color, float daylight) {
        boolean near = layer == Layer.IN_FRONT;
        int shade = IceLight.shadeOf(color);
        falls.enter(painter, screen, seconds, rainfall.lean, rainfall.gust);
        if (!near) {
            falls.drawField(painter, specks, SPECK_PACE, 0, Colors.fade(color, IceLight.farOff(SPECKS, daylight)));
        }
        Swarm flakes = near ? NEAR_FLAKES : FLAKES;
        for (int k = 0; k < flakes.count; k++) {
            int i = layer.numbered(k);
            float radius = flakes.radius(Easing.noise(i, Salt.WET_FLAKE_SIZE), screen);
            // They keep apart: two side by side would fall together as one bright clump.
            falls.placeApart(i, k, flakes.count, flakes.pace, 3 * radius);
            // The clot hangs to one side of the flake and slowly rolls around it.
            float turn = 6.28f * (Easing.noise(i, Salt.WET_FLAKE_TURN) + 0.25f * seconds);
            falls.standAtThing(painter, 1.5f * radius, flakes.stretch);
            painter.fillCircle(0.72f * radius * (float) Math.cos(turn), 0.72f * radius * (float) Math.sin(turn), 0.62f * radius, shade);
            painter.fillBall(0, 0, radius, IceLight.FLAKES_X, IceLight.FLAKES_Y, color, shade);
        }
        painter.restore();
    }
}
