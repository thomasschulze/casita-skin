// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Spell;

/**
 * Draws the sparks of Pixelguy's {@link Spell} as opaque squares in his cells and on his grid. They glow of themselves,
 * so the scene's light leaves their colors alone. Stateless.
 */
final class SpellRenderer {
    /** Gold, pink, white, violet, orange and mint. */
    private static final int[] HUES = {0xFFFFD83D, 0xFFFF5CB8, 0xFFFFFFFF, 0xFF9A5CFF, 0xFFFF9A2E, 0xFF4DF0C0};

    /** Draws {@code spell} beside and on the house that {@code fit} places. */
    void draw(Painter painter, Spell spell, FigureFit fit) {
        float cell = PixelguyGrid.cell(fit);
        if (!(cell > 0)) return;
        float floor = PixelguyGrid.floor(fit);
        spell.each((x, up, cells, hue) -> {
            float left = (PixelguyGrid.column(fit, x) - cells / 2) * cell, bottom = floor - (PixelguyGrid.cells(up) - cells / 2) * cell;
            painter.fillRoundRect(left, bottom - cells * cell, left + cells * cell, bottom, 0, HUES[hue]);
        });
    }
}
