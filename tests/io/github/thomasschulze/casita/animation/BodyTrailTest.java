// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.Random;

/** The body trails its fast motions on two springs, and leaves the slow ones alone. Looked at fully loose, whatever the house is. */
public final class BodyTrailTest {
    private static final long FRAME_MS = 16;

    /** What moves the house: shapes a fresh pose at a moment. */
    private interface Motion {
        void shape(long ms, Pose.Builder pose);
    }

    public static void main(String[] args) {
        theTopIsLeftBehindAFastLeanAndSettles();
        itTrailsABendAndASlideTheSameWay();
        whatIsSlowLeavesTheBodyExactlyAsItIs();
        theFrameRateMakesNoDifference();
        aSmoothMotionTrailsWithoutAJump();
        theGlideAsideTrailsLess();
        aSomersaultDoesNotCurlUp();
        mirroredItTrailsTheSameWayOnScreen();
        theSameMomentTwiceAddsTheSame();
        afterAGapItStartsAtRest();
        aStalledFrameDoesNotKick();
        halfAsLooseIsHalfTheCurve();
        System.out.println("BodyTrailTest passed");
    }

    /** Leaning 10 degrees to the right in 0.2 s, the top stays behind to the left, comes past rest once, in an S on the way, and is still. */
    static void theTopIsLeftBehindAFastLeanAndSettles() {
        BodyTrail trail = new BodyTrail(1);
        float least = 0, most = 0;
        int turns = 0, inAnS = 0;
        float side = 0;
        for (long ms = 0; ms <= 1000; ms += FRAME_MS) {
            Pose.Builder pose = trailed(trail, ms, lean(200));
            float upper = (pose.bend() - pose.counterBend()) / 2, lower = (pose.bend() + pose.counterBend()) / 2;
            if (ms <= 150) least = Math.min(least, pose.bend());
            most = Math.max(most, pose.bend());
            if (upper >= 0.1f && lower <= -0.1f) inAnS++;
            if (Math.abs(pose.bend()) > 0.1f) { // Less than that is less than half a drawn step.
                if (pose.bend() * side < 0) turns++;
                side = pose.bend();
            }
            if (ms >= 200 + 400) assert pose.bend() == 0 && pose.counterBend() == 0 : "exactly still again at " + ms + ": " + pose.bend();
        }
        assert least < -1 : "the top is behind within 150 ms: " + least;
        assert turns == 1 && most > 0.1f && most < 1 : "past rest once, a little: " + turns + " times, by " + most;
        assert inAnS >= 1 : "an S on the way back";
    }

    static void itTrailsABendAndASlideTheSameWay() {
        assert mostTrailed((ms, pose) -> pose.bend(0.1f * Math.min(ms, 200))) < -1 : "bending right";
        assert mostTrailed((ms, pose) -> pose.offset(0.001f * Math.min(ms, 200), 0)) < -1 : "sliding right";
        assert mostTrailed((ms, pose) -> pose.offset(-0.001f * Math.min(ms, 200), 0)) > 1 : "sliding left";
        assert mostTrailed((ms, pose) -> pose.offset(0, 0.001f * Math.min(ms, 200))) == 0 : "straight down there is nothing to trail";
        assert mostTrailed((ms, pose) -> pose.size(1 - 0.0008f * Math.min(ms, 200))) == 0 : "nor as it shrinks";
    }

