// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import static io.github.thomasschulze.casita.animation.PixelguyRoute.CELL;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.still;
import static io.github.thomasschulze.casita.animation.PixelguyRoute.stunt;

import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import io.github.thomasschulze.casita.animation.PixelguyRoute.Leg;
import java.util.ArrayList;
import java.util.List;

/**
 * Pixelguy, as a crash test dummy, drives his sports car into the house's wall, flies out through the windscreen and over the
 * roof and lands on his head on the other side (see {@link CrashTestRide} for the cars). He gets up slowly and stands dazed until
 * another car throws his own over the roof and onto him; then his head turns up in its window and he drives off. He is a thing here,
 * whose face never changes; the house does all the feeling: it is shoved aside, follows both flights with wide eyes, worries
 * about him and laughs once he is back.
 */
final class PixelguyCrashTestAct implements Choreography {
    /** How long the dummy flies, from where in the car and how high, and where he lands on his head, just beside the right wall. */
    private static final long FLIGHT_MS = 1400;
    private static final float WINDSCREEN_X = CrashTestRide.RESTS_X + 30 * CELL, WINDSCREEN_LIFT = 42 * CELL, HEAD_X = 146 * CELL;
    /** How long he sticks there, topples over, bounces once, lies still and gets up. */
    private static final long STICKS_MS = 110, TOPPLES_MS = 330, BOUNCES_MS = 150, LIES_MS = 650, GETS_UP_MS = 1500;
    /** Where he lies, and where his hip is as he stands: over his feet, which stay where they are while he gets up. */
    private static final float LIES_X = 180 * CELL, STANDS_X = LIES_X + Move.DUMMY_ROCK.placedAhead() * CELL;
    /** How long he takes to rock back and forth once, and how long he lies again, knocked flat, before the wreck hides him. */
    private static final long ROCKS_MS = 720, FLOORED_MS = 100;
    /** When he lands on his head. */
    static final long ON_HIS_HEAD_AT_MS = CrashTestRide.FLIES_OUT_AT_MS + FLIGHT_MS;
    static final PixelguyRoute ROUTE = new PixelguyRoute(WINDSCREEN_LIFT, legs());

    static final long DURATION_MS = CrashTestRide.GONE_AT_MS + 650;
    /** When its eyes dart to the yellow car and to the orange one. */
    static final long NOTICES_AT_MS = 200, HEARS_AT_MS = CrashTestRide.OTHER_AT_MS + 250;

    /** How long its eyes take to dart to a car, and to turn to what flies off after a crash. */
    private static final long DARTS_MS = 130, TURNS_SHUT_MS = 80;
    /** When it hops as the ground shakes: it goes down for it just before the wreck does. */
    static final long HOPS_AT_MS = CrashTestRide.LANDS_AT_MS - 40;

    /** How long after the first crash it has sprung back, and how far past its resting place then, in house widths. */
    static final long SPRUNG_BACK_MS = 600;
    static final float SPRINGS_PAST = 4 * CELL;
    // What the first crash does to it, each as milliseconds after it and the value then.
    /** How far it is shoved aside, in house widths, how far its hips curve away before its roof, in degrees, and how much slimmer it is squeezed. */
    private static final float[] SHOVED_AT = {0, 100, 170, SPRUNG_BACK_MS, 950}, SHOVES = {0, 0.085f, 0.085f, -SPRINGS_PAST, 0};
    private static final float[] HIPS_AT = {0, 70, 240, 480, 800}, HIPS = {0, 9, -4, 1.5f, 0};
    private static final float[] SQUEEZED_AT = {0, 60, 110, 320, 600}, SQUEEZES = {0, 0.06f, 0.06f, -0.03f, 0};
    /** How its roof whips after, leaning and bending, in degrees. */
    private static final float[] WHIPS_AT = {40, 280, 340, 660, 1000}, LEANS = {0, 4.5f, 4.5f, -1, 0}, BENDS = {0, 7, 7, -2, 0};

    /** How much bigger its eyes grow as it starts, is shocked and worries. */
    private static final float STARTLED_EYES = 0.15f, SHOCKED_EYES = 0.28f, WORRIED_EYES = 0.06f;

