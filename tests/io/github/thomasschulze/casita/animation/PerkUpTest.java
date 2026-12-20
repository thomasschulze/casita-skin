// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

public final class PerkUpTest {
    public static void main(String[] args) {
        theFlickSwingsBackPastTheListeningLeanAndSettles();
        System.out.println("PerkUpTest passed");
    }

    /** The ear flicks over, swings back a little past where it came from and settles there, without a jolt. */
    static void theFlickSwingsBackPastTheListeningLeanAndSettles() {
        PerkUp perkUp = new PerkUp();
        perkUp.start(0);
        float furthest = 0, pastAfter = 0, previous = 0;
        for (long ms = 0; ms < PerkUp.DURATION_MS; ms += 5) {
            float extra = extraTiltAt(perkUp, ms);
            furthest = Math.min(furthest, extra);
            if (furthest < PerkUp.EXTRA_TILT_DEGREES + 0.01f) pastAfter = Math.max(pastAfter, extra);
            assert ms == 0 || Math.abs(extra - previous) < 0.6f : "no jolt at " + ms + ": " + previous + " to " + extra;
            previous = extra;
        }
        float swing = pastAfter / -PerkUp.EXTRA_TILT_DEGREES;
        assert swing >= 0.05f && swing <= 0.15f : "swings back past the listening lean by " + swing + " of the flick";
        assert Math.abs(extraTiltAt(perkUp, PerkUp.DURATION_MS - 1)) < 0.05f : "and settles on it";
    }

    private static float extraTiltAt(PerkUp perkUp, long ms) {
        Pose.Builder pose = new Pose.Builder();
        perkUp.applyToBody(ms, pose);
        return pose.tilt();
    }
}
