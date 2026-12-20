// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The touchdown is what sets a landing house wobbling, so the wobble starts right there. From then on the lean only
 * swings and dies away: nothing pushes it a second time.
 */
public final class LandingWobbleTest {
    private static final long STEP_MS = 5;
    /** The most the lean's speed may change from one sample to the next, in degrees a second; a push is a jump of 75. */
    private static final float NO_PUSH = 30;

    public static void main(String[] args) {
        wobblesFromTheTouchdown(Trick.FLIP, FlipAct.TAKE_OFF_MS + FlipAct.AIR_MS);
        wobblesFromTheTouchdown(Trick.KICKFLIP, KickflipAct.LANDED_AT_MS);
        wobblesFromTheTouchdown(Trick.OLLIE, OllieAct.LANDED_AT_MS);
        System.out.println("LandingWobbleTest passed");
    }

    static void wobblesFromTheTouchdown(Trick trick, long touchDownMs) {
        assert Math.abs(tilt(trick, touchDownMs)) < 0.01f : trick + " lands upright: " + tilt(trick, touchDownMs);
        assert Math.abs(tilt(trick, touchDownMs + 50)) > 2 : trick + " wobbles 50 ms after landing: " + tilt(trick, touchDownMs + 50);
        for (long ms = touchDownMs + STEP_MS; ms < trick.act().durationMillis(); ms += STEP_MS) {
            float change = Math.abs(speed(trick, ms) - speed(trick, ms - STEP_MS));
            assert change < NO_PUSH : trick + " is pushed again " + (ms - touchDownMs) + " ms after landing: " + change;
        }
    }

    /** How fast the lean changes over the {@link #STEP_MS} from {@code ms} on, in degrees a second. */
    private static float speed(Trick trick, long ms) {
        return (tilt(trick, ms + STEP_MS) - tilt(trick, ms)) * 1000 / STEP_MS;
    }

    private static float tilt(Trick trick, long ms) {
        Pose.Builder pose = new Pose.Builder();
        trick.act().shape(ms, pose);
        return pose.tilt();
    }
}
