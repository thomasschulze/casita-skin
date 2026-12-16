// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/** One frame of the screensaver: the house's pose and where it floats. Immutable. */
public final class NapFrame {
    private final Pose pose;
    private final float driftX;
    private final float driftY;
    private final float seconds;

    NapFrame(Pose pose, float driftX, float driftY, float seconds) {
        this.pose = pose;
        this.driftX = driftX;
        this.driftY = driftY;
        this.seconds = seconds;
    }

    public Pose pose() { return pose; }
    /** Where the house floats across the screen's free room, 0 (left) to 1 (right). */
    public float driftX() { return driftX; }
    /** Where the house floats down the screen's free room, 0 (top) to 1 (bottom). */
    public float driftY() { return driftY; }
    /** Seconds since the screensaver's animation started, for the sky's slow motion and the stars' twinkle. */
    public float seconds() { return seconds; }
}
