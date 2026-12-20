// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * The house's body bent along its spine, the line from the middle of its floor up to its roof's tip: the spine curves
 * evenly, by {@code bendDegrees} at the tip, and every point of the body keeps its distance from the spine, across it.
 * The floor stays where it is, the spine keeps its length, and as the body is the same on both sides of its spine, its
 * area stays as it was however far it bends: the map stretches the side the spine curves away from exactly as much as
 * it squeezes the other. Points are in body lengths, the house's middle at 0, 0 and y down, as {@link CasitaGeometry}
 * draws it. A positive bend turns clockwise on screen, as a positive lean does. Immutable.
 */
final class BentAxis {
    /** The spine's length, from the floor up to the roof's tip. */
    static final float LENGTH = CasitaGeometry.FLOOR_Y - CasitaGeometry.ROOF_TIP_Y;
    /** The body standing straight. */
    static final BentAxis STRAIGHT = new BentAxis(0);
    private final float bendDegrees;
    /** How much the spine turns for each body length along it, in radians; 0 when straight. */
    private final float curvature;

    BentAxis(float bendDegrees) {
        this.bendDegrees = bendDegrees;
        this.curvature = (float) Math.toRadians(bendDegrees) / LENGTH;
    }

    /** Whether the body is straight, so every point stays where it is. */
    boolean straight() { return curvature == 0; }

    /** Where the body's point {@code x}, {@code y} goes as it bends: sideways. */
    float x(float x, float y) {
        if (straight()) return x;
        double turn = curvature * up(y);
        return (float) ((1 - Math.cos(turn)) / curvature + x * Math.cos(turn));
    }

    /** And down. */
    float y(float x, float y) {
        if (straight()) return y;
        double turn = curvature * up(y);
        return (float) (CasitaGeometry.FLOOR_Y - Math.sin(turn) / curvature + x * Math.sin(turn));
    }

    /** How far the body has turned at height {@code y}, in degrees, clockwise: nothing at the floor, all of the bend at the tip. */
    float turnDegrees(float y) {
        return straight() ? 0 : bendDegrees * up(y) / LENGTH;
    }

    /** How far up the spine {@code y} is, from the floor. */
    private static float up(float y) { return CasitaGeometry.FLOOR_Y - y; }
}
