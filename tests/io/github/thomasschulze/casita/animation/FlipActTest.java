// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

public final class FlipActTest {
    private static final FlipAct FLIP = new FlipAct();
    private static final long TOUCH_DOWN_MS = FlipAct.TAKE_OFF_MS + FlipAct.AIR_MS;

    public static void main(String[] args) {
        staysCrouchedUntilItTakesOff();
        springsIntoAStretchEarlyInTheAir();
        holdsTheLandingSquash();
        shrinksOnlyAsFarAsItIsTurned();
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

    /** Upright the house is its own size, in the air too; it is smaller only while it is turned, and alike on the way over and back. */
    static void shrinksOnlyAsFarAsItIsTurned() {
        float smallest = 1;
        for (long ms = 0; ms < FLIP.durationMillis(); ms += 5) {
            Pose.Builder pose = new Pose.Builder();
            FLIP.shape(ms, pose);
            float upright = Math.min(Math.abs(pose.tilt()), Math.abs(360 - pose.tilt()));
            if (ms <= FlipAct.TAKE_OFF_MS + FlipAct.AIR_MS / 10 || ms >= TOUCH_DOWN_MS - FlipAct.AIR_MS / 10) {
                assert pose.size() == 1 : "upright at its own size at " + ms + ": " + pose.size();
            }
            if (upright > 45 && upright <= 180) assert Math.abs(pose.size() - (1 - FlipAct.AIR_SHRINK)) < 1e-4f : "as small as it gets at " + ms + ": " + pose.size();
            smallest = Math.min(smallest, pose.size());
        }
        assert smallest >= 1 - FlipAct.AIR_SHRINK - 1e-6f : "no smaller: " + smallest;
        for (float degrees = 0; degrees <= 180; degrees += 5) {
            assert Math.abs(FlipAct.sizeTurned(degrees) - FlipAct.sizeTurned(360 - degrees)) < 1e-5f : "alike at " + degrees + " degrees from upright";
        }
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
        return pose.build().squash();
    }
}
