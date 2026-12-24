// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** How much the house moves from one frame to the next, for what clings to it or lies on it. Pure. */
final class HouseMotion {
    /** How many degrees of a lean or a turn move it as much as a house width. */
    private static final float DEGREES = 90;
    /** After a gap longer than this, in seconds, nothing tells how the house has moved. */
    private static final float LONGEST_STEP = 0.5f;

    private HouseMotion() {}

    /** How fast it moved from {@code from} to {@code to} within {@code step} seconds, in house widths a second, a hop, a squash, a lean and a turn together; 0 if that cannot be told. */
    static float speed(Pose from, Pose to, float step) {
        if (!(step > 0) || step > LONGEST_STEP) return 0;
        return (Math.abs(to.offsetX() - from.offsetX()) + Math.abs(to.offsetY() - from.offsetY()) + Math.abs(to.scaleY() - from.scaleY())
                + (Math.abs(to.tilt() - from.tilt()) + (float) Math.abs(Math.IEEEremainder(to.turn() - from.turn(), 360))) / DEGREES) / step;
    }
}
