// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** Every jump flies as gravity has it: up and down on a parabola, slowest at the top. A hiccup is a jolt, not a jump. */
public final class JumpTest {
    private static final int STEPS = 10;
    /** A hop flies from 90 to 292.5 ms; the last 2.5 are left out, so that the steps fall on whole milliseconds. */
    private static final long HOP_TAKES_OFF_MS = (long) (Hop.TAKE_OFF * Hop.DURATION_MS), HOP_AIR_MS = 200;

    /** How high a house is, in house widths, at {@code share} (0 to 1) of its flight. */
    private interface Flight {
        float heightAt(float share);
    }

    /** The acts that jump or leave the floor, each with its jumps, or with none and why. A new act belongs in here or in {@link #STAYS}. */
    private static final Map<Act, List<Flight>> JUMPS = new EnumMap<>(Act.class);
    static {
        noJump(Act.CHAT, "the house's own hop as it wakes, which \"the hop\" covers");
        hops(Act.NAP, NapAct.DOZE_UNTIL_MS);
        noJump(Act.DANCE, "a bounce on the beat");
        jumps(Act.FLIP, JumpTest::somersault);
        noJump(Act.HICCUP, "a jolt");
        hops(Act.WOW, WowAct.GASP_AT_MS);
        hops(Act.PONDER, PonderAct.AHA_AT_MS + 100);
        onTheBoard(Act.KICKFLIP);
        onTheBoard(Act.OLLIE);
        // Its two hops before are a Hop as well, but cut to whole milliseconds of the beat, which is too rough to measure.
        jumps(Act.DANCE_PARTY, JumpTest::finale);
        noJump(Act.MOONWALK, "it stands on its legs");
        hops(Act.HAPPY, HappyAct.FIRST_HOP_AT_MS, HappyAct.SECOND_HOP_AT_MS);
        noJump(Act.ZAK_CASITA, "a small lift, eased");
        hops(Act.PIXELGUY_SKATE, PixelguySkateAct.FIRST_HOP_AT_MS, PixelguySkateAct.SECOND_HOP_AT_MS);
        hops(Act.PIXELGUY_PARACHUTE, PixelguyParachuteAct.HOP_AT_MS);
        hops(Act.PIXELGUY_DRIVE_IN, PixelguyDriveInAct.GASP_AT_MS, PixelguyDriveInAct.HOPS_AT_MS);
        hops(Act.PIXELGUY_CRASH_TEST, PixelguyCrashTestAct.HOPS_AT_MS);
    }

    /** The acts that stay on the floor. */
    private static final Set<Act> STAYS = EnumSet.of(Act.SNEEZE, Act.YAWN, Act.WINK, Act.SHOOTING_STAR, Act.SAD, Act.MINI_CASITA, Act.PIXEL, Act.PIXELGUY,
        Act.PIXELGUY_CLIMB, Act.PIXELGUY_DROP_IN, Act.PIXELGUY_RUN_THROUGH, Act.PIXELGUY_SPELL);

    public static void main(String[] args) {
        theArcLeavesFasterAndHangsLongerThanAHalfSine();
        theListTellsWhichActsLeaveTheFloor();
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
        fallsAtOneRate("Pixelguy bumped off", share -> bumped(share).lift());
        JUMPS.forEach((act, jumps) -> {
            for (int i = 0; i < jumps.size(); i++) fallsAtOneRate(act + "'s jump " + (i + 1), jumps.get(i));
        });
    }

    /** Each act is in one list, and in the one it belongs in by how high the house rises in it, in house widths. */
    static void theListTellsWhichActsLeaveTheFloor() {
        for (Act act : Act.values()) {
            boolean leaves = JUMPS.containsKey(act);
            assert leaves != STAYS.contains(act)
                    : "list " + act + " in JumpTest, in JUMPS with its jumps, or with noJump and why, if it jumps or leaves the floor, else in STAYS";
            float rise = 0;
            for (ShowFrame frame : new ActStage(act, new Random(4), 16).actFrames()) rise = Math.max(rise, -frame.pose().offsetY());
            if (leaves) assert rise > 0.02f : act + " rises only " + rise + ": it belongs in STAYS";
            else assert rise < 0.005f : act + " rises " + rise + ": it belongs in JUMPS";
        }
    }

