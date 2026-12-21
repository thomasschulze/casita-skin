// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.Random;

public final class CasitaAnimatorTest {
    /** Runs the animator at {@code fps} from {@code fromMs} for {@code forMs} and returns the last pose. */
    static Pose run(CasitaAnimator animator, long fromMs, long forMs, int fps, Phase phase, float level, MouthDrive drive) {
        Pose pose = null;
        long step = 1000 / fps;
        for (long ms = fromMs; ms <= fromMs + forMs; ms += step) pose = animator.poseAt(ms, phase, level, drive);
        return pose;
    }

    public static void main(String[] args) {
        breathesSmoothlyAfterWeeks();
        wakeHopsOnceThenSettles();
        wakesWithAHopAfterTheOverlayWasHidden();
        perksUpOnAFollowUpQuestion();
        speakingMouthFollowsTheLevel();
        envelopeIsFrameRateIndependent();
        mouthBabblesWithoutReactiveLevel();
        speakingNodsOnEmphasis();
        theNodShowsAsDeepAsItIsSetAllInOneMoment();
        aNodPlaysToItsEndThroughAChangeOfPhase();
        theNodStopsWithoutAJolt();
        blinksWithinTheGap();
        blinksAtANaturalRateAndWithLargeDarts();
        aDartBlinkPlaysToItsEndAndStartsOnlyWithItsDart();
        theDartsShowExactlyAsTheyAreSet();
        theGazeNeverJumpsAtAChangeOfPhase();
        aChangeOfPhaseInTheSameMomentLeavesTheGaze();
        thinkingShowsBubblesAndHmm();
        theBodyLeansAfterAFarLook();
        sleepingIsGreyWithClosedEyes();
        theBodyBendsWithEachGesture();
        gesturesOffStillsTheBody();
        sameSeedSamePoses();
        askingTwiceAdvancesNothing();
        theBodyTrailsOnlyWithGestures();
        System.out.println("CasitaAnimatorTest passed");
    }

    static void wakeHopsOnceThenSettles() {
        CasitaAnimator animator = new CasitaAnimator(new Random(1));
        run(animator, 0, 1000, 60, Phase.IDLE, 0, MouthDrive.VOICE_LEVEL);
        float lowest = 0, widest = 1;
        for (long ms = 1016; ms < 1016 + Hop.DURATION_MS; ms += 16) {
            Pose pose = animator.poseAt(ms, Phase.LISTENING, 0, MouthDrive.VOICE_LEVEL);
            lowest = Math.min(lowest, pose.offsetY());
            widest = Math.max(widest, pose.scaleX());
        }
        assert lowest < -0.08f : "the house leaves the ground: " + lowest;
        assert widest > 1.03f : "it squashes: " + widest;
        Pose after = run(animator, 1600, 600, 60, Phase.LISTENING, 0, MouthDrive.VOICE_LEVEL);
        assert Math.abs(after.offsetY()) < 0.02f : after.offsetY();
        assert after.soundWaves().visibility() > 0.9f && after.eyeSize() > 1.1f
                && after.bend() < -7 && after.tilt() < -2 : "curls an ear toward the speaker: " + after.bend() + ", " + after.tilt();
        // Listening on to thinking is no wake-up: no second hop.
        float lowestThinking = 0;
        for (long ms = 2216; ms < 2700; ms += 16) lowestThinking = Math.min(lowestThinking, animator.poseAt(ms, Phase.THINKING, 0, MouthDrive.VOICE_LEVEL).offsetY());
        assert lowestThinking > -0.03f : lowestThinking;
    }

    /** The last turn's overlay hid while it still spoke; the next turn, after a gap, wakes with a hop all the same. */
    static void wakesWithAHopAfterTheOverlayWasHidden() {
        CasitaAnimator animator = new CasitaAnimator(new Random(1));
        run(animator, 0, 1000, 60, Phase.SPEAKING, 0.5f, MouthDrive.VOICE_LEVEL);
        long next = 1000 + 30_000;
        float lowest = 0;
        for (long ms = next; ms < next + Hop.DURATION_MS; ms += 16) lowest = Math.min(lowest, animator.poseAt(ms, Phase.LISTENING, 0, MouthDrive.VOICE_LEVEL).offsetY());
        assert lowest < -0.08f : "the house hops on waking: " + lowest;
        // Speaking on to listening without a gap, as in a follow-up question, is no wake-up: it only perks up, lower.
        CasitaAnimator talking = new CasitaAnimator(new Random(1));
        run(talking, 0, 1000, 60, Phase.SPEAKING, 0.5f, MouthDrive.VOICE_LEVEL);
        float lowestFollowUp = 0;
        for (long ms = 1016; ms < 1016 + Hop.DURATION_MS; ms += 16) lowestFollowUp = Math.min(lowestFollowUp, talking.poseAt(ms, Phase.LISTENING, 0, MouthDrive.VOICE_LEVEL).offsetY());
        assert lowestFollowUp < -0.03f && lowestFollowUp > lowest / 2 : "a little hop, well below the wake-up hop: " + lowestFollowUp + " vs " + lowest;
    }

