// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Eases the continuous parts of the pose toward each new target, so a change of phase blends instead of jumping.
 * The mouth's shape and opening, which already follow the voice, and the loops pass straight through. Of the accents
 * it eases only those of the house's own phases, its sound waves, thoughts and snore: it runs before an act shapes the
 * pose, so it never sees the others, and each act fades the accents it brings in and out itself.
 *
 * <p>The parts do not all move at once: the eyes lead, the face follows, then the body, and the sleepy grey settles
 * last, so a change of phase overlaps instead of starting and arriving in one piece.
 *
 * <p>The gaze is eased only across a change of gesture ({@link #retarget()}): what lies between where the eyes looked and
 * where the new gesture has them look melts away, while the gesture's own darts pass as they are set.
 *
 * <p>The lean, the bend and the sideways offset ride a critically damped spring: they gather speed out of the old pose and slow
 * into the new one, slow in and slow out, without swinging past it. The squash and the offset up and down keep the
 * quicker body rate, as the speaking bounce and the listening pulse follow the voice through them and a spring would
 * fall behind it. See docs/adr/0002-body-blends-on-a-spring.md.
 */
final class PoseSmoother {
    /** How fast the gaze moves to a new gesture's, as a share of the way per 1/60 s: the eyes lead. */
    static final float LOOK_RATE = 0.35f;
    /** The rate of the eyes' openness and size and the mouth's width. */
    static final float FACE_RATE = 0.25f;
    /** The rate of the squash, the size, the offset up and down and the accents. */
    static final float BODY_RATE = 0.18f;
    /**
     * The stiffness of the lean's, the bend's and the sideways offset's spring, in radians a second: critically damped, it is 90 %
     * of the way to a new target in about 0.19 s, as the body rate is.
     */
    static final float LEAN_STIFFNESS = 20f;
    /** The rate of the sleepy grey, which settles last. */
    static final float SLEEPINESS_RATE = 0.10f;
    /** The pose the last frame eased to, before anything was laid over it. */
    private final Pose.Builder current = new Pose.Builder();
    private final Spring tilt = new Spring(), bend = new Spring(), offsetX = new Spring();
    /** How far the gaze still is from the gesture's own, since the last change of gesture. */
    private float awayX, awayY;
    private boolean retargeted;
    private boolean started;

    /** Forgets the current pose and its motion, so the next target is taken as it is. */
    void reset() {
        started = false;
        tilt.stop();
        bend.stop();
        offsetX.stop();
        awayX = awayY = 0;
        retargeted = false;
    }

    /** Another gesture takes over from the next frame on: the gaze eases from where it is to the new one's. */
    void retarget() { retargeted = true; }

    /**
     * Eases {@code pose}, the target the house moves toward, in place: afterwards it holds the pose eased from the
     * current one, {@code dtSeconds} later, which is kept as the new current pose. Call it before laying anything over
     * the pose, such as blinking or a hop, so they do not linger.
     */
    void follow(Pose.Builder pose, float dtSeconds) {
        if (started) {
            if (retargeted) {
                awayX = current.lookX() - pose.lookX();
                awayY = current.lookY() - pose.lookY();
            }
            float look = Easing.keep(LOOK_RATE, dtSeconds), face = Easing.keep(FACE_RATE, dtSeconds);
            float keep = Easing.keep(BODY_RATE, dtSeconds), sleepy = Easing.keep(SLEEPINESS_RATE, dtSeconds);
            awayX *= look;
            awayY *= look;
            pose.tilt(tilt.follow(current.tilt(), pose.tilt(), dtSeconds))
                    .bend(bend.follow(current.bend(), pose.bend(), dtSeconds))
                    .offset(offsetX.follow(current.offsetX(), pose.offsetX(), dtSeconds), ease(current.offsetY(), pose.offsetY(), keep))
                    .scale(ease(current.scaleX(), pose.scaleX(), keep), ease(current.scaleY(), pose.scaleY(), keep))
                    .size(ease(current.size(), pose.size(), keep))
                    .sleepiness(ease(current.sleepiness(), pose.sleepiness(), sleepy))
                    .eyeOpenness(ease(current.eyeOpenness(), pose.eyeOpenness(), face))
                    .eyeSize(ease(current.eyeSize(), pose.eyeSize(), face))
                    .look(pose.lookX() + awayX, pose.lookY() + awayY)
                    .mouthWidth(ease(current.mouthWidth(), pose.mouthWidth(), face))
                    .thoughts(eased(current.thoughts(), pose.thoughts(), keep))
                    .soundWaves(eased(current.soundWaves(), pose.soundWaves(), keep), pose.soundLevel())
                    .snore(eased(current.snore(), pose.snore(), keep));
        }
        current.set(pose);
        started = true;
        retargeted = false;
    }

    /** The target's accent, its visibility eased from the current one's; the loop passes straight through. */
    private static Accent eased(Accent from, Accent to, float keep) {
        return to.withVisibility(ease(from.visibility(), to.visibility(), keep));
    }

    private static float ease(float from, float to, float keep) {
        return Easing.approachKeeping(from, to, keep);
    }

    /** The speed of one eased value, which with its position follows a critically damped spring to the target. */
    private static final class Spring {
        private float velocity;

        void stop() { velocity = 0; }

        /**
         * Where the value is {@code dtSeconds} after {@code from}, pulled toward {@code to}: the spring's exact
         * solution, so any frame rate ends up at the same place and no step can make it swing.
         */
        float follow(float from, float to, float dtSeconds) {
            float away = from - to, push = velocity + LEAN_STIFFNESS * away;
            float decay = (float) Math.exp(-LEAN_STIFFNESS * dtSeconds);
            velocity = (velocity - LEAN_STIFFNESS * push * dtSeconds) * decay;
            return to + (away + push * dtSeconds) * decay;
        }
    }
}
