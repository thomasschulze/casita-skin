// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * Turns the voice turn into a pose for every frame: the gesture of the current phase, blended smoothly, with
 * blinking, the wake-up hop and emphasis nods on top. Pure Java and deterministic for a given {@link Random}, so it
 * runs the same on a kiosk and in a test. Not thread safe: call it from the drawing thread only.
 */
public final class CasitaAnimator {
    /** Longer gaps, such as after the app was paused, count as one frame so nothing jumps. */
    private static final float MAX_STEP_SECONDS = 0.1f;
    private final Map<Phase, Gesture> gestures = new EnumMap<>(Phase.class);
    private final LevelEnvelope envelope = new LevelEnvelope();
    private final PoseSmoother smoother = new PoseSmoother();
    private final Blinker blinker;
    private final Babble babble;
    private final Hop hop = new Hop();
    private final Nod nod = new Nod();
    private boolean gesturesEnabled = true;
    private Phase phase;
    private long startedAt;
    private long lastFrameAt = Long.MIN_VALUE;
    private Pose lastPose = Pose.NEUTRAL;

    public CasitaAnimator(Random random) {
        blinker = new Blinker(random);
        babble = new Babble(random);
        gestures.put(Phase.IDLE, new IdleGesture());
        gestures.put(Phase.LISTENING, new ListeningGesture());
        gestures.put(Phase.THINKING, new ThinkingGesture());
        gestures.put(Phase.SPEAKING, new SpeakingGesture());
        gestures.put(Phase.SLEEPING, new SleepingGesture());
    }

    /** Off keeps the face (eyes, mouth, blinking, bubbles) and stills the body: no hop, lean, sway, nod or breathing. */
    public void setGesturesEnabled(boolean enabled) { gesturesEnabled = enabled; }

    /**
     * The pose at {@code nowMillis}.
     *
     * @param level the voice level from 0 to 1, as KS sends it
     * @param reactive false while Reactive activity bar is off: KS sends no level then, so the mouth babbles
     */
    public Pose update(long nowMillis, Phase phase, float level, boolean reactive) {
        if (nowMillis == lastFrameAt && phase == this.phase) return lastPose;
        float dt = lastFrameAt == Long.MIN_VALUE ? 0 : Math.max(0, Math.min(MAX_STEP_SECONDS, (nowMillis - lastFrameAt) / 1000f));
        if (lastFrameAt == Long.MIN_VALUE) startedAt = nowMillis;
        lastFrameAt = nowMillis;
        enter(phase, nowMillis);

        float eased = envelope.update(reactive ? level : 0, dt);
        float speech = 0;
        if (phase == Phase.SPEAKING) {
            speech = reactive ? eased : babble.openness(nowMillis);
            nod.listen(speech, nowMillis);
        }
        Moment moment = new Moment((nowMillis - startedAt) / 1000f, eased, speech, nod.depth(nowMillis));
        Pose target = gestures.get(phase).target(moment);
        if (!gesturesEnabled) target = target.toBuilder().tilt(0).offset(0, 0).scale(1, 1).build();

        Pose.Builder pose = smoother.follow(target, dt).toBuilder();
        if (phase != Phase.SLEEPING) pose.eyeOpenness(pose.eyeOpenness() * blinker.openness(nowMillis));
        if (gesturesEnabled) hop.apply(nowMillis, pose);
        lastPose = pose.build();
        return lastPose;
    }

    private void enter(Phase next, long nowMillis) {
        if (next == phase) return;
        boolean wakes = next == Phase.LISTENING && (phase == null || phase == Phase.IDLE || phase == Phase.SLEEPING);
        if (wakes) hop.start(nowMillis);
        phase = next;
    }
}
