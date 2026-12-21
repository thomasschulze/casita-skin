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
        wobblesFromTheTouchdown(Act.FLIP, FlipAct.TAKE_OFF_MS + FlipAct.AIR_MS);
        wobblesFromTheTouchdown(Act.KICKFLIP, KickflipAct.LANDED_AT_MS);
        wobblesFromTheTouchdown(Act.OLLIE, OllieAct.LANDED_AT_MS);
        System.out.println("LandingWobbleTest passed");
    }

    static void wobblesFromTheTouchdown(Act act, long touchDownMs) {
        assert Math.abs(tilt(act, touchDownMs)) < 0.01f : act + " lands upright: " + tilt(act, touchDownMs);
        assert Math.abs(tilt(act, touchDownMs + 50)) > 2 : act + " wobbles 50 ms after landing: " + tilt(act, touchDownMs + 50);
        for (long ms = touchDownMs + STEP_MS; ms < act.choreography().durationMillis(); ms += STEP_MS) {
            float change = Math.abs(speed(act, ms) - speed(act, ms - STEP_MS));
            assert change < NO_PUSH : act + " is pushed again " + (ms - touchDownMs) + " ms after landing: " + change;
        }
    }

    /** How fast the lean changes over the {@link #STEP_MS} from {@code ms} on, in degrees a second. */
    private static float speed(Act act, long ms) {
        return (tilt(act, ms + STEP_MS) - tilt(act, ms)) * 1000 / STEP_MS;
    }

    private static float tilt(Act act, long ms) {
        Pose.Builder pose = new Pose.Builder();
        act.choreography().shape(ms, pose);
        return pose.tilt();
    }
}
