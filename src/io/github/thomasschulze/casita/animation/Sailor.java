// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The little sailor who walks across the scene in front of the house: where it stands, how far it has walked, whether it
 * looks up and how far it has waved. It is drawn with the scene, not with the house, as it walks out of the figure's
 * room. Immutable.
 */
public final class Sailor {
    /** No sailor at all. */
    public static final Sailor NONE = new Sailor(false, 0, 0, false, 0);

    private final boolean showing;
    private final float x;
    private final float stride;
    private final boolean lookingUp;
    private final float wave;

    private Sailor(boolean showing, float x, float stride, boolean lookingUp, float wave) {
        this.showing = showing;
        this.x = x;
        this.stride = stride;
        this.lookingUp = lookingUp;
        this.wave = wave;
    }

    /**
     * A sailor standing on the floor {@code x} house widths from the house's resting middle, positive right, having
     * walked {@code stride} strides, looking up or ahead, its arm {@code wave} swings into a wave: 0 while it hangs down.
     */
    public static Sailor of(float x, float stride, boolean lookingUp, float wave) {
        if (!finite(x) || !finite(stride)) throw new IllegalArgumentException("a sailor stands somewhere: " + x + ", " + stride);
        if (!(wave >= 0) || !finite(wave)) throw new IllegalArgumentException("a wave counts swings from 0: " + wave);
        return new Sailor(true, x, stride, lookingUp, wave);
    }

    private static boolean finite(float value) { return !Float.isNaN(value) && !Float.isInfinite(value); }

    /** Whether there is a sailor to draw. */
    public boolean showing() { return showing; }
    /** Where its feet are, in house widths from the house's resting middle, positive right. */
    public float x() { return x; }
    /** How far it has walked, in strides: its legs follow the distance, so its feet never slide. */
    public float stride() { return stride; }
    /** Whether it looks up at the house. */
    public boolean lookingUp() { return lookingUp; }
    /** How many swings its raised arm has made; 0 while the arm hangs down. */
    public float wave() { return wave; }
    /** Whether its arm is raised in a wave. */
    public boolean waving() { return wave > 0; }

    @Override public boolean equals(Object other) {
        if (!(other instanceof Sailor)) return false;
        Sailor that = (Sailor) other;
        return showing == that.showing && Float.compare(x, that.x) == 0 && Float.compare(stride, that.stride) == 0
                && lookingUp == that.lookingUp && Float.compare(wave, that.wave) == 0;
    }

    @Override public int hashCode() {
        int h = Boolean.hashCode(showing);
        h = 31 * h + Float.hashCode(x);
        h = 31 * h + Float.hashCode(stride);
        h = 31 * h + Boolean.hashCode(lookingUp);
        return 31 * h + Float.hashCode(wave);
    }

    @Override public String toString() {
        return showing ? "Sailor(" + x + ", " + stride + ", " + (lookingUp ? "up" : "ahead") + ", " + wave + ")" : "Sailor.NONE";
    }
}
