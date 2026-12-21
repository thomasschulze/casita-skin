// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

public final class PoseSmootherTest {
    private static final float FRAME = 1f / 60f;

    public static void main(String[] args) {
        takesTheFirstTargetAsItIs();
        theEyesLeadTheBodyFollowsAndTheGreySettlesLast();
        thirtyAndSixtyFramesASecondArriveAlike();
        theLeanEasesOutOfItsOldPoseAndIntoTheNew();
        theLeanSettlesWithoutOvershootAtAnyFrameRate();
        resetForgetsTheLeansSpeed();
        theBendRidesTheLeansSpring();
        theSizeEasesWithTheSquash();
        theGazeEasesOnlyAfterItIsRetargeted();
        System.out.println("PoseSmootherTest passed");
    }

    static void takesTheFirstTargetAsItIs() {
        PoseSmoother smoother = new PoseSmoother();
        Pose.Builder target = moved();
        smoother.follow(target, FRAME);
        assert target.tilt() == 10 && target.lookX() == 1 && target.sleepiness() == 1;
    }

    static void theEyesLeadTheBodyFollowsAndTheGreySettlesLast() {
        PoseSmoother smoother = new PoseSmoother();
        smoother.follow(new Pose.Builder(), FRAME);
        Pose.Builder pose = moved();
        smoother.retarget();
        smoother.follow(pose, FRAME);
        float look = pose.lookX(), face = (pose.eyeSize() - 1) / 0.5f, mass = (pose.scaleY() - 1) / 0.1f, grey = pose.sleepiness();
        assert look > face && face > mass && mass > grey : look + " " + face + " " + mass + " " + grey;
        assert Math.abs(pose.offsetY() / -0.1f - mass) < 1e-5f : "the bounce's lift moves with its squash, so they stay in step with the voice";
        for (int frame = 1; frame < 6; frame++) smoother.follow(pose = moved(), FRAME);
        float lean = pose.tilt() / 10;
        assert lean > pose.sleepiness() && lean < (pose.eyeSize() - 1) / 0.5f : "after 0.1 s the lean is between the face and the grey: " + lean;
        for (int frame = 0; frame < 60; frame++) smoother.follow(pose = moved(), FRAME);
        assert pose.lookX() > 0.999f && pose.tilt() > 9.99f && pose.sleepiness() > 0.99f : "all arrive within a second";
    }

    static void thirtyAndSixtyFramesASecondArriveAlike() {
        PoseSmoother atSixty = new PoseSmoother(), atThirty = new PoseSmoother();
        atSixty.follow(new Pose.Builder(), FRAME);
        atThirty.follow(new Pose.Builder(), FRAME);
        Pose.Builder sixty = null, thirty = null;
        atSixty.retarget();
        atThirty.retarget();
        for (int frame = 0; frame < 12; frame++) {
            atSixty.follow(sixty = moved(), FRAME);
            if (frame % 2 == 1) atThirty.follow(thirty = moved(), 2 * FRAME);
        }
        assert Math.abs(sixty.lookX() - thirty.lookX()) < 1e-4f && Math.abs(sixty.sleepiness() - thirty.sleepiness()) < 1e-4f;
    }

    /** Slow in and slow out: the lean gathers speed before it covers the way, and is there in about 0.2 s. */
    static void theLeanEasesOutOfItsOldPoseAndIntoTheNew() {
        PoseSmoother smoother = new PoseSmoother();
        smoother.follow(new Pose.Builder(), FRAME);
        float[] tilt = new float[60];
        for (int frame = 0; frame < tilt.length; frame++) {
            Pose.Builder pose = new Pose.Builder().tilt(10).offset(0.1f, 0);
            smoother.follow(pose, FRAME);
            tilt[frame] = pose.tilt();
            assert Math.abs(pose.offsetX() / 0.1f - tilt[frame] / 10) < 1e-4f : "the sideways offset moves with the lean";
        }
        assert tilt[0] < tilt[2] - tilt[1] : "the first step is the smallest: " + tilt[0] + ", then " + (tilt[2] - tilt[1]);
        int ninetyPercent = 0;
        while (tilt[ninetyPercent] < 9) ninetyPercent++;
        float seconds = (ninetyPercent + 1) * FRAME;
        assert seconds > 0.16f && seconds < 0.23f : "90 % of the way after " + seconds + " s";
    }

