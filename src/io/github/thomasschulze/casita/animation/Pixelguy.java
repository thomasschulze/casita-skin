// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Pixelguy, the boy who runs, tumbles, waves and skates in front of the house, climbs its roof, comes down on it on a rope and beside it on a parachute, casts a spell on it and is thrown over it as a crash test dummy: where he stands, how high he
 * is, which way he faces, the move he makes, how far into it he is, how firmly he holds on to the house, and the look of
 * his face and hair. He is drawn with the scene, not with the house, as he runs out of the figure's room. Immutable.
 */
public final class Pixelguy {
    /** What Pixelguy does: a gait or the wave, which repeat, or a move that runs once. */
    public enum Move {
        WALK(true, Face.NEUTRAL), RUN(true, Face.JOY), JOG(true, Face.SMILE), STROLL(true, Face.SMILE),
        STAND(false, Face.SMILE), LOOK_UP(false, Face.SMILE), WAVE(true, Face.JOY), SKID(false, Face.EFFORT),
        CROUCH(false, Face.FOCUS), LAND(false, Face.EFFORT),
        CARTWHEEL(false, Face.EFFORT, 0, 30, 60, 90, 120, 150, 180, 210, 240, 270, 300, 330),
        FLICK_FLACK(false, Face.EFFORT, 0, -30, -60, -90, -120, -150, -180, -210, -240, -270, -300, -330),
        SOMERSAULT(false, Face.EFFORT, 0, 10, 55, 100, 145, 190, 235, 280, 325, 345), SNEAK(true, Face.MISCHIEF),
        LEAP(false, Face.EFFORT), HANG(false, Face.FRIGHT), PULL_UP(false, Face.EFFORT), CLIMB(true, Face.EFFORT),
        SIT(true, Face.SMILE), LOOK_RIGHT(false, Face.SMILE), LOOK_LEFT(false, Face.SMILE), ROPE(true, Face.JOY),
        SLIDE(true, Face.JOY), TOSSED(false, Face.FRIGHT, 0, 22), PUSH(true, Face.SMILE), RIDE(false, Face.SMILE),
        FAKIE(false, Face.JOY), POP(false, Face.FOCUS), SKATE_TURN(false, Face.EFFORT), HEELFLIP(false, Face.EFFORT),
        MANUAL(true, Face.FOCUS), PARACHUTE(false, Face.JOY), GATHER(true, Face.EFFORT), SHOULDER(false, Face.EFFORT),
        CARRY(true, Face.SMILE), CONJURE(false, Face.FOCUS), GIGGLE(true, Face.JOY),
        // As a crash test dummy, whose one face never changes: through the air head first, over from his head onto his back, lying, getting up, rocking on his feet.
        DUMMY_FLY(false, Face.NEUTRAL, 60, 90, 120, 150, 180), DUMMY_TOPPLE(false, Face.NEUTRAL, 180, 210, 240),
        DUMMY_LIE(false, Face.NEUTRAL, -90, -90), DUMMY_GET_UP(false, Face.NEUTRAL, -14, 4, 18, 12), DUMMY_ROCK(false, Face.NEUTRAL, -7, 0, 5, 0);

        private final boolean loops;
        private final Face face;
        /** How far each of its frames is turned, clockwise, in degrees; none if it never turns. */
        private final float[] turns;

        Move(boolean loops, Face face, float... turns) {
            this.loops = loops;
            this.face = face;
            this.turns = turns;
        }

        /** Whether he throws himself about so that nothing the weather leaves stays on him. */
        public boolean shakesOff() {
            switch (this) {
                case CARTWHEEL: case FLICK_FLACK: case SOMERSAULT: case TOSSED: case LEAP: case LAND: case SKID: case HEELFLIP:
                case DUMMY_FLY: case DUMMY_TOPPLE: case DUMMY_LIE: return true;
                default: return false;
            }
        }

        /** The expression that goes with the move, unless an act has another for the moment. */
        public Face face() { return face; }

        /**
         * How far he is turned {@code progress} into the move, in degrees clockwise as he faces right: steadily from the
         * middle of one of its frames to the middle of the next, as he is drawn only every so often. 0 in a move that never turns.
         */
        public float turnAt(float progress) {
            if (turns.length == 0) return 0;
            float at = Math.max(0, Math.min(turns.length - 1, progress * turns.length - 0.5f));
            int before = Math.min(turns.length - 2, (int) at);
            return Easing.mix(turns[before], turns[before + 1], at - before);
        }

        /**
         * How many cells ahead of him, the way he faces, his place lies in this move, compared with the moves before and after it: its
         * frames are drawn about another point, so his place steps by that as it begins and ends, while he stays where he is.
         */
        int placedAhead() { return this == DUMMY_ROCK ? 27 : 0; }

        /**
         * Whether the move repeats, so its progress counts cycles from 0: steps for a gait, so the feet follow the
         * distance and never slide, a hand's grips down the rope or on the cloth he gathers, and swings for the wave, for
         * the legs as he sits, for the arms as he slides, for the leg that pushes the skateboard on, a push each two, and
         * for the arms that balance the manual and for the bobs as he giggles. Every other move runs once, its progress 0 to 1; under his parachute it is
         * how far he swings, 0 with his feet to the left and 1 to the right.
         */
        public boolean loops() { return loops; }
    }

    /** The expression on his face. */
    public enum Face { NEUTRAL, SMILE, JOY, MISCHIEF, FOCUS, EFFORT, FRIGHT, WINK, BLINK }