    /**
     * A follow-up question opens the microphone right after the answer: the house perks up at once, with a little hop,
     * its ear flicked over, its eyes popping and the sound waves there from the first frame, then listens as ever.
     */
    static void perksUpOnAFollowUpQuestion() {
        for (Phase before : new Phase[] {Phase.SPEAKING, Phase.THINKING}) {
            CasitaAnimator animator = new CasitaAnimator(new Random(1));
            run(animator, 0, 1000, 60, before, 0.5f, MouthDrive.VOICE_LEVEL);
            Pose first = animator.poseAt(1016, Phase.LISTENING, 0, MouthDrive.VOICE_LEVEL);
            assert first.soundWaves().visibility() == 1 : before + ": the sound waves are there at once, " + first.soundWaves();
            float mostTilt = 0, biggestEyes = 0;
            for (long ms = 1032; ms < 1016 + PerkUp.DURATION_MS; ms += 16) {
                Pose pose = animator.poseAt(ms, Phase.LISTENING, 0, MouthDrive.VOICE_LEVEL);
                mostTilt = Math.min(mostTilt, pose.tilt());
                biggestEyes = Math.max(biggestEyes, pose.eyeSize());
            }
            Pose settled = run(animator, 1016 + PerkUp.DURATION_MS, 1000, 60, Phase.LISTENING, 0, MouthDrive.VOICE_LEVEL);
            assert mostTilt < settled.tilt() - 3 : before + ": the ear flicks over, " + mostTilt + " vs " + settled.tilt();
            assert biggestEyes > settled.eyeSize() * 1.05f : before + ": the eyes pop, " + biggestEyes + " vs " + settled.eyeSize();
            assert Math.abs(settled.offsetY()) < 0.02f && settled.eyeSize() < 1.2f : before + ": then it listens as ever";
        }
        // Without body motion it still pops its eyes and shows the sound waves at once, but does not hop or lean.
        CasitaAnimator still = new CasitaAnimator(new Random(1));
        still.setBodyMotionEnabled(false);
        run(still, 0, 1000, 60, Phase.SPEAKING, 0.5f, MouthDrive.VOICE_LEVEL);
        assert still.poseAt(1016, Phase.LISTENING, 0, MouthDrive.VOICE_LEVEL).soundWaves().visibility() == 1;
        float biggestEyes = 0;
        for (long ms = 1032; ms < 1016 + PerkUp.DURATION_MS; ms += 16) {
            Pose pose = still.poseAt(ms, Phase.LISTENING, 0, MouthDrive.VOICE_LEVEL);
            assert pose.offsetY() == 0 && pose.tilt() == 0 : "the body stays still: " + pose.offsetY() + " " + pose.tilt();
            biggestEyes = Math.max(biggestEyes, pose.eyeSize());
        }
        assert biggestEyes > 1.2f : "the eyes pop all the same: " + biggestEyes;
    }

