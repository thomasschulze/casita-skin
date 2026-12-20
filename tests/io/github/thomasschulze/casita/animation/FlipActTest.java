// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

public final class FlipActTest {
    private static final FlipAct FLIP = new FlipAct();
    private static final long TOUCH_DOWN_MS = FlipAct.TAKE_OFF_MS + FlipAct.AIR_MS;

    public static void main(String[] args) {
        staysCrouchedUntilItTakesOff();
        springsIntoAStretchEarlyInTheAir();
        holdsTheLandingSquash();
        neverJumps();
        System.out.println("FlipActTest passed");
    }

    /** The anticipation loads the jump: the crouch is at its deepest when the house leaves the floor, not let go before. */
    static void staysCrouchedUntilItTakesOff() {
        float deepest = 0;
        for (long ms = 0; ms <= FlipAct.TAKE_OFF_MS; ms += 5) deepest = Math.min(deepest, squash(ms));
        assert deepest < -0.1f : "a real crouch: " + deepest;
        assert squash(FlipAct.TAKE_OFF_MS) - deepest < 0.02f : "still crouched at take-off: " + squash(FlipAct.TAKE_OFF_MS);
    }

    static void springsIntoAStretchEarlyInTheAir() {
        float tallest = 0;
        for (long ms = FlipAct.TAKE_OFF_MS; ms < FlipAct.TAKE_OFF_MS + FlipAct.AIR_MS / 3; ms += 5) tallest = Math.max(tallest, squash(ms));
        assert tallest >= 0.05f : "stretched tall in the first third of the air: " + tallest;
        assert Math.abs(squash(FlipAct.TAKE_OFF_MS + FlipAct.AIR_MS / 2)) < 0.01f : "natural at the top";
    }

    static void holdsTheLandingSquash() {
        float deepest = 0;
        for (long ms = TOUCH_DOWN_MS; ms < TOUCH_DOWN_MS + FlipAct.LAND_MS; ms += 1) deepest = Math.min(deepest, squash(ms));
        assert deepest < -0.1f : "lands squashed: " + deepest;
        assert squash(TOUCH_DOWN_MS + 70) < 0.9f * deepest : "squashed within 70 ms of landing, not later";
        long heldMs = 0;
        for (long ms = TOUCH_DOWN_MS; ms < TOUCH_DOWN_MS + FlipAct.LAND_MS; ms += 1) if (squash(ms) <= 0.9f * deepest) heldMs++;
        assert heldMs >= 33 : "held squashed for " + heldMs + " ms";
    }

    static void neverJumps() {
        for (long ms = 5; ms < FLIP.durationMillis(); ms += 5) {
            assert Math.abs(squash(ms) - squash(ms - 5)) < 0.04f : "a smooth change at " + ms;
        }
    }

    /** The squash or stretch at {@code ms}, with the deliberate shrink in the air taken out: negative is squashed flat. */
    private static float squash(long ms) {
        Pose.Builder pose = new Pose.Builder();
        FLIP.shape(ms, pose);
        float shrink = (float) Math.sqrt(Math.abs(pose.scaleX() * pose.scaleY()));
        return pose.scaleY() / shrink - 1;
    }
}
