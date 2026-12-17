// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.animation;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class SkyBodyMotionTest {
    public static void main(String[] args) {
        staysCalmBetweenItsMoments();
        movesNowAndThenAtIrregularMoments();
        eachMomentStartsAndEndsAtRest();
        refusesValuesOutOfRange();
        theScreensaverCarriesIt();
        System.out.println("SkyBodyMotionTest passed");
    }

    /** Outside its moments it only drifts a little and does not flare; every value stays in range. */
    static void staysCalmBetweenItsMoments() {
        for (float s = 0; s < 3600; s += 0.05f) {
            SkyBodyMotion motion = SkyBodyMotion.at(s);
            assert motion.swing() >= -1 && motion.swing() <= 1 && motion.flare() >= 0 && motion.flare() <= 1 : s + ": " + motion.swing() + " " + motion.flare();
            if (motion.flare() == 0) assert Math.abs(motion.swing()) <= SkyBodyMotion.DRIFT_SHARE + 1e-6f : s + ": a calm drift, " + motion.swing();
        }
    }

    /** About one moment every half a minute, at uneven gaps, the same every time, and turning both ways. */
    static void movesNowAndThenAtIrregularMoments() {
        List<Float> starts = new ArrayList<>();
        boolean moving = false, left = false, right = false;
        for (float s = 0; s < 3600; s += 0.05f) {
            SkyBodyMotion motion = SkyBodyMotion.at(s);
            boolean now = motion.flare() > 0;
            if (now && !moving) starts.add(s);
            moving = now;
            if (motion.flare() > 0.3f && motion.swing() < -0.3f) left = true;
            if (motion.flare() > 0.3f && motion.swing() > 0.3f) right = true;
        }
        assert starts.size() > 100 && starts.size() <= 120 : "a moment every 30 seconds or so: " + starts.size();
        float shortest = Float.MAX_VALUE, longest = 0;
        for (int i = 1; i < starts.size(); i++) {
            float gap = starts.get(i) - starts.get(i - 1);
            shortest = Math.min(shortest, gap);
            longest = Math.max(longest, gap);
        }
        assert shortest > SkyBodyMotion.MOMENT_SECONDS && longest - shortest > 15 : "uneven gaps: " + shortest + " to " + longest;
        assert left && right : "it turns both ways";
        assert SkyBodyMotion.at(starts.get(7) + 1).swing() == SkyBodyMotion.at(starts.get(7) + 1).swing() : "the same every time";
    }

    /** A moment grows out of the drift and settles back into it, with no jump. */
    static void eachMomentStartsAndEndsAtRest() {
        float step = 1 / 60f, lastSwing = SkyBodyMotion.at(0).swing(), lastFlare = SkyBodyMotion.at(0).flare();
        for (float s = step; s < 600; s += step) {
            SkyBodyMotion motion = SkyBodyMotion.at(s);
            assert Math.abs(motion.swing() - lastSwing) < 0.05f && Math.abs(motion.flare() - lastFlare) < 0.05f : "smooth at " + s;
            lastSwing = motion.swing();
            lastFlare = motion.flare();
        }
    }

    static void refusesValuesOutOfRange() {
        assert SkyBodyMotion.REST.swing() == 0 && SkyBodyMotion.REST.flare() == 0;
        assert SkyBodyMotion.of(0, 0).equals(SkyBodyMotion.REST) && SkyBodyMotion.of(0, 0).hashCode() == SkyBodyMotion.REST.hashCode()
                : "rest is a value: " + SkyBodyMotion.REST;
        assert !SkyBodyMotion.of(0.5f, 0).equals(SkyBodyMotion.of(0.5f, 0.2f)) && !SkyBodyMotion.REST.equals(null);
        for (float[] bad : new float[][] {{1.1f, 0}, {-1.1f, 0}, {0, -0.1f}, {0, 1.1f}, {Float.NaN, 0}, {0, Float.NaN}}) {
            try {
                SkyBodyMotion.of(bad[0], bad[1]);
                assert false : "refuses " + bad[0] + " " + bad[1];
            } catch (IllegalArgumentException expected) {
                // refused
            }
        }
        try {
            new ShowFrame.Builder().pose(Pose.NEUTRAL).skyBodyMotion(null).build();
            assert false : "a frame needs a motion";
        } catch (IllegalArgumentException expected) {
            // refused
        }
    }

    /** The screensaver's frames move the sun or the moon as its clock says; frames built for a moment keep them still. */
    static void theScreensaverCarriesIt() {
        assert new ShowFrame.Builder().pose(Pose.NEUTRAL).build().skyBodyMotion().equals(SkyBodyMotion.REST);
        ShowAnimator show = new ShowAnimator(new Random(3));
        boolean flared = false;
        for (long ms = 0; ms < 120_000; ms += 50) {
            ShowFrame frame = show.frameAt(ms);
            SkyBodyMotion expected = SkyBodyMotion.at(frame.seconds());
            assert frame.skyBodyMotion().equals(expected) : "at " + ms + ": " + frame.skyBodyMotion() + " instead of " + expected;
            flared |= frame.skyBodyMotion().flare() > 0.5f;
        }
        assert flared : "within two minutes the sky moves";
    }
}
