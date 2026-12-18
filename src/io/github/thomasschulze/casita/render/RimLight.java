// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The thin rim of light on the side of the house's body a {@link HouseLight} comes from. Over the body it lays a
 * crescent: the stretch of the outline that faces the light, and inside it the same stretch moved straight in, by
 * more the more squarely each point faces the light, up to the rim's width. So the rim is widest where the edge faces
 * the light straight on, thins out where the edge turns away and is gone on the far side, and it never reaches past
 * the silhouette. The crescent depends only on the light's direction in the body and the house's shape, its roof
 * drag included, so one is made for each whole degree and {@link HouseShape}, the first time it is needed, and kept:
 * all of the resting house's, and the last {@link #DRAGGED_KEPT} of the dragged ones, which come and go with the
 * motion, so a kiosk that shows the house for weeks does not gather them without end. Main thread only.
 */
final class RimLight {
    /** How wide the rim is at its widest, in house widths. */
    static final float WIDTH = 0.02f;
    /**
     * How squarely an edge must face the light to carry a rim at all. The rim tapers to nothing toward it, so where it
     * ends shows no step, and an edge that barely faces the light, such as the roof's far slope under a light from the
     * top right, stays unlit.
     */
    static final float LIT_FROM = 0.15f;
    /** How many crescents of dragged shapes are kept: plenty for a few seconds of any act. */
    static final int DRAGGED_KEPT = 1024;
    /** The resting house's crescents, by degree. */
    private final Outline[] resting = new Outline[360];
    /** The dragged shapes' crescents, by shape and degree, the least recently drawn going first when there are too many. */
    private final Map<Integer, Outline> dragged = new LinkedHashMap<Integer, Outline>(2 * DRAGGED_KEPT, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<Integer, Outline> eldest) { return size() > DRAGGED_KEPT; }
    };

    /**
     * Lays the rim over the house's body, already filled in {@code shape} and entered (see {@link BodyFrame#enter}),
     * painted {@code body} and lit by {@code light} from {@code degrees} in the body (see {@link
     * SoftLight#degreesInBody}).
     */
    void lay(Painter painter, int degrees, int body, HouseLight light, HouseShape shape) {
        painter.fillOutline(crescentOutline(shape, degrees), light.rimColor(body));
    }

    private Outline crescentOutline(HouseShape shape, int degrees) {
        if (shape == HouseShape.REST) {
            if (resting[degrees] == null) resting[degrees] = Outline.polygon(crescent(degrees));
            return resting[degrees];
        }
        Integer key = shape.index() * 360 + degrees;
        Outline outline = dragged.get(key);
        if (outline == null) {
            outline = Outline.polygon(crescent(shape.points(), degrees));
            dragged.put(key, outline);
        }
        return outline;
    }

    /** The crescent on the resting house for a light from {@code degrees} in the body, as x, y pairs. */
    static float[] crescent(int degrees) { return crescent(CasitaGeometry.HOUSE_POINTS, degrees); }

    /** The crescent on the house whose outline runs through {@code outline}'s x, y pairs, for a light from {@code degrees}. */
    static float[] crescent(float[] outline, int degrees) {
        double radians = Math.toRadians(degrees);
        float dx = (float) Math.cos(radians), dy = (float) Math.sin(radians);
        int n = outline.length / 2;
        boolean[] lit = new boolean[n];
        for (int i = 0; i < n; i++) lit[i] = facing(outline, i, dx, dy) > LIT_FROM;
        int start = 0;
        while (start < n && !(lit[start] && !lit[(start + n - 1) % n])) start++;
        List<Float> arc = new ArrayList<>(), inner = new ArrayList<>();
        // The arc runs from the last point turned away before the lit stretch to the first one after it, so the
        // crescent starts and ends on the outline; the inner side moves only the lit points in.
        int i = (start + n - 1) % n;
        add(arc, outline, i);
        do {
            i = (i + 1) % n;
            add(arc, outline, i);
            if (lit[i]) {
                float[] normal = normal(outline, i);
                float depth = WIDTH * (normal[0] * dx + normal[1] * dy - LIT_FROM) / (1 - LIT_FROM);
                inner.add(outline[2 * i] - depth * normal[0]);
                inner.add(outline[2 * i + 1] - depth * normal[1]);
            }
        } while (lit[i]);
        float[] points = new float[arc.size() + inner.size()];
        int k = 0;
        for (float value : arc) points[k++] = value;
        for (int j = inner.size() - 2; j >= 0; j -= 2) {
            points[k++] = inner.get(j);
            points[k++] = inner.get(j + 1);
        }
        return points;
    }

    /** How squarely the outline faces the direction at its point {@code i}: its outward normal along {@code dx}, {@code dy}. */
    private static float facing(float[] outline, int i, float dx, float dy) {
        float[] normal = normal(outline, i);
        return normal[0] * dx + normal[1] * dy;
    }

    /** The outline's outward unit normal at its point {@code i}, from the points on either side. */
    private static float[] normal(float[] outline, int i) {
        int n = outline.length / 2, before = (i + n - 1) % n, after = (i + 1) % n;
        float tx = outline[2 * after] - outline[2 * before], ty = outline[2 * after + 1] - outline[2 * before + 1];
        float length = (float) Math.hypot(tx, ty);
        // The outline runs clockwise on screen (y down), so its outward normal is (ty, -tx).
        return new float[] {ty / length, -tx / length};
    }

    private static void add(List<Float> points, float[] outline, int i) {
        points.add(outline[2 * i]);
        points.add(outline[2 * i + 1]);
    }
}
