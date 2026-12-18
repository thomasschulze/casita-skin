// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Eases the continuous parts of the pose toward each new target, so a change of phase blends instead of jumping.
 * The mouth's shape and opening, which already follow the voice, and the loops pass straight through. Of the accents
 * it eases only those of the house's own phases, its sound waves, thoughts and snore: it runs before an act shapes the
 * pose, so it never sees the others, and each act fades the accents it brings in and out itself.
 *
 * <p>The parts do not all move at once: the eyes lead, the face follows, then the body, and the sleepy grey settles
 * last, so a change of phase overlaps instead of starting and arriving in one piece. The squash keeps the body's rate,
 * as the speaking bounce and the listening pulse follow the voice through it.
 */
final class PoseSmoother {
    /** How fast the gaze moves to its target, as a share of the way per 1/60 s: the eyes lead. */
    static final float LOOK_RATE = 0.35f;
    /** The rate of the eyes' openness and size and the mouth's width. */
    static final float FACE_RATE = 0.25f;
    /** The rate of the lean, the offset, the squash and the accents. */
    static final float BODY_RATE = 0.18f;
    /** The rate of the sleepy grey, which settles last. */
    static final float SLEEPINESS_RATE = 0.10f;
    /** The pose the last frame eased to, before anything was laid over it. */
    private final Pose.Builder current = new Pose.Builder();
    private boolean started;

    /** Forgets the current pose, so the next target is taken as it is. */
    void reset() { started = false; }

    /**
     * Eases {@code pose}, the target the house moves toward, in place: afterwards it holds the pose eased from the
     * current one, {@code dtSeconds} later, which is kept as the new current pose. Call it before laying anything over
     * the pose, such as blinking or a hop, so they do not linger.
     */
    void follow(Pose.Builder pose, float dtSeconds) {
        if (started) {
            float look = Easing.keep(LOOK_RATE, dtSeconds), face = Easing.keep(FACE_RATE, dtSeconds);
            float keep = Easing.keep(BODY_RATE, dtSeconds), sleepy = Easing.keep(SLEEPINESS_RATE, dtSeconds);
            pose.tilt(ease(current.tilt(), pose.tilt(), keep))
                    .offset(ease(current.offsetX(), pose.offsetX(), keep), ease(current.offsetY(), pose.offsetY(), keep))
                    .scale(ease(current.scaleX(), pose.scaleX(), keep), ease(current.scaleY(), pose.scaleY(), keep))
                    .sleepiness(ease(current.sleepiness(), pose.sleepiness(), sleepy))
                    .eyeOpenness(ease(current.eyeOpenness(), pose.eyeOpenness(), face))
                    .eyeSize(ease(current.eyeSize(), pose.eyeSize(), face))
                    .look(ease(current.lookX(), pose.lookX(), look), ease(current.lookY(), pose.lookY(), look))
                    .mouthWidth(ease(current.mouthWidth(), pose.mouthWidth(), face))
                    .thoughts(eased(current.thoughts(), pose.thoughts(), keep))
                    .soundWaves(eased(current.soundWaves(), pose.soundWaves(), keep), pose.soundLevel())
                    .snore(eased(current.snore(), pose.snore(), keep));
        }
        current.set(pose);
        started = true;
    }

    /** The target's accent, its visibility eased from the current one's; the loop passes straight through. */
    private static Accent eased(Accent from, Accent to, float keep) {
        return to.withVisibility(ease(from.visibility(), to.visibility(), keep));
    }

    private static float ease(float from, float to, float keep) {
        return Easing.approachKeeping(from, to, keep);
    }
}
