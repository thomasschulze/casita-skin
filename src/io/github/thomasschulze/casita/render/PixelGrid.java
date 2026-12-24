// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.Arrays;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * A grid of square cells that drawing is sampled into, for pixel Casita and the disguise: whatever covers a cell's middle colors
 * the whole cell, translucent paint blending over what is there. It moves, turns and scales as any canvas does. A
 * sprite has no blends, so each is drawn in the color half way along it, a glow as a disc of half its reach; and what
 * is thinner than a cell is drawn a cell thick, so no line of the face breaks up or vanishes. A disc, an oval, a wedge
 * or a ring lands with its middle on the nearest corner of a cell, so it comes out even, as a pixel artist draws one,
 * two alike come out alike and it moves a whole pixel at a time. Reused from frame to frame
 * on the main thread, as the drawing's other buffers are.
 */
final class PixelGrid implements Painter {
    /** The four sides of a cell, as row and column steps. */
    static final int[][] SIDES = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};
    /** How far a run of a sprite's cells reaches under the cells next to it, as a share of a cell, so no seam shows between them. */
    static final float RUN_OVERLAP = 0.25f;

    /** A shape in the canvas's own lengths: whether it covers a point. */
    private interface Cover { boolean covers(float x, float y); }

    /**
     * The polygon through some points, with its box. Its height is cut into {@link #BANDS}, each knowing the edges that
     * reach into it, so a point is held against a few edges rather than all; the others cannot cross its row.
     */
    private static final class Polygon implements Cover {
        private static final int BANDS = 32;
        final float left, top, right, bottom;
        private final float[] points;
        /** For each band, the edges that reach into it, each by the point it ends at. */
        private final int[][] edges = new int[BANDS][];

        Polygon(float[] points) {
            this.points = points;
            float l = Float.MAX_VALUE, t = Float.MAX_VALUE, r = -Float.MAX_VALUE, b = -Float.MAX_VALUE;
            for (int i = 0; i < points.length; i += 2) {
                l = Math.min(l, points[i]);
                r = Math.max(r, points[i]);
                t = Math.min(t, points[i + 1]);
                b = Math.max(b, points[i + 1]);
            }
            left = l;
            top = t;
            right = r;
            bottom = b;
            int[] reaching = new int[points.length / 2];
            for (int band = 0; band < BANDS; band++) {
                int count = 0;
                for (int i = 0; i < reaching.length; i++) {
                    int from = band(points[2 * before(i) + 1]), to = band(points[2 * i + 1]);
                    if (Math.min(from, to) <= band && band <= Math.max(from, to)) reaching[count++] = i;
                }
                edges[band] = Arrays.copyOf(reaching, count);
            }
        }

        private int before(int i) { return (i == 0 ? points.length / 2 : i) - 1; }

        private int band(float y) { return Math.max(0, Math.min(BANDS - 1, (int) ((y - top) / (bottom - top) * BANDS))); }

        @Override public boolean covers(float x, float y) {
            boolean in = false;
            for (int i : edges[band(y)]) if (crosses(points, before(i), i, x, y)) in = !in;
            return in;
        }
    }

    private int columns, rows;
    private float left, top, cell;
    private int[] colors = new int[0];
    /** The canvas's move, turn and scale: a point x, y lands on the grid at a x + c y + e, b x + d y + f. */
    private float a, b, c, d, e, f;
    private float[] saved = new float[6 * 4];
    private int depth;
    /** Each outline as a polygon, kept as a sprite samples the same outlines on every frame. */
    private final Map<Outline, Polygon> flattened = new WeakHashMap<>();
    /** How far the round shape being drawn moves to land on the nearest corner of a cell, in the canvas's lengths. */
    private float snapX, snapY;

    /** Empties the grid and makes it {@code columns} by {@code rows} cells {@code cell} wide, its first at {@code left}, {@code top}. */
    void reset(int columns, int rows, float left, float top, float cell) {
        this.columns = columns;
        this.rows = rows;
        this.left = left;
        this.top = top;
        this.cell = cell;
        if (colors.length < columns * rows) colors = new int[columns * rows];
        Arrays.fill(colors, 0, columns * rows, 0);
        a = d = 1;
        b = c = e = f = 0;
        depth = 0;
    }

    float middleX(int column) { return left + (column + 0.5f) * cell; }
    float middleY(int row) { return top + (row + 0.5f) * cell; }
    /** The color drawn into a cell, 0 if nothing covers it. */
    int color(int column, int row) { return colors[row * columns + column]; }

    @Override public void save() {
        if (saved.length < 6 * (depth + 1)) saved = Arrays.copyOf(saved, 2 * saved.length);
        int at = 6 * depth++;
        saved[at] = a;
        saved[at + 1] = b;
        saved[at + 2] = c;
        saved[at + 3] = d;
        saved[at + 4] = e;
        saved[at + 5] = f;
    }

    @Override public void restore() {
        int at = 6 * --depth;
        a = saved[at];
        b = saved[at + 1];
        c = saved[at + 2];
        d = saved[at + 3];
        e = saved[at + 4];
        f = saved[at + 5];
    }

    @Override public void translate(float dx, float dy) {
        e += a * dx + c * dy;
        f += b * dx + d * dy;
    }

    @Override public void rotate(float degrees) {
        double radians = Math.toRadians(degrees);
        float cos = (float) Math.cos(radians), sin = (float) Math.sin(radians);
        float na = a * cos + c * sin, nb = b * cos + d * sin;
        c = c * cos - a * sin;
        d = d * cos - b * sin;
        a = na;
        b = nb;
    }

    @Override public void scale(float sx, float sy) {
        a *= sx;
        b *= sx;
        c *= sy;
        d *= sy;
    }

    @Override public void fillOutline(Outline outline, int argb) {
        Polygon polygon = flattened.get(outline);
        if (polygon == null) {
            polygon = new Polygon(outline.points(8, Float.MAX_VALUE));
            flattened.put(outline, polygon);
        }
        paint(polygon.left, polygon.top, polygon.right, polygon.bottom, argb, polygon);
    }

    @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, int fromArgb, float toX, float toY, int toArgb) {
        fillOutline(outline, Colors.mix(fromArgb, toArgb, 0.5f));
    }

    @Override public void fillOutlineGradient(Outline outline, float fromX, float fromY, float toX, float toY, int[] argbs, float[] shares) {
        fillOutline(outline, halfWay(argbs, shares));
    }

    @Override public void fillShapes(float[] points, int corners, int count, boolean soft, int argb) {
        for (int shape = 0; shape < count; shape++) {
            Polygon polygon = new Polygon(Arrays.copyOfRange(points, 2 * corners * shape, 2 * corners * (shape + 1)));
            paint(polygon.left, polygon.top, polygon.right, polygon.bottom, argb, polygon);
        }
    }

    @Override public void fillCircle(float cx, float cy, float radius, int argb) {
        fillOval(cx - radius, cy - radius, cx + radius, cy + radius, argb);
    }

    @Override public void fillOval(float left, float top, float right, float bottom, int argb) { fillArc(left, top, right, bottom, 0, 360, argb); }

    @Override public void fillRoundRect(float left, float top, float right, float bottom, float radius, int argb) {
        float cx = (left + right) / 2, cy = (top + bottom) / 2;
        float halfWidth = Math.max((right - left) / 2, leastHalf()), halfHeight = Math.max((bottom - top) / 2, leastHalf());
        float round = Math.min(radius, Math.min(halfWidth, halfHeight));
        float innerX = halfWidth - round, innerY = halfHeight - round;
        paint(cx - halfWidth, cy - halfHeight, cx + halfWidth, cy + halfHeight, argb, (x, y) -> {
            float dx = Math.max(0, Math.abs(x - cx) - innerX), dy = Math.max(0, Math.abs(y - cy) - innerY);
            return dx * dx + dy * dy <= round * round;
        });
    }

    @Override public void fillArc(float left, float top, float right, float bottom, float startDegrees, float sweepDegrees, int argb) {
        snap((left + right) / 2, (top + bottom) / 2);
        float cx = (left + right) / 2 + snapX, cy = (top + bottom) / 2 + snapY;
        float rx = Math.max((right - left) / 2, leastHalf()), ry = Math.max((bottom - top) / 2, leastHalf());
        paint(cx - rx, cy - ry, cx + rx, cy + ry, argb, (x, y) -> {
            float nx = (x - cx) / rx, ny = (y - cy) / ry;
            return nx * nx + ny * ny <= 1 && within(nx, ny, startDegrees, sweepDegrees);
        });
    }

    @Override public void strokeArc(float left, float top, float right, float bottom, float startDegrees, float sweepDegrees, float width, int argb) {
        snap((left + right) / 2, (top + bottom) / 2);
        float cx = (left + right) / 2 + snapX, cy = (top + bottom) / 2 + snapY, rx = (right - left) / 2, ry = (bottom - top) / 2;
        float half = Math.max(width / 2, leastHalf()), mean = (rx + ry) / 2;
        double start = Math.toRadians(startDegrees), end = Math.toRadians(startDegrees + sweepDegrees);
        float startX = cx + rx * (float) Math.cos(start), startY = cy + ry * (float) Math.sin(start);
        float endX = cx + rx * (float) Math.cos(end), endY = cy + ry * (float) Math.sin(end);
        paint(cx - rx - half, cy - ry - half, cx + rx + half, cy + ry + half, argb, (x, y) -> {
            float nx = (x - cx) / rx, ny = (y - cy) / ry;
            if (Math.abs((float) Math.hypot(nx, ny) - 1) * mean <= half && within(nx, ny, startDegrees, sweepDegrees)) return true;
            // Round caps, where the arc ends.
            return Math.abs(sweepDegrees) < 360 && (square(x - startX) + square(y - startY) <= half * half || square(x - endX) + square(y - endY) <= half * half);
        });
    }

    @Override public void strokeLine(float x1, float y1, float x2, float y2, float width, int argb) {
        float half = Math.max(width / 2, leastHalf()), dx = x2 - x1, dy = y2 - y1, length2 = dx * dx + dy * dy;
        paint(Math.min(x1, x2) - half, Math.min(y1, y2) - half, Math.max(x1, x2) + half, Math.max(y1, y2) + half, argb, (x, y) -> {
            float along = length2 > 0 ? Math.max(0, Math.min(1, ((x - x1) * dx + (y - y1) * dy) / length2)) : 0;
            return square(x - x1 - along * dx) + square(y - y1 - along * dy) <= half * half;
        });
    }

    @Override public void fillVerticalGradient(float left, float top, float right, float bottom, int[] argbs, float[] shares) {
        fillRoundRect(left, top, right, bottom, 0, halfWay(argbs, shares));
    }

    @Override public void fillGlow(float cx, float cy, float radius, int argb) { fillCircle(cx, cy, radius / 2, argb); }

    @Override public void fillBall(float cx, float cy, float radius, float lightX, float lightY, int litArgb, int shadeArgb) {
        fillCircle(cx, cy, radius, Colors.mix(litArgb, shadeArgb, 0.5f));
    }

    /** Finds how far the point {@code x}, {@code y} moves to land on the nearest corner of a cell: {@link #snapX}, {@link #snapY}. */
    private void snap(float x, float y) {
        float det = a * d - b * c;
        float gx = a * x + c * y + e, gy = b * x + d * y + f;
        float dx = left + Math.round((gx - left) / cell) * cell - gx, dy = top + Math.round((gy - top) / cell) * cell - gy;
        snapX = det != 0 ? (d * dx - c * dy) / det : 0;
        snapY = det != 0 ? (a * dy - b * dx) / det : 0;
    }

    /** Half a cell in the canvas's own lengths: half the thickness every shape keeps at least. */
    private float leastHalf() {
        float scale = (float) Math.sqrt(Math.abs(a * d - b * c));
        return scale > 0 ? 0.5f * cell / scale : 0;
    }

    /** Blends {@code argb} over every cell whose middle {@code cover}, which lies within the box given in the canvas's lengths, covers. */
    private void paint(float l, float t, float r, float bottom, int argb, Cover cover) {
        float det = a * d - b * c;
        if (argb >>> 24 == 0 || det == 0) return;
        float minX = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, minY = Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (int corner = 0; corner < 4; corner++) {
            float x = corner % 2 == 0 ? l : r, y = corner < 2 ? t : bottom;
            float gx = a * x + c * y + e, gy = b * x + d * y + f;
            minX = Math.min(minX, gx);
            maxX = Math.max(maxX, gx);
            minY = Math.min(minY, gy);
            maxY = Math.max(maxY, gy);
        }
        int fromColumn = Math.max(0, (int) Math.ceil((minX - left) / cell - 0.5f)), toColumn = Math.min(columns - 1, (int) Math.floor((maxX - left) / cell - 0.5f));
        int fromRow = Math.max(0, (int) Math.ceil((minY - top) / cell - 0.5f)), toRow = Math.min(rows - 1, (int) Math.floor((maxY - top) / cell - 0.5f));
        for (int row = fromRow; row <= toRow; row++) {
            float gy = middleY(row) - f;
            for (int column = fromColumn; column <= toColumn; column++) {
                float gx = middleX(column) - e;
                if (cover.covers((d * gx - c * gy) / det, (a * gy - b * gx) / det)) {
                    int at = row * columns + column;
                    colors[at] = Colors.over(colors[at], argb);
                }
            }
        }
    }

    /** Whether the point at {@code nx}, {@code ny} from an oval's middle, in its radii, lies within the sweep, as Android measures arcs. */
    private static boolean within(float nx, float ny, float startDegrees, float sweepDegrees) {
        if (Math.abs(sweepDegrees) >= 360) return true;
        float start = sweepDegrees < 0 ? startDegrees + sweepDegrees : startDegrees;
        double turned = Math.toDegrees(Math.atan2(ny, nx)) - start;
        return turned - 360 * Math.floor(turned / 360) <= Math.abs(sweepDegrees);
    }

    /** Whether {@code x}, {@code y} lies inside the polygon through {@code points}, by the even-odd rule. */
    static boolean inside(float[] points, float x, float y) {
        boolean in = false;
        for (int i = 0, n = points.length / 2, j = n - 1; i < n; j = i++) {
            if (crosses(points, j, i, x, y)) in = !in;
        }
        return in;
    }

    /** Whether the edge from point {@code j} to point {@code i} crosses the row of {@code x}, {@code y} to the right of it. */
    private static boolean crosses(float[] points, int j, int i, float x, float y) {
        float xi = points[2 * i], yi = points[2 * i + 1], xj = points[2 * j], yj = points[2 * j + 1];
        return (yi > y) != (yj > y) && x < (xj - xi) * (y - yi) / (yj - yi) + xi;
    }

    /** The color half way along a blend through {@code argbs} at {@code shares}. */
    private static int halfWay(int[] argbs, float[] shares) {
        int next = 1;
        while (next < shares.length - 1 && shares[next] < 0.5f) next++;
        float span = shares[next] - shares[next - 1];
        return Colors.mix(argbs[next - 1], argbs[next], span > 0 ? (0.5f - shares[next - 1]) / span : 1);
    }

    private static float square(float value) { return value * value; }
}