    static void speakingMouthFollowsTheLevel() {
        CasitaAnimator animator = new CasitaAnimator(new Random(2));
        Pose quiet = run(animator, 0, 500, 60, Phase.SPEAKING, 0.05f, MouthDrive.VOICE_LEVEL);
        Pose loud = run(animator, 516, 200, 60, Phase.SPEAKING, 0.9f, MouthDrive.VOICE_LEVEL);
        assert quiet.mouth() == MouthShape.OPEN && loud.mouth() == MouthShape.OPEN;
        assert loud.mouthOpenness() > 0.8f && quiet.mouthOpenness() < 0.1f : quiet.mouthOpenness() + " " + loud.mouthOpenness();
        // Fast attack: half way open within two frames.
        CasitaAnimator fresh = new CasitaAnimator(new Random(2));
        fresh.poseAt(0, Phase.SPEAKING, 0, MouthDrive.VOICE_LEVEL);
        fresh.poseAt(16, Phase.SPEAKING, 1, MouthDrive.VOICE_LEVEL);
        assert fresh.poseAt(33, Phase.SPEAKING, 1, MouthDrive.VOICE_LEVEL).mouthOpenness() > 0.6f;
        // Slower release: still open two frames after the voice stops.
        Pose released = run(animator, 732, 33, 60, Phase.SPEAKING, 0, MouthDrive.VOICE_LEVEL);
        assert released.mouthOpenness() > 0.3f : released.mouthOpenness();
    }

    static void envelopeIsFrameRateIndependent() {
        LevelEnvelope at60 = new LevelEnvelope(), at30 = new LevelEnvelope();
        for (int i = 0; i < 6; i++) at60.update(1, 1 / 60f);
        for (int i = 0; i < 3; i++) at30.update(1, 1 / 30f);
        assert Math.abs(at60.value() - at30.value()) < 1e-4f : at60.value() + " " + at30.value();
    }

    static void mouthBabblesWithoutReactiveLevel() {
        CasitaAnimator animator = new CasitaAnimator(new Random(3));
        float most = 0, least = 1;
        for (long ms = 0; ms < 3000; ms += 16) {
            float open = animator.poseAt(ms, Phase.SPEAKING, 0, MouthDrive.BABBLE).mouthOpenness();
            most = Math.max(most, open);
            least = Math.min(least, open);
        }
        assert most > 0.5f && least < 0.05f : least + " " + most;
        // Babbling ignores any level that arrives, for the sound waves too.
        CasitaAnimator listening = new CasitaAnimator(new Random(3));
        assert run(listening, 0, 600, 60, Phase.LISTENING, 1, MouthDrive.BABBLE).soundLevel() == 0;
    }

    static void speakingNodsOnEmphasis() {
        CasitaAnimator animator = new CasitaAnimator(new Random(4));
        run(animator, 0, 500, 60, Phase.SPEAKING, 0, MouthDrive.VOICE_LEVEL);
        float deepest = 0;
        for (long ms = 516; ms < 900; ms += 16) deepest = Math.max(deepest, animator.poseAt(ms, Phase.SPEAKING, 1, MouthDrive.VOICE_LEVEL).offsetY());
        assert deepest > 0.01f : "nods down: " + deepest;

        Nod nod = new Nod();
        nod.listen(1, 1000);
        float highest = 0;
        for (long ms = 1000; ms < 1000 + Nod.LIFT_MS; ms += 5) highest = Math.min(highest, nod.depth(ms));
        assert highest < -0.8f * Nod.LIFT && highest >= -Nod.LIFT : "lifts a hair before the dip: " + highest;
        assert nod.depth(1000 + Nod.LIFT_MS) == 0 && nod.depth(1000 + (Nod.LIFT_MS + Nod.DURATION_MS) / 2) > 0.99f : "then dips";
        assert nod.depth(1000 + Nod.DURATION_MS) == 0 : "and is done in " + Nod.DURATION_MS + " ms";
    }

    /**
     * The nod's bend, dip, squash and gaze are deepest in the same frame, and as deep as they showed while the smoother
     * still flattened them: 2.9 degrees, 0.025 and 0.032 house widths and 0.224 of the gaze's reach, within a tenth.
     */
    static void theNodShowsAsDeepAsItIsSetAllInOneMoment() {
        Nod nod = new Nod();
        nod.listen(1, 1000);
        long deepest = 1000 + (Nod.LIFT_MS + Nod.DURATION_MS) / 2;
        for (long ms = 1000; ms < 1000 + Nod.DURATION_MS; ms += 8) assert nod.depth(ms) <= nod.depth(deepest) : "deepest halfway down and up, not at " + ms;
        Pose.Builder pose = new Pose.Builder();
        nod.applyToFace(deepest, pose);
        assert pose.bend() == 0 && pose.offsetY() == 0 && pose.scaleY() == 1 : "the face alone";
        nod.applyToBody(deepest, pose);
        float[] goes = {pose.bend(), pose.offsetY(), 1 - pose.scaleY(), pose.lookY()}, shown = {2.91f, 0.0251f, 0.0323f, 0.224f};
        for (int i = 0; i < shown.length; i++) {
            assert Math.abs(goes[i] / shown[i] - 1) < 0.1f : "part " + i + " goes as deep as " + goes[i] + ", not " + shown[i];
        }
    }

