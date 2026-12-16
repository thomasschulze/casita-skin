// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * Turns the voice turn into a pose for every frame: the gesture of the current phase, blended smoothly, with
 * blinking, the wake-up hop and emphasis nods on top. Pure Java and deterministic for a given {@link Random}, so it
 * runs the same on a kiosk and in a test. It keeps state between frames, so ask it for frames in time order. Not
 * thread safe: call it from the drawing thread only.
 */
public final class NabuCasaAnimator {
    /** Longer gaps, such as after the app was paused, count as one frame so nothing jumps. */
    private static final float MAX_STEP_SECONDS = 0.1f;
    /**
     * After a gap this long nothing was drawn, as while the overlay was hidden between two turns, the house starts
     * afresh: it takes its new pose at once and wakes with a hop if the turn begins with listening, whatever phase
     * the last frame before the gap showed.
     */
    static final long FRESH_START_AFTER_MS = 1000;
    private final Map<Phase, Gesture> gestures = new EnumMap<>(Phase.class);
    private final LevelEnvelope envelope = new LevelEnvelope();
    private final PoseSmoother smoother = new PoseSmoother();
    private final Blinker blinker;
    private final Babble babble;
    private final Hop hop = new Hop();
    private final Nod nod = new Nod();
    private boolean bodyMotionEnabled = true;
    private Phase phase;
    private long startedAt;
    private long lastFrameAt = Long.MIN_VALUE;
    private Pose lastPose = Pose.NEUTRAL;

    public NabuCasaAnimator(Random random) {
        blinker = new Blinker(random);
        babble = new Babble(random);
        gestures.put(Phase.IDLE, new IdleGesture());
        gestures.put(Phase.LISTENING, new ListeningGesture());
        gestures.put(Phase.THINKING, new ThinkingGesture());
        gestures.put(Phase.SPEAKING, new SpeakingGesture());
        gestures.put(Phase.SLEEPING, new SleepingGesture());
        gestures.put(Phase.DOZING, new DozingGesture());
        for (Phase each : Phase.values()) {
            if (!gestures.containsKey(each)) throw new IllegalStateException("No gesture for " + each);
        }
    }

    /**
     * Whether the body moves: the hop, lean, sway, nod and breathing. It stays as set for every following frame until
     * set again. Off still moves the face: eyes, blinking, mouth, thought bubbles, sound waves and z's. On by default.
     */
    public void setBodyMotionEnabled(boolean enabled) { bodyMotionEnabled = enabled; }

    /**
     * The pose at {@code nowMillis}. Advances the animation to that moment; asking twice for the same moment and
     * phase returns the same pose.
     *
     * @param level the voice level from 0 to 1, as KS sends it. Ignored with {@link MouthDrive#BABBLE}
     * @param drive what moves the mouth while speaking
     */
    public Pose poseAt(long nowMillis, Phase phase, float level, MouthDrive drive) {
        return advance(nowMillis, phase, level, drive);
    }

    /** The pose at {@code nowMillis} with no voice to follow, such as for the screensaver. */
    public Pose poseAt(long nowMillis, Phase phase) {
        return advance(nowMillis, phase, 0, MouthDrive.VOICE_LEVEL);
    }

    private Pose advance(long nowMillis, Phase phase, float level, MouthDrive drive) {
        if (nowMillis == lastFrameAt && phase == this.phase) return lastPose;
        boolean first = lastFrameAt == Long.MIN_VALUE;
        if (first) startedAt = nowMillis;
        boolean fresh = first || nowMillis - lastFrameAt > FRESH_START_AFTER_MS;
        if (fresh) {
            this.phase = null;
            smoother.reset();
        }
        float dt = fresh ? 0 : Math.max(0, Math.min(MAX_STEP_SECONDS, (nowMillis - lastFrameAt) / 1000f));
        lastFrameAt = nowMillis;
        enter(phase, nowMillis);

        boolean voiced = drive == MouthDrive.VOICE_LEVEL;
        float eased = envelope.update(voiced ? level : 0, dt);
        float speech = 0;
        if (phase == Phase.SPEAKING) {
            speech = voiced ? eased : babble.openness(nowMillis);
            nod.listen(speech, nowMillis);
        }
        Moment moment = new Moment(Clock.seconds(nowMillis - startedAt), eased, speech, nod.depth(nowMillis));
        Pose target = gestures.get(phase).target(moment);
        if (!bodyMotionEnabled) target = target.withoutBodyMotion();

        Pose.Builder pose = smoother.follow(target, dt).toBuilder();
        if (phase != Phase.SLEEPING) pose.eyeOpenness(pose.eyeOpenness() * blinker.openness(nowMillis));
        if (bodyMotionEnabled) hop.apply(nowMillis, pose);
        lastPose = pose.build();
        return lastPose;
    }

    private void enter(Phase next, long nowMillis) {
        if (next == phase) return;
        // Dozing is the screensaver's: its nap wakes with a hop of its own, so dozing never starts one here.
        boolean wakes = next == Phase.LISTENING && (phase == null || phase == Phase.IDLE || phase == Phase.SLEEPING);
        if (wakes) hop.start(nowMillis);
        phase = next;
    }
}
