// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import io.github.thomasschulze.casita.animation.Pixelguy.Hair;
import io.github.thomasschulze.casita.animation.Pixelguy.Move;

/**
 * Pixelguy's hair swinging after his head, on foot and at the wheel: his way drags it back, every change of his speed
 * throws it on, and its own weight pulls it down, so it hangs as he is upside down. Two springs hold where its tip is
 * from its place, across and up; the shape nearest to that shows. Nothing here has keyframes of its own.
 *
 * <p>It steps through the act in ticks of {@link #TICK_MS}, however far apart the frames are, and starts over with an act
 * or on going back, so it depends on the act and the moment only. Not thread safe.
 */
final class HairSwing {
    /** How far his hair swings: 1 as drawn, a cartoon's; 0.5 keeps it to its smaller shapes. */
    static final float STRENGTH = 1;
    private static final int TICK_MS = 10;
    /** The springs: how fast they pull, in radians a second, and how soon they come to rest. */
    private static final float FREQUENCY = 16, DAMPING = 0.36f;
    // Below, lengths are in cells and speeds in cells a second.
    /** How far his way takes it back, down as he rises and up as he falls, for each cell a second. */
    private static final float DRAG_ACROSS = 0.018f, DRAG_RISING = 0.0125f, DRAG_FALLING = 0.035f;
    /** How fast he goes down without his hair lifting, as on a climb. */
    private static final float UNFELT_FALL = 60;
    /** The share of a change of his speed that throws it on. */
    private static final float THROW_ACROSS = 1.1f, THROW_UP = 0.65f;
    /** The furthest it goes aside, down and up. */
    private static final float MOST_ACROSS = 9, MOST_DOWN = 6, MOST_UP = 9;
    /** How far its weight takes the tip down: upside down it hangs twice as far from its place. */
    private static final float WEIGHT = 3.1f;
    /** How his fall makes it flutter: by which share of its drag, and how often, in seconds. */
    private static final float FLUTTER = 0.6f, FLUTTER_EVERY = 0.48f;
    /** How far his head is from the middle he turns about, and how high it bobs with each step he runs or jogs. */
    private static final float HEAD_FROM_MIDDLE = 22, RUN_BOB = 2.5f, JOG_BOB = 1.5f;
    /** At which part of a step his head is highest. */
    private static final float HIGHEST_AT = 5 / 6f;
    /** A shape gives way only to one that is this much nearer, and only after it has shown this long. */
    private static final float NEARER = 0.6f;
    private static final int HOLD_MS = 100;
    /** Where each shape has the tip, ahead of its place and above it, in the order of {@link Hair}. */
    private static final float[][] TIPS = {{0, 0}, {-3, 0}, {-6, -0.6f}, {-5.6f, 2}, {3.4f, 0}, {0, 3.2f}, {0, 6.2f}, {0, -3.4f}};
    private static final Hair[] SHAPES = Hair.values();

    private final float strength;
    private final Spring acrossSpring = new Spring(FREQUENCY, DAMPING), upSpring = new Spring(FREQUENCY, DAMPING);

    /** The act it swings in and the last tick of it it has swung through, or -1 before the first. */
    private Choreography act;
    private long tick = -1;
    /** Whether he is there at the end of that tick, his place in cells, as the moves around his own have it, and his move and his turn in it, clockwise as he faces right, in radians. */
    private boolean there;
    private float x, height, turn;
    private Move move;
    private boolean facingLeft;
    /** How fast his head went in that tick, or whether it has not swung with him yet. */
    private boolean resting;
    private float speedAcross, speedUp;
    /** Where the tip is from its place, on the screen: to the right and up. */
    private float across, up;
    private Hair shape = Hair.STILL;
    private int shownForMs;

    HairSwing() { this(STRENGTH); }

    HairSwing(float strength) {
        if (!(strength >= 0)) throw new IllegalArgumentException("hair swings by 0 or more: " + strength);
        this.strength = strength;
    }

    /** The shape of his hair {@code ms} into {@code act}, still if he is not in it. */
    Hair at(Choreography act, long ms) {
        long now = ms / TICK_MS;
        if (act != this.act || now < tick) {
            this.act = act;
            tick = -1;
            there = false;
            find(0);
            resting = true;
        }
        while (tick < now) advance(++tick * TICK_MS);
        return shape;
    }

