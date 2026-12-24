// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * Something that floats around the house or runs over it, such as thought bubbles, z's or a tear: how visible it
 * is and where it is in its loop or run. Immutable.
 */
public final class Accent {
    /** Not there at all. */
    public static final Accent NONE = new Accent(0, 0);
    /** Below this visibility an accent is not drawn. */
    static final float SHOWING_FROM = 0.01f;

    private final float visibility;
    private final float cycle;

    private Accent(float visibility, float cycle) {
        this.visibility = visibility;
        this.cycle = cycle;
    }

    /** An accent {@code visibility} visible, 0 to 1, and {@code cycle} into its loop or run, 0 to 1. */
    public static Accent of(float visibility, float cycle) {
        return visibility == 0 && cycle == 0 ? NONE : new Accent(visibility, cycle);
    }

    /** An accent {@code sinceMs} into its one run of {@code lengthMs}, coming in over {@code inMs} and going over {@code outMs}. */
    static Accent during(long sinceMs, long lengthMs, long inMs, long outMs) {
        return of(Easing.window(sinceMs, lengthMs, inMs, outMs), Easing.clamp01(sinceMs / (float) lengthMs));
    }

    /** How visible it is, 0 (gone) to 1. */
    public float visibility() { return visibility; }
    /** Where it is in its loop or run, 0 to 1. */
    public float cycle() { return cycle; }
    /** Whether it is visible enough to draw. */
    public boolean showing() { return visibility > SHOWING_FROM; }

    /** The same accent at {@code newVisibility}, where it is in its loop unchanged. */
    public Accent withVisibility(float newVisibility) { return of(newVisibility, cycle); }

    @Override public boolean equals(Object other) {
        if (!(other instanceof Accent)) return false;
        Accent that = (Accent) other;
        return Float.compare(visibility, that.visibility) == 0 && Float.compare(cycle, that.cycle) == 0;
    }

    @Override public int hashCode() { return 31 * Float.hashCode(visibility) + Float.hashCode(cycle); }

    @Override public String toString() { return "Accent(" + visibility + ", " + cycle + ")"; }
}
