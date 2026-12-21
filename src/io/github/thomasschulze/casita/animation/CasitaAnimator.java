// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.Random;

/**
 * Turns the voice turn into a pose for every frame: the gesture of the current phase, blended smoothly, with
 * blinking, the wake-up hop, the perk-up of a follow-up question and emphasis nods on top. Pure Java and
 * deterministic for a given {@link Random}, so it runs the same on a kiosk and in a test. It keeps state between
 * frames, so ask it for frames in time order. Not thread safe: call it from the drawing thread only.
 */
public final class CasitaAnimator {
    /** Longer gaps, such as after the app was paused, count as one frame so nothing jumps. */
    private static final float MAX_STEP_SECONDS = 0.1f;
    /**
     * After a gap this long nothing was drawn, as while the overlay was hidden between two turns, the house starts
     * afresh: it takes its new pose at once and wakes with a hop if the turn begins with listening, whatever phase
     * the last frame before the gap showed.
     */
    public static final long FRESH_START_AFTER_MS = 1000;
    private final LevelEnvelope envelope = new LevelEnvelope();
    private final PoseSmoother smoother = new PoseSmoother();
    private final Blinker blinker;
    private final GestureBlink gestureBlink = new GestureBlink();
    private final Babble babble;
    private final Hop hop = new Hop();
    private final PerkUp perkUp = new PerkUp();
    private final Nod nod = new Nod();
    private final RoofDrag roofDrag = new RoofDrag();
    private final BodyTrail bodyTrail = new BodyTrail();
    private boolean bodyMotionEnabled = true;
    private boolean acting;
    private float figureShiftX, figureShiftY;
    private Phase phase;
    private long startedAt;
    private long lastFrameAt = Long.MIN_VALUE;
    /** The moment and the pose being worked on, both reused for every frame, so a frame builds only the pose it returns. */
    private final Moment moment = new Moment();
    private final Pose.Builder work = new Pose.Builder();
    /** The last frame's pose, all laid over, for a second call at the same moment. */
    private final Pose.Builder last = new Pose.Builder();
    /** The last frame's pose as {@link #poseAt} built it, or null while it has not built this frame's pose. */
    private Pose lastPose;

    public CasitaAnimator(Random random) {
        blinker = new Blinker(random);
        babble = new Babble(random);
    }

    /**
     * Whether the body moves: the hops, lean, sway, nod, breathing, body trail and roof drag. It stays as set for every
     * following frame until set again. Off still moves the face: eyes, blinking, mouth, thought bubbles, sound waves and z's. On by default.
     */
    public void setBodyMotionEnabled(boolean enabled) { bodyMotionEnabled = enabled; }

    /**
     * Whether the caller lays an act over the pose, which takes over the gaze: the body then does not lean after the
     * idle eyes, which nobody sees. It stays as set for every following frame until set again. Off at first.
     */
    void setActing(boolean acting) { this.acting = acting; }

    /**
     * Where the whole figure stands on screen, {@code x} to the right and {@code y} down, in house widths, as while the
     * voice skin steps aside for a result panel: as it moves, the body trails as it does after the house's own slide, but less far. Only how it
     * moves from frame to frame counts, not where it is. It stays as set for every following frame until set again.
     * 0, 0 at first.
     */
    public void setFigureShift(float x, float y) {
        figureShiftX = x;
        figureShiftY = y;
    }

    /**
     * The pose at {@code nowMillis}. Advances the animation to that moment; asking twice for the same moment and
     * phase returns the same pose.
     *
     * @param level the voice level from 0 to 1, as KS sends it. Ignored with {@link MouthDrive#BABBLE}
     * @param drive what moves the mouth while speaking
     */
    public Pose poseAt(long nowMillis, Phase phase, float level, MouthDrive drive) {
        poseInto(nowMillis, phase, level, drive, work);
        if (lastPose == null) {
            // These go on last, so they see every motion; the screensaver lays its own over its acts.
            if (bodyMotionEnabled) {
                roofDrag.apply(nowMillis, work, figureShiftX, figureShiftY);
                bodyTrail.apply(nowMillis, work, figureShiftX, figureShiftY);
                last.set(work);
            } else {
                roofDrag.reset();
                bodyTrail.reset();
            }
            lastPose = work.build();
        }
        return lastPose;
    }

    /**
     * Fills {@code out} with the pose at {@code nowMillis}, as {@link #poseAt(long, Phase, float, MouthDrive)} does,
     * without building a {@link Pose}, so the caller can lay more over it and build once. Advances the animation to
     * that moment; asking twice for the same moment and phase fills in the same values and advances nothing.
     */
    void poseInto(long nowMillis, Phase phase, float level, MouthDrive drive, Pose.Builder out) {
        if (nowMillis == lastFrameAt && phase == this.phase) {
            out.set(last);
            return;
        }
        lastPose = null;
        boolean first = lastFrameAt == Long.MIN_VALUE;
        if (first) startedAt = nowMillis;
        boolean fresh = first || nowMillis - lastFrameAt > FRESH_START_AFTER_MS;
        if (fresh) {
            this.phase = null;
            smoother.reset();
            gestureBlink.reset();
        }
        float dt = fresh ? 0 : Math.max(0, Math.min(MAX_STEP_SECONDS, (nowMillis - lastFrameAt) / 1000f));
        lastFrameAt = nowMillis;
        boolean samePhase = phase == this.phase;
        enter(phase, nowMillis);

        boolean voiced = drive == MouthDrive.VOICE_LEVEL;
        float eased = envelope.update(voiced ? level : 0, dt);
        float speech = 0;
        if (phase == Phase.SPEAKING) {
            speech = voiced ? eased : babble.openness(nowMillis);
            nod.listen(speech, nowMillis);
        }
        moment.set(Clock.seconds(nowMillis - startedAt), eased, speech, acting);
        phase.gesture().shape(moment, out.reset());
        if (!bodyMotionEnabled) out.withoutBodyMotion();

        // The smoother keeps the pose before the nod, blinking, the hop and the perk-up, so none of them lingers into the
        // next frame and each shows in the time it is set.
        smoother.follow(out, samePhase, dt);
        nod.applyToFace(nowMillis, out);
        if (phase != Phase.SLEEPING) {
            float gesture = gestureBlink.openness(phase.gesture().blinkOpenness(moment), samePhase, nowMillis);
            out.eyeOpenness(out.eyeOpenness() * blinker.openness(nowMillis) * gesture);
        }
        perkUp.applyToFace(nowMillis, out);
        if (bodyMotionEnabled) {
            nod.applyToBody(nowMillis, out);
            hop.apply(nowMillis, out);
            perkUp.applyToBody(nowMillis, out);
        }
        last.set(out);
    }

    /** The pose at {@code nowMillis} with no voice to follow, such as for the screensaver. */
    public Pose poseAt(long nowMillis, Phase phase) {
        return poseAt(nowMillis, phase, 0, MouthDrive.VOICE_LEVEL);
    }

    private void enter(Phase next, long nowMillis) {
        if (next == phase) return;
        // Dozing is the screensaver's: its nap wakes with a hop of its own, so dozing never starts one here.
        boolean wakes = next == Phase.LISTENING && (phase == null || phase == Phase.IDLE || phase == Phase.SLEEPING);
        if (wakes) hop.start(nowMillis);
        // Listening right after speaking or thinking is a follow-up question: no wake-up, but it perks up.
        boolean followsUp = next == Phase.LISTENING && (phase == Phase.SPEAKING || phase == Phase.THINKING);
        if (followsUp) perkUp.start(nowMillis);
        phase = next;
    }
}
