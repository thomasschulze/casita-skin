// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import io.github.thomasschulze.casita.animation.Pixelguy.Face;
import io.github.thomasschulze.casita.animation.Pixelguy.Hair;

/**
 * How the {@link SportsCar} moves in {@link PixelguyDriveInAct}: it races in from the left, brakes to a full stop with
 * its nose down and rocks back; Pixelguy looks at us and winks, revs the engine twice, burns the tires on the spot and shoots off
 * to the right, its nose up. Lengths are in house widths from the house's resting middle.
 */
final class SportsCarRide {
    /** Where it comes from and goes to: beyond the edge of every usual screen, all of its length. */
    static final float COMES_FROM = -2.2f, GOES_TO = 2.2f;
    /** Where it stops: its tail 3 cells from the edge of the narrowest usual screens, its nose below the mouth. */
    static final float STOP_X = -0.49f;
    /** How fast it comes, in house widths a second, and how long it brakes, evenly. */
    private static final float SPEED = 2;
    private static final long BRAKING_MS = 1000;
    private static final float BRAKES_X = STOP_X - SPEED * BRAKING_MS / 2000f;

    static final long BRAKES_AT_MS = Math.round((BRAKES_X - COMES_FROM) / SPEED * 1000);
    static final long STOPS_AT_MS = BRAKES_AT_MS + BRAKING_MS;
    /** When he turns his head to us and back to the road, and how long he turns it. */
    static final long LOOKS_AT_US_MS = STOPS_AT_MS + 445, LOOKS_BACK_MS = LOOKS_AT_US_MS + 800;
    private static final long TURN_MS = 200;
    /** When he winks at us, for how long, and when his laugh about it becomes a mischievous grin at the road. */
    static final long WINKS_AT_MS = STOPS_AT_MS + 750, WINK_MS = 450, SCHEMES_AT_MS = STOPS_AT_MS + 1450;
    /** When he revs the engine, and for how long each time. */
    static final long[] REVS_AT_MS = {STOPS_AT_MS + 1600, STOPS_AT_MS + 2000};
    static final long REV_MS = 290;
    static final long BURNOUT_AT_MS = STOPS_AT_MS + 2350, SMOKES_AT_MS = BURNOUT_AT_MS + 50;
    /** When it shoots off: LAUNCH_MS in tools/pixelguy/tire_smoke.py after the smoke begins. */
    static final long LAUNCH_AT_MS = SMOKES_AT_MS + 1250;
    /** How far it is after its first second, its way growing with the square of time: LAUNCH in tools/pixelguy/tire_smoke.py. */
    private static final float LAUNCH = 1.7216f;
    static final long GONE_AT_MS = LAUNCH_AT_MS + launchMs(GOES_TO - STOP_X);
    /** From how many house widths a second on its wheels turn too fast to see their holes. */
    private static final float BLURS_FROM = 0.6f;

    /** How the nose goes as it brakes, stops and rocks back: milliseconds after it begins to brake, and cells. */
    private static final float[] ROCKS_AT_MS = {0, 90, BRAKING_MS - 10, BRAKING_MS + 150, BRAKING_MS + 280, BRAKING_MS + 370}, ROCKS = {0, -2, -2, 1.2f, -0.8f, 0};

    private SportsCarRide() {}

    /** Where a car is {@code ms} after it shot off from {@code x}, and how long it takes for so long a {@code way}. */
    static float launched(float x, long ms) {
        float seconds = ms / 1000f;
        return x + LAUNCH * seconds * seconds;
    }
    static long launchMs(float way) { return Math.round(1000 * Math.sqrt(way / LAUNCH)); }

    /** Where the car is {@code ms} into the act; before it where it comes from, and once it is gone where it went. */
    static float xAt(long ms) {
        if (ms < BRAKES_AT_MS) return COMES_FROM + SPEED * Math.max(0, ms) / 1000f;
        long since = Math.min(ms, GONE_AT_MS) - LAUNCH_AT_MS;
        if (since > 0) return launched(STOP_X, since);
        float left = Math.max(0, STOPS_AT_MS - ms) / (float) BRAKING_MS;
        return STOP_X - (STOP_X - BRAKES_X) * left * left;
    }

    /** The car {@code ms} into the act, or {@link SportsCar#NONE} once it is gone. */
    static SportsCar at(long ms) {
        if (ms < 0 || ms >= GONE_AT_MS) return SportsCar.NONE;
        float revving = Easing.bumps(ms, REVS_AT_MS, REV_MS);
        boolean burning = ms >= BURNOUT_AT_MS && ms < LAUNCH_AT_MS;
        float pitch = Easing.keyed(ROCKS_AT_MS, ROCKS, ms - BRAKES_AT_MS) + SportsCar.MOST_PITCH * revving
                + Easing.smooth((ms - BURNOUT_AT_MS) / 60f) + Easing.smooth((ms - LAUNCH_AT_MS) / 100f);
        float turned = Easing.clamp01(Math.min(ms - LOOKS_AT_US_MS, LOOKS_BACK_MS + TURN_MS - ms) / (float) TURN_MS);
        boolean fast = (xAt(ms + 5) - xAt(ms - 5)) / 0.01f > BLURS_FROM;
        return SportsCar.of(xAt(ms), ms, pitch, turned, revving > 0.3f || burning, fast || ms >= BURNOUT_AT_MS, fast, TireSmoke.of(STOP_X, ms - SMOKES_AT_MS))
                .looking(faceAt(ms), Hair.STILL);
    }

    /** His expression at the wheel: glad of the speed, but while he brakes hard, and up to mischief until he shoots off. */
    private static Face faceAt(long ms) {
        if (ms < BRAKES_AT_MS || ms >= LAUNCH_AT_MS) return Face.JOY;
        if (ms < STOPS_AT_MS) return Face.EFFORT;
        if (ms < WINKS_AT_MS) return Face.SMILE;
        if (ms < WINKS_AT_MS + WINK_MS) return Face.WINK;
        return ms < SCHEMES_AT_MS ? Face.JOY : Face.MISCHIEF;
    }
}
