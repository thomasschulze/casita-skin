// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import io.github.thomasschulze.casita.animation.Pixelguy.Hair;
import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Pixelguy's hair swings after his head: it streams, is thrown, lifts, hangs and settles, the same at any frame rate. */
public final class HairSwingTest {
    private static final int TICK_MS = 10;
    /** How long a shape shows at least. */
    private static final int HOLD_MS = 100;
    private static final Set<Act> HIS_ACTS = ActsShowing.pixelguy();

    public static void main(String[] args) {
        itIsTheSameAtAnyFrameRate();
        theShowHasIt();
        itIsStillAtRest();
        itHangsStillAsTheDummyGetsToHisFeet();
        noMoveStartsElsewhere();
        itStreamsAsHeRunsAndTrailsAsHeJogs();
        itSwingsForwardAsHeStopsAndSettles();
        itLiftsAsHeFallsAndIsPressedAsHeLands();
        itHangsAsHeIsUpsideDown();
        itIsHisWhicheverWayHeFaces();
        itTrailsOnTheSkateboardAndInTheCar();
        aShapeLastsLongEnough();
        aWeakerSwingGoesLessFar();
        System.out.println("HairSwingTest passed");
    }

    private static Choreography on(PixelguyRoute route) {
        return new Choreography() {
            @Override public long durationMillis() { return route.length(); }
            @Override public Pixelguy pixelguyAt(long ms) { return route.at(ms); }
        };
    }

    /** The shape at every tick of {@code choreography}. */
    private static List<Hair> shapes(Choreography choreography, float strength) {
        HairSwing swing = new HairSwing(strength);
        List<Hair> shapes = new ArrayList<>();
        for (long ms = 0; ms < choreography.durationMillis(); ms += TICK_MS) shapes.add(swing.at(choreography, ms));
        return shapes;
    }

    private static List<Hair> shapes(Choreography choreography) { return shapes(choreography, HairSwing.STRENGTH); }

    private static Set<Hair> during(List<Hair> shapes, long fromMs, long toMs) { return EnumSet.copyOf(shapes.subList((int) (fromMs / TICK_MS), (int) (toMs / TICK_MS))); }

    /** It follows from the act and the moment alone: at long and short steps, after a gap, on going back and in another act. */
    static void itIsTheSameAtAnyFrameRate() {
        for (Act act : HIS_ACTS) {
            Choreography choreography = act.choreography();
            List<Hair> shapes = shapes(choreography);
            for (int step : new int[] {1, 16, 33, 40, 97, 1700}) {
                HairSwing swing = new HairSwing();
                for (long ms = step / 2; ms < choreography.durationMillis(); ms += step) assert swing.at(choreography, ms) == shapes.get((int) (ms / TICK_MS)) : act + " in steps of " + step + " ms at " + ms;
            }
            HairSwing swing = new HairSwing();
            Random random = new Random(7);
            for (int i = 0; i < 40; i++) {
                long ms = (long) (random.nextFloat() * choreography.durationMillis());
                if (i % 5 == 0) swing.at(Act.PIXELGUY_RUN_THROUGH.choreography(), 700);
                assert swing.at(choreography, ms) == shapes.get((int) (ms / TICK_MS)) : act + " back and forth at " + ms;
            }
        }
    }

    /** The show's frames have it, his face as the act gives it, and no Pixelguy gets none. */
    static void theShowHasIt() {
        for (Act act : HIS_ACTS) {
            Set<Hair> shown = EnumSet.noneOf(Hair.class);
            for (ShowFrame frame : new ActStage(act, new Random(5), 20).actFrames()) {
                if (frame.pixelguy().showing()) shown.add(frame.pixelguy().hair());
                else assert frame.pixelguy().equals(Pixelguy.NONE) : "no hair without him";
                if (frame.sportsCar().showing()) shown.add(frame.sportsCar().hair());
            }
            assert shown.contains(Hair.STILL) == (act != Act.PIXELGUY_RUN_THROUGH) && shown.size() > 1 : act + " shows " + shown;
        }
        HairSwing swing = new HairSwing();
        for (long ms = 0; ms < 2000; ms += 100) assert swing.at(Act.SNEEZE.choreography(), ms) == Hair.STILL : "still without him";
    }

