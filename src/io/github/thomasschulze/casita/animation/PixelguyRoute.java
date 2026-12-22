// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import io.github.thomasschulze.casita.animation.Pixelguy.Move;

/**
 * Where Pixelguy goes in his act, segment by segment: he runs in from beyond the left edge, brakes in front of the
 * house, turns a cartwheel, a flick-flack and a forward somersault, strolls back, turns to the house, looks up, waves
 * and jogs off to the left. A gait keeps its pace, so its steps follow the distance; a flight rises and falls on a
 * parabola at a steady speed, its frames turning steadily. Lengths are in house widths from the house's middle where it
 * stands in the scene, which drifts slowly with its sway.
 */
final class PixelguyRoute {
    /** Where he comes from and goes to: beyond the edge of every usual screen, a 21:9 one swayed toward him too. */
    static final float OFF = -2.0f;
    /** Where he stands beside the house to look up and wave, clear of its eye and mouth. */
    static final float STOP = -0.46f;
    /** How much of a house width a cell of his sprite is. */
    private static final float CELL = 1 / Pixelguy.CELLS_PER_HOUSE;

    private static final Segment[] SEGMENTS = {
        gait(Move.RUN, 1300, OFF, -0.40f, false, 240),
        new Segment(Move.SKID, 520, -0.40f, -0.02f, false, 0, 1 / 520f, 0, true),
        still(Move.CROUCH, 200, -0.02f),
        still(Move.STAND, 240, -0.02f),
        // the cartwheel: a lunge, then over the hands with the legs straddled
        stunt(Move.CARTWHEEL, 180, -0.02f, 0, 0, 1 / 12f, 0),
        stunt(Move.CARTWHEEL, 660, 0, 0.30f, 1 / 12f, 1, 0),
        still(Move.CROUCH, 140, 0.30f),
        // the flick-flack: sit back, fly back onto the hands, push off them onto the feet
        stunt(Move.FLICK_FLACK, 180, 0.30f, 0.30f, 0, 1 / 12f, 0),
        stunt(Move.FLICK_FLACK, 360, 0.30f, 0.17f, 1 / 12f, 7 / 12f, 16 * CELL),
        stunt(Move.FLICK_FLACK, 300, 0.17f, 0.06f, 7 / 12f, 1, 9 * CELL),
        still(Move.LAND, 140, 0.06f),
        still(Move.CROUCH, 120, 0.06f),
        // the forward somersault: wind up deep, stretch off the floor, fly high and tucked, land deep
        stunt(Move.SOMERSAULT, 240, 0.06f, 0.075f, 0, 0.1f, 0),
        stunt(Move.SOMERSAULT, 80, 0.075f, 0.08f, 0.1f, 0.2f, 0),
        stunt(Move.SOMERSAULT, 720, 0.08f, 0.34f, 0.2f, 1, 62 * CELL),
        still(Move.LAND, 220, 0.34f),
        still(Move.CROUCH, 160, 0.34f),
        still(Move.STAND, 440, 0.34f),
        gait(Move.STROLL, 2500, 0.34f, STOP, true, 600),
        still(Move.STAND, 400, STOP),
        still(Move.LOOK_UP, 600, STOP),
        gait(Move.WAVE, 1200, STOP, STOP, false, 200),
        still(Move.LOOK_UP, 400, STOP),
        still(Move.STAND, 300, STOP),
        gait(Move.JOG, 2300, STOP, OFF, true, 315),
    };
    private static final long[] STARTS = starts();

    private PixelguyRoute() {}

    private static long[] starts() {
        long[] starts = new long[SEGMENTS.length + 1];
        for (int i = 0; i < SEGMENTS.length; i++) starts[i + 1] = starts[i] + SEGMENTS[i].ms;
        return starts;
    }

    /** A gait from {@code fromX} to {@code toX} that takes a step each {@code stepMs}, or the wave, a swing each. */
    private static Segment gait(Move move, long ms, float fromX, float toX, boolean facingLeft, long stepMs) {
        return new Segment(move, ms, fromX, toX, facingLeft, 0, 1f / stepMs, 0, false);
    }

    /** A move at one place, facing the house. */
    private static Segment still(Move move, long ms, float x) {
        return new Segment(move, ms, x, x, false, 0, 1f / ms, 0, false);
    }

    /** Part of a move that runs once, from {@code fromProgress} to {@code toProgress}, flying {@code peak} high. */
    private static Segment stunt(Move move, long ms, float fromX, float toX, float fromProgress, float toProgress, float peak) {
        return new Segment(move, ms, fromX, toX, false, fromProgress, (toProgress - fromProgress) / ms, peak, false);
    }

    /** Where Pixelguy is {@code ms} into his act, or {@link Pixelguy#NONE} before it and once he is off. */
    static Pixelguy at(long ms) {
        if (ms < 0 || ms >= STARTS[SEGMENTS.length]) return Pixelguy.NONE;
        int i = 0;
        while (ms >= STARTS[i + 1]) i++;
        Segment segment = SEGMENTS[i];
        long into = ms - STARTS[i];
        float u = into / (float) segment.ms, along = segment.easeOut ? 1 - (1 - u) * (1 - u) : u;
        float progress = segment.fromProgress + segment.progressPerMs * into;
        return Pixelguy.of(Easing.mix(segment.fromX, segment.toX, along), segment.peak * Easing.arc(u), segment.facingLeft,
                segment.move, segment.move.loops() ? progress : Math.min(1, progress));
    }

    /** When {@code move} first begins, in milliseconds into the act. */
    static long startOf(Move move) {
        for (int i = 0; i < SEGMENTS.length; i++) if (SEGMENTS[i].move == move) return STARTS[i];
        throw new IllegalArgumentException("no " + move + " in the act");
    }

    /** When {@code move} last ends, in milliseconds into the act. */
    static long endOf(Move move) {
        for (int i = SEGMENTS.length - 1; i >= 0; i--) if (SEGMENTS[i].move == move) return STARTS[i + 1];
        throw new IllegalArgumentException("no " + move + " in the act");
    }

    /** When {@code move} first leaves the floor, in milliseconds into the act. */
    static long takeOffOf(Move move) {
        for (int i = 0; i < SEGMENTS.length; i++) if (SEGMENTS[i].move == move && SEGMENTS[i].peak > 0) return STARTS[i];
        throw new IllegalArgumentException(move + " never leaves the floor");
    }

    /** A stretch of the route in which he makes one move, his progress growing steadily. */
    private static final class Segment {
        final Move move;
        final long ms;
        final float fromX, toX;
        final boolean facingLeft;
        final float fromProgress, progressPerMs;
        /** How high he flies at the middle of the segment, in house widths; 0 on the floor. */
        final float peak;
        /** Whether he slows to a stop, as in a skid, rather than keeping his speed. */
        final boolean easeOut;

        Segment(Move move, long ms, float fromX, float toX, boolean facingLeft, float fromProgress, float progressPerMs, float peak, boolean easeOut) {
            this.move = move;
            this.ms = ms;
            this.fromX = fromX;
            this.toX = toX;
            this.facingLeft = facingLeft;
            this.fromProgress = fromProgress;
            this.progressPerMs = progressPerMs;
            this.peak = peak;
            this.easeOut = easeOut;
        }
    }
}
