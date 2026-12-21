// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** The roof's tip dips on a sharp stop going down, never past its cap and never sideways, and comes back to rest. */
public class RoofDipTest {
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
        System.out.println("RoofDipTest passed");
    }

    static void aHouseAtRestKeepsItsExactShape() {
        RoofDip dip = new RoofDip();
        Pose.Builder pose = new Pose.Builder();
        for (long ms = 0; ms < 2000; ms += FRAME_MS) {
            dip.apply(ms, pose.reset());
            assert pose.roofDip() == 0 : "at rest at " + ms;
        }
    }

    static void aSharpStopOnTheWayDownDipsTheTipButOneOnTheWayUpDoesNot() {
        RoofDip dip = new RoofDip();
        Pose.Builder pose = new Pose.Builder();
        long ms = 0;
        // Falling at 2 house widths a second, then landing dead.
        for (; ms <= 200; ms += FRAME_MS) dip.apply(ms, pose.reset().offset(0, -0.4f + 0.002f * ms));
        float landed = -0.4f + 0.002f * (ms - FRAME_MS), deepest = 0;
        for (long end = ms + 150; ms < end; ms += FRAME_MS) {
            dip.apply(ms, pose.reset().offset(0, landed));
            deepest = Math.max(deepest, pose.roofDip());
        }
        assert deepest > 0.01f : "dips on landing: " + deepest;

        dip = new RoofDip();
        float highest = 0;
        for (ms = 0; ms <= 200; ms += FRAME_MS) dip.apply(ms, pose.reset().offset(0, -0.002f * ms));
        for (long end = ms + 300; ms < end; ms += FRAME_MS) {
            dip.apply(ms, pose.reset().offset(0, -0.4f));
            highest = Math.max(highest, Math.abs(pose.roofDip()));
        }
        assert highest == 0 : "no dip when it stops rising: " + highest;
    }

    /** The somersault shrinks as it turns, high in the air: only its real landing dips the tip. */
    static void aChangeOfSizeIsNoLanding() {
        RoofDip dip = new RoofDip();
        long touchDown = FlipAct.TAKE_OFF_MS + FlipAct.AIR_MS;
        float deepestInTheAir = 0, deepestLanding = 0;
        for (long ms = 0; ms < Trick.FLIP.durationMillis(); ms += 16) {
            Pose.Builder pose = ShowAnimatorTest.shaped(Trick.FLIP, ms).toBuilder();
            dip.apply(ms, pose);
            if (ms > FlipAct.TAKE_OFF_MS + 200 && ms < touchDown) deepestInTheAir = Math.max(deepestInTheAir, Math.abs(pose.roofDip()));
            else if (ms >= touchDown) deepestLanding = Math.max(deepestLanding, pose.roofDip());
        }
        assert deepestInTheAir < 0.00125f : "less than half a drawn step in the air: " + deepestInTheAir;
        assert deepestLanding > 0.005f : "dips as it lands: " + deepestLanding;
    }

    /** Moving sideways the whole body trails (see {@link BodyTrail}), not the tip on its own. */
    static void leansBendsAndSlidesLeaveTheTipInPlace() {
        RoofDip sliding = new RoofDip(), leaning = new RoofDip();
        Pose.Builder pose = new Pose.Builder();
        for (long ms = 0; ms < 1000; ms += FRAME_MS) {
            float swing = (float) Math.sin(ms / 60.0);
            sliding.apply(ms, pose.reset().bend(10 * swing).offset(0.2f * swing, 0));
            assert pose.roofDip() == 0 : "bending and sliding at " + ms;
            leaning.apply(ms, pose.reset().tilt(10 * swing));
            assert pose.roofDip() == 0 : "leaning at " + ms;
        }
    }

    static void itSettlesBackToTheExactShapeSoonAfterALanding() {
        RoofDip dip = new RoofDip();
        Pose.Builder pose = new Pose.Builder();
        float deepest = 0;
        for (long ms = 0; ms <= 700; ms += FRAME_MS) {
            dip.apply(ms, falling(pose, ms));
            deepest = Math.max(deepest, pose.roofDip());
            if (ms > LANDED_AT + 150) assert Math.abs(pose.roofDip()) < 0.15f * deepest : "settled 150 ms after the landing: " + pose.roofDip() + " of " + deepest;
            if (ms > LANDED_AT + 400) assert pose.roofDip() == 0 : "exactly at rest at " + ms + ": " + pose.roofDip();
        }
    }

    static void itNeverPassesItsCap() {
        RoofDip dip = new RoofDip();
        Pose.Builder pose = new Pose.Builder();
        for (long ms = 0; ms < 3000; ms += FRAME_MS) {
            // Wild motion: whole house widths a frame, spinning, falling and stopping dead.
            float wild = (ms / FRAME_MS) % 2 == 0 ? 1 : -1;
            dip.apply(ms, pose.reset().tilt(wild * 90).offset(wild, (ms / 160) % 2 == 0 ? 0.05f * (ms % 160) : 0));
            assert Math.abs(pose.roofDip()) <= RoofDip.CAP : "capped at " + ms + ": " + pose.roofDip();
        }
    }

    /** In portrait the figure glides down below a result panel: stopping dead there would dip the tip as a landing does. */
    static void glidingDownForAPanelDipsAsAFallDoes() {
        RoofDip falls = new RoofDip(), glides = new RoofDip();
        Pose.Builder fallen = new Pose.Builder(), glided = new Pose.Builder();
        for (long ms = 0; ms <= 400; ms += FRAME_MS) {
            falls.apply(ms, falling(fallen, ms));
            glides.apply(ms, glided.reset(), 0, falling(new Pose.Builder(), ms).offsetY());
            assert fallen.roofDip() == glided.roofDip() : "at " + ms;
        }
    }

    static void theSameMomentTwiceGivesTheSameDip() {
        RoofDip dip = new RoofDip(), twice = new RoofDip();
        Pose.Builder pose = new Pose.Builder(), other = new Pose.Builder();
        for (long ms = 0; ms <= 400; ms += FRAME_MS) {
            dip.apply(ms, falling(pose, ms));
            twice.apply(ms, falling(other, ms));
            twice.apply(ms, falling(other, ms));
            assert pose.roofDip() == other.roofDip() : "at " + ms;
        }
    }

    /** A frame late by a few hundred milliseconds measures the fall over the whole gap, so it is no sharp stop. */
    static void aStalledFrameDoesNotKick() {
        RoofDip dip = new RoofDip();
        Pose.Builder pose = new Pose.Builder();
        long ms = 0;
        for (; ms <= 500; ms += FRAME_MS) dip.apply(ms, pose.reset().offset(0, 0.0004f * ms));
        ms += 400;
        dip.apply(ms, pose.reset().offset(0, 0.0004f * ms));
        assert Math.abs(pose.roofDip()) < 0.001f : "no kick after a stall: " + pose.roofDip();
    }

    static void afterAGapItStartsAtRest() {
        RoofDip dip = new RoofDip();
        Pose.Builder pose = new Pose.Builder();
        for (long ms = 0; ms <= LANDED_AT + 40; ms += FRAME_MS) dip.apply(ms, falling(pose, ms));
        assert pose.roofDip() != 0;
        dip.apply(5000, pose.reset().offset(0, -1));
        assert pose.roofDip() == 0 : "a fresh start, however far the house moved: " + pose.roofDip();
    }

    /** Falling at 2 house widths a second until {@link #LANDED_AT}, then standing. */
    private static Pose.Builder falling(Pose.Builder pose, long ms) {
        return pose.reset().offset(0, -0.002f * Math.max(0, LANDED_AT - ms));
    }
}