    static void itIsStillAtRest() {
        Choreography stands = on(new PixelguyRoute(PixelguyRoute.still(Move.STAND, 2000, 0.4f, false)));
        assert during(shapes(stands), 0, 2000).equals(EnumSet.of(Hair.STILL)) : "still as he stands: " + during(shapes(stands), 0, 2000);
        List<Hair> climbs = shapes(Act.PIXELGUY_CLIMB.choreography()), casts = shapes(Act.PIXELGUY_SPELL.choreography());
        assert during(climbs, PixelguyClimbAct.SITS_AT_MS + 700, PixelguyClimbAct.GETS_UP_AT_MS).equals(EnumSet.of(Hair.STILL)) : "still as he sits";
        assert during(casts, PixelguySpellAct.CONJURES_AT_MS + 200, PixelguySpellAct.GIGGLES_AT_MS + 2000).equals(EnumSet.of(Hair.STILL)) : "still as he casts and giggles";
    }

    /** He straightens up over his feet, which stay where they are: nothing there jerks his head, until he has rocked for a while. */
    static void itHangsStillAsTheDummyGetsToHisFeet() {
        long getsUp = CrashTestRide.FLIES_OUT_AT_MS + PixelguyCrashTestAct.ROUTE.startOf(Move.DUMMY_GET_UP);
        List<Hair> shapes = shapes(Act.PIXELGUY_CRASH_TEST.choreography());
        for (long ms = getsUp + 200; ms < getsUp + 2300; ms += TICK_MS) assert shapes.get((int) (ms / TICK_MS)) == Hair.STILL : shapes.get((int) (ms / TICK_MS)) + " at " + ms;
    }

    /** As one move follows on another on foot, he is where he was, once it is counted how far ahead of him a move has his place: a step there would be a jerk to his hair. */
    static void noMoveStartsElsewhere() {
        int changes = 0;
        for (Act act : ActsShowing.pixelguyOnFoot()) {
            Pixelguy last = Pixelguy.NONE;
            for (long ms = 0; ms < act.durationMillis(); ms += TICK_MS) {
                Pixelguy guy = act.choreography().pixelguyAt(ms);
                if (guy.showing() && last.showing() && guy.move() != last.move()) {
                    changes++;
                    float step = Math.abs(cellsAcross(guy) - cellsAcross(last));
                    assert step <= 5 : act + ": " + step + " cells from " + last + " to " + guy + " at " + ms;
                }
                last = guy;
            }
        }
        assert changes > 40 : changes + " changes of his move";
    }

    /** Where he is across, in cells, wherever the frames of his move are drawn about. */
    private static float cellsAcross(Pixelguy guy) { return guy.x() * Pixelguy.CELLS_PER_HOUSE - (guy.facingLeft() ? -1 : 1) * guy.move().placedAhead(); }

    static void itStreamsAsHeRunsAndTrailsAsHeJogs() {
        List<Hair> runs = shapes(Act.PIXELGUY_RUN_THROUGH.choreography());
        assert during(runs, 0, PixelguyRunThroughAct.GONE_AT_MS).equals(EnumSet.of(Hair.STREAM, Hair.STREAM_UP)) : "streams at a run, up and down with his steps: " + during(runs, 0, PixelguyRunThroughAct.GONE_AT_MS);
        Choreography jogs = on(new PixelguyRoute(PixelguyRoute.jog(-2, 0)));
        assert during(shapes(jogs), 0, jogs.durationMillis()).equals(EnumSet.of(Hair.BACK)) : "trails at a jog: " + during(shapes(jogs), 0, jogs.durationMillis());
    }

