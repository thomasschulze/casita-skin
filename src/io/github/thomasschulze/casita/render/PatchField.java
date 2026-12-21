// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;

/**
 * A field of fine things far off, such as rain or snow dust: a few patches, each one outline of many specks, side by side
 * over the whole screen and sliding along together. So hundreds of specks cost a few dozen calls. Main thread only.
 */
final class PatchField {
    /** A patch's outline spans this many units, about a tablet's pixels, so a painter that makes it an image makes a sharp one. */
    private static final float UNITS = 800;

    /** Which row of the salt picks how far along its patch and how far down a speck hangs, and how large it is. */
    private static final int ALONG = 0, DOWN = 1, SCALE = 2;

    /** A patch's side as a share of the screen's shorter side. */
    private final float size;
    /** How many specks a patch holds, a speck's corners as in {@link #patch}, and from how small to how large they are drawn. */
    private final int specks;
    private final float[] shape;
    private final float smallest, largest;
    /** How far specks hang out below their patch, in patches. */
    private final float overhang;
    /** The patches take turns, so no two next to each other are alike; made on the first draw, as most weathers never need them. */
    private final Outline[] patches;
    private final Salt salts;
    private final Standpoint stands = new Standpoint();

    /**
     * A field of {@code size} with patches of {@code specks}, one for each number in a row of {@code salts}, which picks its pattern;
     * {@code shape}, {@code smallest} and {@code largest} as in {@link #patch}.
     */
    PatchField(float size, int specks, float[] shape, float smallest, float largest, Salt salts) {
        this.size = size;
        this.specks = specks;
        this.shape = shape;
        this.smallest = smallest;
        this.largest = largest;
        this.salts = salts;
        patches = new Outline[salts.count()];
        float lowest = 0;
        for (int k = 1; k < shape.length; k += 2) lowest = Math.max(lowest, shape[k]);
        overhang = largest * lowest;
    }

    /**
     * Draws the field in {@code color} after it slid {@code right} and {@code down} in all, on a canvas turned by the angle of
     * {@code cos} and {@code sin}, up to a quarter turn clockwise: the patches stand in rows on the screen and each leans with the canvas. It thins out by
     * {@code sheets} between two {@link RainSheets}, 0 for an even field.
     */
    void draw(Painter painter, Screen screen, double right, double down, float cos, float sin, float sheets, double seconds, int color) {
        float width = screen.width, height = screen.height, side = size * screen.side, unit = side / UNITS;
        // A patch leans about its top left corner, so it reaches cos to the right and sin down from there, and its specks
        // (1 + overhang) times as far down and to the left. These rows and columns hold all that may reach into the screen;
        // reachesInto leaves out those past a corner.
        int firstColumn = (int) Math.floor(-right / side - cos), lastColumn = (int) Math.floor((width - right) / side + (1 + overhang) * sin);
        int firstRow = (int) Math.floor(-down / side - sin - (1 + overhang) * cos), lastRow = (int) Math.floor((height - down) / side);
        if (patches[0] == null) {
            for (int k = 0; k < patches.length; k++) patches[k] = patch(salts, k, specks, shape, smallest, largest);
        }
        painter.save();
        painter.scale(unit, unit);
        stands.start(1, 1);
        for (int column = firstColumn; column <= lastColumn; column++) {
            int shown = Colors.fade(color, RainSheets.densityAt((column * (double) side + right + side / 2) / width, seconds, sheets));
            for (int row = firstRow; row <= lastRow; row++) {
                float x = (float) (column * (double) side + right), y = (float) (row * (double) side + down);
                if (!reachesInto(screen, x, y, side, cos, sin)) continue;
                stands.moveTo(painter, (x * cos + y * sin) / unit, (y * cos - x * sin) / unit);
                painter.fillOutline(patches[Math.floorMod(column + 2 * row, patches.length)], shown);
            }
        }
        painter.restore();
    }

    /**
     * Whether any of a patch {@code side} wide with its top left corner at {@code x}, {@code y}, leaning by {@code cos} and {@code sin},
     * may show: not if the whole screen lies beyond one of its edges, its overhang included, as it does for those that
     * lean past a corner.
     */
    private boolean reachesInto(Screen screen, float x, float y, float side, float cos, float sin) {
        float across = -x * cos - y * sin, along = x * sin - y * cos;
        float width = screen.width, height = screen.height, over = overhang * side;
        // The screen's corners, measured along the patch's own edges from its top left corner.
        return across + width * cos + height * sin > -over && across < side + over && along + height * cos > -over && along - width * sin < side + over;
    }

    /** A field of round specks, {@code specks} of about {@code radius} patches in each of its patches, whose patterns {@code salts} pick. */
    static PatchField ofDots(float size, int specks, float radius, Salt salts) { return new PatchField(size, specks, oval(radius, radius, 8), 0.5f, 1.4f, salts); }

    /** A speck's shape for {@link #PatchField}: an oval {@code wide} across and {@code tall} high around its middle, of {@code corners}. */
    static float[] oval(float wide, float tall, int corners) {
        // Around the corners and back to the first, so the way in from the thread and out again leaves no notch.
        float[] oval = new float[2 * corners + 2];
        for (int k = 0; k <= corners; k++) {
            oval[2 * k] = wide * (float) Math.cos(2 * Math.PI * k / corners);
            oval[2 * k + 1] = tall * (float) Math.sin(2 * Math.PI * k / corners);
        }
        return oval;
    }

    /**
     * A patch of {@code specks}, spread unevenly but with no large gaps. {@code shape} holds a speck's corners as x, y
     * pairs in patches, around the point it hangs on; each is drawn from {@code smallest} to {@code largest} times that.
     */
    private static Outline patch(Salt salts, int k, int specks, float[] shape, float smallest, float largest) {
        float[] xy = new float[2 * specks], scales = new float[specks];
        for (int i = 0; i < specks; i++) {
            xy[2 * i] = (i + Easing.noise(i, salts, k, ALONG)) / specks * UNITS;
            xy[2 * i + 1] = Easing.fraction(i * 0.618f + 0.35f * Easing.noise(i, salts, k, DOWN)) * UNITS;
            scales[i] = Easing.mix(smallest, largest, Easing.noise(i, salts, k, SCALE)) * UNITS;
        }
        return threaded(xy, scales, shape);
    }

    /**
     * One outline of many specks: they hang on a thread that runs past all of them and back the same way, so it has no
     * width itself. {@code shape} holds a speck's corners as x, y pairs around the point it hangs on, each scaled by its
     * {@code scales} and hung at its {@code xy}.
     */
    private static Outline threaded(float[] xy, float[] scales, float[] shape) {
        int specks = scales.length;
        float[] points = new float[specks * (6 + shape.length)];
        int at = 0;
        for (int i = 0; i < specks; i++) {
            points[at++] = xy[2 * i];
            points[at++] = xy[2 * i + 1];
        }
        for (int i = specks - 1; i >= 0; i--) {
            points[at++] = xy[2 * i];
            points[at++] = xy[2 * i + 1];
            for (int k = 0; k < shape.length; k++) points[at++] = xy[2 * i + k % 2] + scales[i] * shape[k];
            points[at++] = xy[2 * i];
            points[at++] = xy[2 * i + 1];
        }
        return Outline.roundedPolygon(points, new float[points.length / 2]);
    }
}
