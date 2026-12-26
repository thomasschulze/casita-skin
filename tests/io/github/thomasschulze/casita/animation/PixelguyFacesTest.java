// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import static io.github.thomasschulze.casita.animation.Pixelguy.Face.BLINK;
import static io.github.thomasschulze.casita.animation.Pixelguy.Face.EFFORT;
import static io.github.thomasschulze.casita.animation.Pixelguy.Face.FOCUS;
import static io.github.thomasschulze.casita.animation.Pixelguy.Face.FRIGHT;
import static io.github.thomasschulze.casita.animation.Pixelguy.Face.JOY;
import static io.github.thomasschulze.casita.animation.Pixelguy.Face.MISCHIEF;
import static io.github.thomasschulze.casita.animation.Pixelguy.Face.NEUTRAL;
import static io.github.thomasschulze.casita.animation.Pixelguy.Face.SMILE;
import static io.github.thomasschulze.casita.animation.Pixelguy.Face.WINK;

import io.github.thomasschulze.casita.animation.Pixelguy.Face;
import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.LongFunction;

/** Pixelguy's face acts along with each of his acts, beat by beat, each expression long enough to be read. */
public final class PixelguyFacesTest {
    private static final int STEP_MS = 5;
    /** How long an expression lasts at least, how long a blink does and how long a wink may. */
    private static final int READABLE_MS = 200, BLINK_MS = 120, SHORTEST_WINK_MS = 350, LONGEST_WINK_MS = 700;
    /** How long he may stand or sit without a blink. */
    private static final int LONG_REST_MS = 800;
    private static final Set<Act> HIS_ACTS = ActsShowing.pixelguy();
    /** What he shows in each of his acts, one after the other, without the blinks. A new act of his belongs in here. */
    private static final Map<Act, List<Face>> EXPRESSIONS = new EnumMap<>(Act.class);
    static {
        expect(Act.PIXELGUY, JOY, EFFORT, FOCUS, EFFORT, JOY, EFFORT, JOY, FOCUS, EFFORT, JOY, SMILE, JOY, SMILE);
        expect(Act.PIXELGUY_CLIMB, SMILE, MISCHIEF, FOCUS, EFFORT, FRIGHT, EFFORT, JOY, SMILE, WINK, JOY, FOCUS, FRIGHT, EFFORT, JOY, SMILE);
        expect(Act.PIXELGUY_DROP_IN, JOY, EFFORT, JOY, SMILE, MISCHIEF, JOY, FRIGHT, EFFORT, JOY, SMILE);
        expect(Act.PIXELGUY_RUN_THROUGH, JOY);
        expect(Act.PIXELGUY_SKATE, SMILE, FOCUS, EFFORT, JOY, SMILE, FOCUS, EFFORT, JOY, FOCUS, MISCHIEF);
        expect(Act.PIXELGUY_SPELL, SMILE, MISCHIEF, FOCUS, EFFORT, JOY);
        expect(Act.PIXELGUY_PARACHUTE, FRIGHT, JOY, FOCUS, EFFORT, JOY, SMILE, FOCUS, EFFORT, SMILE);
        expect(Act.PIXELGUY_DRIVE_IN, JOY, EFFORT, SMILE, WINK, JOY, MISCHIEF, JOY);
        // As a crash test dummy he has the one face, whatever happens to him.
        expect(Act.PIXELGUY_CRASH_TEST, NEUTRAL);
    }
    /** What he does as he may blink: he stands or sits, facing the house or us. */
    private static final Set<Move> RESTS = EnumSet.of(Move.STAND, Move.LOOK_UP, Move.SIT, Move.LOOK_LEFT, Move.LOOK_RIGHT);

    public static void main(String[] args) {
        eachActHasItsExpressions();
        theyFallOnTheirBeats();
        anExpressionLastsLongEnoughToRead();
        heBlinksAsHeStandsOrSits();
        heWinksAtUs();
        aLegWearsItsFaces();
        System.out.println("PixelguyFacesTest passed");
    }

    private static void expect(Act act, Face... expressions) { EXPRESSIONS.put(act, Arrays.asList(expressions)); }

