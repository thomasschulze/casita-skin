// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Accent;
import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Idea;

/**
 * The steam the house lets off as it thinks hard: with every press but the last a burst comes out from behind the roof's
 * tip, shoots up, slows down, swells, curls away to the left and dissolves. A burst is a comic puff, white with a
 * scalloped edge inked in black, that turns as it curls. Drawn before the house, which stands before it. Stateless.
 */
final class SteamPlume {
    /** When within its press a burst comes out, and how long it lives, in presses: the last one is gone as the run ends. */
    private static final float BORN = 0.36f, LIFE = 2 - BORN;
    /** How far a puff reaches from its middle as it comes out and at its end, in house widths, and how thick its ink is, in its reach. */
    private static final float YOUNG = 0.032f, OLD = 0.056f, INK = 0.14f;
    /**
     * How far a burst rises: as far as the figure's room leaves above the roof's tip for its grown puff, ink and all,
     * and a little to spare; and how far it has curled to the left by its end. In house widths.
     */
    private static final float RISE = CasitaGeometry.ROOF_TIP_Y + CasitaGeometry.FIGURE_DROP + CasitaGeometry.FIGURE_HEIGHT / 2 - OLD * (1 + INK) - 0.004f,
            CURL = 0.17f;
    /** How far below the roof's tip it starts, out of sight. */
    private static final float BEHIND = 0.055f;
    /** A puff's edge: six round bumps. */
    private static final InkedShape PUFF = InkedShape.cloud(6, 0.2f, INK);
    /** How far a burst turns as it curls, in degrees. */
    private static final float TURN = -70;

    /** Draws the steam above the house whose body is {@code body}. */
    void draw(Painter painter, Accent steam, BodyFrame body) {
        if (!steam.showing()) return;
        painter.save();
        body.enterScene(painter);
        for (int burst = 0; burst < Idea.STEAM_PRESSES - 1; burst++) {
            float age = (steam.cycle() * Idea.STEAM_PRESSES - burst - BORN) / LIFE;
            if (age > 0 && age < 1) drawBurst(painter, burst, age, steam.visibility(), body);
        }
        painter.restore();
    }

    private static void drawBurst(Painter painter, int burst, float age, float visibility, BodyFrame body) {
        // It comes out with its ink, quickly. As it dissolves its ink goes ahead of its white, so it goes pale rather than grey.
        float comes = visibility * Easing.smooth(age / 0.16f);
        float seen = comes * (1 - Easing.smooth((age - 0.38f) / 0.62f)), inked = comes * (1 - Easing.smooth((age - 0.26f) / 0.62f));
        if (seen < 0.004f) return;
        // The first presses are gentle, so their bursts are small.
        float strength = Math.min(1, 0.72f + 0.14f * burst), left = 1 - age;
        float up = 1 - left * left * left, reach = strength * Easing.mix(YOUNG, OLD, 1 - left * left);
        // It leaves the roof where its tip is, and floats free of it as it rises.
        float free = Easing.smooth(age), side = burst % 2 == 0 ? 1 : -1;
        float x = Easing.mix(body.hungX(0, CasitaGeometry.ROOF_TIP_Y), body.floorX(), free) - CURL * age * age * strength
                + 0.022f * side * (float) Math.sin(Math.PI * 1.5 * age);
        float y = Easing.mix(body.hungY(0, CasitaGeometry.ROOF_TIP_Y), CasitaGeometry.ROOF_TIP_Y, free) + BEHIND - (RISE + BEHIND) * strength * up;
        PUFF.draw(painter, x, y, reach, side * 25 + TURN * age, seen, inked);
    }
}