    /** As he stops dead it swings on past him, back and is still within 0.8 seconds. */
    static void itSwingsForwardAsHeStopsAndSettles() {
        PixelguyRoute route = new PixelguyRoute(PixelguyRoute.run(-1.5f, 0), PixelguyRoute.still(Move.STAND, 2000, 0, false));
        long stops = route.startOf(Move.STAND);
        List<Hair> shapes = shapes(on(route));
        assert during(shapes, stops, stops + 30).contains(Hair.STREAM) || during(shapes, stops, stops + 30).contains(Hair.STREAM_UP) : "it lags behind the stop";
        assert during(shapes, stops, stops + 300).contains(Hair.FORWARD) : "and swings past: " + shapes.subList((int) stops / TICK_MS, (int) stops / TICK_MS + 60);
        long braked = PixelguyAct.ROUTE.endOf(Move.SKID);
        assert during(shapes(Act.PIXELGUY.choreography()), braked - 50, braked + 100).contains(Hair.FORWARD) : "past him too as he brakes with his heels";
        assert during(shapes, stops + 800, stops + 2000).equals(EnumSet.of(Hair.STILL)) : "then settles: " + during(shapes, stops + 800, stops + 2000);
    }

    static void itLiftsAsHeFallsAndIsPressedAsHeLands() {
        List<Hair> somersault = shapes(Act.PIXELGUY.choreography());
        long lands = PixelguyAct.ROUTE.endOf(Move.SOMERSAULT);
        assert during(somersault, lands, lands + 250).contains(Hair.PRESSED) : "pressed as he lands: " + during(somersault, lands, lands + 250);
        List<Hair> drops = shapes(Act.PIXELGUY_DROP_IN.choreography());
        long sits = PixelguyClimbAct.SITS_AT_MS, bumped = PixelguyDropInAct.BUMP_AT_MS, down = PixelguyDropInAct.LANDS_AT_MS;
        assert during(drops, 300, 1200).contains(Hair.FLYING) : "up as he slides down the rope: " + during(drops, 300, 1200);
        Set<Hair> seated = during(shapes(Act.PIXELGUY_CLIMB.choreography()), sits, sits + 250);
        assert seated.contains(Hair.LIFTED) && seated.contains(Hair.PRESSED) : "up as he drops onto the tip, then pressed: " + seated;
        assert during(drops, bumped, bumped + 300).contains(Hair.PRESSED) : "pressed as the house tosses him up: " + during(drops, bumped, bumped + 300);
        assert during(drops, down, down + 250).contains(Hair.PRESSED) : "pressed as he lands: " + during(drops, down, down + 250);
        List<Hair> parachutes = shapes(Act.PIXELGUY_PARACHUTE.choreography());
        assert during(parachutes, 200, 1000).contains(Hair.FLYING) : "up as he comes fast: " + during(parachutes, 200, 1000);
        Set<Hair> flutters = during(parachutes, 2000, PixelguyParachuteAct.LANDS_AT_MS);
        assert flutters.contains(Hair.LIFTED) && flutters.contains(Hair.STILL) && !flutters.contains(Hair.FLYING) : "it flutters as he sinks: " + flutters;
        assert during(parachutes, PixelguyParachuteAct.LANDS_AT_MS + 1500, PixelguyParachuteAct.ROUTE.startOf(Move.CARRY)).equals(EnumSet.of(Hair.STILL)) : "still once he is down";
    }

    /** On his hands and in the middle of a somersault it hangs from his crown, straight or trailing. */
    static void itHangsAsHeIsUpsideDown() {
        Choreography act = Act.PIXELGUY.choreography();
        List<Hair> shapes = shapes(act);
        for (Move move : new Move[] {Move.CARTWHEEL, Move.FLICK_FLACK, Move.SOMERSAULT}) {
            int hanging = 0, upsideDown = 0;
            for (long ms = 0; ms < act.durationMillis(); ms += TICK_MS) {
                Pixelguy guy = act.pixelguyAt(ms);
                if (guy.move() != move || Math.abs(Math.abs(move.turnAt(guy.progress())) - 200) > 40) continue;
                upsideDown++;
                if (EnumSet.of(Hair.LIFTED, Hair.FLYING, Hair.STREAM_UP).contains(shapes.get((int) (ms / TICK_MS)))) hanging++;
            }
            assert upsideDown > 5 && hanging > 0.5f * upsideDown : move + ": hangs in " + hanging + " of " + upsideDown + " ticks upside down";
        }
    }