    static void theLeanSettlesWithoutOvershootAtAnyFrameRate() {
        PoseSmoother atSixty = new PoseSmoother(), atThirty = new PoseSmoother();
        atSixty.follow(new Pose.Builder(), FRAME);
        atThirty.follow(new Pose.Builder(), FRAME);
        Pose.Builder sixty = null, thirty = null;
        for (int frame = 0; frame < 120; frame++) {
            atSixty.follow(sixty = new Pose.Builder().tilt(10), FRAME);
            assert sixty.tilt() <= 10 : "never past the target: " + sixty.tilt();
            if (frame % 2 == 1) {
                atThirty.follow(thirty = new Pose.Builder().tilt(10), 2 * FRAME);
                assert Math.abs(sixty.tilt() - thirty.tilt()) < 0.05f : "30 and 60 frames a second agree: " + sixty.tilt() + " " + thirty.tilt();
            }
        }
    }

    static void resetForgetsTheLeansSpeed() {
        PoseSmoother smoother = new PoseSmoother();
        smoother.follow(new Pose.Builder(), FRAME);
        for (int frame = 0; frame < 5; frame++) smoother.follow(new Pose.Builder().tilt(10), FRAME);
        smoother.reset();
        Pose.Builder still = new Pose.Builder().tilt(3);
        smoother.follow(still, FRAME);
        smoother.follow(still = new Pose.Builder().tilt(3), FRAME);
        assert still.tilt() == 3 : "taken as it is, and no speed carried over: " + still.tilt();
    }

    /** The bend is a lean along a curve: it gathers speed and settles exactly as the lean does, and forgets it on reset. */
    static void theBendRidesTheLeansSpring() {
        PoseSmoother smoother = new PoseSmoother();
        smoother.follow(new Pose.Builder(), FRAME);
        for (int frame = 0; frame < 40; frame++) {
            Pose.Builder pose = new Pose.Builder().tilt(10).bend(10);
            smoother.follow(pose, FRAME);
            assert pose.bend() == pose.tilt() : "frame " + frame + ": bend " + pose.bend() + ", tilt " + pose.tilt();
        }
        smoother.reset();
        Pose.Builder still = new Pose.Builder().bend(-4);
        smoother.follow(still, FRAME);
        smoother.follow(still = new Pose.Builder().bend(-4), FRAME);
        assert still.bend() == -4 : "taken as it is after a reset: " + still.bend();
    }

    /** A gaze that moves by itself passes as it is; only what lies between two gestures' gazes is eased away, at any frame rate alike. */
    static void theGazeEasesOnlyAfterItIsRetargeted() {
        PoseSmoother atSixty = new PoseSmoother(), atThirty = new PoseSmoother();
        for (PoseSmoother smoother : new PoseSmoother[] {atSixty, atThirty}) {
            smoother.follow(new Pose.Builder(), FRAME);
            Pose.Builder dart = new Pose.Builder().look(0.2f, -0.1f);
            smoother.follow(dart, FRAME);
            assert dart.lookX() == 0.2f && dart.lookY() == -0.1f : "a dart is not rounded off";
            smoother.retarget();
        }
        for (int frame = 0; frame < 12; frame++) {
            Pose.Builder sixty = new Pose.Builder().look(1, 0.5f);
            atSixty.follow(sixty, FRAME);
            if (frame == 0) assert Math.abs(sixty.lookX() - (0.2f + 0.8f * PoseSmoother.LOOK_RATE)) < 1e-5f : "eases from where it looked: " + sixty.lookX();
            if (frame % 2 == 0) continue;
            Pose.Builder thirty = new Pose.Builder().look(1, 0.5f);
            atThirty.follow(thirty, 2 * FRAME);
            assert Math.abs(sixty.lookX() - thirty.lookX()) < 1e-4f && Math.abs(sixty.lookY() - thirty.lookY()) < 1e-4f : "30 and 60 frames a second agree";
        }
        atSixty.retarget();
        atSixty.reset();
        Pose.Builder fresh = new Pose.Builder().look(-0.4f, 0);
        atSixty.follow(fresh, FRAME);
        assert fresh.lookX() == -0.4f : "after a reset the gaze is taken as it is";
    }

    static void theSizeEasesWithTheSquash() {
        PoseSmoother smoother = new PoseSmoother();
        smoother.follow(new Pose.Builder(), FRAME);
        for (int frame = 0; frame < 20; frame++) {
            Pose.Builder pose = new Pose.Builder().scale(1, 1.1f).size(1.1f);
            smoother.follow(pose, FRAME);
            assert pose.size() == pose.scaleY() && pose.size() > 1 && pose.size() < 1.1f : "frame " + frame + ": " + pose.size();
        }
    }

    /** A target with every eased part moved: tilt 10, look 1, eyes half as large again, a 10 % stretch, lifted, fully asleep. */
    private static Pose.Builder moved() {
        return new Pose.Builder().tilt(10).offset(0, -0.1f).look(1, 0).eyeSize(1.5f).scale(1, 1.1f).sleepiness(1);
    }
}