    /** His expression {@code ms} into {@code act}, on foot or at the wheel, or null while he is not there. */
    private static Face faceAt(Act act, long ms) {
        Choreography choreography = act.choreography();
        Pixelguy guy = choreography.pixelguyAt(ms);
        if (guy.showing()) return guy.face();
        SportsCar car = choreography.sportsCarAt(ms);
        return car.showing() ? car.face() : null;
    }

    /** What he shows in {@code act}, one after the other, without the blinks. */
    private static List<Face> expressions(Act act) {
        List<Face> expressions = new ArrayList<>();
        for (long ms = 0; ms < act.choreography().durationMillis(); ms += STEP_MS) {
            Face face = faceAt(act, ms);
            if (face != null && face != BLINK && (expressions.isEmpty() || expressions.get(expressions.size() - 1) != face)) expressions.add(face);
        }
        return expressions;
    }

    static void eachActHasItsExpressions() {
        for (Act act : HIS_ACTS) assert EXPRESSIONS.containsKey(act) : "add what he shows in " + act + " to EXPRESSIONS";
        EXPRESSIONS.forEach((act, expected) -> {
            assert expressions(act).equals(expected) : act + " shows " + expressions(act) + ", not " + expected;
        });
    }

    /** The moves and moments that carry the story show the face that goes with them. */
    static void theyFallOnTheirBeats() {
        during(Act.PIXELGUY, Move.WAVE, JOY);
        during(Act.PIXELGUY, Move.SOMERSAULT, 400, 900, EFFORT);
        during(Act.PIXELGUY_CLIMB, Move.SNEAK, MISCHIEF);
        during(Act.PIXELGUY_SPELL, Move.SNEAK, MISCHIEF);
        during(Act.PIXELGUY_SPELL, Move.GIGGLE, JOY);
        during(Act.PIXELGUY_DROP_IN, Move.TOSSED, FRIGHT);
        during(Act.PIXELGUY_SKATE, Move.HEELFLIP, EFFORT);
        during(Act.PIXELGUY_PARACHUTE, Move.GATHER, EFFORT);
        at(Act.PIXELGUY, PixelguyAct.ROUTE.endOf(Move.SOMERSAULT) + 500, JOY, "he has landed the somersault");
        at(Act.PIXELGUY_CLIMB, PixelguyClimbAct.GRAB_AT_MS + 200, FRIGHT, "the house starts under his hands");
        at(Act.PIXELGUY_DROP_IN, PixelguyDropInAct.BUMP_AT_MS - 200, FRIGHT, "he tips over the eave");
        at(Act.PIXELGUY_DROP_IN, PixelguyDropInAct.BUMP_AT_MS + 200, FRIGHT, "the house bumps him");
        at(Act.PIXELGUY_SKATE, PixelguySkateAct.FLIPPED_AT_MS + 100, JOY, "he has landed the heelflip");
        at(Act.PIXELGUY_SPELL, PixelguySpellAct.SWEEPS_AT_MS + 100, FOCUS, "he casts his spell");
        at(Act.PIXELGUY_PARACHUTE, PixelguyParachuteAct.SEES_AT_MS + 100, FRIGHT, "he comes into view, falling fast");
        at(Act.PIXELGUY_PARACHUTE, PixelguyParachuteAct.HOP_AT_MS + 200, JOY, "the house hops for him");
        at(Act.PIXELGUY_DRIVE_IN, SportsCarRide.BRAKES_AT_MS + 500, EFFORT, "he brakes hard");
        at(Act.PIXELGUY_DRIVE_IN, SportsCarRide.LAUNCH_AT_MS + 300, JOY, "he shoots off");
        for (long rev : SportsCarRide.REVS_AT_MS) at(Act.PIXELGUY_DRIVE_IN, rev + 100, MISCHIEF, "he revs the engine");
    }

    private static void at(Act act, long ms, Face face, String when) { assert faceAt(act, ms) == face : when + ": " + faceAt(act, ms) + ", not " + face; }

    private static void during(Act act, Move move, Face face) { during(act, move, 0, Long.MAX_VALUE, face); }

