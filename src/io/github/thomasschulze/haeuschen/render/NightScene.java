// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import io.github.thomasschulze.haeuschen.animation.NapFrame;

/** Draws the screensaver: the night sky with its stars and moon, and the house floating through it. */
public final class NightScene {
    /** The side of the square the whole figure fits in, as a share of the screen's shorter side. */
    static final float FIGURE_SHARE = 0.45f;

    private final StarField stars = new StarField();
    private final CasitaRenderer casita = new CasitaRenderer();

    /** Fills the box from 0, 0 to {@code width}, {@code height} with one frame of the screensaver. */
    public void draw(Painter painter, NapFrame frame, CasitaStyle style, float width, float height) {
        painter.fillRoundRect(0, 0, width, height, 0, NightPalette.SKY);
        stars.draw(painter, width, height, frame.seconds());
        float box = Math.min(width, height) * FIGURE_SHARE;
        float left = frame.driftX() * Math.max(0, width - box);
        float top = frame.driftY() * Math.max(0, height - box);
        casita.draw(painter, frame.pose(), style, FigureFit.within(left, top, left + box, top + box, 0));
    }
}
