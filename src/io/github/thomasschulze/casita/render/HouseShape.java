// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

/**
 * The house's outline with its roof's tip where a pose's roof drag puts it (see {@link Pose#roofDragX()}). The tip
 * moves in steps of {@link #STEP} house widths, about 1.5 px on a large screen, up to {@link #MAX_STEPS} either way,
 * so there are few shapes and each is made once, the first time it is needed, and kept: Android's path cache, which
 * works on whole outlines, and the rim's crescents keep working. Without drag it is the resting {@link
 * CasitaGeometry#HOUSE} itself. Immutable; {@link #of} is for the main thread only.
 */
final class HouseShape {
    /** How far apart the tip's places are, in house widths. */
    static final float STEP = 0.0025f;
    /** The most steps the tip moves either way: the roof drag's cap. */
    static final int MAX_STEPS = Math.round(Pose.MAX_ROOF_DRAG / STEP);
    private static final int SIDE = 2 * MAX_STEPS + 1;
    /** How many shapes there can be, so a cache can keep something for each by its {@link #index()}. */
    static final int COUNT = SIDE * SIDE;
    private static final HouseShape[] SHAPES = new HouseShape[COUNT];
    /** The resting house. */
    static final HouseShape REST = shape(0, 0);

    private final int index;
    private final float tipX, tipY;
    private final Outline outline;
    private final float[] points;

    private HouseShape(int index, float tipX, float tipY, Outline outline, float[] points) {
        this.index = index;
        this.tipX = tipX;
        this.tipY = tipY;
        this.outline = outline;
        this.points = points;
    }

    /** The house's shape in {@code pose}, its tip on the nearest step. */
    static HouseShape of(Pose pose) { return shape(steps(pose.roofDragX()), steps(pose.roofDragY())); }

    /** The outline, to fill. */
    Outline outline() { return outline; }
    /** Points along the outline, as {@link CasitaGeometry#HOUSE_POINTS} are along the resting one. Do not change them. */
    float[] points() { return points; }
    /** How far the tip has moved from its resting place, in house widths: to the right and down. */
    float tipX() { return tipX; }
    float tipY() { return tipY; }
    /** A number from 0 to {@link #COUNT} - 1 that tells this shape from every other. */
    int index() { return index; }

    private static int steps(float drag) {
        return Math.max(-MAX_STEPS, Math.min(MAX_STEPS, Math.round(drag / STEP)));
    }

    private static HouseShape shape(int stepsX, int stepsY) {
        int index = (stepsY + MAX_STEPS) * SIDE + stepsX + MAX_STEPS;
        HouseShape shape = SHAPES[index];
        if (shape == null) {
            if (stepsX == 0 && stepsY == 0) {
                shape = new HouseShape(index, 0, 0, CasitaGeometry.HOUSE, CasitaGeometry.HOUSE_POINTS);
            } else {
                float tipX = stepsX * STEP, tipY = stepsY * STEP;
                Outline outline = CasitaGeometry.house(tipX, tipY);
                shape = new HouseShape(index, tipX, tipY, outline, CasitaGeometry.points(outline));
            }
            SHAPES[index] = shape;
        }
        return shape;
    }
}
