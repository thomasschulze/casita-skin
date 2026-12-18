// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** The roof's tip lags behind fast motion, dips on a sharp stop going down, never past its cap, and comes back to rest. */
public class RoofDragTest {
    private static final long FRAME_MS = 16;

    public static void main(String[] args) {
        aHouseAtRestKeepsItsExactShape();
        theTipLagsBehindAFastLean();
        theTipLagsBehindASlideAndAMirroredOneTheOtherWay();
        itSettlesBackToTheExactShapeSoonAfterAStop();
        itNeverPassesItsCap();
        aSharpStopOnTheWayDownDipsTheTipButOneOnTheWayUpDoesNot();
        theSameMomentTwiceGivesTheSameDrag();
        afterAGapItStartsAtRest();
        System.out.println("RoofDragTest passed");
    }

    static void aHouseAtRestKeepsItsExactShape() {
        RoofDrag drag = new RoofDrag();
        Pose.Builder pose = new Pose.Builder();
        for (long ms = 0; ms < 2000; ms += FRAME_MS) {
            drag.apply(ms, pose.reset());
            assert pose.roofDragX() == 0 && pose.roofDragY() == 0 : "at rest at " + ms;
        }
    }

    /** Leaning right at 60 degrees a second, the tip trails to the left, the far side of the lean. */
    static void theTipLagsBehindAFastLean() {
        RoofDrag drag = new RoofDrag();
        Pose.Builder pose = new Pose.Builder();
        for (long ms = 0; ms <= 250; ms += FRAME_MS) drag.apply(ms, pose.reset().tilt(0.06f * ms));
        assert pose.roofDragX() < -0.01f : "lags left: " + pose.roofDragX();
        for (long ms = 0; ms <= 250; ms += FRAME_MS) drag.apply(10_000 + ms, pose.reset().tilt(-0.06f * ms));
        assert pose.roofDragX() > 0.01f : "leaning left it lags right: " + pose.roofDragX();
    }

    static void theTipLagsBehindASlideAndAMirroredOneTheOtherWay() {
        RoofDrag drag = new RoofDrag();
        Pose.Builder pose = new Pose.Builder();
        for (long ms = 0; ms <= 250; ms += FRAME_MS) drag.apply(ms, pose.reset().offset(0.002f * ms, 0));
        assert pose.roofDragX() < -0.01f : "sliding right it lags left: " + pose.roofDragX();
        // Turned to its mirror side the body's x runs the other way on screen, so the same lag is a positive x.
        for (long ms = 0; ms <= 250; ms += FRAME_MS) drag.apply(10_000 + ms, pose.reset().offset(0.002f * ms, 0).scale(-1, 1));
        assert pose.roofDragX() > 0.01f : "mirrored: " + pose.roofDragX();
    }

    static void itSettlesBackToTheExactShapeSoonAfterAStop() {
        RoofDrag drag = new RoofDrag();
        Pose.Builder pose = new Pose.Builder();
        long ms = 0;
        for (; ms <= 250; ms += FRAME_MS) drag.apply(ms, pose.reset().tilt(0.06f * ms));
        float atStop = Math.abs(pose.roofDragX());
        float held = 0.06f * (ms - FRAME_MS);
        long stoppedAt = ms;
        for (; ms < stoppedAt + 200; ms += FRAME_MS) drag.apply(ms, pose.reset().tilt(held));
        assert Math.abs(pose.roofDragX()) < 0.25f * atStop : "mostly settled 200 ms after the stop: " + pose.roofDragX() + " of " + atStop;
        for (; ms < stoppedAt + 600; ms += FRAME_MS) drag.apply(ms, pose.reset().tilt(held));
        assert pose.roofDragX() == 0 && pose.roofDragY() == 0 : "exactly at rest: " + pose.roofDragX() + ", " + pose.roofDragY();
    }

    static void itNeverPassesItsCap() {
        RoofDrag drag = new RoofDrag();
        Pose.Builder pose = new Pose.Builder();
        for (long ms = 0; ms < 3000; ms += FRAME_MS) {
            // Wild motion: whole house widths a frame, spinning, falling and stopping dead.
            float wild = (ms / FRAME_MS) % 2 == 0 ? 1 : -1;
            drag.apply(ms, pose.reset().tilt(wild * 90).offset(wild, (ms / 160) % 2 == 0 ? 0.05f * (ms % 160) : 0));
            assert Math.abs(pose.roofDragX()) <= RoofDrag.CAP && Math.abs(pose.roofDragY()) <= RoofDrag.CAP
                    : "capped at " + ms + ": " + pose.roofDragX() + ", " + pose.roofDragY();
        }
    }

    static void aSharpStopOnTheWayDownDipsTheTipButOneOnTheWayUpDoesNot() {
        RoofDrag drag = new RoofDrag();
        Pose.Builder pose = new Pose.Builder();
        long ms = 0;
        // Falling at 2 house widths a second, then landing dead.
        for (; ms <= 200; ms += FRAME_MS) drag.apply(ms, pose.reset().offset(0, -0.4f + 0.002f * ms));
        float landed = -0.4f + 0.002f * (ms - FRAME_MS), deepest = 0;
        for (long end = ms + 150; ms < end; ms += FRAME_MS) {
            drag.apply(ms, pose.reset().offset(0, landed));
            deepest = Math.max(deepest, pose.roofDragY());
        }
        assert deepest > 0.01f : "dips on landing: " + deepest;

        drag = new RoofDrag();
        float highest = 0;
        for (ms = 0; ms <= 200; ms += FRAME_MS) drag.apply(ms, pose.reset().offset(0, -0.002f * ms));
        for (long end = ms + 300; ms < end; ms += FRAME_MS) {
            drag.apply(ms, pose.reset().offset(0, -0.4f));
            highest = Math.max(highest, Math.abs(pose.roofDragY()));
        }
        assert highest == 0 : "no dip when it stops rising: " + highest;
    }

    static void theSameMomentTwiceGivesTheSameDrag() {
        RoofDrag drag = new RoofDrag(), twice = new RoofDrag();
        Pose.Builder pose = new Pose.Builder(), other = new Pose.Builder();
        for (long ms = 0; ms <= 300; ms += FRAME_MS) {
            drag.apply(ms, pose.reset().tilt(0.06f * ms));
            twice.apply(ms, other.reset().tilt(0.06f * ms));
            twice.apply(ms, other.reset().tilt(0.06f * ms));
            assert pose.roofDragX() == other.roofDragX() && pose.roofDragY() == other.roofDragY() : "at " + ms;
        }
    }

    static void afterAGapItStartsAtRest() {
        RoofDrag drag = new RoofDrag();
        Pose.Builder pose = new Pose.Builder();
        for (long ms = 0; ms <= 250; ms += FRAME_MS) drag.apply(ms, pose.reset().tilt(0.06f * ms));
        assert pose.roofDragX() != 0;
        drag.apply(5000, pose.reset().tilt(-20));
        assert pose.roofDragX() == 0 && pose.roofDragY() == 0 : "a fresh start, however far the house moved: " + pose.roofDragX();
    }
}
