// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

/** One frame of the screensaver: what the house does, its pose and where it floats. Immutable. */
public final class NapFrame {
    private final Phase phase;
    private final Pose pose;
    private final float driftX;
    private final float driftY;
    private final float seconds;

    /**
     * A frame, as {@link NapAnimator} makes them; also for drawing a chosen moment.
     *
     * @param driftX where the house floats across the free room, 0 (left) to 1 (right)
     * @param driftY where the house floats down the free room, 0 (top) to 1 (bottom)
     * @param seconds seconds since the animation started
     */
    public NapFrame(Phase phase, Pose pose, float driftX, float driftY, float seconds) {
        if (!(driftX >= 0 && driftX <= 1 && driftY >= 0 && driftY <= 1)) {
            throw new IllegalArgumentException("Drift must be 0 to 1, was " + driftX + ", " + driftY);
        }
        this.phase = phase;
        this.pose = pose;
        this.driftX = driftX;
        this.driftY = driftY;
        this.seconds = seconds;
    }

    /** {@link Phase#SLEEPING} or {@link Phase#DOZING}. */
    public Phase phase() { return phase; }
    public Pose pose() { return pose; }
    /** Where the house floats across the screen's free room, 0 (left) to 1 (right). */
    public float driftX() { return driftX; }
    /** Where the house floats down the screen's free room, 0 (top) to 1 (bottom). */
    public float driftY() { return driftY; }
    /** Seconds since the screensaver's animation started, for the sky's slow motion and the stars' twinkle. */
    public float seconds() { return seconds; }
}
