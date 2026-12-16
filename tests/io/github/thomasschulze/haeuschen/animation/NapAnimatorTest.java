// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.animation;

import java.util.Random;

public final class NapAnimatorTest {
    public static void main(String[] args) {
        startsAsleepThenDozesAndSleepsAgain();
        dozingEyesAreASleepySlit();
        floatsInsideTheRoom();
        floatsAlsoWithoutBodyMotion();
        sameSeedSameFrames();
        System.out.println("NapAnimatorTest passed");
    }

    static void startsAsleepThenDozesAndSleepsAgain() {
        NapSchedule schedule = new NapSchedule(new Random(5));
        assert schedule.phaseAt(1000) == Phase.SLEEPING;
        assert schedule.phaseAt(1000 + NapSchedule.MIN_SLEEP_MS - 1) == Phase.SLEEPING : "sleeps at least 40 s";
        long dozeStart = -1, dozeEnd = -1;
        for (long ms = 1000; ms < 1000 + 2 * NapSchedule.MAX_SLEEP_MS; ms += 100) {
            Phase phase = schedule.phaseAt(ms);
            if (phase == Phase.DOZING && dozeStart < 0) dozeStart = ms;
            if (phase == Phase.SLEEPING && dozeStart >= 0) {
                dozeEnd = ms;
                break;
            }
        }
        assert dozeStart >= 1000 + NapSchedule.MIN_SLEEP_MS && dozeStart <= 1000 + NapSchedule.MAX_SLEEP_MS : dozeStart;
        long doze = dozeEnd - dozeStart;
        assert doze >= NapSchedule.MIN_DOZE_MS && doze <= NapSchedule.MAX_DOZE_MS + 100 : "dozes 5 to 8 s: " + doze;
        // A long gap, such as hours in the background, still lands on a valid phase.
        Phase later = schedule.phaseAt(10_000_000);
        assert later == Phase.SLEEPING || later == Phase.DOZING;
    }

    static void dozingEyesAreASleepySlit() {
        NapAnimator animator = new NapAnimator(new Random(5));
        NapFrame asleep = animator.frameAt(0);
        for (long ms = 0; ms < 3000; ms += 16) asleep = animator.frameAt(ms);
        assert asleep.phase() == Phase.SLEEPING;
        assert asleep.pose().eyeOpenness() < 0.05f && asleep.pose().snoreVisibility() > 0.9f : "asleep at first";
        // The gesture itself: open, but well short of awake, and drawn as eyes rather than closed lines (0.25).
        Pose dozing = new DozingGesture().target(new Moment(2, 0, 0, 0));
        assert dozing.eyeOpenness() > 0.25f && dozing.eyeOpenness() < 0.8f : dozing.eyeOpenness();
        assert dozing.snoreVisibility() == 0 && dozing.sleepiness() > 0 && dozing.sleepiness() < 1;
        assert dozing.mouth() == MouthShape.SOFT_SMILE;
        // Through the animator: some frame of the first doze has its eyes open to the slit.
        float widest = 0;
        boolean dozed = false;
        for (long ms = 3000; ms < NapSchedule.MAX_SLEEP_MS + NapSchedule.MAX_DOZE_MS; ms += 16) {
            NapFrame frame = animator.frameAt(ms);
            widest = Math.max(widest, frame.pose().eyeOpenness());
            dozed |= frame.phase() == Phase.DOZING;
        }
        assert dozed : "the frame says when it dozes";
        assert widest > 0.4f && widest <= DozingGesture.EYE_SLIT + 0.01f : "opens to the slit while dozing: " + widest;
    }

    static void floatsInsideTheRoom() {
        NapAnimator animator = new NapAnimator(new Random(2));
        float minX = 1, maxX = 0, minY = 1, maxY = 0;
        for (long ms = 0; ms < 400_000; ms += 250) {
            NapFrame frame = animator.frameAt(ms);
            assert frame.driftX() >= 0 && frame.driftX() <= 1 && frame.driftY() >= 0 && frame.driftY() <= 1;
            minX = Math.min(minX, frame.driftX());
            maxX = Math.max(maxX, frame.driftX());
            minY = Math.min(minY, frame.driftY());
            maxY = Math.max(maxY, frame.driftY());
        }
        assert maxX - minX > 0.9f && maxY - minY > 0.9f : "wanders over the whole room";
        NapFrame a = animator.frameAt(400_000), b = animator.frameAt(400_100);
        float step = Math.abs(a.driftX() - b.driftX()) + Math.abs(a.driftY() - b.driftY());
        assert step < 0.01f : "gently: " + step;
        assert near(animator.frameAt(401_000).seconds(), 401) : "seconds count from the first frame";
    }

    static void floatsAlsoWithoutBodyMotion() {
        NapAnimator animator = new NapAnimator(new Random(2));
        animator.setBodyMotionEnabled(false);
        NapFrame first = animator.frameAt(0), later = null;
        for (long ms = 0; ms <= 20_000; ms += 16) later = animator.frameAt(ms);
        assert later.pose().scaleY() == 1 && later.pose().tilt() == 0 : "no breathing";
        assert Math.abs(first.driftX() - later.driftX()) > 0.05f : "still floats";
    }

    static void sameSeedSameFrames() {
        NapAnimator a = new NapAnimator(new Random(9)), b = new NapAnimator(new Random(9));
        for (long ms = 0; ms < 120_000; ms += 33) {
            NapFrame x = a.frameAt(ms), y = b.frameAt(ms);
            assert x.pose().eyeOpenness() == y.pose().eyeOpenness() && x.driftX() == y.driftX() && x.driftY() == y.driftY();
        }
    }

    static boolean near(float a, float b) { return Math.abs(a - b) < 1e-3f; }
}
