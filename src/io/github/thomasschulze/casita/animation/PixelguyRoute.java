// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import io.github.thomasschulze.casita.animation.Pixelguy.Face;
import io.github.thomasschulze.casita.animation.Pixelguy.Hair;
import io.github.thomasschulze.casita.animation.Pixelguy.Move;
import java.util.ArrayList;
import java.util.List;
import java.util.function.LongFunction;

/**
 * Where Pixelguy goes in an act, leg by leg. A gait keeps its pace, so its steps follow the distance; a flight rises
 * and falls on a parabola at a steady speed, its frames turning steadily. Lengths are in house widths from the house's
 * middle where it stands in the scene, which drifts slowly with its sway. Immutable once made.
 */
final class PixelguyRoute {
    /** How far aside he comes from and goes to: beyond the edge of every usual screen, a 21:9 one swayed toward him too; on two wheels he stops a little sooner. */
    static final float OFF = 2.0f;
    /** How long he shuts his eyes to blink. */
    private static final long BLINK_MS = 120;
    /** How much of a house width a cell of his sprite is. */
    static final float CELL = 1 / Pixelguy.CELLS_PER_HOUSE;
    /** How long he takes to jog a house width, and for each step of it. */
    private static final float JOG_MS_PER_HOUSE = 2300 / 1.54f;
    private static final long JOG_STEP_MS = 315;
    /** How long he takes to run a house width, and for each step of it. */
    private static final float RUN_MS_PER_HOUSE = 1300 / 1.6f;
    private static final long RUN_STEP_MS = 240;
    /** How high the roof's tip is under him as he sits on it, and how high his sprite's floor then is, 29.4 cells lower. */
    static final float TIP_LIFT = RoofLine.heightAt(0), SEAT_LIFT = TIP_LIFT - 29.4f * CELL;
    /** How far from the middle he starts or ends going along the roof's slope, near the eave and near the tip. */
    static final float SLOPE_FOOT = 0.46f, SLOPE_TOP = 0.06f;

    private final Leg[] legs;
    private final long[] starts;

    /** A route that starts on the floor. */
    PixelguyRoute(Leg... legs) { this(0, legs); }