    /** A nod begun on the answer's last word goes on as the house calms down: its gaze ends where it would have, not cut off. */
    static void aNodPlaysToItsEndThroughAChangeOfPhase() {
        for (boolean moving : new boolean[] {true, false}) {
            CasitaAnimator animator = new CasitaAnimator(new Random(4));
            animator.setBodyMotionEnabled(moving);
            run(animator, 0, 992, 125, Phase.SPEAKING, 0, MouthDrive.VOICE_LEVEL);
            long nodsFrom = 0;
            float deepest = 0, lowest = 0;
            for (long ms = 1000; ms < 1800; ms += 8) {
                boolean speaking = nodsFrom == 0 || ms < nodsFrom + 100;
                Pose pose = animator.poseAt(ms, speaking ? Phase.SPEAKING : Phase.SLEEPING, speaking ? 1 : 0, MouthDrive.VOICE_LEVEL);
                if (nodsFrom == 0 && pose.lookY() != 0) nodsFrom = ms - 8;
                deepest = Math.max(deepest, pose.lookY());
                lowest = Math.max(lowest, pose.offsetY());
                if (nodsFrom != 0 && ms > nodsFrom + Nod.DURATION_MS + 16) assert Math.abs(pose.lookY()) < 1e-4f : "over at " + ms + ": " + pose.lookY();
            }
            assert deepest > 0.9f * Nod.LOOK_DOWN : "its gaze goes all the way down: " + deepest;
            assert moving ? lowest > 0.8f * Nod.DIP : lowest < 1e-3f : "and its body with it, if gestures are on: " + lowest;
        }
    }

    /** It comes to rest slowing down, as nothing rounds its stop off after it: the last steps are the smallest. */
    static void theNodStopsWithoutAJolt() {
        Nod nod = new Nod();
        nod.listen(1, 1000);
        long end = 1000 + Nod.DURATION_MS;
        assert nod.depth(end - 8) < 0.02f : "nearly there 8 ms before the end: " + nod.depth(end - 8);
        for (long ms = 1008; ms <= end + 8; ms += 8) {
            assert Math.abs(nod.depth(ms) - nod.depth(ms - 8)) < 0.12f : "no jump at " + ms;
        }
    }

    static void blinksWithinTheGap() {
        CasitaAnimator animator = new CasitaAnimator(new Random(5));
        boolean blinked = false;
        for (long ms = 0; ms < Blinker.MAX_GAP_MS + Blinker.BLINK_MS + 100; ms += 16) {
            if (animator.poseAt(ms, Phase.IDLE, 0, MouthDrive.VOICE_LEVEL).eyeOpenness() < 0.3f) blinked = true;
        }
        assert blinked;
    }

    /**
     * Idle, the house blinks 12 to 20 times a minute, as people at rest do: the blinks of its own clock, and those that
     * come with its large darts of gaze. The dart blinks are laid over after the smoother, so they shut the eyes.
     */
    static void blinksAtANaturalRateAndWithLargeDarts() {
        CasitaAnimator animator = new CasitaAnimator(new Random(3));
        Glance glance = IdleGesture.GLANCE;
        int blinks = 0, dartBlinksSeen = 0;
        boolean shut = false;
        for (long ms = 0; ms < 600_000; ms += 16) {
            boolean nowShut = animator.poseAt(ms, Phase.IDLE, 0, MouthDrive.VOICE_LEVEL).eyeOpenness() < 0.3f;
            if (nowShut && !shut) {
                blinks++;
                if (glance.openness(Clock.seconds(ms)) < 0.5f) dartBlinksSeen++;
            }
            shut = nowShut;
        }
        float perMinute = blinks / 10f;
        assert perMinute >= 12 && perMinute <= 20 : "blinks a minute: " + perMinute;
        assert dartBlinksSeen > 5 : "blinks with darts that close the eyes: " + dartBlinksSeen;
    }

