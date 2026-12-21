// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.Arrays;

/**
 * A comic shape: white, inked in black all round, as the sleeping house's z's, the thought bubbles and the steam are. It
 * keeps its colors in any light, so it reads on the light and dark backdrops, a white card and the night sky. Its white
 * and its ink are one outline each, made once at about their size on the screen, so a fading shape shows no seams. The
 * ink lies under the white, so where both fade together the black shows through and the shape greys as it goes; what
 * should go pale instead starts fading its ink ahead of its white. Immutable.
 */
final class InkedShape {
    /** How many points each bump of a cloud is traced through, from the notch before it. */
    private static final int BUMP_POINTS = 8;
    /** A cloud's outlines are made this many times larger than its units, about its size on the screen. */
    private static final float CLOUD_DRAWN = 50;
    /** How many times larger than its units the outlines are made, as the canvas keeps a path at its size. */
    private final float drawn;
    private final Outline fill, ink;

    private InkedShape(Outline fill, Outline ink, float drawn) {
        this.fill = fill;
        this.ink = ink;
        this.drawn = drawn;
    }

    /**
     * The polygon through {@code points}, x, y pairs in the shape's units, its corners cut by {@code cuts}, with ink
     * {@code inkWidth} thick all round, its corners rounded that much more. Made {@code drawn} times as large.
     */
    static InkedShape polygon(float[] points, float[] cuts, float inkWidth, float drawn) {
        float[] inkCuts = new float[cuts.length];
        for (int i = 0; i < cuts.length; i++) inkCuts[i] = cuts[i] + inkWidth;
        return new InkedShape(Outline.scaled(points, cuts, drawn), Outline.scaled(Outline.inset(points, -inkWidth), inkCuts, drawn), drawn);
    }

    /**
     * A cloud reaching 1 from its middle: a ring of {@code bumps} round bumps, two neighbours meeting in a notch
     * {@code notch} in from that. Its ink is the same bumps {@code inkWidth} larger, so it runs as thick into the notches as
     * round the bumps.
     */
    static InkedShape cloud(int bumps, float notch, float inkWidth) {
        float half = (float) Math.PI / bumps, meet = 1 - notch;
        // How far a bump's middle lies from the cloud's, so that it reaches 1 and meets its neighbour at the notch.
        float middle = (1 - meet * meet) / (2 * (1 - meet * (float) Math.cos(half)));
        return new InkedShape(ring(bumps, middle, 1 - middle, CLOUD_DRAWN), ring(bumps, middle, 1 - middle + inkWidth, CLOUD_DRAWN), CLOUD_DRAWN);
    }

    /** The outline round {@code count} circles of {@code radius} whose middles lie {@code middle} from the shape's, notch to notch. */
    private static Outline ring(int count, float middle, float radius, float drawn) {
        double half = Math.PI / count;
        // Where two neighbours meet, from the shape's middle, and how far round from straight out a bump runs to there.
        double meet = middle * Math.cos(half) + Math.sqrt(radius * radius - middle * middle * Math.sin(half) * Math.sin(half));
        double reach = Math.atan2(meet * Math.sin(half), meet * Math.cos(half) - middle);
        float[] points = new float[2 * count * BUMP_POINTS], cuts = new float[count * BUMP_POINTS];
        // The arcs run on one curve through each bump; only the notches stay sharp.
        Arrays.fill(cuts, Float.MAX_VALUE);
        for (int i = 0; i < count; i++) {
            double out = -Math.PI / 2 + 2 * half * i;
            for (int j = 0; j < BUMP_POINTS; j++) {
                double angle = out - reach + 2 * reach * j / BUMP_POINTS;
                int at = i * BUMP_POINTS + j;
                points[2 * at] = drawn * (float) (middle * Math.cos(out) + radius * Math.cos(angle));
                points[2 * at + 1] = drawn * (float) (middle * Math.sin(out) + radius * Math.sin(angle));
                if (j == 0) cuts[at] = 0;
            }
        }
        return Outline.roundedPolygon(points, cuts);
    }

    /**
     * Draws it with its middle at {@code x}, {@code y}, {@code size} times its units, turned {@code degrees} clockwise, its
     * white seen {@code seen} and its ink {@code inked}.
     */
    void draw(Painter painter, float x, float y, float size, float degrees, float seen, float inked) {
        if (seen <= 0 || size <= 0) return;
        painter.save();
        painter.translate(x, y);
        painter.rotate(degrees);
        painter.scale(size / drawn, size / drawn);
        painter.fillOutline(ink, Colors.fade(CasitaStyle.COMIC_INK, inked));
        painter.fillOutline(fill, Colors.fade(CasitaStyle.COMIC_FILL, seen));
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