    static void everyJumpKeepsItsHeight() {
        assert Math.abs(hop(0.5f) - 0.14f) < 1e-3f : hop(0.5f);
        assert Math.abs(somersault(0.5f) - FlipAct.LIFT) < 1e-3f : somersault(0.5f);
        assert Math.abs(finale(0.5f) - 0.16f) < 1e-3f : finale(0.5f);
        assert Math.abs(bumped(0.5f).lift() - 0.5875f) < 1e-3f : bumped(0.5f);
    }

    /** Pixelguy after the bump, from it to his landing: tossed, then turning, on one bow and at a steady speed across. */
    private static Pixelguy bumped(float share) {
        long from = PixelguyDropInAct.BUMP_AT_MS, to = PixelguyDropInAct.LANDS_AT_MS;
        Pixelguy guy = PixelguyDropInAct.ROUTE.at(from + Math.round(share * (to - from))), first = PixelguyDropInAct.ROUTE.at(from);
        float lands = PixelguyDropInAct.ROUTE.at(to).x();
        assert Math.abs(guy.x() - Easing.mix(first.x(), lands, share)) < 1e-3f : "steadily across: " + guy;
        return guy;
    }

    private static void jumps(Act act, Flight... flights) {
        assert flights.length > 0 : "give the jumps of " + act + ", or why it has none, with noJump";
        JUMPS.put(act, Arrays.asList(flights));
    }

    /** {@code act} leaves the floor without a jump of its own to measure, and {@code why}. */
    private static void noJump(Act act, String why) {
        assert !why.isEmpty() : "say why " + act + " has no jump";
        JUMPS.put(act, Collections.emptyList());
    }

    /** A {@link Hop} at each of {@code hopsAtMs}. */
    private static void hops(Act act, long... hopsAtMs) {
        jumps(act, Arrays.stream(hopsAtMs).mapToObj(at -> (Flight) share -> height(act, at + HOP_TAKES_OFF_MS, HOP_AIR_MS, share)).toArray(Flight[]::new));
    }

    /** Onto the board, in the trick itself and off the board again. */
    private static void onTheBoard(Act act) {
        BoardTrick trick = BoardTrick.of(act);
        jumps(act,
                share -> height(act, SkateRide.HOP_ON_AT_MS, SkateRide.HOP_ON_MS, share),
                share -> height(act, trick.popAtMs, trick.airMs, share),
                share -> height(act, trick.hopOffAtMs, SkateRide.HOP_OFF_MS, share));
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
        Pose.Builder pose = new Pose.Builder();
        Hop.shape(HOP_TAKES_OFF_MS + Math.round(share * HOP_AIR_MS), pose);
        return -pose.offsetY();
    }

    /** The somersault turns about its middle, so its middle is what flies. */
    private static float somersault(float share) {
        Pose pose = ShowAnimatorTest.shaped(Act.FLIP, FlipAct.TAKE_OFF_MS + (long) (share * FlipAct.AIR_MS));
        float middle = Pose.MIDDLE_ABOVE_FLOOR * pose.drawnScaleY();
        return -pose.offsetY() + middle * (float) Math.cos(Math.toRadians(pose.tilt())) - middle;
    }

    private static float finale(float share) {
        Pose.Builder pose = new Pose.Builder();
        DanceMove.FINALE.shape(1 + 0.9f * share, 1, pose);
        return -pose.offsetY();
    }

    private static float height(Act act, long fromMs, long airMs, float share) {
        return -ShowAnimatorTest.shaped(act, fromMs + Math.round(share * (double) airMs)).offsetY();
    }
}
