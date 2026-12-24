// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The parachute Pixelguy comes down on: where it is, what becomes of it and how far that has gone. Its place is that of
 * his hip, so the same x and lift as his keep its lines in his hands. Like him it belongs to the scene, not to the house.
 * Immutable.
 */
public final class Parachute {
    /** What becomes of the parachute, one after the other. */
    public enum State {
        /** Open above him; its progress is how far it leans, 0 to the left and 1 to the right. */
        OPEN,
        /** Losing its air and falling to the left behind him, once he has landed. */
        FALLING,
        /** Lying in a heap at his feet. */
        HEAP,
        /** Pulled together by his hands until it is a bundle. */
        GATHERED
    }

    /** No parachute at all. */
    public static final Parachute NONE = new Parachute(false, 0, 0, State.OPEN, 0);

    private final boolean showing;
    private final float x;
    private final float lift;
    private final State state;
    private final float progress;

    private Parachute(boolean showing, float x, float lift, State state, float progress) {
        this.showing = showing;
        this.x = x;
        this.lift = lift;
        this.state = state;
        this.progress = progress;
    }

    /**
     * The parachute of a Pixelguy whose hip is {@code x} house widths from the house's resting middle, positive right, and
     * who is {@code lift} house widths above the floor, {@code progress} into {@code state}, 0 to 1.
     */
    public static Parachute of(float x, float lift, State state, float progress) {
        if (!Float.isFinite(x) || !(lift >= 0) || !Float.isFinite(lift)) throw new IllegalArgumentException("a parachute is somewhere over the floor: " + x + ", " + lift);
        if (state == null) throw new IllegalArgumentException("a parachute is in some state");
        if (!(progress >= 0 && progress <= 1)) throw new IllegalArgumentException(state + " runs from 0 to 1: " + progress);
        return new Parachute(true, x, lift, state, progress);
    }

    /** Whether there is a parachute to draw. */
    public boolean showing() { return showing; }
    /** Whether it is open above him, so that no weather reaches him. */
    public boolean sheltering() { return showing && state == State.OPEN; }
    /** Where the hip of the Pixelguy it belongs to is, in house widths from the house's resting middle, positive right. */
    public float x() { return x; }
    /** How high above the floor he is, in house widths. */
    public float lift() { return lift; }
    /** What becomes of it. */
    public State state() { return state; }
    /** How far that has gone, 0 to 1. */
    public float progress() { return progress; }

    @Override public String toString() {
        return showing ? "Parachute(" + x + ", " + lift + ", " + state + " " + progress + ")" : "Parachute.NONE";
    }
}
