// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * One of the two feet the house stands on while it dances on its legs (see {@link Legs}): where its shoe stands on the
 * floor, sideways in house widths from the house's resting middle, how far its heel is up, how far it stands on the
 * tips of its toes and how far its shoe gives as it steps. Immutable.
 */
public final class Foot {
    /** A flat foot right under the house's resting middle. */
    public static final Foot AT_REST = new Foot(0, 0, 0, 0);

    private final float x;
    private final float heelLift;
    private final float onTip;
    private final float squash;

    private Foot(float x, float heelLift, float onTip, float squash) {
        this.x = x;
        this.heelLift = heelLift;
        this.onTip = onTip;
        this.squash = squash;
    }

    /** A foot whose shoe stands {@code x} sideways, its heel {@code heelLift} up, 0 to 1, its toes on the floor. */
    public static Foot of(float x, float heelLift) { return new Foot(x, heelLift, 0, 0); }

    /** A foot as {@link #of(float, float)}, up {@code onTip} on the tips of its toes, 0 to 1. */
    public static Foot of(float x, float heelLift, float onTip) { return new Foot(x, heelLift, onTip, 0); }

    /** A foot as {@link #of(float, float, float)}, its shoe squashed by {@code squash} where it stands, as {@link Pose#squash()} is. */
    public static Foot of(float x, float heelLift, float onTip, float squash) { return new Foot(x, heelLift, onTip, squash); }

    /** Where the middle of the shoe stands, sideways; it stays on the resting floor. */
    public float x() { return x; }
    /** How far the heel is up: 0 flat on the floor, 1 as high as it goes with the toes still on the floor, the shoe bending at the ball. */
    public float heelLift() { return heelLift; }
    /** How far the shoe stands on the tips of its toes: 0 not at all, 1 turned all the way up about its tip. Only a toe stand rises onto them. */
    public float onTip() { return onTip; }
    /** How far its shoe gives as it steps: negative is flatter and wider, keeping its area; 0 its own shape. */
    public float squash() { return squash; }

    @Override public boolean equals(Object other) {
        if (!(other instanceof Foot)) return false;
        Foot that = (Foot) other;
        return Float.compare(x, that.x) == 0 && Float.compare(heelLift, that.heelLift) == 0 && Float.compare(onTip, that.onTip) == 0
                && Float.compare(squash, that.squash) == 0;
    }

    @Override public int hashCode() { return 31 * (31 * (31 * Float.hashCode(x) + Float.hashCode(heelLift)) + Float.hashCode(onTip)) + Float.hashCode(squash); }

    @Override public String toString() { return "Foot(" + x + ", " + heelLift + ", " + onTip + ", " + squash + ")"; }
}
