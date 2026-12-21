// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** On the board and in the dances the body curves instead of tipping over stiffly: its floor stays down and its hips lead. */
public final class SCurveTest {
    public static void main(String[] args) {
        rollingTheFloorStaysFlatOnTheDeck();
        inTheOllieTheFloorTipsWithTheBoardAndTheTopStaysMoreUpright();
        theDancesCurveMoreThanTheyTip();
        theHipsLeadASwayThroughItsMiddle();
        theTwistTurnsTheMiddleFurtherThanTheTop();
        atNoStrengthEveryMoveLeavesThePoseAlone();
        System.out.println("SCurveTest passed");
    }

    /** From where it starts to roll until it crouches for the trick, the house stands flat on the level board and leans into the roll in an S. */
    static void rollingTheFloorStaysFlatOnTheDeck() {
        for (Trick trick : new Trick[] {Trick.KICKFLIP, Trick.OLLIE}) {
            long until = trick == Trick.KICKFLIP ? KickflipAct.CROUCH_AT_MS : OllieAct.CROUCH_AT_MS;
            float mostRight = 0, mostLeft = 0, lastX = shaped(trick, SkateRide.RIDE_AT_MS).offsetX();
            for (long ms = SkateRide.RIDE_AT_MS + 16; ms <= until; ms += 16) {
                Pose.Builder pose = shaped(trick, ms);
                assert pose.tilt() == 0 : trick + " tips by " + pose.tilt() + " at " + ms;
                float lean = turnAt(pose, 0.5f), rolled = pose.offsetX() - lastX;
                if (Math.abs(lean) > 0.5f && Math.abs(rolled) > 1e-3f) assert lean * rolled > 0 : trick + " leans into the roll at " + ms;
                if (Math.abs(lean) > 2) assert Math.abs(turnAt(pose, 1)) < 0.6f * Math.abs(lean) : trick + "'s top comes back upright at " + ms;
                mostRight = Math.max(mostRight, lean);
                mostLeft = Math.min(mostLeft, lean);
                lastX = pose.offsetX();
            }
            // It rolls across faster than it sets out, so it leans further one way.
            assert Math.min(mostRight, -mostLeft) > 2 && Math.max(mostRight, -mostLeft) > 4.5f : trick + " leans to " + mostRight + " and " + mostLeft;
        }
    }

    static void inTheOllieTheFloorTipsWithTheBoardAndTheTopStaysMoreUpright() {
        float steepest = 0, top = 0;
        for (long ms = OllieAct.POP_AT_MS; ms < OllieAct.LANDED_AT_MS; ms += 16) {
            Pose.Builder pose = shaped(Trick.OLLIE, ms);
            assert Math.abs(pose.tilt() - pose.build().skateboard().tilt()) < 1e-4f : "its floor lies on the deck at " + ms;
            if (pose.tilt() < steepest) {
                steepest = pose.tilt();
                top = turnAt(pose, 1);
            }
        }
        assert steepest < -17 && top < 0 && top > 0.5f * steepest : "tipped " + steepest + ", its top only " + top;
    }

    /** Where a dance leans furthest, less than half of the top's turn is the stiff tipping of the whole house. */
    static void theDancesCurveMoreThanTheyTip() {
        for (Motion dance : new Motion[] {SWAY, STEP_TOUCH, LEAN}) {
            Pose.Builder furthest = null;
            for (float beat = 0; beat < 4; beat += 0.02f) {
                Pose.Builder pose = at(dance, beat);
                if (furthest == null || Math.abs(turnAt(pose, 1)) > Math.abs(turnAt(furthest, 1))) furthest = pose;
            }
            assert Math.abs(turnAt(furthest, 1)) > 9 && Math.abs(furthest.tilt()) < 0.4f * Math.abs(turnAt(furthest, 1))
                    : "tips " + furthest.tilt() + " of " + turnAt(furthest, 1);
        }
    }

    /** As a sway passes upright the lower half already goes to the new side, and the top is still in the middle: an S. */
    static void theHipsLeadASwayThroughItsMiddle() {
        assertHipsLead(SWAY, 1, -1);
        assertHipsLead(SWAY, 2, 1);
        assertHipsLead(STEP_TOUCH, 2, -1);
        assertHipsLead(LEAN, 2, -1);
    }

    private static void assertHipsLead(Motion dance, float beat, int side) {
        Pose.Builder pose = at(dance, beat);
        assert side * turnAt(pose, 0.5f) > 2 && Math.abs(turnAt(pose, 1)) < 0.5f : "at beat " + beat + " the middle turns " + turnAt(pose, 0.5f) + ", the top " + turnAt(pose, 1);
    }

    static void theTwistTurnsTheMiddleFurtherThanTheTop() {
        Pose.Builder pose = at((beat, builder) -> DanceMove.TWIST.shape(beat, 1, builder), 0.25f);
        assert turnAt(pose, 0.5f) > 8 && turnAt(pose, 1) < 0.7f * turnAt(pose, 0.5f) : turnAt(pose, 0.5f) + ", " + turnAt(pose, 1);
    }

    static void atNoStrengthEveryMoveLeavesThePoseAlone() {
        Pose before = new Pose.Builder().tilt(2).bend(3).counterBend(-1).offset(0.1f, 0.05f).build();
        for (DanceMove move : DanceMove.values()) {
            for (float beat = 0; beat <= DanceMove.BEATS_PER_MOVE; beat += 0.1f) {
                Pose.Builder pose = before.toBuilder();
                move.shape(beat, 0, pose);
                assert pose.tilt() == 2 && pose.bend() == 3 && pose.counterBend() == -1 : move + " at " + beat;
                assert pose.offsetX() == 0.1f && pose.offsetY() == 0.05f : move + " at " + beat;
            }
        }
    }

    /** A dance, by the beat. */
    private interface Motion { void shape(float beat, Pose.Builder pose); }

    /** The dance act well into it, when it dances in full. */
    private static final Motion SWAY = (beat, pose) -> Trick.DANCE.act().shape((long) ((4 + beat) * DanceBeat.BEAT_MS), pose);
    private static final Motion STEP_TOUCH = (beat, pose) -> DanceMove.STEP_TOUCH.shape(beat, 1, pose);
    private static final Motion LEAN = (beat, pose) -> DanceMove.LEAN.shape(beat, 1, pose);

    private static Pose.Builder at(Motion dance, float beat) {
        Pose.Builder pose = new Pose.Builder();
        dance.shape(beat, pose);
        return pose;
    }

    private static Pose.Builder shaped(Trick trick, long ms) {
        Pose.Builder pose = new Pose.Builder();
        trick.act().shape(ms, pose);
        return pose;
    }

    /** How far the body has turned at {@code share} of its height, 0 at the floor and 1 at the roof's tip, in degrees. */
    private static float turnAt(Pose.Builder pose, float share) {
        return pose.tilt() + share * (pose.bend() + pose.counterBend() * (1 - share));
    }
}