    /**
     * A blink that came with a dart runs to its end when the house leaves the calm state, and the eyes never jump half
     * shut on entering it in the middle of one. Frames 8 ms apart, so a blink's own closing moves less than 0.35 a frame.
     */
    static void aDartBlinkPlaysToItsEndAndStartsOnlyWithItsDart() {
        Glance glance = IdleGesture.GLANCE;
        int checked = 0;
        for (long dartBlink = 2000; dartBlink < 900_000 && checked < 6; dartBlink += 8) {
            boolean starts = glance.openness(Clock.seconds(dartBlink)) < 1 && glance.openness(Clock.seconds(dartBlink - 8)) == 1;
            if (!starts) continue;
            checked++;
            CasitaAnimator leaving = new CasitaAnimator(new Random(9)), entering = new CasitaAnimator(new Random(9));
            // The first frame sets the animators' clock to the glance's; then they pick up a second before the blink.
            leaving.poseAt(0, Phase.IDLE);
            entering.poseAt(0, Phase.LISTENING);
            float leavingBefore = -1, enteringBefore = -1;
            for (long ms = dartBlink - 1000; ms < dartBlink + 400; ms += 8) {
                Phase leavingPhase = ms < dartBlink + 60 ? Phase.IDLE : Phase.LISTENING;
                Phase enteringPhase = ms < dartBlink + 40 ? Phase.LISTENING : Phase.IDLE;
                float left = leaving.poseAt(ms, leavingPhase, 0, MouthDrive.VOICE_LEVEL).eyeOpenness();
                float entered = entering.poseAt(ms, enteringPhase, 0, MouthDrive.VOICE_LEVEL).eyeOpenness();
                if (ms > dartBlink - 400) {
                    assert Math.abs(left - leavingBefore) < 0.35f : "leaving at " + ms + ": " + leavingBefore + " to " + left;
                    assert Math.abs(entered - enteringBefore) < 0.35f : "entering at " + ms + ": " + enteringBefore + " to " + entered;
                }
                leavingBefore = left;
                enteringBefore = entered;
            }
        }
        assert checked == 6 : "dart blinks found: " + checked;
    }

    /** The eyes dart in the time the glance sets, 30 to 80 ms: nothing rounds a dart off on its way to the screen. */
    static void theDartsShowExactlyAsTheyAreSet() {
        CasitaAnimator animator = new CasitaAnimator(new Random(3));
        for (long ms = 0; ms < 60_000; ms += 8) {
            Pose pose = animator.poseAt(ms, Phase.IDLE);
            float x = IdleGesture.GLANCE.x(Clock.seconds(ms)), y = IdleGesture.GLANCE.y(Clock.seconds(ms));
            assert Math.abs(pose.lookX() - x) < 1e-5f && Math.abs(pose.lookY() - y) < 1e-5f
                    : "at " + ms + " looks at " + pose.lookX() + ", " + pose.lookY() + ", not " + x + ", " + y;
        }
    }

    /**
     * From every phase to every other, just before, within and after a large dart, and once more before the first
     * change has settled: in a frame the gaze moves no further than the eyes' easing takes it plus the dart's own step.
     */
    static void theGazeNeverJumpsAtAChangeOfPhase() {
        long dart = largeDartAfter(2000);
        for (Phase from : Phase.values()) {
            for (Phase to : Phase.values()) {
                if (from == to) continue;
                for (long into = -16; into <= 96; into += 16) {
                    assertTheGazeEases(from, to, dart + into, Long.MAX_VALUE);
                    assertTheGazeEases(from, to, dart + into, dart + into + 32);
                }
            }
        }
    }

    /** Plays {@code from}, {@code to} from {@code changeAt} on and {@code from} again from {@code backAt} on, and checks every step of the gaze. */
    private static void assertTheGazeEases(Phase from, Phase to, long changeAt, long backAt) {
        CasitaAnimator animator = new CasitaAnimator(new Random(3));
        animator.poseAt(0, from);
        long start = changeAt - 960;
        Pose before = animator.poseAt(start, from);
        for (long ms = start + 16; ms < changeAt + 640; ms += 16) {
            Phase phase = ms < changeAt || ms >= backAt ? from : to;
            Pose pose = animator.poseAt(ms, phase);
            Pose.Builder now = gazeOf(phase, ms), last = gazeOf(phase, ms - 16);
            boolean eases = eases(before.lookX(), pose.lookX(), now.lookX(), last.lookX()) && eases(before.lookY(), pose.lookY(), now.lookY(), last.lookY());
            assert eases : from + " to " + to + ", " + (ms - changeAt) + " ms after the change, from " + before.lookX() + ", " + before.lookY()
                    + " to " + pose.lookX() + ", " + pose.lookY();
            before = pose;
        }
    }

