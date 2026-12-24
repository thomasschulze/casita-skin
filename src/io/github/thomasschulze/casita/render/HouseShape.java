// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;
import java.util.Map;

/**
 * The house's outline in a pose: its roof's tip as far down as it dips (see {@link Pose#roofDip()}), its walls
 * bowed by a squash (see {@link WallBulge}) and its body bent along its spine (see {@link Pose#bend()}, {@link
 * Pose#counterBend()}, {@link BentAxis}). Each moves in small steps up to its cap, about 1.5 px on a large screen for the tip, so a motion meets the
 * same shapes again and each is made once: Android's path cache, which works on whole outlines, and the shading's ends
 * keep working. Without dip, bend or bow it is the resting {@link CasitaGeometry#HOUSE} itself, always kept; of the
 * others the last {@link #KEPT} drawn are kept, so a kiosk that shows the house for weeks does not gather them without
 * end. Immutable; {@link #of} is for the main thread only.
 */
final class HouseShape {
    /** How far apart the tip's places are, in house widths. */
    static final float STEP = 0.0025f;
    /** The most steps the tip moves either way: the dip's cap. */
    static final int MAX_STEPS = Math.round(Pose.MAX_ROOF_DIP / STEP);
    /** How far apart the bends are, in degrees: about 0.002 house widths at the tip. */
    private static final float BEND_STEP = 0.25f;
    private static final int MAX_BEND_STEPS = Math.round(Pose.MAX_BEND / BEND_STEP);
    /** How far apart the counter bends are, in degrees: about 0.0015 house widths at the tip. */
    private static final float COUNTER_BEND_STEP = 0.5f;
    private static final int MAX_COUNTER_BEND_STEPS = Math.round(Pose.MAX_COUNTER_BEND / COUNTER_BEND_STEP);
    /** How far apart the walls' bows are, in house widths. */
    private static final float BOW_STEP = 0.0025f;
    private static final int MAX_BOW_STEPS = Math.round(WallBulge.MAX / BOW_STEP);
    /**
     * How many shapes besides the resting one are kept, the least recently drawn going first: enough that the
     * screensaver's acts, which bend, dip and bow at once, meet most of their shapes again.
     */
    static final int KEPT = 1024;
    private static final int DIP_SIDE = 2 * MAX_STEPS + 1, BEND_SIDE = 2 * MAX_BEND_STEPS + 1,
            COUNTER_BEND_SIDE = 2 * MAX_COUNTER_BEND_STEPS + 1;
    private static final Map<Integer, HouseShape> SHAPES = new KeptMap<Integer, HouseShape>(KEPT);
    /** The resting house's area, which a bowed house keeps. */
    private static final float REST_AREA = CasitaGeometry.area(CasitaGeometry.HOUSE);
    /** For each step of bow, {@link #heightScale()}, found the first time it is needed; 0 until then. */
    private static final float[] HEIGHT_SCALES = new float[MAX_BOW_STEPS + 1];
    /** The shape drawn last, as most frames draw the same shape as the one before. */
    private static HouseShape last;
    /** The resting house. */
    static final HouseShape REST = new HouseShape(0, 0, key(0, 0, 0, 0), 0, 0, 0, 0, 1, BentAxis.STRAIGHT, CasitaGeometry.HOUSE,
            CasitaGeometry.HOUSE_POINTS);

    /** The steps its tip has dipped and its walls have bowed. */
    private final int dips, bows;
    private final int key;
    private final float tipX, tipY, dipX, dipY, heightScale;
    private final BentAxis axis;
    private final Outline outline;
    private float[] points;

    private HouseShape(int dips, int bows, int key, float tipX, float tipY, float dipX, float dipY, float heightScale, BentAxis axis, Outline outline,
            float[] points) {
        this.dips = dips;
        this.bows = bows;
        this.key = key;
        this.tipX = tipX;
        this.tipY = tipY;
        this.dipX = dipX;
        this.dipY = dipY;
        this.heightScale = heightScale;
        this.axis = axis;
        this.outline = outline;
        this.points = points;
    }