    /** The calm house, minutes long, with its breath, its sway and its leans after far looks; the nod; the bop to music. */
    static void whatIsSlowLeavesTheBodyExactlyAsItIs() {
        CasitaAnimator calm = new CasitaAnimator(new Random(3));
        Pose.Builder pose = new Pose.Builder();
        BodyTrail trail = new BodyTrail(1);
        for (long ms = 0; ms < 600_000; ms += FRAME_MS) {
            calm.poseInto(ms, Phase.IDLE, 0, MouthDrive.VOICE_LEVEL, pose);
            assertUntouched("calm", trail, ms, pose);
        }
        for (Phase phase : new Phase[] {Phase.THINKING, Phase.SLEEPING, Phase.DOZING}) {
            CasitaAnimator animator = new CasitaAnimator(new Random(3));
            trail.reset();
            for (long ms = 0; ms < 60_000; ms += FRAME_MS) {
                animator.poseInto(ms, phase, 0, MouthDrive.VOICE_LEVEL, pose);
                assertUntouched(phase.toString(), trail, ms, pose);
            }
        }
        CasitaAnimator speaking = new CasitaAnimator(new Random(3));
        trail.reset();
        for (long ms = 0; ms < 60_000; ms += FRAME_MS) {
            speaking.poseInto(ms, Phase.SPEAKING, 0, MouthDrive.BABBLE, pose);
            assertUntouched("speaking, nods and all", trail, ms, pose);
        }
        MusicBop bop = new MusicBop();
        trail.reset();
        for (long ms = 0; ms < 60_000; ms += FRAME_MS) {
            bop.follow(true, FRAME_MS / 1000f);
            bop.shape(pose.reset(), ms / 1000f, 1, false);
            assertUntouched("bopping", trail, ms, pose);
        }
    }

    private static void assertUntouched(String what, BodyTrail trail, long ms, Pose.Builder pose) {
        float bend = pose.bend();
        trail.apply(ms, pose);
        assert pose.bend() == bend && pose.counterBend() == 0 : what + " at " + ms + ": " + (pose.bend() - bend);
    }

    static void theFrameRateMakesNoDifference() {
        float[] slow = sampled(30), usual = sampled(60), quick = sampled(120);
        for (int i = 0; i < usual.length; i++) {
            assert Math.abs(slow[i] - usual[i]) < 0.1f && Math.abs(quick[i] - usual[i]) < 0.1f
                    : "after " + 100 * i + " ms: " + slow[i] + " at 30, " + usual[i] + " at 60, " + quick[i] + " at 120 frames a second";
        }
    }

    /** The trail of a 0.3 s lean every 100 ms, at {@code rate} frames a second. */
    private static float[] sampled(int rate) {
        BodyTrail trail = new BodyTrail(1);
        float[] bends = new float[10];
        for (int frame = 0; frame <= rate; frame++) {
            float bend = trailed(trail, Math.round(frame * 1000.0 / rate), lean(300)).bend();
            if (frame % (rate / 10) == 0 && frame < rate) bends[frame / (rate / 10)] = bend;
        }
        return bends;
    }

    static void aSmoothMotionTrailsWithoutAJump() {
        BodyTrail trail = new BodyTrail(1);
        float before = 0;
        for (long ms = 0; ms <= 1000; ms += FRAME_MS) {
            float bend = trailed(trail, ms, lean(200)).bend();
            assert Math.abs(bend - before) < 1.6f : "from " + before + " to " + bend + " at " + ms;
            before = bend;
        }
    }

    /** Gliding left for a result panel, the top trails less than 3 degrees and hardly swings past, so the house does not wobble there. */
    static void theGlideAsideTrailsLess() {
        BodyTrail trail = new BodyTrail(1);
        StepAside glide = new StepAside();
        float most = 0, past = 0;
        glide.amountAt(0, false);
        for (long ms = FRAME_MS; ms <= 1500; ms += FRAME_MS) {
            Pose.Builder pose = new Pose.Builder();
            trail.apply(ms, pose, -0.6f * glide.amountAt(ms, true), 0);
            most = Math.max(most, pose.bend());
            past = Math.min(past, pose.bend());
            if (ms > StepAside.DURATION_MS + 400) assert pose.bend() == 0 : "still at " + ms;
        }
        assert most > 1 && most < 3 : "trails to the right by " + most;
        assert past > -0.25f : "hardly past rest: " + past;
    }

    static void aSomersaultDoesNotCurlUp() {
        BodyTrail trail = new BodyTrail(1);
        for (long ms = 0; ms < Trick.FLIP.durationMillis(); ms += FRAME_MS) {
            Pose.Builder pose = ShowAnimatorTest.shaped(Trick.FLIP, ms).toBuilder();
            trail.apply(ms, pose);
            boolean tipped = pose.tilt() > 20 && pose.tilt() < 340;
            assert Math.abs(pose.bend()) < (tipped ? 3 : 5) : "curls by " + pose.bend() + " at " + pose.tilt() + "°";
        }
    }