    /** Whether a gaze goes from {@code before} to {@code after} no further than the eyes' share of the way to its target, plus the target's own step from {@code last} to {@code now}. */
    private static boolean eases(float before, float after, float now, float last) {
        float share = 1 - Easing.keep(PoseSmoother.LOOK_RATE, 0.016f);
        return Math.abs(after - before) <= share * Math.abs(before - now) + Math.abs(now - last) + 1e-4f;
    }

    /** The pose the gesture of {@code phase} moves toward at {@code ms}, with no voice. */
    private static Pose.Builder gazeOf(Phase phase, long ms) {
        Pose.Builder pose = new Pose.Builder();
        phase.gesture().shape(new Moment().set(Clock.seconds(ms), 0, 0), pose);
        return pose;
    }

    /** A phase that changes without time passing shows the same gaze: the ease to the new one starts from there. */
    static void aChangeOfPhaseInTheSameMomentLeavesTheGaze() {
        for (Phase to : new Phase[] {Phase.THINKING, Phase.SLEEPING, Phase.LISTENING}) {
            CasitaAnimator animator = new CasitaAnimator(new Random(3));
            Pose before = run(animator, 0, 4000, 60, Phase.IDLE, 0, MouthDrive.VOICE_LEVEL), after = animator.poseAt(4000, to);
            assert Math.abs(before.lookX() - after.lookX()) < 1e-6f && Math.abs(before.lookY() - after.lookY()) < 1e-6f
                    : to + ": " + before.lookX() + ", " + before.lookY() + " to " + after.lookX() + ", " + after.lookY();
        }
    }

    /** When the first large sideways dart of the idle glance after {@code ms} starts, on a 16 ms frame. */
    private static long largeDartAfter(long ms) {
        // A frame before the dart still shows the old spot.
        for (long at = ms - ms % 16; ; at += 16) {
            float from = IdleGesture.GLANCE.x(Clock.seconds(at)), next = IdleGesture.GLANCE.x(Clock.seconds(at + 16));
            float to = IdleGesture.GLANCE.x(Clock.seconds(at) + Glance.MAX_DART_SECONDS + 0.016f);
            if (next != from && Math.abs(to - from) > Glance.LARGE_DART * IdleGesture.LOOK_REACH) return at;
        }
    }

    static void thinkingShowsBubblesAndHmm() {
        Pose pose = run(new CasitaAnimator(new Random(6)), 0, 800, 60, Phase.THINKING, 0, MouthDrive.VOICE_LEVEL);
        assert pose.mouth() == MouthShape.HMM && pose.thoughts().visibility() > 0.95f;
        assert pose.lookX() > 0.4f && pose.lookY() < -0.4f : "looks up and to the right";
    }

    /**
     * Awake, the body bends a little from side to side over a long sway; thinking it sways further, bending more than it
     * leans; asleep its top droops to the left.
     */
    static void theBodyBendsWithEachGesture() {
        float least = 0, most = 0;
        CasitaAnimator idle = new CasitaAnimator(new Random(3));
        for (long ms = 0; ms < 20_000; ms += 16) {
            float bend = idle.poseAt(ms, Phase.IDLE).bend();
            least = Math.min(least, bend);
            most = Math.max(most, bend);
        }
        assert least < -2 && most > 2 && least >= -IdleGesture.SWAY_BEND - 0.01f && most <= IdleGesture.SWAY_BEND + 0.01f
                : "a gentle sway both ways: " + least + " to " + most;
        float widest = 0;
        CasitaAnimator thinking = new CasitaAnimator(new Random(3));
        for (long ms = 0; ms < 6000; ms += 16) {
            Pose pose = thinking.poseAt(ms, Phase.THINKING);
            if (Math.abs(pose.bend()) > Math.abs(widest)) widest = pose.bend();
            assert Math.abs(pose.bend()) >= 3 * Math.abs(pose.tilt()) : "bends more than it leans: " + pose.bend() + ", " + pose.tilt();
        }
        assert Math.abs(widest) > 5 : "thinking sways its top: " + widest;
        Pose asleep = run(new CasitaAnimator(new Random(3)), 0, 3000, 60, Phase.SLEEPING, 0, MouthDrive.VOICE_LEVEL);
        assert asleep.bend() < -5 && Math.abs(asleep.tilt()) < 1 : "its top droops: " + asleep.bend() + ", " + asleep.tilt();
    }

