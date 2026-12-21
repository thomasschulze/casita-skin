// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** Everything that leaves the floor flies as gravity has it: up and down on a parabola, slowest at the top. */
public final class JumpTest {
    private static final int STEPS = 10;

    /** How high a house is, in house widths, at {@code share} (0 to 1) of its flight. */
    private interface Flight {
        float heightAt(float share);
    }

    public static void main(String[] args) {
        theArcLeavesFasterAndHangsLongerThanAHalfSine();
        everyJumpFallsAtOneRate();
        everyJumpKeepsItsHeight();
        System.out.println("JumpTest passed");
    }

    static void theArcLeavesFasterAndHangsLongerThanAHalfSine() {
        assert Easing.arc(0) == 0 && Easing.arc(0.5f) == 1 && Easing.arc(1) == 0;
        assert Easing.arc(-1) == 0 && Easing.arc(2) == 0 : "on the floor before and after";
        for (float u = 0.05f; u < 0.5f; u += 0.05f) {
            assert Easing.arc(u) > Easing.bump(u) : "higher on the way at " + u;
            assert Math.abs(Easing.arc(u) - Easing.arc(1 - u)) < 1e-6f : "the same up as down at " + u;
        }
    }

    static void everyJumpFallsAtOneRate() {
        fallsAtOneRate("the hop", JumpTest::hop);
        fallsAtOneRate("the somersault", JumpTest::somersault);
        fallsAtOneRate("the kickflip", share -> height(Trick.KICKFLIP, KickflipAct.POP_AT_MS, KickflipAct.AIR_MS, share));
        fallsAtOneRate("the ollie", share -> height(Trick.OLLIE, OllieAct.POP_AT_MS, OllieAct.AIR_MS, share));
        for (Trick trick : new Trick[] {Trick.KICKFLIP, Trick.OLLIE}) {
            long offAt = trick == Trick.KICKFLIP ? KickflipAct.HOP_OFF_AT_MS : OllieAct.HOP_OFF_AT_MS;
            fallsAtOneRate(trick + " hopping on", share -> height(trick, SkateRide.HOP_ON_AT_MS, SkateRide.HOP_ON_MS, share));
            fallsAtOneRate(trick + " hopping off", share -> height(trick, offAt, SkateRide.HOP_OFF_MS, share));
        }
        fallsAtOneRate("the finale", JumpTest::finale);
    }

    static void everyJumpKeepsItsHeight() {
        assert Math.abs(hop(0.5f) - 0.14f) < 1e-3f : hop(0.5f);
        assert Math.abs(somersault(0.5f) - FlipAct.LIFT) < 1e-3f : somersault(0.5f);
        assert Math.abs(finale(0.5f) - 0.16f) < 1e-3f : finale(0.5f);
    }

    /** The speed changes by the same amount from step to step, within 5 %, all through the flight. */
    private static void fallsAtOneRate(String name, Flight flight) {
        float least = Float.MAX_VALUE, most = 0;
        for (int i = 1; i < STEPS; i++) {
            float fall = 2 * flight.heightAt(i / (float) STEPS) - flight.heightAt((i - 1) / (float) STEPS) - flight.heightAt((i + 1) / (float) STEPS);
            least = Math.min(least, fall);
            most = Math.max(most, fall);
        }
        assert least > 0 && most / least < 1.05f : name + " falls between " + least + " and " + most + " a step";
    }

    private static float hop(float share) {
        // Exact shares of the flight fall between two milliseconds, so the hop is asked for its lift.
        return Hop.lift(Hop.TAKE_OFF + share * (Hop.TOUCH_DOWN - Hop.TAKE_OFF));
    }

    /** The somersault turns about its middle, so its middle is what flies. */
    private static float somersault(float share) {
        Pose pose = ShowAnimatorTest.shaped(Trick.FLIP, FlipAct.TAKE_OFF_MS + (long) (share * FlipAct.AIR_MS));
        float middle = Pose.MIDDLE_ABOVE_FLOOR * pose.drawnScaleY();
        return -pose.offsetY() + middle * (float) Math.cos(Math.toRadians(pose.tilt())) - middle;
    }

    private static float finale(float share) {
        Pose.Builder pose = new Pose.Builder();
        DanceMove.FINALE.shape(1 + 0.9f * share, 1, pose);
        return -pose.offsetY();
    }

    private static float height(Trick trick, long fromMs, long airMs, float share) {
        return -ShowAnimatorTest.shaped(trick, fromMs + Math.round(share * (double) airMs)).offsetY();
    }
}
