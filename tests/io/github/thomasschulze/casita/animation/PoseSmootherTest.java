// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

public final class PoseSmootherTest {
    private static final float FRAME = 1f / 60f;

    public static void main(String[] args) {
        takesTheFirstTargetAsItIs();
        theEyesLeadTheBodyFollowsAndTheGreySettlesLast();
        thirtyAndSixtyFramesASecondArriveAlike();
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
        smoother.follow(pose, FRAME);
        float look = pose.lookX(), face = (pose.eyeSize() - 1) / 0.5f, body = pose.tilt() / 10;
        float mass = (pose.scaleY() - 1) / 0.1f, grey = pose.sleepiness();
        assert look > face && face > body && body > grey : look + " " + face + " " + body + " " + grey;
        assert Math.abs(mass - body) < 1e-5f : "the squash moves with the body, so the voice's pulse stays lively";
        for (int frame = 0; frame < 60; frame++) smoother.follow(pose = moved(), FRAME);
        assert pose.lookX() > 0.999f && pose.tilt() > 9.99f && pose.sleepiness() > 0.99f : "all arrive within a second";
    }

    static void thirtyAndSixtyFramesASecondArriveAlike() {
        PoseSmoother atSixty = new PoseSmoother(), atThirty = new PoseSmoother();
        atSixty.follow(new Pose.Builder(), FRAME);
        atThirty.follow(new Pose.Builder(), FRAME);
        Pose.Builder sixty = null, thirty = null;
        for (int frame = 0; frame < 12; frame++) {
            atSixty.follow(sixty = moved(), FRAME);
            if (frame % 2 == 1) atThirty.follow(thirty = moved(), 2 * FRAME);
        }
        assert Math.abs(sixty.lookX() - thirty.lookX()) < 1e-4f && Math.abs(sixty.sleepiness() - thirty.sleepiness()) < 1e-4f;
    }

    /** A target with every eased part moved: tilt 10, look 1, eyes half as large again, a 10 % stretch, fully asleep. */
    private static Pose.Builder moved() {
        return new Pose.Builder().tilt(10).look(1, 0).eyeSize(1.5f).scale(1, 1.1f).sleepiness(1);
    }
}
