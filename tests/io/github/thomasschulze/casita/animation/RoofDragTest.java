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
        aChangeOfSizeIsNoLanding();
        theSameMomentTwiceGivesTheSameDrag();
        afterAGapItStartsAtRest();
        aStalledFrameDoesNotKick();
        turningOverKeepsTheTipWhereItIs();
        theTipLagsBehindAFastBend();
        aSwayTooSlowToShowLeavesTheRoofExact();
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

    /** Whipping its top right, as the sneeze does, the bent body swings its tip right, and the tip trails to the left. */
    static void theTipLagsBehindAFastBend() {
        RoofDrag drag = new RoofDrag();
        Pose.Builder pose = new Pose.Builder();
        for (long ms = 0; ms <= 128; ms += FRAME_MS) drag.apply(ms, pose.reset().bend(0.11f * ms));
        assert pose.roofDragX() < -0.01f : "lags left: " + pose.roofDragX();
        for (long ms = 0; ms <= 128; ms += FRAME_MS) drag.apply(10_000 + ms, pose.reset().bend(-0.11f * ms));
        assert pose.roofDragX() > 0.01f : "bending left it lags right: " + pose.roofDragX();
    }

    /** The calm house's 2.5 degree bend sway over 15.5 s, or a lean as slow, pulls the tip too little to show: none at all. */
    static void aSwayTooSlowToShowLeavesTheRoofExact() {
        RoofDrag drag = new RoofDrag();
        Pose.Builder pose = new Pose.Builder();
        for (long ms = 0; ms < 600_000; ms += FRAME_MS) {
            float sway = IdleGesture.SWAY.at(ms / 1000f);
            drag.apply(ms, pose.reset().bend(IdleGesture.SWAY_BEND * sway).tilt(0.5f * sway));
            assert pose.roofDragX() == 0 && pose.roofDragY() == 0 : "still at " + ms + ": " + pose.roofDragX();
        }
    }

    static void theTipLagsBehindASlideAndAMirroredOneTheOtherWay() {
        RoofDrag drag = new RoofDrag();
        Pose.Builder pose = new Pose.Builder();
        for (long ms = 0; ms <= 250; ms += FRAME_MS) drag.apply(ms, pose.reset().offset(0.002f * ms, 0));
        assert pose.roofDragX() < -0.01f : "sliding right it lags left: " + pose.roofDragX();
        // The whole figure moving across the screen, as it steps aside, drags it the same way.
        for (long ms = 0; ms <= 250; ms += FRAME_MS) drag.apply(5_000 + ms, pose.reset(), 0.002f * ms, 0);
        assert pose.roofDragX() < -0.01f : "the figure moving right lags left: " + pose.roofDragX();
        // Turned to its mirror side the body's x runs the other way on screen, so the same lag is a positive x.
        for (long ms = 0; ms <= 250; ms += FRAME_MS) drag.apply(10_000 + ms, pose.reset().offset(0.002f * ms, 0).turnWidth(-1));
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
        for (; ms < stoppedAt + 150; ms += FRAME_MS) drag.apply(ms, pose.reset().tilt(held));
        assert Math.abs(pose.roofDragX()) < 0.1f * atStop : "settled 150 ms after the stop: " + pose.roofDragX() + " of " + atStop;
        for (; ms < stoppedAt + 400; ms += FRAME_MS) drag.apply(ms, pose.reset().tilt(held));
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

    /** The somersault shrinks as it turns, high in the air: only its real landing dips the tip. */
    static void aChangeOfSizeIsNoLanding() {
        RoofDrag drag = new RoofDrag();
        long touchDown = FlipAct.TAKE_OFF_MS + FlipAct.AIR_MS;
        float deepestInTheAir = 0, deepestLanding = 0;
        for (long ms = 0; ms < Trick.FLIP.durationMillis(); ms += 16) {
            Pose.Builder pose = ShowAnimatorTest.shaped(Trick.FLIP, ms).toBuilder();
            drag.apply(ms, pose);
            if (ms > FlipAct.TAKE_OFF_MS + 200 && ms < touchDown) deepestInTheAir = Math.max(deepestInTheAir, Math.abs(pose.roofDragY()));
            else if (ms >= touchDown) deepestLanding = Math.max(deepestLanding, pose.roofDragY());
        }
        assert deepestInTheAir < 0.00125f : "less than half a drawn step in the air: " + deepestInTheAir;
        assert deepestLanding > 0.005f : "dips as it lands: " + deepestLanding;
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

    /** A frame late by a few hundred milliseconds measures the motion over the whole gap, so the tip does not jump. */
    static void aStalledFrameDoesNotKick() {
        RoofDrag drag = new RoofDrag();
        Pose.Builder pose = new Pose.Builder();
        long ms = 0;
        for (; ms <= 500; ms += FRAME_MS) drag.apply(ms, pose.reset().tilt(0.01f * ms));
        float steady = pose.roofDragX();
        ms += 400;
        drag.apply(ms, pose.reset().tilt(0.01f * ms));
        assert Math.abs(pose.roofDragX()) < 1.5f * Math.abs(steady) : "no kick after a stall: " + pose.roofDragX() + " vs " + steady;
    }

    /** Spinning edge-on to its mirror side mid-slide, the lag stays on the same side of the screen. */
    static void turningOverKeepsTheTipWhereItIs() {
        RoofDrag drag = new RoofDrag();
        Pose.Builder pose = new Pose.Builder();
        for (long ms = 0; ms <= 250; ms += FRAME_MS) drag.apply(ms, pose.reset().offset(0.002f * ms, 0).turnWidth(0.05f));
        float before = pose.roofDragX();
        drag.apply(266, pose.reset().offset(0.002f * 266, 0).turnWidth(-0.05f));
        assert before < 0 && pose.roofDragX() > 0 : "the same screen side, so the opposite body side: " + before + " then " + pose.roofDragX();
        assert Math.abs(pose.roofDragX() + before) < 0.2f * Math.abs(before) : "and about as far";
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
