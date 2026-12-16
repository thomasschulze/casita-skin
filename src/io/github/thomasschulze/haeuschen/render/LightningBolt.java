// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import io.github.thomasschulze.haeuschen.animation.Easing;
import io.github.thomasschulze.haeuschen.animation.Lightning;

/**
 * A storm's lightning: the sky lights up with each flash and a jagged bolt runs from the clouds down behind the hill,
 * left or right of the house and of a shape of its own for each strike. How bright comes from the frame, so the house
 * flinches at the same moment. Immutable.
 */
final class LightningBolt {
    static final int PIECES = 7;
    private static final float SKY_LIGHT = 0.42f;
    private static final int SIDE_SALT = 11, PLACE_SALT = 12, JAG_SALT = 13;

    /** The flash on the sky and the bolt, behind the hill. */
    void drawSky(Painter painter, float width, float height, float seconds, float flash) {
        if (flash <= 0.01f) return;
        painter.fillRoundRect(0, 0, width, height, 0, Colors.fade(WeatherPalette.LIGHTNING_SKY, SKY_LIGHT * flash));
        int strike = Lightning.strikeAt(seconds);
        float place = Easing.noise(strike, PLACE_SALT);
        float x = (Easing.noise(strike, SIDE_SALT) < 0.5f ? 0.06f + 0.2f * place : 0.74f + 0.2f * place) * width;
        float y = 0.14f * height, side = Math.min(width, height);
        int glow = Colors.fade(WeatherPalette.BOLT, 0.3f * flash), core = Colors.fade(WeatherPalette.BOLT, flash);
        for (int k = 1; k <= PIECES; k++) {
            float nx = x + (Easing.noise(strike * PIECES + k, JAG_SALT) - 0.5f) * 0.09f * width;
            float ny = 0.14f * height + 0.8f * height * k / PIECES;
            painter.strokeLine(x, y, nx, ny, 0.02f * side, glow);
            painter.strokeLine(x, y, nx, ny, 0.006f * side, core);
            x = nx;
            y = ny;
        }
    }

    /** A fainter flash over everything, the house included. */
    void drawFront(Painter painter, float width, float height, float flash) {
        if (flash <= 0.01f) return;
        painter.fillRoundRect(0, 0, width, height, 0, Colors.fade(WeatherPalette.LIGHTNING_SKY, 0.12f * flash));
    }
}
