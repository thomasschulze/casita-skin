// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Accent;
import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Idea;

/**
 * The steam the house lets off as it thinks hard: with every press but the last a burst comes out from behind the roof's
 * tip, shoots up, slows down, swells, curls away to the left and dissolves. A burst is a few soft glows, shaded below and
 * lit on its crown as a cloud is, so it has no edge. Drawn before the house, which stands before it. Stateless.
 */
final class SteamPlume {
    /** When within its press a burst comes out, and how long it lives, in presses: the last one is gone as the run ends. */
    private static final float BORN = 0.36f, LIFE = 2 - BORN;
    /** How far a burst rises, and how far it has curled to the left by its end, in house widths. */
    private static final float RISE = 0.17f, CURL = 0.17f;
    /** How far a puff's glow reaches as it comes out and at its end; it shows to about half of that. */
    private static final float YOUNG = 0.042f, OLD = 0.09f;
    /** How far below the roof's tip it starts, out of sight. */
    private static final float BEHIND = 0.055f;
    /** The puffs of a burst around its middle: x, y and size, as shares of its reach. The last is its crown. */
    private static final float[][] PUFFS = {{-0.62f, 0.2f, 0.72f}, {0.58f, 0.3f, 0.66f}, {0.05f, -0.28f, 0.95f}};
    /** How far a burst turns as it curls, in degrees. */
    private static final float TURN = -70;

    /** Draws the steam above the house whose body is {@code body}. */
    void draw(Painter painter, Accent steam, BodyFrame body, PropLight light) {
        if (!steam.showing()) return;
        painter.save();
        body.enterScene(painter);
        for (int burst = 0; burst < Idea.STEAM_PRESSES - 1; burst++) {
            float age = (steam.cycle() * Idea.STEAM_PRESSES - burst - BORN) / LIFE;
            if (age > 0 && age < 1) drawBurst(painter, burst, age, steam.visibility(), body, light);
        }
        painter.restore();
    }

    private static void drawBurst(Painter painter, int burst, float age, float visibility, BodyFrame body, PropLight light) {
        float seen = visibility * Easing.smooth(age / 0.16f) * (1 - Easing.smooth((age - 0.38f) / 0.62f));
        if (seen < 0.004f) return;
        // The first presses are gentle, so their bursts are small.
        float strength = Math.min(1, 0.72f + 0.14f * burst), left = 1 - age;
        float up = 1 - left * left * left, reach = strength * Easing.mix(YOUNG, OLD, 1 - left * left);
        // It leaves the roof where its tip is, and floats free of it as it rises.
        float free = Easing.smooth(age), side = burst % 2 == 0 ? 1 : -1;
        float x = Easing.mix(body.hungX(0, CasitaGeometry.ROOF_TIP_Y), body.floorX(), free) - CURL * age * age * strength
                + 0.022f * side * (float) Math.sin(Math.PI * 1.5 * age);
        float y = Easing.mix(body.hungY(0, CasitaGeometry.ROOF_TIP_Y), CasitaGeometry.ROOF_TIP_Y, free) + BEHIND - (RISE + BEHIND) * strength * up;
        int crown = light.lit(CasitaStyle.STEAM_COLOR), shade = light.shade(CasitaStyle.STEAM_SHADE, 0);
        double turn = Math.toRadians(side * 25 + TURN * age);
        float cos = (float) Math.cos(turn), sin = (float) Math.sin(turn);
        for (float[] puff : PUFFS) {
            float px = x + reach * (puff[0] * cos - puff[1] * sin), py = y + reach * (puff[0] * sin + puff[1] * cos), r = reach * puff[2];
            painter.fillGlow(px - 0.22f * r * light.towardX(), py + 0.24f * r, 1.08f * r, Colors.fade(shade, 0.62f * seen));
            painter.fillGlow(px + 0.12f * r * light.towardX(), py - 0.12f * r, r, Colors.fade(crown, 0.95f * seen));
        }
        // Light gathers on the crown.
        float r = reach * PUFFS[2][2];
        painter.fillGlow(x + 0.34f * r * light.towardX(), y - 0.5f * r, 0.62f * r, Colors.fade(crown, 0.9f * seen));
    }
}
