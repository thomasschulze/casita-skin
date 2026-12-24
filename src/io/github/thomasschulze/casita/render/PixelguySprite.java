// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pixelguy;
import io.github.thomasschulze.casita.animation.Pixelguy.Face;
import io.github.thomasschulze.casita.animation.Pixelguy.Hair;

/**
 * Pixelguy as pixel art: his {@link PixelguyFigure}, head and body in one, tinted by the light and filled in runs. Facing
 * left, it is its mirror image. Reused from frame to frame on the main thread.
 */
final class PixelguySprite {
    private final PixelguyFigure figure = new PixelguyFigure();
    private final int[] lit = new int[PixelguyFrames.PALETTE.length];
    private final int[] colors = new int[PixelguyFigure.WIDTH * PixelguyFigure.HEIGHT];

    private final SpriteSurface surface = new SpriteSurface(SpriteSurface.Kind.PIXELGUY);

    /** The surface of what {@link #paint} last painted. Good until it paints again. */
    SpriteSurface surface() { return surface; }

    /** The figure {@link #colorAt} looks at. */
    private static final class Neutral {
        static final PixelguyFigure FIGURE = new PixelguyFigure();
    }

    /**
     * The frame {@code guy} shows: a move that loops shows each of its frames for an equal share of a cycle, two steps
     * of a gait or two swings of the wave or of his legs as he sits; any other move goes through its frames once as its
     * progress goes from 0 to 1.
     */
    static int frameOf(Pixelguy guy) {
        int[] frames = PixelguyFrames.of(guy.move());
        int count = frames.length;
        if (guy.move().loops()) return frames[(int) Math.floor(guy.progress() * count / 2) % count];
        return frames[Math.min(count - 1, (int) (guy.progress() * count))];
    }

    /**
     * The color of a frame's cell with a neutral face and still hair, unlit, by its column and row in the canvas; 0 where
     * the frame has none.
     */
    static int colorAt(int frame, int column, int row) {
        if (column < 0 || row < 0 || column >= PixelguyFigure.WIDTH || row >= PixelguyFigure.HEIGHT) return 0;
        Neutral.FIGURE.compose(frame, Face.NEUTRAL, Hair.STILL);
        return PixelguyFrames.PALETTE[Neutral.FIGURE.indexAt(column, row)];
    }

    /**
     * Paints {@code frame} with this face and hair, mirrored if it faces left, the canvas's top left corner at
     * {@code left}, {@code top}, each cell {@code cell} wide, in {@code light}.
     */
    void paint(Painter painter, int frame, Face face, Hair hair, boolean facingLeft, float left, float top, float cell, PropLight light) {
        figure.compose(frame, face, hair);
        for (int i = 1; i < lit.length; i++) lit[i] = light.lit(PixelguyFrames.PALETTE[i]);
        int columns = figure.columns(), rows = figure.rows(), first = figure.left(), last = first + columns - 1;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                colors[row * columns + column] = lit[figure.indexAt(facingLeft ? last - column : first + column, figure.top() + row)];
            }
        }
        float boxLeft = left + (facingLeft ? PixelguyFigure.WIDTH - 1 - last : first) * cell, boxTop = top + figure.top() * cell;
        PixelRuns.fill(painter, colors, columns, rows, boxLeft, boxTop, cell);
        surface.place(colors, columns, rows, boxLeft, boxTop, cell);
    }
}
