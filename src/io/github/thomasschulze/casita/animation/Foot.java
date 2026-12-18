// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * One of the two feet the house stands on while it dances on its legs (see {@link Legs}): where its shoe stands on the
 * floor, sideways in house widths, and how far its heel is up. On {@link Legs} the place counts from the house's
 * resting middle; while a step works it out (see {@link MoonwalkStep}) it counts from the foot's own hip. Immutable.
 */
public final class Foot {
    /** A flat foot right under the house's resting middle. */
    public static final Foot AT_REST = new Foot(0, 0);

    private final float x;
    private final float heelLift;

    private Foot(float x, float heelLift) {
        this.x = x;
        this.heelLift = heelLift;
    }

    /** A foot whose shoe stands {@code x} sideways, its heel {@code heelLift} up, 0 to 1. */
    public static Foot of(float x, float heelLift) { return new Foot(x, heelLift); }

    /** Where the middle of the shoe stands, sideways; it stays on the resting floor. */
    public float x() { return x; }
    /** How far the heel is up: 0 flat on the floor, 1 up on its toe, the shoe turned about its tip. */
    public float heelLift() { return heelLift; }

    @Override public boolean equals(Object other) {
        if (!(other instanceof Foot)) return false;
        Foot that = (Foot) other;
        return Float.compare(x, that.x) == 0 && Float.compare(heelLift, that.heelLift) == 0;
    }

    @Override public int hashCode() { return 31 * Float.hashCode(x) + Float.hashCode(heelLift); }

    @Override public String toString() { return "Foot(" + x + ", " + heelLift + ")"; }
}
