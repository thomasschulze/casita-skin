// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import io.github.thomasschulze.casita.animation.Pixelguy.Move;

/**
 * Where Pixelguy goes in an act, leg by leg. A gait keeps its pace, so its steps follow the distance; a flight rises
 * and falls on a parabola at a steady speed, its frames turning steadily. Lengths are in house widths from the house's
 * middle where it stands in the scene, which drifts slowly with its sway. Immutable once made.
 */
final class PixelguyRoute {
    /** How far aside he comes from and goes to: beyond the edge of every usual screen, a 21:9 one swayed toward him too. */
    static final float OFF = 2.0f;
    /** How much of a house width a cell of his sprite is. */
    static final float CELL = 1 / Pixelguy.CELLS_PER_HOUSE;
    /** How long he takes to jog a house width, and for each step of it. */
    private static final float JOG_MS_PER_HOUSE = 2300 / 1.54f;
    private static final long JOG_STEP_MS = 315;

    private final Leg[] legs;
    private final long[] starts;

    PixelguyRoute(Leg... legs) {
        this.legs = legs;
        starts = new long[legs.length + 1];
        for (int i = 0; i < legs.length; i++) {
            starts[i + 1] = starts[i] + legs[i].ms;
            if (i > 0) legs[i].goesOnFrom(legs[i - 1]);
        }
    }

    /** A gait from {@code fromX} to {@code toX} that takes a step each {@code stepMs}, or a move on the spot that repeats as often. */
    static Leg gait(Move move, long ms, float fromX, float toX, boolean facingLeft, long stepMs) {
        return new Leg(move, ms, fromX, toX, facingLeft, 0, ms / (float) stepMs);
    }

    /** A gait gone backwards: facing away from where he goes, its steps in reverse. */
    static Leg backwards(Move move, long ms, float fromX, float toX, boolean facingLeft, long stepMs) {
        return new Leg(move, ms, fromX, toX, facingLeft, ms / (float) stepMs, 0);
    }

    /** The jog, at the one pace he has in every act, the way he goes. */
    static Leg jog(float fromX, float toX) {
        return gait(Move.JOG, Math.round(Math.abs(toX - fromX) * JOG_MS_PER_HOUSE), fromX, toX, toX < fromX, JOG_STEP_MS);
    }

    /** A move at one place. */
    static Leg still(Move move, long ms, float x, boolean facingLeft) {
        return new Leg(move, ms, x, x, facingLeft, 0, 1);
    }

    /** Part of a move that runs once, from {@code fromProgress} to {@code toProgress}. */
    static Leg stunt(Move move, long ms, float fromX, float toX, boolean facingLeft, float fromProgress, float toProgress) {
        return new Leg(move, ms, fromX, toX, facingLeft, fromProgress, toProgress);
    }

    /** Where Pixelguy is {@code ms} into his act, or {@link Pixelguy#NONE} before it and once he is off. */
    Pixelguy at(long ms) {
        if (ms < 0 || ms >= length()) return Pixelguy.NONE;
        int i = 0;
        while (ms >= starts[i + 1]) i++;
        return legs[i].at((ms - starts[i]) / (float) legs[i].ms);
    }

    /** As {@link #at}, but before the act already where he comes from and once he is off still where he went, for who looks for him. */
    Pixelguy lastSeenAt(long ms) { return at(Math.max(0, Math.min(ms, length() - 1))); }

    /** When he is off, in milliseconds into the act. */
    long length() { return starts[legs.length]; }

    /** When {@code move} first begins, in milliseconds into the act. */
    long startOf(Move move) {
        for (int i = 0; i < legs.length; i++) if (legs[i].move == move) return starts[i];
        throw new IllegalArgumentException("no " + move + " in the act");
    }

    /** When {@code move} last ends, in milliseconds into the act. */
    long endOf(Move move) {
        for (int i = legs.length - 1; i >= 0; i--) if (legs[i].move == move) return starts[i + 1];
        throw new IllegalArgumentException("no " + move + " in the act");
    }

    /** When {@code move} first leaves the floor on a flight, in milliseconds into the act. */
    long takeOffOf(Move move) {
        for (int i = 0; i < legs.length; i++) if (legs[i].move == move && legs[i].peak > 0) return starts[i];
        throw new IllegalArgumentException(move + " never leaves the floor");
    }

    /** How he gets from one end of a leg to the other: steadily, slowing to a stop as in a skid, or speeding up as in a fall. */
    private enum Pace { STEADY, BRAKING, FALLING }

    /** A stretch of the route in which he makes one move, his progress changing steadily. Refined only while its route is made. */
    static final class Leg {
        private final Move move;
        private final long ms;
        private final float fromX, toX;
        private final boolean facingLeft;
        private final float fromProgress, toProgress;
        private float peak;
        private float fromLift, toLift;
        private float fromGrip, toGrip;
        private Pace pace = Pace.STEADY;

        private Leg(Move move, long ms, float fromX, float toX, boolean facingLeft, float fromProgress, float toProgress) {
            this.move = move;
            this.ms = ms;
            this.fromX = fromX;
            this.toX = toX;
            this.facingLeft = facingLeft;
            this.fromProgress = fromProgress;
            this.toProgress = toProgress;
        }

        /** Flies {@code height} house widths high at the middle of the leg. */
        Leg flying(float height) {
            peak = height;
            return this;
        }

        /** Goes to {@code height} house widths above the floor, at its end holding on to the house; a leg without this ends on the floor. */
        Leg onHouse(float height) {
            toLift = height;
            toGrip = 1;
            return this;
        }

        Leg braking() {
            pace = Pace.BRAKING;
            return this;
        }

        Leg falling() {
            pace = Pace.FALLING;
            return this;
        }

        /** Starts as high up, and holding on to the house as firmly, as the leg before ends. */
        private void goesOnFrom(Leg before) {
            fromLift = before.toLift;
            fromGrip = before.toGrip;
        }

        private Pixelguy at(float u) {
            float along = pace == Pace.BRAKING ? 1 - (1 - u) * (1 - u) : pace == Pace.FALLING ? u * u : u;
            float lift = Easing.mix(fromLift, toLift, along) + peak * Easing.arc(u);
            return Pixelguy.of(Easing.mix(fromX, toX, along), lift, facingLeft, move, Easing.mix(fromProgress, toProgress, u))
                    .holding(Easing.mix(fromGrip, toGrip, along));
        }
    }
}