    /** He shows {@code face} from {@code fromMs} to {@code toMs} after he first makes {@code move}, as long as he makes it. */
    private static void during(Act act, Move move, long fromMs, long toMs, Face face) {
        long first = -1;
        int seen = 0;
        for (long ms = 0; ms < act.choreography().durationMillis(); ms += STEP_MS) {
            Pixelguy guy = act.choreography().pixelguyAt(ms);
            if (!guy.showing() || guy.move() != move) continue;
            if (first < 0) first = ms;
            if (ms - first < fromMs || ms - first >= toMs) continue;
            assert guy.face() == face : act + ", " + move + " at " + ms + ": " + guy.face() + ", not " + face;
            seen++;
        }
        assert seen > 0 : act + " has a " + move;
    }

    /** An expression lasts long enough whether or not he blinks in it, and a blink is always as long. */
    static void anExpressionLastsLongEnoughToRead() {
        for (Act act : HIS_ACTS) {
            Face shown = null;
            long since = 0, open = 0;
            for (long ms = 0; ms <= act.choreography().durationMillis(); ms += STEP_MS) {
                Face face = faceAt(act, ms);
                if (face == BLINK) continue;
                assert ms - open <= STEP_MS || ms - open == BLINK_MS + STEP_MS : act + " blinks for " + (ms - open - STEP_MS) + " ms at " + open;
                open = ms;
                if (face == shown) continue;
                assert shown == null || ms - since >= READABLE_MS : act + " shows " + shown + " for only " + (ms - since) + " ms at " + since;
                shown = face;
                since = ms;
            }
        }
    }

    /** On foot, he blinks only while he stands or sits, and at least once wherever he does so for {@link #LONG_REST_MS} on end. */
    static void heBlinksAsHeStandsOrSits() {
        for (Act act : HIS_ACTS) {
            long restsFrom = -1;
            boolean blinked = false;
            for (long ms = 0; ms <= act.choreography().durationMillis(); ms += STEP_MS) {
                Pixelguy guy = act.choreography().pixelguyAt(ms);
                boolean rests = guy.showing() && RESTS.contains(guy.move()), blinks = guy.face() == BLINK;
                assert rests || !blinks : act + " blinks at " + ms + " in a " + guy;
                if (rests) {
                    if (restsFrom < 0) restsFrom = ms;
                    blinked |= blinks;
                    continue;
                }
                assert restsFrom < 0 || blinked || ms - restsFrom < LONG_REST_MS : act + " rests from " + restsFrom + " to " + ms + " without a blink";
                restsFrom = -1;
                blinked = false;
            }
        }
    }

    /** A wink is for us: he gives it facing us, from the roof's tip and from his car. */
    static void heWinksAtUs() {
        for (Act act : HIS_ACTS) {
            int winking = 0;
            for (long ms = 0; ms < act.choreography().durationMillis(); ms += STEP_MS) {
                if (faceAt(act, ms) != WINK) continue;
                SportsCar car = act.choreography().sportsCarAt(ms);
                assert act.choreography().pixelguyAt(ms).move() == Move.SIT || car.turnedToUs() == 1 : act + " winks at " + ms + ", not at us";
                winking += STEP_MS;
            }
            boolean winks = act == Act.PIXELGUY_CLIMB || act == Act.PIXELGUY_DRIVE_IN;
            assert winks ? winking >= SHORTEST_WINK_MS && winking <= LONGEST_WINK_MS : winking == 0 : act + " winks for " + winking + " ms";
        }
    }

    /** A leg wears its move's face, or another, and another still for a part of it, wherever he goes on it. */
    static void aLegWearsItsFaces() {
        LongFunction<Pixelguy> way = ms -> Pixelguy.of(0, 0.1f, false, Move.PARACHUTE, 0.5f);
        PixelguyRoute route = new PixelguyRoute(PixelguyRoute.still(Move.CROUCH, 500, 0, false),
            PixelguyRoute.still(Move.STAND, 500, 0, false).wearing(SMILE).wearing(FRIGHT, 200, 400).blinking(100),
            PixelguyRoute.floating(Move.PARACHUTE, 500, way).wearing(EFFORT));
        assert route.at(0).face() == Move.CROUCH.face() && route.at(499).face() == Move.CROUCH.face() : "the move's own";
        assert route.at(500).face() == SMILE && route.at(699).face() == BLINK && route.at(720).face() == FRIGHT && route.at(900).face() == SMILE : "its own, and part by part";
        assert route.at(1000).face() == EFFORT && route.at(1000).lift() == 0.1f : "floating too";
        assert route.at(1500) == Pixelguy.NONE : "none once he is off";
    }
}
