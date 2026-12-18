// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The roof's tip lagging behind the house (see {@link Pose#roofDragX()}). It follows the body's motion through a
 * spring, with no keyframes of its own: it trails sideways by how fast the tip moves sideways, as the house leans or
 * slides, and dips for a moment when the roof stops sharply on its way down, as the house lands or a squash ends,
 * then settles back in about 150 ms. It is never more than {@link #CAP} either way and comes back to exactly 0, 0 at
 * rest.
 *
 * <p>It reads the finished pose, after everything else has shaped it, so it sees every motion an act or a gesture
 * makes. Keeps state between frames: ask for frames in time order. The same moment twice gives the same drag; after a
 * gap of more than {@link CasitaAnimator#FRESH_START_AFTER_MS} it starts at rest. Not thread safe.
 */
final class RoofDrag {
    /** The most the tip moves either way, in house widths. */
    static final float CAP = 0.03f;
    /** How far the tip trails, in house widths, for each house width a second it moves sideways. */
    static final float LAG_SECONDS = 0.03f;
    /** How hard a sharp stop on the way down throws the tip down: its speed for each unit of speed lost. */
    static final float DIP_SHARE = 0.6f;
    /** Slowing down on the way down more gently than this, in house widths per second squared, does not dip. */
    static final float SHARP_STOP = 6f;
    /** The spring's natural frequency in radians per second and its damping: settled in about 150 ms. */
    static final float FREQUENCY = 40f, DAMPING = 0.6f;
    /** The tip's height above the floor's middle, where the body leans around. */
    private static final float TIP_HEIGHT = 2 * Pose.MIDDLE_ABOVE_FLOOR;
    /** Below this the tip is at rest, so the exact resting shape comes back. */
    private static final float AT_REST = 1e-4f;
    /** The longest step the spring takes at once, so it stays stable however far apart the frames are. */
    private static final float SUBSTEP_SECONDS = 1 / 240f;
    /** Longer gaps count as one such step, as in {@link CasitaAnimator}. */
    private static final float MAX_STEP_SECONDS = 0.1f;

    private long lastFrameAt = Long.MIN_VALUE;
    private float lastTilt, lastOffsetX, lastOffsetY, lastScaleY, lastDownSpeed;
    /** The tip's place and speed in the body, x toward the house's right, y down. */
    private float x, xSpeed, y, ySpeed;
    private float dragX, dragY;

    /** Sets the roof drag of {@code pose} at {@code nowMillis}, from how its lean and offset moved since the last frame. */
    void apply(long nowMillis, Pose.Builder pose) {
        if (nowMillis != lastFrameAt) advance(nowMillis, pose);
        pose.roofDrag(dragX, dragY);
    }

    private void advance(long nowMillis, Pose.Builder pose) {
        boolean fresh = lastFrameAt == Long.MIN_VALUE || nowMillis < lastFrameAt
                || nowMillis - lastFrameAt > CasitaAnimator.FRESH_START_AFTER_MS;
        if (fresh) {
            x = xSpeed = y = ySpeed = lastDownSpeed = 0;
        } else {
            float dt = Math.min(MAX_STEP_SECONDS, (nowMillis - lastFrameAt) / 1000f);
            follow(pose, dt);
        }
        lastFrameAt = nowMillis;
        lastTilt = pose.tilt();
        lastOffsetX = pose.offsetX();
        lastOffsetY = pose.offsetY();
        lastScaleY = pose.scaleY();
        dragX = capped(x);
        dragY = capped(y);
    }

    private void follow(Pose.Builder pose, float dt) {
        float turn = (float) Math.toRadians(wrapped(pose.tilt() - lastTilt)) / dt;
        float moveX = (pose.offsetX() - lastOffsetX) / dt, moveY = (pose.offsetY() - lastOffsetY) / dt;
        double tilt = Math.toRadians(pose.tilt());
        float cos = (float) Math.cos(tilt), sin = (float) Math.sin(tilt);
        // The tip's speed in the body: the slide along the body's own x, plus the lean swinging the tip around the floor;
        // down, the body's fall plus the squash, which brings the roof down toward the floor.
        float across = moveX * cos + moveY * sin + turn * TIP_HEIGHT;
        float down = -moveX * sin + moveY * cos - TIP_HEIGHT * (pose.scaleY() - lastScaleY) / dt;
        // Turned to its mirror side, the body's x runs the other way on screen.
        float side = pose.scaleX() < 0 ? -1 : 1;
        float target = -LAG_SECONDS * across * side;

        float lost = lastDownSpeed - Math.max(0, down);
        float sharp = lost - SHARP_STOP * dt;
        if (lastDownSpeed > 0 && sharp > 0) ySpeed += DIP_SHARE * sharp;
        lastDownSpeed = Math.max(0, down);

        int steps = (int) Math.ceil(dt / SUBSTEP_SECONDS);
        float h = dt / steps, stiffness = FREQUENCY * FREQUENCY, friction = 2 * DAMPING * FREQUENCY;
        for (int i = 0; i < steps; i++) {
            xSpeed += (stiffness * (target - x) - friction * xSpeed) * h;
            x += xSpeed * h;
            ySpeed += (-stiffness * y - friction * ySpeed) * h;
            y += ySpeed * h;
        }
        if (target == 0 && Math.abs(x) < AT_REST && Math.abs(xSpeed) < AT_REST * FREQUENCY) x = xSpeed = 0;
        if (Math.abs(y) < AT_REST && Math.abs(ySpeed) < AT_REST * FREQUENCY) y = ySpeed = 0;
    }

    /** {@code value} pressed softly into the cap: close to it for small values, never past it. */
    private static float capped(float value) {
        return value == 0 ? 0 : CAP * (float) Math.tanh(value / CAP);
    }

    /** A change of lean in degrees, taken the short way round, so a lean that wraps past a full turn does not jump. */
    private static float wrapped(float degrees) {
        return degrees - 360 * Math.round(degrees / 360);
    }
}