    /** The dummy's way from the car to where that buries him; he keeps his one face on it. */
    private static Leg[] legs() {
        List<Leg> legs = new ArrayList<>();
        legs.add(new PixelguyRoute.Flight(FLIGHT_MS, WINDSCREEN_X, HEAD_X, WINDSCREEN_LIFT, false).part(Move.DUMMY_FLY, 0, FLIGHT_MS, 0, 1));
        legs.add(stunt(Move.DUMMY_TOPPLE, STICKS_MS, HEAD_X, HEAD_X, false, 0, 0));
        legs.add(stunt(Move.DUMMY_TOPPLE, TOPPLES_MS, HEAD_X, LIES_X, false, 0, 1).falling());
        legs.add(stunt(Move.DUMMY_LIE, BOUNCES_MS, LIES_X, LIES_X, false, 0, 0).flying(PixelguyRoute.bowOf(BOUNCES_MS)));
        legs.add(stunt(Move.DUMMY_LIE, LIES_MS, LIES_X, LIES_X, false, 1, 1));
        legs.add(still(Move.DUMMY_GET_UP, GETS_UP_MS, LIES_X, false));
        long outOfTheCar = FLIGHT_MS + STICKS_MS + TOPPLES_MS + BOUNCES_MS + LIES_MS + GETS_UP_MS;
        for (long left = CrashTestRide.LANDS_AT_MS - CrashTestRide.FLIES_OUT_AT_MS - outOfTheCar - FLOORED_MS; left > 0; left -= ROCKS_MS) {
            long ms = Math.min(ROCKS_MS, left);
            legs.add(stunt(Move.DUMMY_ROCK, ms, STANDS_X, STANDS_X, false, 0, ms / (float) ROCKS_MS));
        }
        legs.add(still(Move.DUMMY_LIE, FLOORED_MS, LIES_X, false));
        return legs.toArray(new Leg[0]);
    }

    /** How long {@code ms} into the act the first crash, the second one and the wreck's landing are past. */
    private static long sinceCrash(long ms) { return ms - CrashTestRide.CRASH_AT_MS; }
    private static long sinceToss(long ms) { return ms - CrashTestRide.TOSS_AT_MS; }
    private static long sinceLanding(long ms) { return ms - CrashTestRide.LANDS_AT_MS; }

    /** Where the foot of the house's left wall is {@code ms} into the act, as the crash shoves and squeezes it, in house widths from its resting middle. */
    static float leftWallAt(long ms) {
        long hit = sinceCrash(ms);
        return Easing.keyed(SHOVED_AT, SHOVES, hit) - 0.5f / (1 + Easing.keyed(SQUEEZED_AT, SQUEEZES, hit));
    }

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public Pixelguy pixelguyAt(long ms) { return ROUTE.at(ms - CrashTestRide.FLIES_OUT_AT_MS); }

    @Override public SportsCar sportsCarAt(long ms) { return CrashTestRide.yellowAt(ms); }

    @Override public SportsCar otherCarAt(long ms) { return CrashTestRide.orangeAt(ms); }

    @Override public void shape(long ms, Pose.Builder pose) {
        if (ms <= NOTICES_AT_MS) return;
        float on = Easing.window(ms, DURATION_MS, 300, 600);
        float noticed = Easing.smooth((ms - NOTICES_AT_MS) / (float) DARTS_MS) * on;
        look(ms, noticed, pose);
        move(ms, on, pose);
        feel(ms, noticed, on, pose);
        shutEyes(ms, pose);
    }

    /** Its eyes, on what matters by {@code noticed}, 0 to 1: the yellow car, the dummy, the orange car and the wreck. After each crash they turn while they are shut. */
    private static void look(long ms, float noticed, Pose.Builder pose) {
        Pixelguy dummy = ROUTE.lastSeenAt(ms - CrashTestRide.FLIES_OUT_AT_MS);
        float yellow = PixelguyWatch.aside(CrashTestRide.yellowXAt(ms)), x = yellow, y = 0.6f;
        float onDummy = Easing.smooth((ms - CrashTestRide.FLIES_OUT_AT_MS) / (float) TURNS_SHUT_MS);
        x = Easing.mix(x, PixelguyWatch.aside(dummy), onDummy);
        y = Easing.mix(y, PixelguyWatch.down(dummy), onDummy);
        float onOrange = Easing.smooth((ms - HEARS_AT_MS) / (float) DARTS_MS);
        x = Easing.mix(x, PixelguyWatch.aside(CrashTestRide.orangeXAt(ms)), onOrange);
        y = Easing.mix(y, 0.7f, onOrange);
        float onWreck = Easing.smooth(sinceToss(ms) / (float) TURNS_SHUT_MS);
        x = Easing.mix(x, yellow, onWreck);
        y = Easing.mix(y, Math.max(-1, 0.8f - 2.6f * CrashTestRide.crashAt(ms).lift()), onWreck);
        pose.look(Easing.mix(pose.lookX(), x, noticed), Easing.mix(pose.lookY(), y, noticed));
    }

