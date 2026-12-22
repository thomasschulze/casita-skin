// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Accent;
import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Idea;

/**
 * The steam the house lets off as it thinks hard: with every press but the last a burst comes out from behind the roof's
 * tip, shoots up, slows down, swells, curls away to the left and dissolves. A burst is a small cloud billow, painted as
 * the sky's clouds are ({@link CloudLobe}) and lit by the scene's light, but nearly white in any light, with a soft gleam
 * on its crown; it tips a little as it curls. Drawn before the house, which stands before it. Stateless.
 */
final class SteamPlume {
    /** When within its press a burst comes out, and how long it lives, in presses: the last one is gone as the run ends. */
    private static final float BORN = 0.36f, LIFE = 2 - BORN;
    /** How far a billow reaches to either side of its middle as it comes out and at its end, in house widths. */
    private static final float YOUNG = 0.045f, OLD = 0.08f;
    /** A burst: a crown and two smaller puffs on a soft base, about one and a half units wide and one high. */
    private static final CloudLobe BILLOW = new CloudLobe(0, -0.55f, 0.45f, -0.45f, -0.32f, 0.32f, 0.45f, -0.3f, 0.3f);
    /** How far the billow reaches above its middle, in its half widths: its crown, which stays on top as far as it tips. */
    private static final float TOP = BILLOW.height / 2 / BILLOW.half;
    /**
     * How far a burst rises: as far as the figure's room leaves above the roof's tip for its grown billow, and a little to
     * spare; and how far it has curled to the left by its end. In house widths.
     */
    private static final float RISE = CasitaGeometry.ROOF_TIP_Y + CasitaGeometry.FIGURE_DROP + CasitaGeometry.FIGURE_HEIGHT / 2 - OLD * TOP - 0.004f,
            CURL = 0.17f;
    /** How far below the roof's tip it starts, out of sight. */
    private static final float BEHIND = 0.055f;
    /** How far a burst tips as it comes out, either way by turns, and how far back it tips as it curls, in degrees. */
    private static final float TIP = 8, TIP_BACK = -14;
    /** How far toward white its lit side and its shade are painted, so steam is nearly white in any light; and how strong its gleam is. */
    private static final float LIT_WHITE = 0.85f, SHADE_WHITE = 0.6f, SHADE_DEPTH = 0.12f, GLEAM = 0.7f;

    /** Draws the steam above the house whose body is {@code body}, lit by {@code light}. */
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
        // It comes out quickly, and fades as it dissolves.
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
        float tip = side * TIP + TIP_BACK * age, units = reach / BILLOW.half;
        // The light comes from where it does in the scene, however the billow tips.
        double back = Math.toRadians(-tip);
        float cos = (float) Math.cos(back), sin = (float) Math.sin(back);
        float dx = light.towardX() * cos - light.towardY() * sin, dy = light.towardX() * sin + light.towardY() * cos;
        int lit = Colors.mix(light.lit(CasitaStyle.STEAM_COLOR), 0xFFFFFFFF, LIT_WHITE);
        int shade = Colors.mix(light.shade(CasitaStyle.STEAM_COLOR, SHADE_DEPTH), 0xFFFFFFFF, SHADE_WHITE);
        painter.save();
        painter.translate(x, y);
        painter.rotate(tip);
        painter.scale(units / CloudLobe.DRAWN, units / CloudLobe.DRAWN);
        // The billow's base is at its 0, so its middle comes to the burst's.
        painter.translate(0, BILLOW.height / 2 * CloudLobe.DRAWN);
        BILLOW.fill(painter, dx, dy, Colors.fade(lit, seen), Colors.fade(shade, seen));
        BILLOW.gleam(painter, dx, dy, Colors.fade(0xFFFFFFFF, GLEAM * seen));
        painter.restore();
    }
}
