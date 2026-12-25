// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Season;
import io.github.thomasschulze.casita.animation.TimeOfYear;

/** The haze of autumn over the foot of the sky, which melts the far cloud bank into it. As dense as there is autumn and open sky. */
final class AutumnHaze {
    /** Where it starts, as a share of the way down the screen. */
    private static final float FROM = 0.7f;
    /** How dense it is from there to the bottom edge, at these shares of that way. */
    private static final float[] SHARES = {0, 0.6f, 1}, DENSE = {0, 0.24f, 0.5f};
    /** Its color comes from this share of the way down the sky. */
    private static final float COLOR_AT = 0.95f;

    /** Kept, so a frame makes no array. */
    private final int[] colors = new int[SHARES.length];

    /** Draws it in {@code sky}'s color at {@code year}'s time; {@code skyLight}, 0 to 1, is how open the sky is. */
    void draw(Painter painter, Screen screen, SkyGradient sky, TimeOfYear year, float skyLight) {
        float strength = year.share(Season.AUTUMN) * skyLight;
        if (strength <= 0) return;
        int color = sky.colorAt(COLOR_AT);
        for (int i = 0; i < colors.length; i++) colors[i] = Colors.fade(color, DENSE[i] * strength);
        painter.fillVerticalGradient(0, FROM * screen.height, screen.width, screen.height, colors, SHARES);
    }
}
