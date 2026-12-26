// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import static io.github.thomasschulze.casita.animation.PixelguyRoute.CELL;
import static io.github.thomasschulze.casita.animation.SportsCarRide.COMES_FROM;
import static io.github.thomasschulze.casita.animation.SportsCarRide.GOES_TO;

/**
 * How the two {@link SportsCar}s move in {@link PixelguyCrashTestAct}: the yellow one, the dummy at the wheel, races in from the
 * left and into the house's wall, which pushes the wreck back; the orange one races in from the right, slips its low nose
 * under the wreck's and drives on, and the wreck flies over the roof, once round, and comes down on its wheels on the other side.
 * There the dummy's head turns up in its window, and he drives off to the right. Both come from and go to where the car of {@link SportsCarRide} does. Lengths are in house widths from the
 * house's resting middle.
 */
final class CrashTestRide {
    /** How far a car's nose is ahead of its middle, and a wreck's. */
    private static final float NOSE = 104 * CELL, CRUMPLED_NOSE = 90 * CELL;

    /** How fast the yellow car comes, in house widths a second, and where its nose meets the wall, which leans toward it a little. */
    private static final float SPEED = 1.15f, HITS_X = -0.5f - 3 * CELL - NOSE;
    static final long CRASH_AT_MS = Math.round((HITS_X - COMES_FROM) / SPEED * 1000);
    /** When the dummy flies out through the windscreen. */
    static final long FLIES_OUT_AT_MS = CRASH_AT_MS + 50;
    /** Where the wreck rests: its nose goes with the wall as that gives and springs back, and stays where the wall has been furthest. */
    static final float RESTS_X = -0.5f - PixelguyCrashTestAct.SPRINGS_PAST - CRUMPLED_NOSE;

    /** When the orange car throws the wreck: once the dummy, back on his feet, has stood dazed for 1.15 seconds. */
    static final long TOSS_AT_MS = CRASH_AT_MS + 5340;
    /** How fast the orange car goes, how far its nose is under the wreck's then, and when it sets out for that. */
    private static final float OTHER_SPEED = 2.1f, UNDER = 22 * CELL, OTHER_HITS_X = RESTS_X + CRUMPLED_NOSE - UNDER + NOSE;
    static final long OTHER_AT_MS = TOSS_AT_MS - Math.round((GOES_TO - OTHER_HITS_X) / OTHER_SPEED * 1000);

    /** How long the wreck is in the air, and where it comes down. */
    private static final long TOSS_MS = 1420;
    static final long LANDS_AT_MS = TOSS_AT_MS + TOSS_MS;
    static final float LANDS_X = 194 * CELL;
    /** How long it bounces, the first and the second time. */
    private static final long BOUNCE_MS = 220, SECOND_BOUNCE_MS = 120;
    /** How far ahead of the resting wreck's middle the glass bursts out as it is hit again: the last splinters in the frame. */
    private static final float SPLINTERS = 10 * CELL;

    /** When the dummy's head rises in the window and how long it takes, when he starts the engine and when he drives off. */
    static final long RISES_AT_MS = LANDS_AT_MS + 800;
    private static final long RISE_MS = 450;
    static final long LEAVES_AT_MS = RISES_AT_MS + RISE_MS + 550;
    private static final long STARTS_AT_MS = LEAVES_AT_MS - 450;
    static final long GONE_AT_MS = LEAVES_AT_MS + SportsCarRide.launchMs(GOES_TO - LANDS_X);
    /** How long after he drives off the front wheels turn too fast to see their holes. */
    private static final long BLURS_AFTER_MS = 200;

    private CrashTestRide() {}

    /** Where the yellow car is {@code ms} into the act; before it where it comes from, and once it is gone where it went. */
    static float yellowXAt(long ms) {
        if (ms < CRASH_AT_MS) return COMES_FROM + SPEED * Math.max(0, ms) / 1000f;
        if (ms < TOSS_AT_MS) return PixelguyCrashTestAct.leftWallAt(Math.min(ms, CRASH_AT_MS + PixelguyCrashTestAct.SPRUNG_BACK_MS)) - CRUMPLED_NOSE;
        if (ms < LANDS_AT_MS) return Easing.mix(RESTS_X, LANDS_X, tossed(ms));
        return SportsCarRide.launched(LANDS_X, Math.max(0, Math.min(ms, GONE_AT_MS) - LEAVES_AT_MS));
    }

    /** How far the wreck is on its way through the air, 0 to 1. */
    private static float tossed(long ms) { return (ms - TOSS_AT_MS) / (float) TOSS_MS; }

    /** The yellow car {@code ms} into the act, or {@link SportsCar#NONE} once it is gone. */
    static SportsCar yellowAt(long ms) {
        if (ms < 0 || ms >= GONE_AT_MS) return SportsCar.NONE;
        boolean comes = ms < CRASH_AT_MS;
        return SportsCar.of(yellowXAt(ms), ms, 0, 0, ms >= STARTS_AT_MS, comes || ms > LEAVES_AT_MS, comes || ms > LEAVES_AT_MS + BLURS_AFTER_MS, TireSmoke.NONE).with(crashAt(ms));
    }

    /** What the crash has made of the yellow car {@code ms} into the act. */
    static CarCrash crashAt(long ms) {
        if (ms < CRASH_AT_MS) return CarCrash.NONE.withDummy(1);
        if (ms < TOSS_AT_MS) return (ms < FLIES_OUT_AT_MS ? CarCrash.WRECK.withDummy(1) : CarCrash.WRECK).shattered(HITS_X, ms - CRASH_AT_MS);
        if (ms < LANDS_AT_MS) {
            return CarCrash.WRECK.tossed(bow(ms - TOSS_AT_MS, TOSS_MS), Math.round(CarCrash.TWELFTHS * tossed(ms))).shattered(RESTS_X + SPLINTERS, ms - TOSS_AT_MS);
        }
        CarCrash standing = ms < RISES_AT_MS ? CarCrash.WRECK : CarCrash.WRECK.withDummy(Easing.smooth((ms - RISES_AT_MS) / (float) RISE_MS));
        long since = ms - LANDS_AT_MS;
        return standing.carrying(1 - (float) Math.exp(-since / (1000 * SnowFollower.GATHERS))).hopping(bow(since, BOUNCE_MS) + bow(since - BOUNCE_MS, SECOND_BOUNCE_MS));
    }

    /** How high a bow of {@code lengthMs}, the toss or a bounce, has the wreck {@code ms} after it left the floor. */
    private static float bow(long ms, long lengthMs) { return PixelguyRoute.bowOf(lengthMs) * Easing.arc(ms / (float) lengthMs); }

    /** Where the orange car is, or would be before it comes and once it is gone: it never brakes. */
    static float orangeXAt(long ms) { return GOES_TO - OTHER_SPEED * (ms - OTHER_AT_MS) / 1000f; }

    /** The orange car {@code ms} into the act, or {@link SportsCar#NONE} before it comes and once it is gone. */
    static SportsCar orangeAt(long ms) {
        float x = orangeXAt(ms);
        if (x > GOES_TO || x < COMES_FROM) return SportsCar.NONE;
        return SportsCar.of(x, ms, 0, 0, false, true, true, TireSmoke.NONE).with(CarCrash.ORANGE);
    }
}