    /** Swings on by the tick from {@code ms} on, in which he goes from where he was found last to where he is found next. */
    private void advance(long ms) {
        float lastX = x, lastHeight = height, lastTurn = turn;
        Move lastMove = move;
        boolean wasThere = there;
        find(ms + TICK_MS);
        if (!wasThere) {
            shape = Hair.STILL;
            resting = true;
        }
        if (!wasThere || !there) return;
        float seconds = TICK_MS / 1000f;
        // A move that follows on another starts at a turn of its own, which is a new picture, not a spin.
        float spin = move == lastMove ? (turn - lastTurn) / seconds : 0;
        float headAcross = (x - lastX) / seconds + side() * HEAD_FROM_MIDDLE * (float) Math.cos(turn) * spin;
        float headUp = (height - lastHeight) / seconds - HEAD_FROM_MIDDLE * (float) Math.sin(turn) * spin;
        float dragAcross = -DRAG_ACROSS * headAcross;
        float dragUp = headUp > 0 ? -DRAG_RISING * headUp : DRAG_FALLING * Math.max(0, -headUp - UNFELT_FALL) * (1 + FLUTTER * Easing.wave(ms / 1000f, FLUTTER_EVERY));
        if (resting) {
            // He comes into the act on his way, his hair with it.
            across = dragAcross;
            up = dragUp;
            acrossSpring.stop();
            upSpring.stop();
        } else {
            acrossSpring.push(-THROW_ACROSS * (headAcross - speedAcross));
            upSpring.push(-THROW_UP * (headUp - speedUp));
            across = acrossSpring.follow(across, dragAcross, seconds);
            up = upSpring.follow(up, dragUp, seconds);
        }
        across = Math.max(-MOST_ACROSS, Math.min(MOST_ACROSS, across));
        up = Math.max(-MOST_DOWN, Math.min(MOST_UP, up));
        speedAcross = headAcross;
        speedUp = headUp;
        shapeUp();
        resting = false;
    }

    /** Finds him in the act, on foot or in his car. */
    private void find(long ms) {
        Pixelguy guy = act.pixelguyAt(ms);
        SportsCar car = guy.showing() ? SportsCar.NONE : act.sportsCarAt(ms);
        there = guy.showing() || car.showing();
        if (!there) return;
        height = guy.lift() * Pixelguy.CELLS_PER_HOUSE + bob(guy);
        move = guy.move();
        turn = (float) Math.toRadians(move.turnAt(guy.progress()));
        facingLeft = guy.facingLeft();
        x = (guy.showing() ? guy.x() : car.x()) * Pixelguy.CELLS_PER_HOUSE - side() * move.placedAhead();
    }

    private static float bob(Pixelguy guy) {
        float most = guy.move() == Move.RUN ? RUN_BOB : guy.move() == Move.JOG ? JOG_BOB : 0;
        return most == 0 ? 0 : most * (float) Math.cos(2 * Math.PI * (guy.progress() - HIGHEST_AT));
    }

    private int side() { return facingLeft ? -1 : 1; }

    /** Takes the shape nearest to the tip, seen from his head, turned and mirrored as it is. */
    private void shapeUp() {
        float forward = side() * across, down = up - WEIGHT, sin = (float) Math.sin(turn), cos = (float) Math.cos(turn);
        float ahead = strength * (forward * cos - down * sin), above = strength * (forward * sin + down * cos + WEIGHT);
        Hair nearest = shape;
        for (Hair other : SHAPES) if (away(other, ahead, above) < away(nearest, ahead, above)) nearest = other;
        shownForMs += TICK_MS;
        boolean gives = shownForMs >= HOLD_MS && away(nearest, ahead, above) < away(shape, ahead, above) - NEARER;
        if (nearest == shape || !resting && !gives) return;
        shape = nearest;
        shownForMs = 0;
    }

    private static float away(Hair shape, float ahead, float above) {
        float[] tip = TIPS[shape.ordinal()];
        return (float) Math.hypot(ahead - tip[0], above - tip[1]);
    }
}