    static void itIsHisWhicheverWayHeFaces() {
        assert shapes(on(there(1))).equals(shapes(on(there(-1)))) : "his hair is the same the other way round";
    }

    /** Him running, stopping, tossed up and landing, to the right or, with -1, to the left. */
    private static PixelguyRoute there(int side) {
        boolean left = side < 0;
        return new PixelguyRoute(PixelguyRoute.run(-1.5f * side, 0), PixelguyRoute.still(Move.CROUCH, 200, 0, left),
            PixelguyRoute.stunt(Move.SOMERSAULT, 720, 0, 0.3f * side, left, 0.2f, 1).flying(0.24f), PixelguyRoute.still(Move.LAND, 400, 0.3f * side, left));
    }

    static void itTrailsOnTheSkateboardAndInTheCar() {
        Choreography skates = Act.PIXELGUY_SKATE.choreography();
        List<Hair> onTheBoard = shapes(skates);
        assert during(onTheBoard, 1000, PixelguySkateAct.TURN_AT_MS).equals(EnumSet.of(Hair.BACK)) : "back as he rolls: " + during(onTheBoard, 1000, PixelguySkateAct.TURN_AT_MS);
        assert during(onTheBoard, PixelguySkateAct.FLIP_AT_MS, PixelguySkateAct.FLIP_AT_MS + 250).contains(Hair.PRESSED) : "pressed as he pops";
        List<Hair> drives = shapes(Act.PIXELGUY_DRIVE_IN.choreography());
        long stops = SportsCarRide.STOPS_AT_MS, launch = SportsCarRide.LAUNCH_AT_MS;
        assert during(drives, 0, SportsCarRide.BRAKES_AT_MS).equals(EnumSet.of(Hair.STREAM)) : "streams as he races in: " + during(drives, 0, SportsCarRide.BRAKES_AT_MS);
        assert during(drives, stops + 700, launch).equals(EnumSet.of(Hair.STILL)) : "still as he stands: " + during(drives, stops + 700, launch);
        Set<Hair> off = during(drives, launch, SportsCarRide.GONE_AT_MS);
        assert off.contains(Hair.BACK) && off.contains(Hair.STREAM) : "and streams again as he shoots off: " + off;
    }

    /** No shape flashes by: each lasts long enough, unless he goes. */
    static void aShapeLastsLongEnough() {
        for (Act act : HIS_ACTS) {
            List<Hair> shapes = shapes(act.choreography());
            int since = 0;
            for (int i = 1; i < shapes.size(); i++) {
                boolean there = act.choreography().pixelguyAt(i * TICK_MS).showing() || act.choreography().sportsCarAt(i * TICK_MS).showing();
                if (shapes.get(i) == shapes.get(i - 1) || !there) continue;
                assert (i - since) * TICK_MS >= HOLD_MS || since == 0 : act + ": " + shapes.get(i - 1) + " for " + (i - since) * TICK_MS + " ms at " + since * TICK_MS;
                since = i;
            }
        }
    }

    /** One number sets how far it swings: at half the strength his run only takes it back. */
    static void aWeakerSwingGoesLessFar() {
        Set<Hair> calm = during(shapes(Act.PIXELGUY_RUN_THROUGH.choreography(), 0.5f), 0, PixelguyRunThroughAct.GONE_AT_MS);
        assert calm.equals(EnumSet.of(Hair.BACK)) : "calmer: " + calm;
        for (float strength : new float[] {-0.1f, Float.NaN}) {
            try {
                new HairSwing(strength);
            } catch (IllegalArgumentException expected) {
                continue;
            }
            throw new AssertionError("a strength of " + strength + " is refused, " + Arrays.toString(Hair.values()));
        }
    }
}
