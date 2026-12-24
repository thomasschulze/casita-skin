// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Carries the {@link Wetness} from frame to frame: it comes within {@link #COMES} seconds of rain, dries within {@link
 * #DRIES} after it, and one rain gives way to another as slowly as it comes. While the house hops, shakes or turns, what
 * clings to it runs up to {@link #SHAKEN} times as fast. Not thread safe.
 */
final class WetnessFollower {
    /** How many seconds it takes until all is wet, and until all is dry again. */
    static final float COMES = 8, DRIES = 12;
    /** How many times as fast the water runs off a house that moves with all its might. */
    static final float SHAKEN = 7;
    /** How fast the house moves, in house widths a second, when the water starts to notice and when it runs off fastest. */
    private static final float MOVES_FROM = 0.25f, MOVES_FULLY = 1.6f;
    /** How many degrees of a lean or a turn move the water as much as a house width. */
    private static final float DEGREES = 90;
    /** After a gap longer than this, in seconds, nothing tells how the house has moved. */
    private static final float LONGEST_STEP = 0.5f;

    private Wetness wet = Wetness.DRY;
    private float amount;
    /** The share of each rain in the water there is, together 1: sleet, rain, pouring and storm. */
    private final float[] shares = {0, 1, 0, 0};
    /** The shares {@link #mixToward} goes to, kept so that no frame allocates them. */
    private final float[] now = new float[4];
    private Pose last;

    /** The wetness {@code step} seconds after the last frame, {@code seconds} into the show, the house in {@code pose}; as the show starts, all that {@code weather} makes of it. */
    Wetness follow(Weather weather, float seconds, float step, Pose pose) {
        Wetness toward = Wetness.of(weather);
        if (last == null || seconds == 0 && step == 0) {
            wet = Wetness.settled(weather, seconds);
            amount = wet.amount();
            if (wet.showing()) mixToward(toward, 1);
        } else {
            step = Math.max(0, step);
            // On a dry scene a rain starts as itself.
            if (toward.showing()) mixToward(toward, amount > 0 ? step / COMES : 1);
            amount = toward.showing() ? Math.min(1, amount + step / COMES) : Math.max(0, amount - step / DRIES);
            Wetness next = new Wetness(amount * shares[0], amount * shares[1], amount * shares[2], amount * shares[3], 0, 0);
            wet = next.at(wet.glassSeconds() + step * next.glassPace(), wet.houseSeconds() + step * next.housePace() * shaken(pose, step));
        }
        last = pose;
        return wet;
    }

    /** Takes the shares {@code by}, 0 to 1, toward the one that rains now; they stay 1 together. */
    private void mixToward(Wetness toward, float by) {
        now[0] = toward.mix(1, 0, 0, 0);
        now[1] = toward.mix(0, 1, 0, 0);
        now[2] = toward.mix(0, 0, 1, 0);
        now[3] = toward.mix(0, 0, 0, 1);
        float missing = 0;
        for (int i = 0; i < shares.length; i++) missing += Math.max(0, now[i] - shares[i]);
        if (missing <= 0) return;
        float way = Math.min(1, by / missing);
        for (int i = 0; i < shares.length; i++) shares[i] += (now[i] - shares[i]) * way;
    }

    /** How many times as fast the water runs, the house having moved to {@code pose} within {@code step} seconds. */
    private float shaken(Pose pose, float step) {
        if (!(step > 0) || step > LONGEST_STEP) return 1;
        float moved = Math.abs(pose.offsetX() - last.offsetX()) + Math.abs(pose.offsetY() - last.offsetY()) + Math.abs(pose.scaleY() - last.scaleY())
                + (Math.abs(pose.tilt() - last.tilt()) + (float) Math.abs(Math.IEEEremainder(pose.turn() - last.turn(), 360))) / DEGREES;
        return 1 + (SHAKEN - 1) * Easing.smooth((moved / step - MOVES_FROM) / (MOVES_FULLY - MOVES_FROM));
    }
}