    /**
     * The house's shape in {@code pose}, each part on its nearest step. Drawn mirrored, as the moonwalk's spin shows its other
     * side, the body bends the other way in its own frame, so on screen it bends as the pose says.
     */
    static HouseShape of(Pose pose) {
        int side = pose.turnWidth() < 0 ? -1 : 1;
        int dips = steps(pose.roofDip(), STEP, MAX_STEPS);
        int bends = steps(side * pose.bend(), BEND_STEP, MAX_BEND_STEPS), bows = steps(WallBulge.of(pose), BOW_STEP, MAX_BOW_STEPS);
        int counterBends = steps(side * pose.counterBend(), COUNTER_BEND_STEP, MAX_COUNTER_BEND_STEPS);
        if (last == null || last.key != key(dips, bends, counterBends, bows)) last = kept(dips, bends, counterBends, bows);
        return last;
    }

    /** The shape at those steps, made the first time and kept. */
    private static HouseShape kept(int dips, int bends, int counterBends, int bows) {
        if (dips == 0 && bends == 0 && counterBends == 0 && bows == 0) return REST;
        int key = key(dips, bends, counterBends, bows);
        HouseShape shape = SHAPES.get(key);
        if (shape == null) {
            shape = make(key, dips, bends, counterBends, bows);
            SHAPES.put(key, shape);
        }
        return shape;
    }

    /** This shape before it bends, its tip as far down and its walls bowed as far. */
    HouseShape straight() { return axis.straight() ? this : kept(dips, 0, 0, bows); }

    /** The outline, to fill. */
    Outline outline() { return outline; }
    /** Points along the outline, as {@link CasitaGeometry#HOUSE_POINTS} are along the resting one. Do not change them. */
    float[] points() {
        if (points == null) points = CasitaGeometry.points(outline);
        return points;
    }
    /** How far the roof's tip has moved from its resting place, dipped and bent, in house widths: to the right and down. */
    float tipX() { return tipX; }
    float tipY() { return tipY; }
    /** How far the dip alone moves the tip, in house widths: to the right and down. It runs along the bent spine, so also a little sideways. */
    float dipX() { return dipX; }
    float dipY() { return dipY; }
    /** How the body bends: where its points go. */
    BentAxis axis() { return axis; }
    /** How much lower the house is drawn than the pose says, so the walls' bow costs no area: 1 with straight walls. */
    float heightScale() { return heightScale; }
    private static int steps(float value, float step, int max) {
        return Math.max(-max, Math.min(max, Math.round(value / step)));
    }

    private static int key(int dips, int bends, int counterBends, int bows) {
        int curve = (bows * COUNTER_BEND_SIDE + counterBends + MAX_COUNTER_BEND_STEPS) * BEND_SIDE + bends + MAX_BEND_STEPS;
        return curve * DIP_SIDE + dips + MAX_STEPS;
    }

    private static HouseShape make(int key, int dips, int bends, int counterBends, int bows) {
        float dip = dips * STEP;
        BentAxis axis = bends == 0 && counterBends == 0 ? BentAxis.STRAIGHT : new BentAxis(bends * BEND_STEP, counterBends * COUNTER_BEND_STEP);
        float tipY = CasitaGeometry.ROOF_TIP_Y + dip;
        Outline flat = CasitaGeometry.house(dip, bows * BOW_STEP);
        Outline outline = axis.straight() ? flat : flat.mapped(axis);
        float x = axis.x(0, tipY), y = axis.y(0, tipY), rest = CasitaGeometry.ROOF_TIP_Y;
        return new HouseShape(dips, bows, key, x, y - rest, x - axis.x(0, rest), y - axis.y(0, rest), heightScale(bows), axis, outline, null);
    }

    /** How much lower a house with walls bowed by {@code bows} steps is drawn to keep its area. */
    private static float heightScale(int bows) {
        if (bows == 0) return 1;
        if (HEIGHT_SCALES[bows] == 0) HEIGHT_SCALES[bows] = REST_AREA / CasitaGeometry.area(CasitaGeometry.house(0, bows * BOW_STEP));
        return HEIGHT_SCALES[bows];
    }
}
