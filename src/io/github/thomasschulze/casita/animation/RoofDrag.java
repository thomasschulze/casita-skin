// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The roof's tip lagging behind the house (see {@link Pose#roofDragX()}). It follows the body's motion through a
 * spring, with no keyframes of its own: it trails sideways by how fast the tip moves sideways, as the house leans,
 * bends or slides, and dips for a moment when the roof stops sharply on its way down, as the house lands or a squash ends,
 * then settles back in about 150 ms. It is never more than {@link #CAP} either way and comes back to exactly 0, 0 at
 * rest.
 *
 * <p>It reads the finished pose, after everything else has shaped it, so it sees every motion an act or a gesture
 * makes. Keeps state between frames: ask for frames in time order. The same moment twice gives the same drag; after a
 * gap of more than {@link CasitaAnimator#FRESH_START_AFTER_MS} it starts at rest. Not thread safe.
 */
final class RoofDrag {
    /** The most the tip moves either way, in house widths. */
    static final float CAP = Pose.MAX_ROOF_DRAG;
    /** How far the tip trails, in house widths, for each house width a second it moves sideways. */
    static final float LAG_SECONDS = 0.03f;
    /** How hard a sharp stop on the way down throws the tip down: its speed for each unit of speed lost. */
    static final float DIP_SHARE = 0.6f;
    /** Slowing down on the way down more gently than this, in house widths per second squared, does not dip. */
    static final float SHARP_STOP = 6f;
    /** The spring's natural frequency, in radians per second. With its damping, settled in about 150 ms. */
    static final float FREQUENCY = 40f;
    /** The spring's damping: a little below critical, so the tip swings back just past rest once. */
    static final float DAMPING = 0.6f;
    /** How far past the cap the spring may pull the tip, so a long fast move does not hold it there after the move ends. */
    private static final float TARGET_LIMIT = 2 * CAP;
    /** The tip's height above the floor's middle, where the body leans around. */
    private static final float TIP_HEIGHT = 2 * Pose.MIDDLE_ABOVE_FLOOR;
    /**
     * A pull smaller than this, in house widths, is no pull: the calm house's slow bend sway and other motions too
     * slow to show leave the roof exactly in place; its lean after a far look does not. It is a fifth of the steps the drawn tip moves in.
     */
    static final float UNSEEN_PULL = 0.0005f;
    /** Below this the tip is at rest, so the exact resting shape comes back. */
    private static final float AT_REST = 1e-4f;
    /** The longest step the spring takes at once, so it stays stable however far apart the frames are. */
    private static final float SUBSTEP_SECONDS = 1 / 240f;
    /** The spring moves at most this far between two frames; speeds are still measured over the whole gap. */
    private static final float MAX_STEP_SECONDS = 0.1f;

    private long lastFrameAt = Long.MIN_VALUE;
    private float lastTilt, lastBendShift, lastOffsetX, lastOffsetY, lastScaleY, lastDownSpeed;
    private float lastShiftX, lastShiftY;
    /** Whether the last frame's body was turned to its mirror side. */
    private boolean lastMirrored;
    /** The tip's place and speed in the body, x toward the house's right, y down. */
    private float x, xSpeed, y, ySpeed;
    private float dragX, dragY;

    /** Forgets the motion so far: the next frame starts at rest, as after a gap. */
    void reset() { lastFrameAt = Long.MIN_VALUE; }

    /** Sets the roof drag of {@code pose} at {@code nowMillis}, from how its lean and offset moved since the last frame. */
    void apply(long nowMillis, Pose.Builder pose) { apply(nowMillis, pose, 0, 0); }

    /**
     * Sets the roof drag of {@code pose} at {@code nowMillis}, with the whole figure shifted {@code shiftX} to the
     * right and {@code shiftY} down on screen, in house widths, as while the voice skin steps aside: that motion drags
     * the roof as the pose's own offset does.
     */
    void apply(long nowMillis, Pose.Builder pose, float shiftX, float shiftY) {
        if (nowMillis != lastFrameAt) advance(nowMillis, pose, shiftX, shiftY);
        pose.roofDrag(dragX, dragY);
    }

    private void advance(long nowMillis, Pose.Builder pose, float shiftX, float shiftY) {
        boolean fresh = lastFrameAt == Long.MIN_VALUE || nowMillis < lastFrameAt
                || nowMillis - lastFrameAt > CasitaAnimator.FRESH_START_AFTER_MS;
        if (fresh) {
            x = xSpeed = y = ySpeed = lastDownSpeed = 0;
        } else {
            follow(pose, shiftX - lastShiftX, shiftY - lastShiftY, (nowMillis - lastFrameAt) / 1000f);
        }
        lastFrameAt = nowMillis;
        lastTilt = pose.tilt();
        lastBendShift = bendShift(pose.bend());
        lastOffsetX = pose.offsetX();
        lastOffsetY = pose.offsetY();
        lastScaleY = pose.scaleY();
        lastMirrored = pose.turnWidth() < 0;
        lastShiftX = shiftX;
        lastShiftY = shiftY;
        dragX = capped(x);
        dragY = capped(y);
    }

    /**
     * Moves the spring on by the motion since the last frame, {@code gap} seconds ago, while the whole figure moved
     * {@code shiftedX}, {@code shiftedY} on screen.
     */
    private void follow(Pose.Builder pose, float shiftedX, float shiftedY, float gap) {
        float turn = (float) Math.toRadians(wrapped(pose.tilt() - lastTilt)) / gap;
        float bending = (bendShift(pose.bend()) - lastBendShift) / gap;
        float moveX = (pose.offsetX() - lastOffsetX + shiftedX) / gap, moveY = (pose.offsetY() - lastOffsetY + shiftedY) / gap;
        double tilt = Math.toRadians(pose.tilt());
        float cos = (float) Math.cos(tilt), sin = (float) Math.sin(tilt);
        // The tip's speed in the body: the slide along the body's own x, plus the lean swinging the tip around the floor
        // and the bend carrying it over; down, the body's fall plus the squash, which brings the roof down toward the floor;
        // a change of size is no fall, so the somersault's shrink in the air does not dip the tip as a landing does.
        float across = moveX * cos + moveY * sin + turn * TIP_HEIGHT * pose.drawnScaleY() + bending * Math.abs(pose.drawnScaleX());
        float down = -moveX * sin + moveY * cos - TIP_HEIGHT * pose.size() * (pose.scaleY() - lastScaleY) / gap;
        // Turned to its mirror side, the body's x runs the other way on screen; as it turns over, the tip stays where
        // it is on screen.
        boolean mirrored = pose.turnWidth() < 0;
        if (mirrored != lastMirrored) {
            x = -x;
            xSpeed = -xSpeed;
        }
        float target = clamp(-LAG_SECONDS * across * (mirrored ? -1 : 1), TARGET_LIMIT);
        if (Math.abs(target) < UNSEEN_PULL) target = 0;

        float lostDownSpeed = lastDownSpeed - Math.max(0, down);
        float beyondGentle = lostDownSpeed - SHARP_STOP * gap;
        if (lastDownSpeed > 0 && beyondGentle > 0) ySpeed += DIP_SHARE * beyondGentle;
        lastDownSpeed = Math.max(0, down);

        float dt = Math.min(MAX_STEP_SECONDS, gap);
        int steps = (int) Math.ceil(dt / SUBSTEP_SECONDS);
        float step = dt / steps, stiffness = FREQUENCY * FREQUENCY, friction = 2 * DAMPING * FREQUENCY;
        for (int i = 0; i < steps; i++) {
            xSpeed += (stiffness * (target - x) - friction * xSpeed) * step;
            x += xSpeed * step;
            ySpeed += (-stiffness * y - friction * ySpeed) * step;
            y += ySpeed * step;
        }
        // A hard landing throws the tip no further than a long fast lean pulls it, so it is back as soon.
        if (Math.abs(y) > TARGET_LIMIT) {
            y = clamp(y, TARGET_LIMIT);
            ySpeed = 0;
        }
        if (target == 0 && Math.abs(x) < AT_REST && Math.abs(xSpeed) < AT_REST * FREQUENCY) x = xSpeed = 0;
        if (Math.abs(y) < AT_REST && Math.abs(ySpeed) < AT_REST * FREQUENCY) y = ySpeed = 0;
    }

    /**
     * How far a body bent {@code bendDegrees} carries its tip sideways, in house widths: along the bent spine, which
     * keeps its length, the tip ends up (1 - cos bend) / bend of its height to the side.
     */
    static float bendShift(float bendDegrees) {
        double bend = Math.toRadians(bendDegrees);
        return bend == 0 ? 0 : (float) (TIP_HEIGHT * (1 - Math.cos(bend)) / bend);
    }

    /** {@code value} pressed softly into the cap: close to it for small values, never past it. */
    private static float capped(float value) {
        return value == 0 ? 0 : CAP * (float) Math.tanh(value / CAP);
    }

    private static float clamp(float value, float limit) { return Math.max(-limit, Math.min(limit, value)); }

    /** A change of lean in degrees, taken the short way round, so a lean that wraps past a full turn does not jump. */
    private static float wrapped(float degrees) {
        return degrees - 360 * Math.round(degrees / 360);
    }
}