    static void mirroredItTrailsTheSameWayOnScreen() {
        Motion slide = (ms, pose) -> pose.offset(0.001f * Math.min(ms, 200), 0);
        float facing = mostTrailed(slide), mirrored = mostTrailed((ms, pose) -> { slide.shape(ms, pose); pose.turnWidth(-1); });
        assert facing == mirrored : facing + ", " + mirrored;
    }

    static void theSameMomentTwiceAddsTheSame() {
        BodyTrail trail = new BodyTrail(1);
        for (long ms = 0; ms <= 300; ms += FRAME_MS) {
            Pose.Builder first = trailed(trail, ms, lean(200)), again = trailed(trail, ms, lean(200));
            assert first.bend() == again.bend() && first.counterBend() == again.counterBend() : ms;
        }
    }

    static void afterAGapItStartsAtRest() {
        BodyTrail trail = new BodyTrail(1);
        for (long ms = 0; ms <= 160; ms += FRAME_MS) trailed(trail, ms, lean(200));
        Pose.Builder back = trailed(trail, 160 + CasitaAnimator.FRESH_START_AFTER_MS + 1, (ms, pose) -> pose.tilt(-10));
        assert back.bend() == 0 && back.counterBend() == 0 : back.bend();
        for (long ms = 5000; ms <= 5160; ms += FRAME_MS) trailed(trail, ms, (at, pose) -> pose.tilt(0.05f * (at - 5000)));
        trail.reset();
        assert trailed(trail, 5176, (ms, pose) -> pose.tilt(30)).bend() == 0 : "and after a reset";
    }

    /** A frame that comes half a second late sees the motion in between as slow, and never more than a fast one pulls. */
    static void aStalledFrameDoesNotKick() {
        BodyTrail trail = new BodyTrail(1);
        trailed(trail, 0, (ms, pose) -> pose.tilt(0));
        float most = 0;
        for (long ms = 500; ms < 1500; ms += FRAME_MS) most = Math.max(most, Math.abs(trailed(trail, ms, (at, pose) -> pose.tilt(60)).bend()));
        assert most <= 8.1f : "no further than the cap: " + most;
    }

    static void halfAsLooseIsHalfTheCurve() {
        BodyTrail loose = new BodyTrail(1), half = new BodyTrail(0.5f), stiff = new BodyTrail(0);
        for (long ms = 0; ms <= 600; ms += FRAME_MS) {
            Pose.Builder a = trailed(loose, ms, lean(200)), b = trailed(half, ms, lean(200)), c = trailed(stiff, ms, lean(200));
            assert Math.abs(a.bend() / 2 - b.bend()) < 1e-5f && Math.abs(a.counterBend() / 2 - b.counterBend()) < 1e-5f : ms;
            assert c.bend() == 0 && c.counterBend() == 0 : ms;
        }
    }

    /** A lean of 10 degrees to the right that starts and stops softly, within {@code durationMs}. */
    private static Motion lean(long durationMs) { return (ms, pose) -> pose.tilt(10 * Easing.smooth(ms / (float) durationMs)); }

    private static Pose.Builder trailed(BodyTrail trail, long ms, Motion motion) {
        Pose.Builder pose = new Pose.Builder();
        motion.shape(ms, pose);
        trail.apply(ms, pose);
        return pose;
    }

    /** The farthest the body trails during the first 200 ms of {@code motion}, in degrees, negative to the left. */
    private static float mostTrailed(Motion motion) {
        BodyTrail trail = new BodyTrail(1);
        float most = 0;
        for (long ms = 0; ms <= 200; ms += FRAME_MS) {
            Pose.Builder pose = new Pose.Builder();
            motion.shape(ms, pose);
            float own = pose.bend();
            trail.apply(ms, pose);
            if (Math.abs(pose.bend() - own) > Math.abs(most)) most = pose.bend() - own;
        }
        return most;
    }
}
