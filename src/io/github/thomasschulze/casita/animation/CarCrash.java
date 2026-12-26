// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * What the crash test asks of a {@link SportsCar} beyond how it drives: which of the two cars it is, who sits at its wheel, whether
 * it is a wreck, how that is tossed through the air, how much of what the weather leaves it carries, and the glass that flew out of its
 * windscreen. Immutable.
 */
public final class CarCrash {
    /** Who sits at the wheel. */
    public enum Driver { PIXELGUY, DUMMY, NOBODY }

    /** Into how many steps a full turn in the air is cut. */
    static final int TWELFTHS = 12;

    /** The yellow car, whole, on its wheels, with Pixelguy at the wheel. */
    public static final CarCrash NONE = new CarCrash(false, false, Driver.PIXELGUY, 1, false, 0, 0, 0, -1, 1);
    /** The yellow car as a wreck, on its wheels, its nose crumpled, its windscreen gone and nobody at the wheel. Its nose neither rises nor dives any more. */
    static final CarCrash WRECK = new CarCrash(false, true, Driver.NOBODY, 1, false, 0, 0, 0, -1, 1);
    /** The orange car, which faces left. Its windows are dark, so nobody is seen in it, and its nose neither rises nor dives. */
    static final CarCrash ORANGE = new CarCrash(true, false, Driver.NOBODY, 1, false, 0, 0, 0, -1, 1);

    private final boolean orange, wrecked;
    private final Driver driver;
    private final float risen;
    private final boolean inTheAir;
    private final float lift;
    private final int twelfths;
    private final float glassX;
    private final long glassMs;
    private final float carries;

    private CarCrash(boolean orange, boolean wrecked, Driver driver, float risen, boolean inTheAir, float lift, int twelfths, float glassX, long glassMs, float carries) {
        this.orange = orange;
        this.wrecked = wrecked;
        this.driver = driver;
        this.risen = risen;
        this.inTheAir = inTheAir;
        this.lift = lift;
        this.twelfths = twelfths;
        this.glassX = glassX;
        this.glassMs = glassMs;
        this.carries = carries;
    }

    /** The same with the crash test dummy at the wheel, his head {@code risen} so far into the window, 0 (out of sight) to 1. */
    CarCrash withDummy(float risen) {
        if (orange) throw new IllegalArgumentException("nobody is seen in the orange car");
        if (!(risen >= 0 && risen <= 1)) throw new IllegalArgumentException("he rises from 0 to 1: " + risen);
        return new CarCrash(false, wrecked, Driver.DUMMY, risen, inTheAir, lift, twelfths, glassX, glassMs, carries);
    }

    /** The wreck in the air, its wheels {@code lift} house widths above the floor were it level, turned about its middle by so many {@code twelfths} of a turn, counterclockwise. Nobody shows in it there, and it {@link #carries} nothing. */
    CarCrash tossed(float lift, int twelfths) { return raised(true, lift, Math.floorMod(twelfths, TWELFTHS)); }

    /** The wreck hopping on its wheels, {@code lift} house widths up: level, and what lies on it stays. */
    CarCrash hopping(float lift) { return raised(false, lift, 0); }

    private CarCrash raised(boolean inTheAir, float lift, int twelfths) {
        if (!wrecked) throw new IllegalArgumentException("only the wreck leaves the floor");
        if (!(lift >= 0 && lift < Float.POSITIVE_INFINITY)) throw new IllegalArgumentException("it is on the floor or above it: " + lift);
        return new CarCrash(false, true, driver, risen, inTheAir, lift, twelfths, glassX, glassMs, inTheAir ? 0 : carries);
    }

    /** The same with the glass that burst out of the windscreen {@code ms} ago, its pieces flying from the windscreen of a whole car whose middle is at {@code fromX}; none before that. */
    CarCrash shattered(float fromX, long ms) {
        if (orange) throw new IllegalArgumentException("the orange car keeps its windscreen");
        if (!Float.isFinite(fromX)) throw new IllegalArgumentException("the glass flies from somewhere: " + fromX);
        return new CarCrash(false, wrecked, driver, risen, inTheAir, lift, twelfths, fromX, Math.max(-1, ms), carries);
    }

    /** The same with {@code share} of what the weather leaves on a car that has stood for a while, 0 to 1. */
    CarCrash carrying(float share) {
        if (!(share >= 0 && share <= 1)) throw new IllegalArgumentException("it carries from 0 to 1: " + share);
        return new CarCrash(orange, wrecked, driver, risen, inTheAir, lift, twelfths, glassX, glassMs, share);
    }

    /** Whether it is the orange car, which faces left, not the yellow one. */
    public boolean isOrange() { return orange; }
    /** Whether the car is a wreck. */
    public boolean isWrecked() { return wrecked; }
    public Driver driver() { return driver; }
    /** How far the dummy's head has come up in the window, 0 to 1. */
    public float risen() { return risen; }
    /** Whether the wreck flies, so that nothing the weather leaves stays on it. */
    public boolean isInTheAir() { return inTheAir; }
    /** How high the wreck is above the floor, in house widths. */
    public float lift() { return lift; }
    /** How far the wreck is turned about its middle, counterclockwise, in twelfths of a turn, 0 to 11. */
    public int twelfths() { return twelfths; }
    /** Whether glass has burst out of the windscreen. */
    public boolean hasGlass() { return glassMs >= 0; }
    /** From where the glass flies, given as the middle of a whole car with its windscreen there, in house widths from the house's resting middle, positive right. */
    public float glassX() { return glassX; }
    /** How long ago it burst, in milliseconds. */
    public long glassMillis() { return glassMs; }
    /** How much the car carries of the snow, the bursting drops and the dew that the weather leaves on one that has stood for a while, 0 to 1: a flight throws all of it off. The water that runs along it keeps to its own rounds. */
    public float carries() { return carries; }

    @Override public String toString() {
        return (orange ? "orange" : wrecked ? "wreck" : "whole") + ", " + driver + (inTheAir ? ", in the air" : "") + ", " + lift + " up, turned " + twelfths + "/" + TWELFTHS;
    }
}