    /** The shape his hair takes as he moves, in his head's own frame: {@code BACK} is away from where he looks. */
    public enum Hair { STILL, BACK, STREAM, STREAM_UP, FORWARD, LIFTED, FLYING, PRESSED }

    /** How many cells of his sprite fit across the house, which sets his size and how high a cell lifts him. */
    public static final float CELLS_PER_HOUSE = 256;

    /** No Pixelguy at all. */
    public static final Pixelguy NONE = new Pixelguy(false, 0, 0, false, Move.STAND, 0, 0, Face.NEUTRAL, Hair.STILL);

    private final boolean showing;
    private final float x;
    private final float lift;
    private final boolean facingLeft;
    private final Move move;
    private final float progress;
    private final float grip;
    private final Face face;
    private final Hair hair;

    private Pixelguy(boolean showing, float x, float lift, boolean facingLeft, Move move, float progress, float grip, Face face, Hair hair) {
        this.showing = showing;
        this.x = x;
        this.lift = lift;
        this.facingLeft = facingLeft;
        this.move = move;
        this.progress = progress;
        this.grip = grip;
        this.face = face;
        this.hair = hair;
    }

    /**
     * Pixelguy {@code x} house widths from the house's resting middle, positive right, which drifts slowly with the
     * house's sway, so he keeps his place beside it, {@code lift} house widths above
     * the floor, facing left or right, {@code progress} into his {@code move}: cycles if it {@link Move#loops loops},
     * else 0 to 1. His face is neutral and his hair still.
     */
    public static Pixelguy of(float x, float lift, boolean facingLeft, Move move, float progress) {
        if (!Float.isFinite(x) || !Float.isFinite(lift)) throw new IllegalArgumentException("Pixelguy stands somewhere: " + x + ", " + lift);
        if (!(lift >= 0)) throw new IllegalArgumentException("Pixelguy never sinks below the floor: " + lift);
        if (move == null) throw new IllegalArgumentException("Pixelguy always makes a move");
        if (!(progress >= 0) || !Float.isFinite(progress) || !move.loops() && progress > 1) {
            throw new IllegalArgumentException(move + " runs from 0" + (move.loops() ? "" : " to 1") + ": " + progress);
        }
        return new Pixelguy(true, x, lift, facingLeft, move, progress, 0, Face.NEUTRAL, Hair.STILL);
    }

    /**
     * Him holding on to the house by {@code grip}, 0 to 1: with 1 he goes wherever the roof next to him goes as the house
     * breathes, bends and squashes, with 0 he stays in the scene. His place is always given for the resting house.
     */
    public Pixelguy holding(float grip) {
        if (!(grip >= 0 && grip <= 1)) throw new IllegalArgumentException("a grip is 0 to 1: " + grip);
        return new Pixelguy(showing, x, lift, facingLeft, move, progress, grip, face, hair);
    }

    /** Him with this expression, his hair in this shape. */
    public Pixelguy looking(Face face, Hair hair) {
        if (face == null || hair == null) throw new IllegalArgumentException("Pixelguy always has a face and hair: " + face + ", " + hair);
        return new Pixelguy(showing, x, lift, facingLeft, move, progress, grip, face, hair);
    }

    /** Him with his hair in this shape, if there is a Pixelguy. */
    Pixelguy withHair(Hair hair) { return showing ? looking(face, hair) : this; }

    /** Whether there is a Pixelguy to draw. */
    public boolean showing() { return showing; }
    /** Where his hip is, in house widths from the house's resting middle, positive right. */
    public float x() { return x; }
    /** How high he is, in house widths above the floor; 0 on his feet. */
    public float lift() { return lift; }
    /** Whether he faces left; his frames face right and are mirrored for the left. */
    public boolean facingLeft() { return facingLeft; }
    /** The move he makes. */
    public Move move() { return move; }
    /** How far into his move he is: cycles if it {@link Move#loops loops}, else 0 to 1. */
    public float progress() { return progress; }
    /** How firmly he holds on to the house, 0 to 1 (see {@link #holding}). */
    public float grip() { return grip; }
    /** The expression on his face. */
    public Face face() { return face; }
    /** The shape of his hair. */
    public Hair hair() { return hair; }

    @Override public boolean equals(Object other) {
        if (!(other instanceof Pixelguy)) return false;
        Pixelguy that = (Pixelguy) other;
        return showing == that.showing && Float.compare(x, that.x) == 0 && Float.compare(lift, that.lift) == 0
                && facingLeft == that.facingLeft && move == that.move && Float.compare(progress, that.progress) == 0
                && Float.compare(grip, that.grip) == 0 && face == that.face && hair == that.hair;
    }

    @Override public int hashCode() {
        int h = Boolean.hashCode(showing);
        h = 31 * h + Float.hashCode(x);
        h = 31 * h + Float.hashCode(lift);
        h = 31 * h + Boolean.hashCode(facingLeft);
        h = 31 * h + move.hashCode();
        h = 31 * h + Float.hashCode(progress);
        h = 31 * h + Float.hashCode(grip);
        h = 31 * h + face.hashCode();
        return 31 * h + hair.hashCode();
    }

    @Override public String toString() {
        return showing ? "Pixelguy(" + x + ", " + lift + ", " + (facingLeft ? "left" : "right") + ", " + move + " " + progress + (grip > 0 ? ", holding " + grip : "")
                + (face != Face.NEUTRAL || hair != Hair.STILL ? ", " + face + ", hair " + hair : "") + ")"
                : "Pixelguy.NONE";
    }
}
