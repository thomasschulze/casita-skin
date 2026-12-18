// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The little legs the house grows to dance on in the screensaver, in white socks and black shoes: how visible they
 * are, which way the shoes point and where each {@link Foot} stands. The legs join the house's floor and follow its
 * lean, squash and stretch; the feet stay on the resting floor. Immutable.
 */
public final class Legs {
    /** No legs at all: the house rests on its floor. */
    public static final Legs NONE = new Legs(0, 1, Foot.AT_REST, Foot.AT_REST);
    /** How far the house's floor rises above the resting floor to stand on its legs, in house widths. */
    public static final float STANDING_HEIGHT = 0.22f;
    /** Where the legs join the floor, sideways from its middle, in house widths at the resting width. */
    public static final float HIP_X = 0.17f;

    private final float visibility;
    private final float facing;
    private final Foot left;
    private final Foot right;

    private Legs(float visibility, float facing, Foot left, Foot right) {
        this.visibility = visibility;
        this.facing = facing;
        this.left = left;
        this.right = right;
    }

    /**
     * Legs {@code visibility} visible, 0 to 1, their shoes pointing {@code facing}: 1 to the right, -1 to the left and
     * between the two turning through the front, at 0 seen toe on. {@code left} and {@code right} are the feet as seen
     * on screen while the house faces you.
     */
    public static Legs of(float visibility, float facing, Foot left, Foot right) {
        if (left == null || right == null) throw new IllegalArgumentException("both feet are required");
        return visibility == 0 ? NONE : new Legs(visibility, facing, left, right);
    }

    /** How visible they are, 0 (gone) to 1. */
    public float visibility() { return visibility; }
    /** Which way the shoes point, -1 (left) to 1 (right); near 0 they are seen from the front. */
    public float facing() { return facing; }
    /** The foot on the left, as seen on screen. */
    public Foot left() { return left; }
    /** The foot on the right, as seen on screen. */
    public Foot right() { return right; }
    /** Whether they are visible enough to draw. */
    public boolean showing() { return visibility > Accent.SHOWING_FROM; }

    /** These legs with both heels at least {@code amount} up, 0 to 1, as when it stands on its toes. */
    Legs onToes(float amount) {
        return this == NONE ? NONE : new Legs(visibility, facing, left.withHeelUp(amount), right.withHeelUp(amount));
    }

    @Override public boolean equals(Object other) {
        if (!(other instanceof Legs)) return false;
        Legs that = (Legs) other;
        return Float.compare(visibility, that.visibility) == 0 && Float.compare(facing, that.facing) == 0
                && left.equals(that.left) && right.equals(that.right);
    }

    @Override public int hashCode() {
        int h = Float.hashCode(visibility);
        h = 31 * h + Float.hashCode(facing);
        h = 31 * h + left.hashCode();
        return 31 * h + right.hashCode();
    }

    @Override public String toString() { return "Legs(" + visibility + ", " + facing + ", " + left + ", " + right + ")"; }
}
