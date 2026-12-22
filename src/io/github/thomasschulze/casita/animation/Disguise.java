// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The novelty disguise the house grows on its face: big glasses, a nose hanging from them, bushy eyebrows and a
 * moustache. How far it has grown, which may pass 1 as it pops on, and how far the eyebrows are raised. Immutable.
 */
public final class Disguise {
    /** No disguise at all. */
    public static final Disguise NONE = new Disguise(0, 0);

    private final float size;
    private final float browLift;

    private Disguise(float size, float browLift) {
        this.size = size;
        this.browLift = browLift;
    }

    /**
     * A disguise grown to {@code size} of its own, 0 to a little past 1, with its eyebrows {@code browLift} raised, 0
     * (resting on the glasses) to 1 (raised high).
     */
    public static Disguise of(float size, float browLift) {
        return size == 0 && browLift == 0 ? NONE : new Disguise(size, browLift);
    }

    /** How far it has grown, 0 (gone) to 1 (its own size); a little more as it pops on. */
    public float size() { return size; }
    /** How far the eyebrows are raised, 0 to 1. */
    public float browLift() { return browLift; }
    /** Whether it is large enough to draw. */
    public boolean showing() { return size > Accent.SHOWING_FROM; }

    @Override public boolean equals(Object other) {
        if (!(other instanceof Disguise)) return false;
        Disguise that = (Disguise) other;
        return Float.compare(size, that.size) == 0 && Float.compare(browLift, that.browLift) == 0;
    }

    @Override public int hashCode() { return 31 * Float.hashCode(size) + Float.hashCode(browLift); }

    @Override public String toString() { return "Disguise(" + size + ", " + browLift + ")"; }
}
