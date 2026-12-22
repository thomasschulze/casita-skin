// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The skateboard the house rides in the screensaver: how visible it is, where it is, how far it has flipped and how far
 * it gives where the house lands on it.
 * Lengths are in house widths from where the board rests, its wheels on the house's resting floor and its middle
 * under the house's middle; negative y is up. Immutable.
 */
public final class Skateboard {
    /** No board at all. */
    public static final Skateboard NONE = new Skateboard(0, 0, 0, 0, 0, 0);
    /** How far the top of the deck stands above the floor: how far the house rises to stand on the board. */
    public static final float STANDING_HEIGHT = 0.135f;

    private final float visibility;
    private final float offsetX;
    private final float offsetY;
    private final float tilt;
    private final float roll;
    private final float squash;

    private Skateboard(float visibility, float offsetX, float offsetY, float tilt, float roll, float squash) {
        this.visibility = visibility;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.tilt = tilt;
        this.roll = roll;
        this.squash = squash;
    }

    /**
     * A board {@code visibility} visible, 0 to 1, shifted {@code offsetX}, {@code offsetY} from where it rests,
     * leaning {@code tilt} degrees around its middle (positive lifts the tail, as {@link Pose#tilt()} leans right)
     * and {@code roll} turns about its long axis, as in a kickflip: 0 and 1 are upright.
     */
    public static Skateboard of(float visibility, float offsetX, float offsetY, float tilt, float roll) {
        return of(visibility, offsetX, offsetY, tilt, roll, 0);
    }

    /**
     * As {@link #of(float, float, float, float, float)}, squashed by {@code squash} where it stands, as {@link Pose#squash()}
     * is: negative flattens and widens it, keeping its area.
     */
    public static Skateboard of(float visibility, float offsetX, float offsetY, float tilt, float roll, float squash) {
        return visibility == 0 ? NONE : new Skateboard(visibility, offsetX, offsetY, tilt, roll, squash);
    }

    /** How visible it is, 0 (gone) to 1. */
    public float visibility() { return visibility; }
    /** Shift from where it rests, in house widths. */
    public float offsetX() { return offsetX; }
    /** Shift from where it rests, in house widths. Negative is up. */
    public float offsetY() { return offsetY; }
    /** Lean around the deck's middle, in degrees. Positive turns clockwise on screen. */
    public float tilt() { return tilt; }
    /** How far it has turned about its long axis, in turns: 0 upright, 0.5 upside down. */
    public float roll() { return roll; }
    /** How far it gives where the house lands on it: negative is flatter and wider, 0 its own shape. */
    public float squash() { return squash; }
    /** How far the top of its deck stands above the floor, squashed as it is, in house widths. */
    public float deckHeight() { return STANDING_HEIGHT * (1 + squash) - offsetY; }
    /** Whether it is visible enough to draw. */
    public boolean showing() { return visibility > Accent.SHOWING_FROM; }

    @Override public boolean equals(Object other) {
        if (!(other instanceof Skateboard)) return false;
        Skateboard that = (Skateboard) other;
        return Float.compare(visibility, that.visibility) == 0 && Float.compare(offsetX, that.offsetX) == 0
                && Float.compare(offsetY, that.offsetY) == 0 && Float.compare(tilt, that.tilt) == 0 && Float.compare(roll, that.roll) == 0
                && Float.compare(squash, that.squash) == 0;
    }

    @Override public int hashCode() {
        int h = Float.hashCode(visibility);
        h = 31 * h + Float.hashCode(offsetX);
        h = 31 * h + Float.hashCode(offsetY);
        h = 31 * h + Float.hashCode(tilt);
        h = 31 * h + Float.hashCode(roll);
        return 31 * h + Float.hashCode(squash);
    }

    @Override public String toString() {
        return "Skateboard(" + visibility + ", " + offsetX + ", " + offsetY + ", " + tilt + ", " + roll + ", " + squash + ")";
    }
}
