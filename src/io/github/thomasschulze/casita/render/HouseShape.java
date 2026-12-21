// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;
import java.util.Map;

/**
 * The house's outline in a pose: its roof's tip where the roof drag puts it (see {@link Pose#roofDragX()}), its walls
 * bowed by a squash (see {@link WallBulge}) and its body bent along its spine (see {@link Pose#bend()}, {@link
 * Pose#counterBend()}, {@link BentAxis}). Each moves in small steps up to its cap, about 1.5 px on a large screen for the tip, so a motion meets the
 * same shapes again and each is made once: Android's path cache, which works on whole outlines, and the shading's ends
 * keep working. Without drag, bend or bow it is the resting {@link CasitaGeometry#HOUSE} itself, always kept; of the
 * others the last {@link #KEPT} drawn are kept, so a kiosk that shows the house for weeks does not gather them without
 * end. Immutable; {@link #of} is for the main thread only.
 */
final class HouseShape {
    /** How far apart the tip's places are, in house widths. */
    static final float STEP = 0.0025f;
    /** The most steps the tip moves either way: the roof drag's cap. */
    static final int MAX_STEPS = Math.round(Pose.MAX_ROOF_DRAG / STEP);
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
     * screensaver's acts, which bend, drag and bow at once, meet most of their shapes again.
     */
    static final int KEPT = 1024;
    private static final int DRAG_SIDE = 2 * MAX_STEPS + 1, BEND_SIDE = 2 * MAX_BEND_STEPS + 1,
            COUNTER_BEND_SIDE = 2 * MAX_COUNTER_BEND_STEPS + 1;
    private static final Map<Integer, HouseShape> SHAPES = new KeptMap<Integer, HouseShape>(KEPT);
    /** The resting house's area, which a bowed house keeps. */
    private static final float REST_AREA = CasitaGeometry.area(CasitaGeometry.HOUSE);
    /** For each step of bow, {@link #heightScale()}, found the first time it is needed; 0 until then. */
    private static final float[] HEIGHT_SCALES = new float[MAX_BOW_STEPS + 1];
    /** The shape drawn last, as most frames draw the same shape as the one before. */
    private static HouseShape last;
    /** The resting house. */
    static final HouseShape REST = new HouseShape(key(0, 0, 0, 0, 0), 0, 0, 0, 0, 1, BentAxis.STRAIGHT, CasitaGeometry.HOUSE,
            CasitaGeometry.HOUSE_POINTS);

    private final int key;
    private final float tipX, tipY, dragX, dragY, heightScale;
    private final BentAxis axis;
    private final Outline outline;
    private float[] points;

    private HouseShape(int key, float tipX, float tipY, float dragX, float dragY, float heightScale, BentAxis axis, Outline outline,
            float[] points) {
        this.key = key;
        this.tipX = tipX;
        this.tipY = tipY;
        this.dragX = dragX;
        this.dragY = dragY;
        this.heightScale = heightScale;
        this.axis = axis;
        this.outline = outline;
        this.points = points;
    }

    /**
     * The house's shape in {@code pose}, each part on its nearest step. Drawn mirrored, as the spin shows its other
     * side, the body bends the other way in its own frame, so on screen it bends as the pose says.
     */
    static HouseShape of(Pose pose) {
        int side = pose.turnWidth() < 0 ? -1 : 1;
        int dragX = steps(pose.roofDragX(), STEP, MAX_STEPS), dragY = steps(pose.roofDragY(), STEP, MAX_STEPS);
        int bends = steps(side * pose.bend(), BEND_STEP, MAX_BEND_STEPS), bows = steps(WallBulge.of(pose), BOW_STEP, MAX_BOW_STEPS);
        int counterBends = steps(side * pose.counterBend(), COUNTER_BEND_STEP, MAX_COUNTER_BEND_STEPS);
        if (dragX == 0 && dragY == 0 && bends == 0 && counterBends == 0 && bows == 0) return REST;
        int key = key(dragX, dragY, bends, counterBends, bows);
        if (last != null && last.key == key) return last;
        HouseShape shape = SHAPES.get(key);
        if (shape == null) {
            shape = make(key, dragX * STEP, dragY * STEP, bends * BEND_STEP, counterBends * COUNTER_BEND_STEP, bows);
            SHAPES.put(key, shape);
        }
        last = shape;
        return shape;
    }

    /** The outline, to fill. */
    Outline outline() { return outline; }
    /** Points along the outline, as {@link CasitaGeometry#HOUSE_POINTS} are along the resting one. Do not change them. */
    float[] points() {
        if (points == null) points = CasitaGeometry.points(outline);
        return points;
    }
    /** How far the roof's tip has moved from its resting place, dragged and bent, in house widths: to the right and down. */
    float tipX() { return tipX; }
    float tipY() { return tipY; }
    /** How far the roof drag alone moves the bent tip, in house widths: to the right and down. */
    float dragX() { return dragX; }
    float dragY() { return dragY; }
    /** How the body bends: where its points go. */
    BentAxis axis() { return axis; }
    /** How much lower the house is drawn than the pose says, so the walls' bow costs no area: 1 with straight walls. */
    float heightScale() { return heightScale; }
    private static int steps(float value, float step, int max) {
        return Math.max(-max, Math.min(max, Math.round(value / step)));
    }

    private static int key(int dragX, int dragY, int bends, int counterBends, int bows) {
        int curve = (bows * COUNTER_BEND_SIDE + counterBends + MAX_COUNTER_BEND_STEPS) * BEND_SIDE + bends + MAX_BEND_STEPS;
        return (curve * DRAG_SIDE + dragY + MAX_STEPS) * DRAG_SIDE + dragX + MAX_STEPS;
    }

    private static HouseShape make(int key, float dragX, float dragY, float bend, float counterBend, int bows) {
        BentAxis axis = bend == 0 && counterBend == 0 ? BentAxis.STRAIGHT : new BentAxis(bend, counterBend);
        float tipY = CasitaGeometry.ROOF_TIP_Y + dragY;
        Outline flat = CasitaGeometry.house(dragX, dragY, bows * BOW_STEP);
        Outline outline = axis.straight() ? flat : flat.mapped(axis);
        float x = axis.x(dragX, tipY), y = axis.y(dragX, tipY), rest = CasitaGeometry.ROOF_TIP_Y;
        return new HouseShape(key, x, y - rest, x - axis.x(0, rest), y - axis.y(0, rest), heightScale(bows), axis, outline, null);
    }

    /** How much lower a house with walls bowed by {@code bows} steps is drawn to keep its area. */
    private static float heightScale(int bows) {
        if (bows == 0) return 1;
        if (HEIGHT_SCALES[bows] == 0) HEIGHT_SCALES[bows] = REST_AREA / CasitaGeometry.area(CasitaGeometry.house(0, 0, bows * BOW_STEP));
        return HEIGHT_SCALES[bows];
    }
}