    /**
     * Calm, the body follows the eyes when they rest far to one side for a while: a small lean the same way, a moment
     * behind them, and none while they look nearly straight ahead. It happens seldom, or the house looks restless.
     */
    static void theBodyLeansAfterAFarLook() {
        int frame = 10, frames = 60_000;
        float[] look = new float[frames], lean = new float[frames];
        CasitaAnimator animator = new CasitaAnimator(new Random(3));
        float most = 0;
        for (int i = 0; i < frames; i++) {
            Pose pose = animator.poseAt((long) i * frame, Phase.IDLE);
            look[i] = pose.lookX();
            lean[i] = pose.tilt();
            most = Math.max(most, Math.abs(lean[i]));
        }
        assert most > 1.2f && most <= IdleGesture.LEAN_TILT + 0.01f : "leans up to a little: " + most;
        int bestLag = -1;
        double best = -1;
        for (int lag = 0; lag <= 50; lag++) {
            double together = correlation(look, lean, lag);
            if (together > best) { best = together; bestLag = lag; }
        }
        assert best > 0.3 : "to the side the eyes look: " + best;
        assert bestLag * frame >= 80 && bestLag * frame <= 250 : "the lean trails the eyes by " + bestLag * frame + " ms";
        int shifts = 0;
        float stood = 0;
        for (int i = 0; i < frames; i += 60) {
            if (Math.abs(lean[i] - stood) <= 0.4f) continue;
            shifts++;
            stood = lean[i];
        }
        assert shifts >= 20 && shifts <= 60 : "shifts 2 to 6 times a minute: " + shifts + " in 10 minutes";
        int still = 0, aheadFor = 0;
        for (int i = 0; i < frames; i++) {
            aheadFor = Math.abs(look[i]) < Glance.AHEAD_SPREAD * IdleGesture.LOOK_REACH ? aheadFor + 1 : 0;
            if (aheadFor * frame <= 600) continue;
            still++;
            assert Math.abs(lean[i]) < 0.01f : "upright while it looks ahead at " + i * frame + ": " + lean[i];
        }
        assert still > 1000 : "it often looks ahead: " + still;
    }

    /** How alike {@code later}, taken {@code lag} frames on, runs to {@code first}: 1 for exactly alike, -1 for the opposite. */
    private static double correlation(float[] first, float[] later, int lag) {
        int n = first.length - lag;
        double a = 0, b = 0, aa = 0, bb = 0, ab = 0;
        for (int i = 0; i < n; i++) {
            double x = first[i], y = later[i + lag];
            a += x;
            b += y;
            aa += x * x;
            bb += y * y;
            ab += x * y;
        }
        return (n * ab - a * b) / Math.sqrt((n * aa - a * a) * (n * bb - b * b));
    }

    static void sleepingIsGreyWithClosedEyes() {
        Pose pose = run(new CasitaAnimator(new Random(7)), 0, 1500, 60, Phase.SLEEPING, 0, MouthDrive.VOICE_LEVEL);
        assert pose.sleepiness() > 0.95f && pose.eyeOpenness() < 0.05f && pose.snore().visibility() > 0.95f;
        assert pose.mouth() == MouthShape.SOFT_SMILE;
    }

    static void gesturesOffStillsTheBody() {
        CasitaAnimator animator = new CasitaAnimator(new Random(8));
        animator.setBodyMotionEnabled(false);
        run(animator, 0, 300, 60, Phase.IDLE, 0, MouthDrive.VOICE_LEVEL);
        for (long ms = 316; ms < 3000; ms += 16) {
            Pose pose = animator.poseAt(ms, ms < 1500 ? Phase.LISTENING : Phase.SPEAKING, 0.8f, MouthDrive.VOICE_LEVEL);
            assert Math.abs(pose.tilt()) < 1e-3f && Math.abs(pose.bend()) < 1e-3f && Math.abs(pose.offsetY()) < 1e-3f && Math.abs(pose.scaleY() - 1) < 1e-3f : ms;
        }
        assert animator.poseAt(3016, Phase.SPEAKING, 0.8f, MouthDrive.VOICE_LEVEL).mouthOpenness() > 0.5f : "the mouth still talks";
    }

