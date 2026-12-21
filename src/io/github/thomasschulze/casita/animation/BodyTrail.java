// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The body trailing its own motion: as the house leans, bends or slides fast, its top is left behind, swings just past
 * and settles, as a soft body does. Its motion pulls two springs, a quick one that curves the upper half of the body and
 * a slower one that curves the lower half. While they are at odds, on the way back, the body stands in a slight S
 * ({@link Pose#counterBend()}). Nothing here has keyframes of its own.
 *
 * <p>Only what moves the roof's tip faster than {@link #UNFELT_SPEED} is felt, so breathing, the sways, the lean after a
 * far look, the nod and the bop to music leave the body exactly as it is, and it comes back to exactly that at rest.
 *
 * <p>It reads the finished pose, after everything else has shaped it. Keeps state between frames: ask for frames in
 * time order. The same moment twice adds the same; after a gap of more than {@link
 * CasitaAnimator#FRESH_START_AFTER_MS} it starts at rest. Not thread safe.
 */
final class BodyTrail {
    /** How loose the body is: the share of the springs' curve that shows, 0 (stiff) to 1. */
    static final float LOOSENESS = 0.5f;
    /** The tip's speed up to which the body does not trail, in house widths a second. */
    static final float UNFELT_SPEED = 0.5f;
    /** How far each spring is pulled, in degrees, for each house width a second beyond that. */
    private static final float PULL = 5;
    /** The most each spring is pulled, in degrees; while the whole figure glides aside less, so that its top stays clear of the panel. */
    private static final float MOST_PULL = 4, MOST_PULL_GLIDING = 1.35f;
    /** The springs: the upper half quick, the lower half slower, both swinging past rest once. */
    private static final float UPPER_FREQUENCY = 40, LOWER_FREQUENCY = 20, DAMPING = 0.6f;
    /** From this turning speed on, in degrees a second, the body tumbles rather than leans and trails less, and over that much more not at all. */
    private static final float TUMBLING_FROM = 200, TUMBLING_OVER = 100;
    /** Closer to rest than this, in degrees, a spring that is not pulled is at rest: less than half a drawn step. */
    private static final float AT_REST = 0.05f;
    /** The tip's height above the floor's middle, where the body leans around. */
    private static final float TIP_HEIGHT = 2 * Pose.MIDDLE_ABOVE_FLOOR;

    private final float looseness;
    private final Spring upperSpring = new Spring(UPPER_FREQUENCY, DAMPING), lowerSpring = new Spring(LOWER_FREQUENCY, DAMPING);
    /** How far each half of the body is curved, in degrees. */
    private float upper, lower;
    private long lastFrameAt = Long.MIN_VALUE;
    private float lastTilt, lastTipShift, lastOffsetX, lastOffsetY, lastShiftX, lastShiftY;

    BodyTrail() { this(LOOSENESS); }

    BodyTrail(float looseness) { this.looseness = looseness; }

    /** Forgets the motion so far: the next frame starts at rest, as after a gap. */
    void reset() { lastFrameAt = Long.MIN_VALUE; }

    /** Lets the body of {@code pose} trail its motion since the last frame, at {@code nowMillis}. */
    void apply(long nowMillis, Pose.Builder pose) { apply(nowMillis, pose, 0, 0); }

    /**
     * Lets the body of {@code pose} trail its motion since the last frame, at {@code nowMillis}, with the whole figure
     * shifted {@code shiftX} to the right and {@code shiftY} down on screen, in house widths, as while the voice skin
     * steps aside: it trails that motion as it does the pose's own offset, but less far.
     */
    void apply(long nowMillis, Pose.Builder pose, float shiftX, float shiftY) {
        if (nowMillis != lastFrameAt) advance(nowMillis, pose, shiftX, shiftY);
        pose.bend(pose.bend() + looseness * (lower + upper)).counterBend(pose.counterBend() + looseness * (lower - upper));
    }

    private void advance(long nowMillis, Pose.Builder pose, float shiftX, float shiftY) {
        boolean fresh = lastFrameAt == Long.MIN_VALUE || nowMillis < lastFrameAt
                || nowMillis - lastFrameAt > CasitaAnimator.FRESH_START_AFTER_MS;
        float tipShift = tipShift(pose.bend(), pose.counterBend());
        if (fresh) {
            upper = lower = 0;
            upperSpring.stop();
            lowerSpring.stop();
        } else {
            float gap = (nowMillis - lastFrameAt) / 1000f;
            float turning = wrapped(pose.tilt() - lastTilt) / gap;
            float moveX = (pose.offsetX() - lastOffsetX + shiftX - lastShiftX) / gap;
            float moveY = (pose.offsetY() - lastOffsetY + shiftY - lastShiftY) / gap;
            double tilt = Math.toRadians(pose.tilt());
            // How fast the tip moves across the body: with the slide, with the lean around the floor and with the bend.
            float across = moveX * (float) Math.cos(tilt) + moveY * (float) Math.sin(tilt)
                    + (float) Math.toRadians(turning) * TIP_HEIGHT * pose.drawnScaleY()
                    + (tipShift - lastTipShift) / gap * Math.abs(pose.drawnScaleX());
            boolean gliding = shiftX != lastShiftX || shiftY != lastShiftY;
            float pull = pull(across, Math.abs(turning), gliding ? MOST_PULL_GLIDING : MOST_PULL);
            upper = settled(upperSpring, upperSpring.follow(upper, pull, gap), pull, UPPER_FREQUENCY);
            lower = settled(lowerSpring, lowerSpring.follow(lower, pull, gap), pull, LOWER_FREQUENCY);
        }
        lastFrameAt = nowMillis;
        lastTilt = pose.tilt();
        lastTipShift = tipShift;
        lastOffsetX = pose.offsetX();
        lastOffsetY = pose.offsetY();
        lastShiftX = shiftX;
        lastShiftY = shiftY;
    }

    /** The curve each spring is pulled to, in degrees, while the tip moves {@code across} the body: back against the motion, up to {@code most}. */
    private static float pull(float across, float turning, float most) {
        float felt = Math.max(0, Math.abs(across) - UNFELT_SPEED) * (1 - Easing.smooth((turning - TUMBLING_FROM) / TUMBLING_OVER));
        return felt == 0 ? 0 : -Math.signum(across) * most * (float) Math.tanh(PULL * felt / most);
    }

    /** {@code value}, or exactly 0 with the spring stopped once nothing pulls it and what is left is too small to show. */
    private static float settled(Spring spring, float value, float pull, float frequency) {
        if (pull != 0 || Math.abs(value) >= AT_REST || Math.abs(spring.speed()) >= AT_REST * frequency) return value;
        spring.stop();
        return 0;
    }

    /**
     * How far a body bent {@code bendDegrees}, with {@code counterBendDegrees} low in it, carries its tip sideways, in
     * house widths: along an evenly bent spine, which keeps its length, the tip ends up (1 - cos bend) / bend of its
     * height to the side, and the counter bend adds a sixth of its own angle.
     */
    private static float tipShift(float bendDegrees, float counterBendDegrees) {
        double bend = Math.toRadians(bendDegrees), even = bend == 0 ? 0 : (1 - Math.cos(bend)) / bend;
        return (float) (TIP_HEIGHT * (even + Math.toRadians(counterBendDegrees) / 6));
    }

    /** A change of lean in degrees, taken the short way round, so a lean that wraps past a full turn does not jump. */
    private static float wrapped(float degrees) { return degrees - 360 * Math.round(degrees / 360); }
}
