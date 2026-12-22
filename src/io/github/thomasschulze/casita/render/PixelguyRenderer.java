// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pixelguy;

/**
 * Draws Pixelguy where he is: his {@link PixelguySprite} upright on the screen, his soles on the house's resting floor
 * line or as many whole rows above it as he flies, moved a whole cell at a time as pixel art moves. Reused from frame to
 * frame on the main thread.
 */
final class PixelguyRenderer {
    /** How many of the sprite's cells fit across the house. */
    static final float CELLS_PER_HOUSE = 256;

    private final PixelguySprite sprite = new PixelguySprite();

    /** Draws {@code guy} beside the house that {@code fit} places, in {@code light}. */
    void draw(Painter painter, Pixelguy guy, FigureFit fit, PropLight light) {
        float cell = fit.houseWidth() / CELLS_PER_HOUSE;
        if (!(cell > 0)) return;
        int hip = guy.facingLeft() ? PixelguyFrames.CANVAS_WIDTH - 1 - PixelguyFrames.HIP_COLUMN : PixelguyFrames.HIP_COLUMN;
        float left = cell * Math.round((fit.centerX() + guy.x() * fit.houseWidth()) / cell - hip - 0.5f);
        float floor = fit.centerY() + CasitaGeometry.FLOOR_Y * fit.houseWidth();
        float top = floor - (PixelguyFrames.FLOOR_ROW + 1 + Math.round(guy.lift() * CELLS_PER_HOUSE)) * cell;
        sprite.paint(painter, PixelguySprite.frameOf(guy), guy.facingLeft(), left, top, cell, light);
    }
}
