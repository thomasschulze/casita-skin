// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/** The solid house trails its own turn: its top is left behind, swings past the front and settles, and its floor turns as the act says. */
public final class TurnTrailTest {
    private static final long FRAME_MS = 16;
    /** How long the spins last: the dance party's, the moonwalk's and the one in the dance party's moonwalk. */
    private static final long SLOW_MS = 1250, USUAL_MS = 600, FAST_MS = 400;

    public static void main(String[] args) {
        theTopIsLeftBehindSwingsPastAndSettles();
        itTrailsATurnToEitherSideAlike();
        itStretchesAsItSpinsAndSinksAsItStops();
        onlyTheTwistAndTheStretchAreItsOwn();
        aHouseThatDoesNotTurnIsLeftExactlyAsItIs();
        theFrameRateMakesNoDifference();
        theSameMomentTwiceAddsTheSame();
        afterAGapItStartsAtRest();
        aStalledFrameDoesNotKick();
        System.out.println("TurnTrailTest passed");
    }

    /** The faster the spin, the farther behind and past the front, but never so far that the house wrings itself. */
    static void theTopIsLeftBehindSwingsPastAndSettles() {
        assertSwings(SLOW_MS, 16, 19, 0.5f, 2);
        assertSwings(USUAL_MS, 26, 29, 3.5f, 6);
        assertSwings(FAST_MS, 29, 32, 4.5f, 7);
    }

    private static void assertSwings(long spinMs, float behindFrom, float behindTo, float pastFrom, float pastTo) {
        TurnTrail trail = new TurnTrail();
        float behind = 0, past = 0, before = 0;
        for (long ms = 0; ms <= spinMs + 1000; ms += FRAME_MS) {
            float twist = trailed(trail, ms, spin(1, spinMs)).twist();
            behind = Math.min(behind, twist);
            past = Math.max(past, twist);
            assert Math.abs(twist - before) < 7 : "no jump at " + ms + ": " + before + " to " + twist;
            if (ms < spinMs) assert twist <= 0 : "behind as long as it turns, at " + ms + ": " + twist;
            if (ms >= spinMs + 450) assert Math.abs(twist) < 1.5f : "as good as still at " + ms + ": " + twist;
            if (ms >= spinMs + 900) assert twist == 0 : "exactly still again at " + ms + ": " + twist;
            before = twist;
        }
        assert -behind > behindFrom && -behind < behindTo : "left behind in " + spinMs + " ms by " + -behind;
        assert past > pastFrom && past < pastTo : "past the front after " + spinMs + " ms by " + past;
    }

    static void itTrailsATurnToEitherSideAlike() {
        TurnTrail right = new TurnTrail(), left = new TurnTrail();
        for (long ms = 0; ms <= 1500; ms += FRAME_MS) {
            Pose.Builder a = trailed(right, ms, spin(1, USUAL_MS)), b = trailed(left, ms, spin(-1, USUAL_MS));
            assert Math.abs(a.twist() + b.twist()) < 1e-2f && Math.abs(a.scaleY() - b.scaleY()) < 1e-4f : ms + ": " + a.twist() + ", " + b.twist();
        }
    }

    static void itStretchesAsItSpinsAndSinksAsItStops() {
        for (long spinMs : new long[] {SLOW_MS, USUAL_MS, FAST_MS}) {
            TurnTrail trail = new TurnTrail();
            float tallest = 1, lowest = 1;
            for (long ms = 0; ms <= spinMs + 1200; ms += FRAME_MS) {
                Pose.Builder pose = trailed(trail, ms, spin(1, spinMs));
                assert Math.abs(pose.scaleX() * pose.scaleY() - 1) < 1e-5f : "it keeps its area at " + ms;
                tallest = Math.max(tallest, pose.scaleY());
                lowest = Math.min(lowest, pose.scaleY());
                if (ms >= spinMs + 900) assert pose.scaleY() == 1 : "its own height again at " + ms + ": " + pose.scaleY();
            }
            assert tallest > 1.035f && tallest < 1.065f : "taller in " + spinMs + " ms: " + tallest;
            // Less than the 3 % from which on the walls would bow.
            assert lowest > 0.975f && lowest < (spinMs == SLOW_MS ? 1 : 0.99f) : "lower after " + spinMs + " ms: " + lowest;
        }
    }

    /** It turns neither the floor nor the hips on it and moves no foot. */
    static void onlyTheTwistAndTheStretchAreItsOwn() {
        TurnTrail trail = new TurnTrail();
        for (long ms = 0; ms <= 1500; ms += FRAME_MS) {
            Pose own = ShowAnimatorTest.shaped(Act.MOONWALK, 1500 + ms);
            Pose.Builder trailing = own.toBuilder();
            trail.apply(ms, trailing);
            assert trailing.build().legs().equals(own.legs()) : "its feet stay planted at " + ms;
            assert trailing.turn() == own.turn() && trailing.offsetX() == own.offsetX() && trailing.offsetY() == own.offsetY() && trailing.tilt() == own.tilt()
                    && trailing.bend() == own.bend() && trailing.size() == own.size() : "at " + ms;
        }
    }

