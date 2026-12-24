// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The little legs the house grows to dance on in the screensaver, in white socks and black shoes: how visible they
 * are, which way the shoes point and where each {@link Foot} stands. It also owns the legs' geometry, which the act
 * that sets them and the drawing share: where the hips sit on the house's body ({@link #hipBodyX}, {@link #HIP_UP}),
 * and how far legs of a given visibility lift the house ({@link #liftAt}). The legs join the house at its hips and
 * follow its lean, squash and stretch; the feet stay on the resting floor, in the scene, sideways from the house's
 * resting middle, where the act put them. That is by design: body motion laid on afterwards, such as a bop to the
 * music or a flinch at lightning, moves the hips only, and the legs stretch or bend to reach their planted feet rather
 * than slide across the floor. An act whose own body motion should carry the feet along sets the legs after it.
 * Immutable.
 */
public final class Legs {
    /** No legs at all: the house rests on its floor. */
    public static final Legs NONE = new Legs(0, 1, Foot.AT_REST, Foot.AT_REST);
    /** How far the house's floor rises above the resting floor to stand on its legs, in house widths. */
    public static final float STANDING_HEIGHT = 0.22f;
    /** Where the legs join the floor, sideways from its middle, in house widths at the resting width. */
    public static final float HIP_X = 0.17f;
    /** How far up under the house's floor the hips sit, in house widths at the resting height. */
    public static final float HIP_UP = 0.03f;
    /**
     * How far the house rises as it stands on the tips of both shoes, in house widths: less than the drawn shoe lifts
     * its ankle, about 0.063, as the ankle also moves forward about 0.11 from the side, so the legs reach a little less
     * than their length and the knees stay soft. The drawing's shoe is made to match, and CasitaRendererTest ties the two.
     */
    public static final float TOE_STAND_RISE = 0.045f;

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

    /**
     * Where the hip on {@code side} (-1 left, 1 right, as seen on screen) sits on the house's body, sideways from the
     * floor's middle, in house widths at the resting width; {@link #HIP_UP} up under the floor. The drawing carries this
     * point with the body as it moves, leans, squashes and stretches.
     */
    public static float hipBodyX(int side) {
        if (side != -1 && side != 1) throw new IllegalArgumentException("side must be -1 or 1, was " + side);
        return side * HIP_X;
    }

    /**
     * Where the leg on {@code side} joins the floor, sideways from the floor's middle, for a house drawn
     * {@code scaleX} of its width ({@link Pose#drawnScaleX()}) and turned by {@code turn} degrees ({@link Pose#turn()}), the
     * hips being in the middle of its depth: {@link #hipBodyX} without the lean, on purpose. An act places each foot
     * from here, and a small lean leaves the feet where they stand: the moonwalk's 4 degrees move the drawn hip about
     * a five-hundredth of the house's width sideways, and the leg slants that little.
     */
    public static float hipX(int side, float scaleX, float turn) {
        return hipBodyX(side) * scaleX * (float) Math.cos(Math.toRadians(turn));
    }

    /**
     * How far legs {@code visibility} visible, 0 to 1, lift the house's floor above the resting floor, in house widths:
     * the house rises as its legs grow, and the drawing grows the legs just as far.
     */
    public static float liftAt(float visibility) {
        return visibility * STANDING_HEIGHT;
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
