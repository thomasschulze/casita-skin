// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The skateboard's parts as they look at one turn about its long axis, from the side and {@link #CAMERA_DEGREES} above.
 * Looking down on the board is the same as the board turned that much toward the viewer, so one projection serves every
 * turn: a point {@code up} from the middle of the deck and {@code across} away from the viewer shows {@code up * cos -
 * across * sin} above it. Nothing changes over from one view to another on the way round, so a kickflip never jumps. The
 * shapes are in house widths, {@link #DRAWN} times as large, around the middle of the deck. Immutable.
 */
final class BoardView {
    /** How far above the board the viewer looks from. */
    static final float CAMERA_DEGREES = 18;
    /** The outlines are made this many times larger than house widths: about their size on the screen, as Android 7 smears a path it enlarges. */
    static final float DRAWN = 400;

    /** The deck: half its length, where its nose and tail start to curve up and how far they do, its thickness and its width. */
    static final float HALF_LENGTH = 0.58f, KICK_FROM = 0.4f, KICK = 0.06f, THICKNESS = 0.033f, WIDTH = 0.18f;
    /** The deck's edges: half way down the kick its sides start to round off into the nose. */
    private static final float ROUND_FROM = HALF_LENGTH - WIDTH / 2;
    /** Where along one half of the deck the points of its outline lie, from the middle out: along the flat, the kick, round the nose. */
    private static final float[] ALONG = {0.3f, 0.4f, 0.46f, ROUND_FROM + 0.02f, ROUND_FROM + 0.05f, ROUND_FROM + 0.075f, HALF_LENGTH - 0.003f, HALF_LENGTH};
    /** The plies' edges, from the bottom of the deck up. */
    private static final float BOTTOM = -THICKNESS / 2, LOW = -THICKNESS / 6, HIGH = THICKNESS / 6, TOP = THICKNESS / 2;

    /** The cosine and sine of the turn as the viewer sees it: at a cosine of 0 the deck stands on its edge, below a sine of 0 its top shows. */
    final float cos, sin;
    /** The whole deck, then without its farthest ply, then its nearest ply alone, then the side that shows: each drawn over the one before. */
    final Outline deck, plies, ply, face;
    /** A truck's plate, its hanger and its axle, and a wheel around its own middle, its rim as wide as it shows. */
    final Outline plate, hanger, axle, wheel;

    /** The board turned {@code degrees} about its long axis, 0 on its wheels. */
    BoardView(int degrees) {
        double turn = Math.toRadians(degrees - CAMERA_DEGREES);
        cos = (float) Math.cos(turn);
        sin = (float) Math.sin(turn);
        boolean top = showsTop();
        deck = slab(BOTTOM, TOP);
        plies = top ? slab(LOW, TOP) : slab(BOTTOM, HIGH);
        ply = top ? slab(HIGH, TOP) : slab(BOTTOM, LOW);
        face = top ? slab(TOP, TOP) : slab(BOTTOM, BOTTOM);
        float under = BOTTOM - SkateboardRenderer.PLATE, drop = SkateboardRenderer.AXLE;
        plate = around(0.012f, box(0.062f, 0.034f, under, BOTTOM));
        hanger = around(0.014f, box(0.036f, 0.026f, under, under), box(0.014f, SkateboardRenderer.WHEEL_SPREAD - 0.004f, drop - 0.013f, drop + 0.009f));
        axle = around(0.006f, box(0.0075f, SkateboardRenderer.WHEEL_SPREAD + SkateboardRenderer.WHEEL_WIDTH / 2 + 0.006f, drop - 0.0075f, drop + 0.0075f));
        wheel = wheel();
    }

    /** Whether the deck's top faces the viewer, and not its bottom. */
    boolean showsTop() { return sin < 0; }

    /** How far below the middle of the deck a point lies on the screen, {@code up} from it and {@code across} away from the viewer, drawn. */
    float down(float up, float across) { return -(up * cos - across * sin) * DRAWN; }

    /** The part of the deck between two heights in it, as it shows: its outline swept from one to the other. */
    private Outline slab(float from, float to) {
        int half = ALONG.length;
        float[] points = new float[8 * half];
        float above = Math.max(from * cos, to * cos), below = Math.min(from * cos, to * cos);
        for (int i = 0; i < 2 * half; i++) {
            float x = i < half ? -ALONG[half - 1 - i] : ALONG[i - half];
            float kick = Math.max(0, (Math.abs(x) - KICK_FROM) / (HALF_LENGTH - KICK_FROM)), round = Math.max(0, (Math.abs(x) - ROUND_FROM) / (HALF_LENGTH - ROUND_FROM));
            float middle = KICK * kick * kick * cos, reach = WIDTH / 2 * (float) Math.sqrt(Math.max(0, 1 - round * round)) * Math.abs(sin);
            set(points, i, x, -(middle + above + reach));
            set(points, 4 * half - 1 - i, x, -(middle + below - reach));
        }
        return smooth(points);
    }

    /** A wheel, a short cylinder across the board, its rim swept from its far side to its near one. */
    private Outline wheel() {
        int count = 14;
        float[] points = new float[2 * count];
        float half = SkateboardRenderer.WHEEL_WIDTH / 2 * Math.abs(sin), radius = SkateboardRenderer.WHEEL_RADIUS / (float) Math.cos(Math.PI / count);
        for (int i = 0; i < count; i++) {
            double angle = 2 * Math.PI * (i + 0.5) / count;
            float y = radius * (float) Math.sin(angle) * Math.abs(cos);
            set(points, i, radius * (float) Math.cos(angle), i < count / 2 ? y + half : y - half);
        }
        return smooth(points);
    }

    /** Where the corners of a box show, as x, y pairs: {@code halfAlong} to either side, {@code halfAcross} nearer and farther, between two heights. */
    private float[] box(float halfAlong, float halfAcross, float from, float to) {
        float above = Math.max(from * cos, to * cos) + halfAcross * Math.abs(sin), below = Math.min(from * cos, to * cos) - halfAcross * Math.abs(sin);
        return new float[] {-halfAlong, -above, halfAlong, -above, halfAlong, -below, -halfAlong, -below};
    }

    private static void set(float[] points, int i, float x, float y) {
        points[2 * i] = x * DRAWN;
        points[2 * i + 1] = y * DRAWN;
    }

    /** A curve along the polygon through {@code points}: each corner cut as far as it goes. */
    private static Outline smooth(float[] points) {
        float[] cuts = new float[points.length / 2];
        Arrays.fill(cuts, Float.MAX_VALUE);
        return Outline.roundedPolygon(points, cuts);
    }

    /** The tightest shape around {@code boxes}, its corners rounded from {@code cut} away. */
    private static Outline around(float cut, float[]... boxes) {
        List<float[]> corners = new ArrayList<>();
        for (float[] box : boxes) for (int i = 0; i < box.length; i += 2) corners.add(new float[] {box[i], box[i + 1]});
        float[] first = corners.get(0);
        for (float[] corner : corners) if (corner[0] < first[0] || corner[0] == first[0] && corner[1] < first[1]) first = corner;
        List<float[]> hull = new ArrayList<>();
        // Walks round them clockwise on the screen, each time to the corner that leaves all others on one side.
        for (float[] at = first; hull.size() <= corners.size(); ) {
            hull.add(at);
            float[] next = null;
            for (float[] corner : corners) {
                if (distance(at, corner) < 1e-5f) continue;
                float side = next == null ? 1 : (next[1] - at[1]) * (corner[0] - at[0]) - (next[0] - at[0]) * (corner[1] - at[1]);
                if (side > 1e-9f || side > -1e-9f && distance(at, corner) > distance(at, next)) next = corner;
            }
            at = next;
            if (distance(at, first) < 1e-5f) break;
        }
        float[] points = new float[2 * hull.size()], cuts = new float[hull.size()];
        for (int i = 0; i < cuts.length; i++) set(points, i, hull.get(i)[0], hull.get(i)[1]);
        Arrays.fill(cuts, cut * DRAWN);
        return Outline.roundedPolygon(points, cuts);
    }

    private static float distance(float[] a, float[] b) { return (float) Math.hypot(a[0] - b[0], a[1] - b[1]); }
}
