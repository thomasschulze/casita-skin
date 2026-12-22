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
    static final float HALF_LENGTH = 0.58f, KICK_FROM = 0.4f, KICK = 0.08f, THICKNESS = 0.03f, WIDTH = 0.18f;
    /** The deck's edges: half way down the kick its sides start to round off into the nose. */
    private static final float ROUND_FROM = HALF_LENGTH - WIDTH / 2;
    /** Where along one half of the deck the points of its outline lie, from the middle out: along the flat, the kick, round the nose. */
    private static final float[] ALONG = {0.3f, 0.4f, 0.46f, ROUND_FROM + 0.02f, ROUND_FROM + 0.05f, ROUND_FROM + 0.075f, HALF_LENGTH - 0.003f, HALF_LENGTH};
    /** The deck's bottom and top. */
    static final float BOTTOM = -THICKNESS / 2, TOP = THICKNESS / 2;
    /** The maple plies the deck is pressed from, each as thick. */
    static final int PLIES = 7;

    /** The cosine and sine of the turn as the viewer sees it: at a cosine of 0 the deck stands on its edge, below a sine of 0 its top shows. */
    final float cos, sin;
    /** The whole deck, then the side that shows, drawn over it. */
    final Outline deck, face;
    /**
     * The darker plies, every other one from the second up, each a band along the deck's near edge, the side of it that
     * shows, drawn over the maple deck; the outer plies and those between are the deck's own maple.
     */
    final Outline[] darkPlies = new Outline[PLIES / 2];
    /**
     * A truck, in house widths: how thick its plate is below the deck, how far along the plate's middle lies inward from
     * the axle and how far it reaches to either side, how far in the kingpin sits, how tall its bushing is, and how far down
     * the bushing the hanger's pivot starts.
     */
    private static final float PLATE = 0.008f, PLATE_IN = 0.02f, PLATE_HALF = 0.056f, KINGPIN_IN = 0.052f, BUSHING = 0.022f, PIVOT = 0.015f;
    /**
     * A truck's parts, from the deck down, drawn with the middle of the board toward larger x: the plate screwed to the
     * deck, the urethane bushing on the kingpin below it, inward of the axle, the hanger that runs from its pivot round
     * the bushing down and out to the axle, and the axle through both wheels.
     */
    final Part plate, bushing, hanger, axle;
    /**
     * A wheel around its own middle, its rim as wide as it shows; and on its outer face, each round its middle and as flat
     * as that face shows: the face, the bearing set in it, the hex nut on the axle and the nut's top.
     */
    final Outline wheel, rim, bearing, nut, nutTop;

    /** A part's outline, drawn, and where it lies: its middle and how far it reaches from there to either side, drawn. */
    static final class Part {
        final Outline outline;
        final float x, y, halfX, halfY;

        private Part(Outline outline, float x, float y, float halfX, float halfY) {
            this.outline = outline;
            this.x = x;
            this.y = y;
            this.halfX = halfX;
            this.halfY = halfY;
        }
    }

    /** The board turned {@code degrees} about its long axis, 0 on its wheels. */
    BoardView(int degrees) {
        double turn = Math.toRadians(degrees - CAMERA_DEGREES);
        cos = (float) Math.cos(turn);
        sin = (float) Math.sin(turn);
        boolean top = showsTop();
        deck = slab(BOTTOM, TOP, false);
        face = top ? slab(TOP, TOP, false) : slab(BOTTOM, BOTTOM, false);
        float ply = THICKNESS / PLIES;
        for (int i = 0; i < darkPlies.length; i++) darkPlies[i] = slab(BOTTOM + (2 * i + 1) * ply, BOTTOM + (2 * i + 2) * ply, true);
        float drop = SkateboardRenderer.AXLE, under = BOTTOM - PLATE, spread = SkateboardRenderer.WHEEL_SPREAD;
        plate = around(0.006f, box(PLATE_IN, PLATE_HALF, 0.03f, under, BOTTOM));
        bushing = around(0.008f, box(KINGPIN_IN, 0.011f, 0.012f, under - BUSHING, under));
        hanger = around(0.008f, box(KINGPIN_IN, 0.013f, 0.016f, under - PIVOT, under - PIVOT), box(0, 0.012f, spread - 0.006f, drop - 0.011f, drop + 0.008f));
        axle = around(0.005f, box(0, 0.006f, spread + SkateboardRenderer.WHEEL_WIDTH / 2 + 0.004f, drop - 0.006f, drop + 0.006f));
        wheel = wheel();
        float r = SkateboardRenderer.WHEEL_RADIUS;
        rim = disc(r);
        bearing = disc(SkateboardRenderer.BEARING * r);
        nut = hexagon(SkateboardRenderer.NUT * r);
        nutTop = hexagon(SkateboardRenderer.NUT_TOP * r);
    }

    /** Whether the deck's top faces the viewer, and not its bottom. */
    boolean showsTop() { return sin < 0; }

    /** How far below the middle of the deck a point lies on the screen, {@code up} from it and {@code across} away from the viewer, drawn. */
    float down(float up, float across) { return -(up * cos - across * sin) * DRAWN; }

    /**
     * The part of the deck between two heights in it, as it shows: its outline swept from one to the other; or, at its
     * {@code edge}, only the band along the side nearer the viewer.
     */
    private Outline slab(float from, float to, boolean edge) {
        int half = ALONG.length;
        float[] points = new float[8 * half];
        float above = Math.max(from * cos, to * cos), below = Math.min(from * cos, to * cos);
        // The face that shows covers the slab's far side; its edge shows beyond it: below while the face lies above the rest of the deck on the screen.
        float faceAbove = showsTop() == cos > 0 ? 1 : -1;
        for (int i = 0; i < 2 * half; i++) {
            float x = i < half ? -ALONG[half - 1 - i] : ALONG[i - half];
            float kick = Math.max(0, (Math.abs(x) - KICK_FROM) / (HALF_LENGTH - KICK_FROM)), round = Math.max(0, (Math.abs(x) - ROUND_FROM) / (HALF_LENGTH - ROUND_FROM));
            float middle = KICK * kick * kick * cos, halfWidth = WIDTH / 2 * (float) Math.sqrt(Math.max(0, 1 - round * round));
            float reach = halfWidth * Math.abs(sin), near = -faceAbove * reach;
            set(points, i, x, -(middle + above + (edge ? near : reach)));
            set(points, 4 * half - 1 - i, x, -(middle + below + (edge ? near : -reach)));
        }
        return Outline.smoothPolygon(points);
    }

    /** A wheel, a short cylinder across the board, its rim swept from its far side to its near one. */
    private Outline wheel() {
        int count = 14;
        float[] points = ring(count, SkateboardRenderer.WHEEL_RADIUS / (float) Math.cos(Math.PI / count), 0.5);
        float half = SkateboardRenderer.WHEEL_WIDTH / 2 * Math.abs(sin) * DRAWN;
        for (int i = 0; i < count; i++) points[2 * i + 1] += i < count / 2 ? half : -half;
        return Outline.smoothPolygon(points);
    }

    /** A round face of {@code radius} on a wheel, as flat as the wheel's face shows. */
    private Outline disc(float radius) {
        int count = 12;
        return Outline.smoothPolygon(ring(count, radius / (float) Math.cos(Math.PI / count), 0.5));
    }

    /** A hexagon of {@code radius} to its corners on a wheel's face, a flat side up, as flat as the face shows; its corners a little rounded. */
    private Outline hexagon(float radius) {
        float[] cuts = new float[6];
        Arrays.fill(cuts, 0.12f * radius * DRAWN);
        return Outline.roundedPolygon(ring(6, radius, 0), cuts);
    }

    /**
     * {@code count} points round a wheel's middle at {@code radius}, the first {@code phase} of a step past the right, as
     * flat as the wheel's face shows, drawn.
     */
    private float[] ring(int count, float radius, double phase) {
        float[] points = new float[2 * count];
        for (int i = 0; i < count; i++) {
            double angle = 2 * Math.PI * (i + phase) / count;
            set(points, i, radius * (float) Math.cos(angle), radius * (float) Math.sin(angle) * Math.abs(cos));
        }
        return points;
    }

    /**
     * Where the corners of a box show, as x, y pairs: {@code halfAlong} to either side of {@code along}, {@code halfAcross}
     * nearer and farther, between two heights.
     */
    private float[] box(float along, float halfAlong, float halfAcross, float from, float to) {
        float above = Math.max(from * cos, to * cos) + halfAcross * Math.abs(sin), below = Math.min(from * cos, to * cos) - halfAcross * Math.abs(sin);
        return new float[] {along - halfAlong, -above, along + halfAlong, -above, along + halfAlong, -below, along - halfAlong, -below};
    }

    private static void set(float[] points, int i, float x, float y) {
        points[2 * i] = x * DRAWN;
        points[2 * i + 1] = y * DRAWN;
    }

    /** The tightest shape around {@code boxes}, its corners rounded from {@code cut} away, and where it lies. */
    private static Part around(float cut, float[]... boxes) {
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
        float left = Float.MAX_VALUE, right = -Float.MAX_VALUE, top = Float.MAX_VALUE, bottom = -Float.MAX_VALUE;
        for (int i = 0; i < cuts.length; i++) {
            set(points, i, hull.get(i)[0], hull.get(i)[1]);
            left = Math.min(left, points[2 * i]);
            right = Math.max(right, points[2 * i]);
            top = Math.min(top, points[2 * i + 1]);
            bottom = Math.max(bottom, points[2 * i + 1]);
        }
        Arrays.fill(cuts, cut * DRAWN);
        return new Part(Outline.roundedPolygon(points, cuts), (left + right) / 2, (top + bottom) / 2, (right - left) / 2, (bottom - top) / 2);
    }

    private static float distance(float[] a, float[] b) { return (float) Math.hypot(a[0] - b[0], a[1] - b[1]); }
}
