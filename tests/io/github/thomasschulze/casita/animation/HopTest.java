// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

public final class HopTest {
    private static final long FRAME_MS = 5;

    public static void main(String[] args) {
        keepsItsAreaThroughout();
        springsFromTheCrouchStraightIntoTheStretch();
        stretchesWhereItIsFastAndIsNaturalAtTheTop();
        squashesTheMomentItLands();
        holdsTheLandingSquashForAFewFrames();
        neverJumps();
        startsAndEndsAtRest();
        System.out.println("HopTest passed");
    }

    static void keepsItsAreaThroughout() {
        for (float strength : new float[] {0.3f, 0.9f, 1}) {
            for (long ms = 0; ms < Hop.DURATION_MS; ms += FRAME_MS) {
                Pose pose = hopAt(ms, strength);
                assert Math.abs(pose.scaleX() * pose.scaleY() - 1) < 1e-5f : "area at " + ms + ": " + pose.scaleX() * pose.scaleY();
            }
        }
        Pose squashed = new Pose.Builder().squashOrStretch(-0.2f).build();
        assert squashed.scaleY() < 1 && squashed.scaleX() > 1 && Math.abs(squashed.scaleX() * squashed.scaleY() - 1) < 1e-6f;
    }

    static void springsFromTheCrouchStraightIntoTheStretch() {
        assert Hop.squash(Hop.TAKE_OFF) < -0.1f : "crouched at take-off";
        float lowestAfter = 0;
        boolean stretched = false;
        for (float p = Hop.TAKE_OFF; p < Hop.APEX && !stretched; p += 0.005f) {
            lowestAfter = Math.min(lowestAfter, Hop.squash(p));
            stretched = Hop.squash(p) > 0.07f;
        }
        assert stretched : "tall soon after take-off";
        for (float p = Hop.TAKE_OFF; Hop.squash(p) < 0; p += 0.005f) {
            assert Hop.squash(p + 0.005f) > Hop.squash(p) : "no rest between crouch and stretch, at " + p;
        }
    }

    static void stretchesWhereItIsFastAndIsNaturalAtTheTop() {
        assert Math.abs(Hop.squash(Hop.APEX)) < 1e-4f : "natural at the slow top: " + Hop.squash(Hop.APEX);
        float climbing = Hop.squash(Hop.TAKE_OFF + 0.1f), falling = Hop.squash(Hop.TOUCH_DOWN - 0.03f);
        assert climbing > 0.05f && falling > 0.05f : climbing + " " + falling;
    }

    static void squashesTheMomentItLands() {
        float soonAfter = Hop.squash(Hop.TOUCH_DOWN + 0.08f);
        assert soonAfter < -0.09f : "squashed flat 36 ms after landing: " + soonAfter;
        assert hopAt((long) (Hop.TOUCH_DOWN * Hop.DURATION_MS) + 30, 1).offsetY() == 0 : "on the floor";
    }

    /** The impact reads as a blow: the house stays squashed for at least two frames before it lets go. */
    static void holdsTheLandingSquashForAFewFrames() {
        float deepest = 0;
        for (float p = Hop.TOUCH_DOWN; p < 1; p += 0.001f) deepest = Math.min(deepest, Hop.squash(p));
        long heldMs = 0;
        for (long ms = (long) (Hop.TOUCH_DOWN * Hop.DURATION_MS); ms < Hop.DURATION_MS; ms++) {
            if (Hop.squash(ms / (float) Hop.DURATION_MS) <= 0.9f * deepest) heldMs++;
        }
        assert heldMs >= 33 : "held squashed for " + heldMs + " ms";
    }

    static void neverJumps() {
        float previous = 0;
        for (long ms = 0; ms < Hop.DURATION_MS; ms += FRAME_MS) {
            float height = hopAt(ms, 1).scaleY();
            assert ms == 0 || Math.abs(height - previous) < 0.04f : "a smooth change at " + ms + ": " + previous + " to " + height;
            previous = height;
        }
    }

    static void startsAndEndsAtRest() {
        assert Math.abs(hopAt(0, 1).scaleY() - 1) < 1e-6f;
        assert Math.abs(hopAt(Hop.DURATION_MS - 1, 1).scaleY() - 1) < 1e-3f;
        Pose after = hopAt(Hop.DURATION_MS, 1);
        assert after.scaleX() == 1 && after.scaleY() == 1 && after.offsetY() == 0 : "nothing after it";
    }

    private static Pose hopAt(long ms, float strength) {
        Pose.Builder pose = new Pose.Builder();
        Hop.shape(ms, strength, pose);
        return pose.build();
    }
}