    /** A route that starts {@code fromLift} house widths above the floor. */
    PixelguyRoute(float fromLift, Leg... legs) {
        this.legs = legs;
        legs[0].fromLift = fromLift;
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

    /** The run, at the one pace he has in every act, the way he goes. */
    static Leg run(float fromX, float toX) {
        return gait(Move.RUN, Math.round(Math.abs(toX - fromX) * RUN_MS_PER_HOUSE), fromX, toX, toX < fromX, RUN_STEP_MS);
    }

    /** How high a somersault of {@code ms} bows, in house widths: all fall at one gravity, 62 cells high in 0.72 seconds. */
    static float bowOf(long ms) { return 62 * CELL * (ms / 720f) * (ms / 720f); }

    /** A move at one place. */
    static Leg still(Move move, long ms, float x, boolean facingLeft) {
        return new Leg(move, ms, x, x, facingLeft, 0, 1);
    }

    /** Him seated on the tip facing us for {@code ms}, swinging one leg, then the other, 0.45 seconds each. */
    static Leg sit(long ms) { return gait(Move.SIT, ms, 0, 0, false, 450).onHouse(SEAT_LIFT); }

    /** Him seated on the tip with his head turned aside, halfway with a {@code turn} of 0 and into profile with 1. */
    static Leg look(Move aside, long ms, float turn) {
        return stunt(aside, ms, 0, 0, false, turn, turn).onHouse(SEAT_LIFT);
    }

    /** Part of a move that runs once, from {@code fromProgress} to {@code toProgress}. */
    static Leg stunt(Move move, long ms, float fromX, float toX, boolean facingLeft, float fromProgress, float toProgress) {
        return new Leg(move, ms, fromX, toX, facingLeft, fromProgress, toProgress);
    }

    /** A stretch in which he makes {@code move} and goes wherever {@code way} has him, by the milliseconds into it; it ends on the floor. */
    static Leg floating(Move move, long ms, LongFunction<Pixelguy> way) {
        Leg leg = new Leg(move, ms, 0, 0, false, 0, 0);
        leg.way = way;
        return leg;
    }

    /** Where Pixelguy is {@code ms} into his act and the face he makes, his hair still, or {@link Pixelguy#NONE} before it and once he is off. */
    Pixelguy at(long ms) {
        if (ms < 0 || ms >= length()) return Pixelguy.NONE;
        int i = 0;
        while (ms >= starts[i + 1]) i++;
        return legs[i].at(ms - starts[i]);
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

    /** One flight of {@code ms} down to the floor from {@code fromLift} above it, on one parabola, in which he makes several moves. */
    static final class Flight {
        private final long ms;
        private final float fromX, toX, fromLift;
        private final boolean facingLeft;

        Flight(long ms, float fromX, float toX, float fromLift, boolean facingLeft) {
            this.ms = ms;
            this.fromX = fromX;
            this.toX = toX;
            this.fromLift = fromLift;
            this.facingLeft = facingLeft;
        }

        /** The part from {@code fromMs} to {@code toMs}, in {@code move}: a part {@code d} as long as the flight bows {@code d * d} as high. */
        Leg part(Move move, long fromMs, long toMs, float fromProgress, float toProgress) {
            float from = fromMs / (float) ms, to = toMs / (float) ms;
            return stunt(move, toMs - fromMs, Easing.mix(fromX, toX, from), Easing.mix(fromX, toX, to), facingLeft, fromProgress, toProgress)
                    .flying(bowOf(ms) * (to - from) * (to - from)).aloft(Easing.mix(fromLift, 0, to) + bowOf(ms) * Easing.arc(to));
        }
    }

    /** How he gets from one end of a leg to the other: steadily, slowing to a stop as in a skid, slowing to half his speed, or speeding up as in a fall. */
    private enum Pace { STEADY, BRAKING, HALVING, FALLING }

    /** An expression he has for a part of a leg, from {@code from} to before {@code until}, in milliseconds into it. */
    private static final class Expression {
        private final Face face;
        private final long from, until;

        private Expression(Face face, long from, long until) {
            this.face = face;
            this.from = from;
            this.until = until;
        }
    }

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
        /** Where he is by the milliseconds into the leg, or null to go from one end to the other. */
        private LongFunction<Pixelguy> way;
        /** The faces he makes other than his move's own, a later one over an earlier one. */
        private final List<Expression> expressions = new ArrayList<>(0);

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
            toGrip = 1;
            return aloft(height);
        }

        /** Goes to {@code height} house widths above the floor without holding on to the house, on a rope or in the air. */
        Leg aloft(float height) {
            toLift = height;
            return this;
        }

        Leg braking() {
            pace = Pace.BRAKING;
            return this;
        }

        /** Rolls out to half the speed he comes with. */
        Leg halving() {
            pace = Pace.HALVING;
            return this;
        }

        Leg falling() {
            pace = Pace.FALLING;
            return this;
        }

        /** Has this expression all along, not the one that goes with the move. */
        Leg wearing(Face face) { return wearing(face, 0, ms); }

        /** Has this expression from {@code fromMs} to before {@code untilMs} into the leg. */
        Leg wearing(Face face, long fromMs, long untilMs) {
            expressions.add(new Expression(face, fromMs, untilMs));
            return this;
        }

        /** Blinks {@code afterMs} into the leg. */
        Leg blinking(long afterMs) { return wearing(Face.BLINK, afterMs, afterMs + BLINK_MS); }

        /** Starts as high up, and holding on to the house as firmly, as the leg before ends. */
        private void goesOnFrom(Leg before) {
            fromLift = before.toLift;
            fromGrip = before.toGrip;
        }

        private Pixelguy at(long into) { return placeAt(into).looking(faceAt(into), Hair.STILL); }

        private Face faceAt(long into) {
            for (int i = expressions.size() - 1; i >= 0; i--) {
                Expression expression = expressions.get(i);
                if (into >= expression.from && into < expression.until) return expression.face;
            }
            return move.face();
        }

        private Pixelguy placeAt(long into) {
            if (way != null) return way.apply(into);
            float u = into / (float) ms;
            float along = pace == Pace.BRAKING ? 1 - (1 - u) * (1 - u) : pace == Pace.HALVING ? u + u * (1 - u) / 3 : pace == Pace.FALLING ? u * u : u;
            float lift = Easing.mix(fromLift, toLift, along) + peak * Easing.arc(u);
            return Pixelguy.of(Easing.mix(fromX, toX, along), lift, facingLeft, move, Easing.mix(fromProgress, toProgress, u))
                    .holding(Easing.mix(fromGrip, toGrip, along));
        }
    }
}
