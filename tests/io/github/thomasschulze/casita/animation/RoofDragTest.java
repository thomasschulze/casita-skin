// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** The roof's tip dips on a sharp stop going down, never past its cap and never sideways, and comes back to rest. */
public class RoofDragTest {
    private static final long FRAME_MS = 16, LANDED_AT = 208;

    public static void main(String[] args) {
        aHouseAtRestKeepsItsExactShape();
        leansBendsAndSlidesLeaveTheTipInPlace();
        itSettlesBackToTheExactShapeSoonAfterALanding();
        itNeverPassesItsCap();
        aSharpStopOnTheWayDownDipsTheTipButOneOnTheWayUpDoesNot();
        aChangeOfSizeIsNoLanding();
        glidingDownForAPanelDipsAsAFallDoes();
        theSameMomentTwiceGivesTheSameDip();
        afterAGapItStartsAtRest();
        aStalledFrameDoesNotKick();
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

    /** Moving sideways the whole body trails (see {@link BodyTrail}), not the tip on its own. */
    static void leansBendsAndSlidesLeaveTheTipInPlace() {
        RoofDrag drag = new RoofDrag();
        Pose.Builder pose = new Pose.Builder();
        for (long ms = 0; ms < 1000; ms += FRAME_MS) {
            float swing = (float) Math.sin(ms / 60.0);
            drag.apply(ms, pose.reset().bend(10 * swing).offset(0.2f * swing, 0));
            assert pose.roofDragX() == 0 && pose.roofDragY() == 0 : "bending and sliding at " + ms;
            drag.apply(ms, pose.reset().tilt(10 * swing));
            assert pose.roofDragX() == 0 : "leaning at " + ms;
        }
    }

    static void itSettlesBackToTheExactShapeSoonAfterALanding() {
        RoofDrag drag = new RoofDrag();
        Pose.Builder pose = new Pose.Builder();
        float deepest = 0;
        for (long ms = 0; ms <= 700; ms += FRAME_MS) {
            drag.apply(ms, falling(pose, ms));
            deepest = Math.max(deepest, pose.roofDragY());
            if (ms > LANDED_AT + 150) assert Math.abs(pose.roofDragY()) < 0.15f * deepest : "settled 150 ms after the landing: " + pose.roofDragY() + " of " + deepest;
            if (ms > LANDED_AT + 400) assert pose.roofDragY() == 0 : "exactly at rest at " + ms + ": " + pose.roofDragY();
        }
    }

    static void itNeverPassesItsCap() {
        RoofDrag drag = new RoofDrag();
        Pose.Builder pose = new Pose.Builder();
        for (long ms = 0; ms < 3000; ms += FRAME_MS) {
            // Wild motion: whole house widths a frame, spinning, falling and stopping dead.
            float wild = (ms / FRAME_MS) % 2 == 0 ? 1 : -1;
            drag.apply(ms, pose.reset().tilt(wild * 90).offset(wild, (ms / 160) % 2 == 0 ? 0.05f * (ms % 160) : 0));
            assert Math.abs(pose.roofDragY()) <= RoofDrag.CAP : "capped at " + ms + ": " + pose.roofDragY();
        }
    }

    /** In portrait the figure glides down below a result panel: stopping dead there would dip the tip as a landing does. */
    static void glidingDownForAPanelDipsAsAFallDoes() {
        RoofDrag falls = new RoofDrag(), glides = new RoofDrag();
        Pose.Builder fallen = new Pose.Builder(), glided = new Pose.Builder();
        for (long ms = 0; ms <= 400; ms += FRAME_MS) {
            falls.apply(ms, falling(fallen, ms));
            glides.apply(ms, glided.reset(), 0, falling(new Pose.Builder(), ms).offsetY());
            assert fallen.roofDragY() == glided.roofDragY() : "at " + ms;
        }
    }

    static void theSameMomentTwiceGivesTheSameDip() {
        RoofDrag drag = new RoofDrag(), twice = new RoofDrag();
        Pose.Builder pose = new Pose.Builder(), other = new Pose.Builder();
        for (long ms = 0; ms <= 400; ms += FRAME_MS) {
            drag.apply(ms, falling(pose, ms));
            twice.apply(ms, falling(other, ms));
            twice.apply(ms, falling(other, ms));
            assert pose.roofDragY() == other.roofDragY() : "at " + ms;
        }
    }

    /** A frame late by a few hundred milliseconds measures the fall over the whole gap, so it is no sharp stop. */
    static void aStalledFrameDoesNotKick() {
        RoofDrag drag = new RoofDrag();
        Pose.Builder pose = new Pose.Builder();
        long ms = 0;
        for (; ms <= 500; ms += FRAME_MS) drag.apply(ms, pose.reset().offset(0, 0.0004f * ms));
        ms += 400;
        drag.apply(ms, pose.reset().offset(0, 0.0004f * ms));
        assert Math.abs(pose.roofDragY()) < 0.001f : "no kick after a stall: " + pose.roofDragY();
    }

    static void afterAGapItStartsAtRest() {
        RoofDrag drag = new RoofDrag();
        Pose.Builder pose = new Pose.Builder();
        for (long ms = 0; ms <= LANDED_AT + 40; ms += FRAME_MS) drag.apply(ms, falling(pose, ms));
        assert pose.roofDragY() != 0;
        drag.apply(5000, pose.reset().offset(0, -1));
        assert pose.roofDragY() == 0 : "a fresh start, however far the house moved: " + pose.roofDragY();
    }

    /** Falling at 2 house widths a second until {@link #LANDED_AT}, then standing. */
    private static Pose.Builder falling(Pose.Builder pose, long ms) {
        return pose.reset().offset(0, -0.002f * Math.max(0, LANDED_AT - ms));
    }
}
