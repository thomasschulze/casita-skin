// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/**
 * The house's body bent along its spine, the line from the middle of its floor up to its roof's tip: the spine turns by
 * {@code bendDegrees} up to the tip, evenly or, with a {@code counterBendDegrees}, more in its lower half and less, or
 * back, in its upper one (see {@link io.github.thomasschulze.casita.animation.Pose#counterBend()}), and every point of the body keeps its distance from the spine, across it.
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
    /** Where between a point and the floor an uneven spine is read, as shares from -1 to 1, and how much each reading counts: Gauss and Legendre's four points. */
    private static final double[] READ_AT = {-0.8611363115940526, -0.3399810435848563, 0.3399810435848563, 0.8611363115940526};
    private static final double[] READ_WEIGHT = {0.3478548451374538, 0.6521451548625461, 0.6521451548625461, 0.3478548451374538};
    private final float bendDegrees, counterBendDegrees;
    /** How much the spine turns for each body length along it on the whole, in radians. */
    private final float curvature;

    /** A body that curves evenly. */
    BentAxis(float bendDegrees) { this(bendDegrees, 0); }

    BentAxis(float bendDegrees, float counterBendDegrees) {
        this.bendDegrees = bendDegrees;
        this.counterBendDegrees = counterBendDegrees;
        this.curvature = (float) Math.toRadians(bendDegrees) / LENGTH;
    }

    /** Whether the body is straight, so every point stays where it is. */
    boolean straight() { return curvature == 0 && even(); }

    /** Whether the spine curves the same all the way up. */
    private boolean even() { return counterBendDegrees == 0; }

    /** Where the body's point {@code x}, {@code y} goes as it bends: sideways. */
    float x(float x, float y) {
        if (straight()) return x;
        if (!even()) return (float) (spine(y, true) + x * Math.cos(turn(y)));
        double turn = curvature * up(y);
        return (float) ((1 - Math.cos(turn)) / curvature + x * Math.cos(turn));
    }

    /** And down. */
    float y(float x, float y) {
        if (straight()) return y;
        if (!even()) return (float) (CasitaGeometry.FLOOR_Y - spine(y, false) + x * Math.sin(turn(y)));
        double turn = curvature * up(y);
        return (float) (CasitaGeometry.FLOOR_Y - Math.sin(turn) / curvature + x * Math.sin(turn));
    }

    /** How far the body has turned at height {@code y}, in degrees, clockwise: nothing at the floor, the bend at the tip. */
    float turnDegrees(float y) {
        if (straight()) return 0;
        float share = up(y) / LENGTH, turn = bendDegrees * up(y) / LENGTH;
        return even() ? turn : turn + counterBendDegrees * share * (1 - share);
    }

    /** How far an uneven body has turned at height {@code y}, in radians. */
    private double turn(double y) {
        double share = (CasitaGeometry.FLOOR_Y - y) / LENGTH;
        return Math.toRadians(share * (bendDegrees + counterBendDegrees * (1 - share)));
    }

    /**
     * How far an uneven spine has got at height {@code y}, to the side or up: the sum of its small steps, each the way
     * the body turns there, read at four heights, which is exact to a millionth of a house width.
     */
    private double spine(float y, boolean aside) {
        double half = up(y) / 2.0, sum = 0;
        for (int i = 0; i < READ_AT.length; i++) {
            double turn = turn(CasitaGeometry.FLOOR_Y - half * (1 + READ_AT[i]));
            sum += READ_WEIGHT[i] * (aside ? Math.sin(turn) : Math.cos(turn));
        }
        return half * sum;
    }

    /** How far up the spine {@code y} is, from the floor. */
    private static float up(float y) { return CasitaGeometry.FLOOR_Y - y; }
}
