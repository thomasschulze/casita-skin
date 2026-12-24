// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.util.Arrays;
import java.util.List;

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

    /** The weathers that rain, as {@link Wetness#mix} takes them. */
    private static final List<Weather> RAINS = Arrays.asList(Weather.SLEET, Weather.RAIN, Weather.POURING, Weather.STORM);

    private Wetness wet = Wetness.DRY;
    private float amount;
    /** The share of each of {@link #RAINS} in the water there is, together 1. */
    private final float[] shares = {0, 1, 0, 0};
    private Pose last;

    /** The wetness {@code step} seconds after the last frame, {@code seconds} into the show, the house in {@code pose}; as the show starts, all that {@code weather} makes of it. */
    Wetness follow(Weather weather, float seconds, float step, Pose pose) {
        boolean rains = RAINS.contains(weather);
        if (last == null || seconds == 0 && step == 0) {
            wet = Wetness.settled(weather, seconds);
            amount = wet.amount();
            if (rains) mixToward(weather, 1);
        } else {
            step = Math.max(0, step);
            // On a dry scene a rain starts as itself.
            if (rains) mixToward(weather, amount > 0 ? step / COMES : 1);
            amount = rains ? Math.min(1, amount + step / COMES) : Math.max(0, amount - step / DRIES);
            Wetness next = new Wetness(amount * shares[0], amount * shares[1], amount * shares[2], amount * shares[3], 0, 0);
            wet = next.at(wet.glassSeconds() + step * next.glassPace(), wet.houseSeconds() + step * next.housePace() * shaken(pose, step));
        }
        last = pose;
        return wet;
    }

    /** Takes the shares {@code by}, 0 to 1, toward all of it being {@code rain}'s; they stay 1 together. */
    private void mixToward(Weather rain, float by) {
        int its = RAINS.indexOf(rain);
        float missing = 1 - shares[its], way = missing > by ? by / missing : 1;
        for (int i = 0; i < shares.length; i++) shares[i] += ((i == its ? 1 : 0) - shares[i]) * way;
    }

    /** How many times as fast the water runs, the house having moved to {@code pose} within {@code step} seconds. */
    private float shaken(Pose pose, float step) {
        if (!(step > 0) || step > LONGEST_STEP) return 1;
        float moved = Math.abs(pose.offsetX() - last.offsetX()) + Math.abs(pose.offsetY() - last.offsetY()) + Math.abs(pose.scaleY() - last.scaleY())
                + (Math.abs(pose.tilt() - last.tilt()) + (float) Math.abs(Math.IEEEremainder(pose.turn() - last.turn(), 360))) / DEGREES;
        return 1 + (SHAKEN - 1) * Easing.smooth((moved / step - MOVES_FROM) / (MOVES_FULLY - MOVES_FROM));
    }
}