    static void sameSeedSamePoses() {
        CasitaAnimator a = new CasitaAnimator(new Random(9)), b = new CasitaAnimator(new Random(9));
        for (long ms = 0; ms < 8000; ms += 16) {
            Phase phase = ms < 4000 ? Phase.IDLE : Phase.SPEAKING;
            Pose x = a.poseAt(ms, phase, 0, MouthDrive.BABBLE), y = b.poseAt(ms, phase, 0, MouthDrive.BABBLE);
            assert x.eyeOpenness() == y.eyeOpenness() && x.mouthOpenness() == y.mouthOpenness();
        }
    }

    /**
     * A second call at the same moment gives the same pose, the very same instance from poseAt, and moves nothing on:
     * not the blinking, not the smoother, not the hop. An animator asked once per frame stays in step with one asked
     * twice, through the wake-up hop, a change of phase and blinks.
     */
    static void askingTwiceAdvancesNothing() {
        CasitaAnimator once = new CasitaAnimator(new Random(5)), twice = new CasitaAnimator(new Random(5));
        Pose.Builder filled = new Pose.Builder();
        for (long ms = 0; ms < 12_000; ms += 16) {
            Phase phase = ms < 1000 ? Phase.IDLE : ms < 6000 ? Phase.LISTENING : Phase.SPEAKING;
            float level = (ms / 16) % 7 / 7f;
            Pose expected = once.poseAt(ms, phase, level, MouthDrive.VOICE_LEVEL);
            Pose first = twice.poseAt(ms, phase, level, MouthDrive.VOICE_LEVEL);
            twice.poseInto(ms, phase, level, MouthDrive.VOICE_LEVEL, filled);
            Pose again = twice.poseAt(ms, phase, level, MouthDrive.VOICE_LEVEL);
            assert again == first : "the same pose at " + ms;
            PoseTest.assertSamePose(expected, first, "in step at " + ms);
            PoseTest.assertSamePose(first, filled.build(), "filled in at " + ms);
        }
    }

    /** The body trails the curl toward the speaker and the wake-up hop dips the roof; with Gestures off it keeps its exact shape. */
    static void theBodyTrailsOnlyWithGestures() {
        CasitaAnimator moving = new CasitaAnimator(new Random(5)), still = new CasitaAnimator(new Random(5));
        still.setBodyMotionEnabled(false);
        float deepest = 0, mostCurved = 0;
        for (long ms = 0; ms < 6000; ms += 16) {
            Phase phase = ms < 1000 ? Phase.IDLE : ms < 3000 ? Phase.LISTENING : Phase.SPEAKING;
            Pose pose = moving.poseAt(ms, phase, 0.8f, MouthDrive.BABBLE), flat = still.poseAt(ms, phase, 0.8f, MouthDrive.BABBLE);
            deepest = Math.max(deepest, Math.abs(pose.roofDragY()));
            mostCurved = Math.max(mostCurved, Math.abs(pose.counterBend()));
            assert flat.roofDragY() == 0 && flat.bend() == 0 && flat.counterBend() == 0 : "nothing trails without gestures at " + ms;
        }
        assert deepest > 0.005f : "the roof dips as the house lands: " + deepest;
        assert mostCurved > 0.1f : "the body trails as it curls: " + mostCurved;
        // Switched back on, it starts from rest, with no kick from the motion it missed.
        still.setBodyMotionEnabled(true);
        Pose back = still.poseAt(6000, Phase.SPEAKING, 0.8f, MouthDrive.BABBLE);
        assert back.roofDragY() == 0 && back.counterBend() == 0 : "no kick when gestures come back";
    }

    static void breathesSmoothlyAfterWeeks() {
        long weeks = 30 * 24 * 3600_000L;
        CasitaAnimator animator = new CasitaAnimator(new Random(4));
        animator.poseAt(0, Phase.IDLE);
        int moved = 0;
        Pose previous = animator.poseAt(weeks, Phase.IDLE);
        for (long ms = weeks + 16; ms < weeks + 16 * 40; ms += 16) {
            Pose pose = animator.poseAt(ms, Phase.IDLE);
            if (pose.scaleY() != previous.scaleY()) moved++;
            previous = pose;
        }
        assert moved > 35 : "breathes on every frame, a month in: " + moved;
    }
}