    /** Its body: it leans after its eyes, is shoved by the first crash, leans out of the way of the orange car and hops as the wreck shakes the ground. */
    private static void move(long ms, float on, Pose.Builder pose) {
        long hit = sinceCrash(ms), toss = sinceToss(ms), landed = sinceLanding(ms);
        float bodyNoticed = PixelguyWatch.bodyNoticed(ms - NOTICES_AT_MS);
        float struck = Easing.smooth(hit / 200f), settled = Easing.smooth((hit - 700) / 500f);
        float after = Easing.smooth((ms - ON_HIS_HEAD_AT_MS + 250) / 500f);
        float away = Easing.smooth((toss + 420) / 300f) * (1 - Easing.smooth((toss - 550) / 600f));
        PixelguyWatch.leanToward(pose, -bodyNoticed * (1 - struck) + (2 * after - 1 - 1.3f * away) * settled * on);

        pose.offset(pose.offsetX() + Easing.keyed(SHOVED_AT, SHOVES, hit), pose.offsetY());
        pose.counterBend(pose.counterBend() + Easing.keyed(HIPS_AT, HIPS, hit));
        pose.tilt(pose.tilt() + Easing.keyed(WHIPS_AT, LEANS, hit)).bend(pose.bend() + Easing.keyed(WHIPS_AT, BENDS, hit) - 5 * Easing.bump(landed / 420f));
        pose.squashOrStretch(Easing.keyed(SQUEEZED_AT, SQUEEZES, hit));
        Hop.shape(ms - HOPS_AT_MS, 0.55f, pose);
    }

    /** Its face, its brows up by {@code noticed}, 0 to 1: startled by each car, shocked after each crash, worried until the dummy turns up, and then it laughs. */
    private static void feel(long ms, float noticed, float on, Pose.Builder pose) {
        long hit = sinceCrash(ms), toss = sinceToss(ms), landed = sinceLanding(ms), turnsUp = ms - CrashTestRide.RISES_AT_MS;
        // Each crash wipes the start off its face while its eyes close.
        float crashed = Easing.smooth(hit / 60f);
        float startled = Math.max(PixelguyWatch.startled(ms - NOTICES_AT_MS) * (1 - crashed), PixelguyWatch.startled(ms - HEARS_AT_MS) * (1 - Easing.smooth(toss / 60f)));
        float shocked = Math.max(Easing.backOut((hit - 180) / 250f) * (1 - Easing.smooth((hit - 1700) / 600f)), Easing.backOut((toss - 60) / 250f) * (1 - Easing.smooth((landed - 700) / 500f)));
        float relieved = Easing.smooth((turnsUp - 420) / 250f), worried = Easing.smooth((hit - 180) / 250f) * (1 - relieved);
        pose.brows(noticed).browLift(Math.max(Math.max(startled, shocked), 0.6f * worried));
        pose.eyeSize(pose.eyeSize() * (1 + Math.max(STARTLED_EYES * startled, Math.max(SHOCKED_EYES * shocked, WORRIED_EYES * worried))));
        pose.eyeSmile(Math.max(pose.eyeSmile(), 0.85f * relieved * on));

        float laughs = Easing.window(turnsUp - 500, 1900, 250, 350);
        if (laughs > 0.2f) pose.mouth(MouthShape.OPEN).mouthOpenness(0.45f * laughs).mouthWidth(1 + 0.08f * laughs);
        else if (relieved < 0.8f && (startled > 0.3f || hit >= 0)) {
            pose.mouth(MouthShape.ROUND).mouthOpenness(Easing.mix(0.3f + 0.3f * startled, 0.25f + 0.5f * Math.max(shocked, 0.5f * startled), crashed));
        }
    }

    /** It squeezes its eyes shut at each crash and as the wreck comes down. */
    private static void shutEyes(long ms, Pose.Builder pose) {
        float shut = Math.max(Easing.window(sinceCrash(ms), 260, 40, 110), Math.max(Easing.window(sinceToss(ms) + 30, 200, 40, 90), Easing.window(sinceLanding(ms) + 30, 260, 40, 110)));
        pose.eyeOpenness(pose.eyeOpenness() * (1 - shut));
    }
}
