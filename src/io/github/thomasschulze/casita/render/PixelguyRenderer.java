// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pixelguy;
import io.github.thomasschulze.casita.animation.Pose;

/**
 * Draws Pixelguy where he is: his {@link PixelguySprite} upright on the screen, his soles on the house's resting floor
 * line or as many whole rows above it as he is up, moved a whole cell at a time as pixel art moves. As far as he holds on
 * to the house he goes where the roof next to him goes, still upright. Reused from frame to frame on the main thread.
 */
final class PixelguyRenderer {
    private final PixelguySprite sprite = new PixelguySprite();
    private final SpriteSurface surface = new SpriteSurface(SpriteSurface.Kind.PIXELGUY);

    /** Him as {@link #draw} last drew him, for the weather to land on. Good until the next frame. */
    SpriteSurface surface() { return surface; }

    /** Draws {@code guy} with the house in {@code pose} that {@code fit} places, in {@code light}. */
    void draw(Painter painter, Pixelguy guy, Pose pose, FigureFit fit, PropLight light) {
        surface.clear();
        float cell = PixelguyGrid.cell(fit);
        if (!(cell > 0)) return;
        float x = guy.x(), lift = guy.lift();
        if (guy.grip() > 0) {
            BodyFrame house = new BodyFrame(pose, fit.centerX(), fit.centerY(), fit.houseWidth());
            x += guy.grip() * house.roofShiftX(guy.x());
            lift -= guy.grip() * house.roofShiftY(guy.x());
        }
        int hip = guy.facingLeft() ? PixelguyFrames.CANVAS_WIDTH - 1 - PixelguyFrames.HIP_COLUMN : PixelguyFrames.HIP_COLUMN;
        float left = cell * (PixelguyGrid.column(fit, x) - hip);
        float top = PixelguyGrid.floor(fit) - (PixelguyFrames.FLOOR_ROW + 1 + PixelguyGrid.cells(lift)) * cell;
        // On his rope he waits and starts above the top edge, where nothing of him shows.
        if (top + PixelguyFrames.CANVAS_HEIGHT * cell <= 0) return;
        sprite.paint(painter, PixelguySprite.frameOf(guy), guy.facingLeft(), left, top, cell, light, surface);
        surface.on(PixelguyGrid.floor(fit));
        surface.faces(left + (hip + 0.5f) * cell, guy.facingLeft(), guy.grip() > 0);
    }
}
