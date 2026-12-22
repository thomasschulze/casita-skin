// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * A comic shape: white or a color of its own, inked in black all round, as the sleeping house's z's, the thought bubbles
 * and the hearts are. It
 * keeps its colors in any light, so it reads on the light and dark backdrops, a white card and the night sky. Its white
 * and its ink are one outline each, made once at about their size on the screen, so a fading shape shows no seams. The
 * ink lies under the white, so where both fade together the black shows through and the shape greys as it goes; what
 * should go pale instead starts fading its ink ahead of its white. Immutable.
 */
final class InkedShape {
    /** How many times larger than its units the outlines are made, as the canvas keeps a path at its size. */
    private final float drawn;
    private final Outline fill, ink;
    /** The color its fill is drawn in. */
    private final int color;

    private InkedShape(Outline fill, Outline ink, float drawn, int color) {
        this.fill = fill;
        this.ink = ink;
        this.drawn = drawn;
        this.color = color;
    }

    /**
     * The polygon through {@code points}, x, y pairs in the shape's units, its corners cut by {@code cuts}, with ink
     * {@code inkWidth} thick all round, its corners rounded that much more, filled in {@code color}. Made {@code drawn}
     * times as large.
     */
    static InkedShape polygon(float[] points, float[] cuts, float inkWidth, float drawn, int color) {
        float[] inkCuts = new float[cuts.length];
        for (int i = 0; i < cuts.length; i++) inkCuts[i] = cuts[i] + inkWidth;
        return new InkedShape(Outline.scaled(points, cuts, drawn), Outline.scaled(Outline.inset(points, -inkWidth), inkCuts, drawn), drawn, color);
    }

    /**
     * Draws it with its middle at {@code x}, {@code y}, {@code size} times its units, turned {@code degrees} clockwise, its
     * fill seen {@code seen} and its ink {@code inked}.
     */
    void draw(Painter painter, float x, float y, float size, float degrees, float seen, float inked) {
        if (seen <= 0 || size <= 0) return;
        painter.save();
        painter.translate(x, y);
        painter.rotate(degrees);
        painter.scale(size / drawn, size / drawn);
        painter.fillOutline(ink, Colors.fade(CasitaStyle.COMIC_INK, inked));
        painter.fillOutline(fill, Colors.fade(color, seen));
        painter.restore();
    }

    /**
     * A white disc of {@code radius} round {@code x}, {@code y} on a ring of ink {@code inkWidth} thick, its white seen
     * {@code seen} and its ink {@code inked}: plain circles need no outline.
     */
    static void drawDisc(Painter painter, float x, float y, float radius, float inkWidth, float seen, float inked) {
        if (seen <= 0 || radius <= 0) return;
        painter.fillCircle(x, y, radius + inkWidth, Colors.fade(CasitaStyle.COMIC_INK, inked));
        painter.fillCircle(x, y, radius, Colors.fade(CasitaStyle.COMIC_FILL, seen));
    }
}