    static void aHouseThatDoesNotTurnIsLeftExactlyAsItIs() {
        TurnTrail trail = new TurnTrail();
        for (Act act : Act.values()) {
            if (turns(act)) continue;
            trail.reset();
            for (long ms = 0; ms <= act.durationMillis(); ms += FRAME_MS) {
                Pose own = ShowAnimatorTest.shaped(act, ms);
                Pose.Builder pose = own.toBuilder();
                trail.apply(ms, pose);
                assert pose.twist() == 0 && pose.scaleX() == own.scaleX() && pose.scaleY() == own.scaleY() : act + " at " + ms;
            }
        }
    }

    private static boolean turns(Act act) {
        for (long ms = 0; ms <= act.durationMillis(); ms += FRAME_MS) if (ShowAnimatorTest.shaped(act, ms).turn() != 0) return true;
        return false;
    }

    static void theFrameRateMakesNoDifference() {
        float[][] slow = sampled(30), usual = sampled(60), quick = sampled(120);
        for (int i = 0; i < usual.length; i++) {
            assert Math.abs(slow[i][0] - usual[i][0]) < 1.5f && Math.abs(quick[i][0] - usual[i][0]) < 1.5f
                    : "after " + 100 * i + " ms: " + slow[i][0] + " at 30, " + usual[i][0] + " at 60, " + quick[i][0] + " at 120 frames a second";
            assert Math.abs(slow[i][1] - usual[i][1]) < 5e-3f && Math.abs(quick[i][1] - usual[i][1]) < 5e-3f : "and as tall after " + 100 * i + " ms";
        }
    }

    /** The twist and the height of a 0.6 s spin every 100 ms, at {@code rate} frames a second. */
    private static float[][] sampled(int rate) {
        TurnTrail trail = new TurnTrail();
        float[][] samples = new float[10][];
        for (int frame = 0; frame < rate; frame++) {
            Pose.Builder pose = trailed(trail, Math.round(frame * 1000.0 / rate), spin(1, USUAL_MS));
            if (frame % (rate / 10) == 0) samples[frame / (rate / 10)] = new float[] {pose.twist(), pose.scaleY()};
        }
        return samples;
    }

    static void theSameMomentTwiceAddsTheSame() {
        TurnTrail trail = new TurnTrail();
        for (long ms = 0; ms <= 900; ms += FRAME_MS) {
            Pose.Builder first = trailed(trail, ms, spin(1, USUAL_MS)), again = trailed(trail, ms, spin(1, USUAL_MS));
            assert first.twist() == again.twist() && first.scaleY() == again.scaleY() : ms;
        }
    }

    static void afterAGapItStartsAtRest() {
        TurnTrail trail = new TurnTrail();
        for (long ms = 0; ms <= 320; ms += FRAME_MS) trailed(trail, ms, spin(1, USUAL_MS));
        Pose.Builder back = trailed(trail, 320 + CasitaAnimator.FRESH_START_AFTER_MS + 1, spin(1, 1_000_000));
        assert back.twist() == 0 && back.scaleY() == 1 : back.twist();
        for (long ms = 5000; ms <= 5320; ms += FRAME_MS) trailed(trail, ms, (at, pose) -> pose.turn(0.5f * (at - 5000)));
        trail.reset();
        assert trailed(trail, 5336, (ms, pose) -> pose.turn(90)).twist() == 0 : "and after a reset";
    }

    /** A frame that comes late sees one fast turn, and never pulls farther than the fastest does. */
    static void aStalledFrameDoesNotKick() {
        TurnTrail trail = new TurnTrail();
        trailed(trail, 0, (ms, pose) -> pose.turn(0));
        float most = 0;
        for (long ms = 200; ms < 1200; ms += FRAME_MS) most = Math.max(most, Math.abs(trailed(trail, ms, (at, pose) -> pose.turn(170)).twist()));
        assert most < 1.3f * TurnTrail.MOST_TWIST : most;
    }

    /** What turns the house: shapes a fresh pose at a moment. */
    private interface Motion {
        void shape(long ms, Pose.Builder pose);
    }

    /** One spin to {@code side} within {@code durationMs}, as the dances do. */
    private static Motion spin(float side, long durationMs) { return (ms, pose) -> pose.turn(SpinTurn.turnAt(side, ms / (float) durationMs)); }

    private static Pose.Builder trailed(TurnTrail trail, long ms, Motion motion) {
        Pose.Builder pose = new Pose.Builder();
        motion.shape(ms, pose);
        trail.apply(ms, pose);
        return pose;
    }
}
