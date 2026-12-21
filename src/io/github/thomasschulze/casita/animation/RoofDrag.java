// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The roof's tip dipping for a moment when the roof stops sharply on its way down, as the house lands or a squash ends
 * (see {@link Pose#roofDragY()}), and settling back in about 150 ms. A spring with no keyframes of its own, driven by
 * the body's motion. It is never more than {@link #CAP} either way and comes back to exactly 0 at rest. What trails
 * sideways is the whole body (see {@link BodyTrail}).
 *
 * <p>It reads the finished pose, after everything else has shaped it, so it sees every motion an act or a gesture
 * makes. Keeps state between frames: ask for frames in time order. The same moment twice gives the same dip; after a
 * gap of more than {@link CasitaAnimator#FRESH_START_AFTER_MS} it starts at rest. Not thread safe.
 */
final class RoofDrag {
    /** The most the tip moves either way, in house widths. */
    static final float CAP = Pose.MAX_ROOF_DRAG;
    /** How hard a sharp stop on the way down throws the tip down: its speed for each unit of speed lost. */
    static final float DIP_SHARE = 0.6f;
    /** Slowing down on the way down more gently than this, in house widths per second squared, does not dip. */
    static final float SHARP_STOP = 6f;
    /** The spring's natural frequency, in radians per second. With its damping, settled in about 150 ms. */
    static final float FREQUENCY = 40f;
    /** The spring's damping: a little below critical, so the tip swings back just past rest once. */
    static final float DAMPING = 0.6f;
    /** How far past the cap a hard landing may throw the tip, so it is back soon. */
    private static final float FARTHEST = 2 * CAP;
    /** The tip's height above the floor's middle, where the body leans around. */
    private static final float TIP_HEIGHT = 2 * Pose.MIDDLE_ABOVE_FLOOR;
    /** Below this the tip is at rest, so the exact resting shape comes back. */
    private static final float AT_REST = 1e-4f;
    /** The longest step the spring takes at once, so it stays stable however far apart the frames are. */
    private static final float SUBSTEP_SECONDS = 1 / 240f;
    /** The spring moves at most this far between two frames; speeds are still measured over the whole gap. */
    private static final float MAX_STEP_SECONDS = 0.1f;

    private long lastFrameAt = Long.MIN_VALUE;
    private float lastOffsetX, lastOffsetY, lastShiftX, lastShiftY, lastScaleY, lastDownSpeed;
    /** How far down the tip is from its place in the body, and how fast it moves. */
    private float y, ySpeed;

    /** Forgets the motion so far: the next frame starts at rest, as after a gap. */
    void reset() { lastFrameAt = Long.MIN_VALUE; }

    /** Sets the roof's dip in {@code pose} at {@code nowMillis}, from how it fell and squashed since the last frame. */
    void apply(long nowMillis, Pose.Builder pose) { apply(nowMillis, pose, 0, 0); }

    /**
     * Sets the roof's dip in {@code pose} at {@code nowMillis}, with the whole figure shifted {@code shiftX} to the
     * right and {@code shiftY} down on screen, in house widths, as while the voice skin steps aside: gliding down below
     * a panel counts as falling, as the pose's own offset does.
     */
    void apply(long nowMillis, Pose.Builder pose, float shiftX, float shiftY) {
        if (nowMillis != lastFrameAt) advance(nowMillis, pose, shiftX, shiftY);
        // Pressed softly into the cap: close to the spring's place for a small dip, never past it.
        pose.roofDrag(0, y == 0 ? 0 : CAP * (float) Math.tanh(y / CAP));
    }

    private void advance(long nowMillis, Pose.Builder pose, float shiftX, float shiftY) {
        boolean fresh = lastFrameAt == Long.MIN_VALUE || nowMillis < lastFrameAt
                || nowMillis - lastFrameAt > CasitaAnimator.FRESH_START_AFTER_MS;
        if (fresh) y = ySpeed = lastDownSpeed = 0;
        else follow(pose, shiftX - lastShiftX, shiftY - lastShiftY, (nowMillis - lastFrameAt) / 1000f);
        lastFrameAt = nowMillis;
        lastOffsetX = pose.offsetX();
        lastOffsetY = pose.offsetY();
        lastShiftX = shiftX;
        lastShiftY = shiftY;
        lastScaleY = pose.scaleY();
    }

    /**
     * Moves the spring on by the motion since the last frame, {@code gap} seconds ago, while the whole figure moved
     * {@code shiftedX}, {@code shiftedY} on screen.
     */
    private void follow(Pose.Builder pose, float shiftedX, float shiftedY, float gap) {
        float movedX = pose.offsetX() - lastOffsetX + shiftedX, movedY = pose.offsetY() - lastOffsetY + shiftedY;
        double tilt = Math.toRadians(pose.tilt());
        // The roof's speed down the body: its fall plus the squash, which brings the roof down toward the floor. A
        // change of size is no fall, so the somersault's shrink in the air does not dip the tip as a landing does.
        float down = (-movedX * (float) Math.sin(tilt) + movedY * (float) Math.cos(tilt)
                - TIP_HEIGHT * pose.size() * (pose.scaleY() - lastScaleY)) / gap;
        float beyondGentle = lastDownSpeed - Math.max(0, down) - SHARP_STOP * gap;
        if (lastDownSpeed > 0 && beyondGentle > 0) ySpeed += DIP_SHARE * beyondGentle;
        lastDownSpeed = Math.max(0, down);

        float dt = Math.min(MAX_STEP_SECONDS, gap);
        int steps = (int) Math.ceil(dt / SUBSTEP_SECONDS);
        float step = dt / steps, stiffness = FREQUENCY * FREQUENCY, friction = 2 * DAMPING * FREQUENCY;
        for (int i = 0; i < steps; i++) {
            ySpeed += (-stiffness * y - friction * ySpeed) * step;
            y += ySpeed * step;
        }
        if (Math.abs(y) > FARTHEST) {
            y = Math.signum(y) * FARTHEST;
            ySpeed = 0;
        }
        if (Math.abs(y) < AT_REST && Math.abs(ySpeed) < AT_REST * FREQUENCY) y = ySpeed = 0;
    }
}
