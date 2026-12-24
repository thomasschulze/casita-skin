// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The rope Pixelguy comes down on, let down from beyond the top of the screen over the house's
 * resting middle: how low its end is and how its free part swings. Like him it belongs to the scene, not to the house.
 * In house widths, up from the floor and to the right. Immutable.
 */
public final class Rope {
    /** No rope at all. */
    public static final Rope NONE = new Rope(false, 0, 0, 0, 0);
    /** How long one of its ripples is. */
    private static final float RIPPLE_LENGTH = 0.45f;

    private final boolean showing;
    private final float end;
    private final float tautFrom;
    private final float swing;
    private final float ripple;

    private Rope(boolean showing, float end, float tautFrom, float swing, float ripple) {
        this.showing = showing;
        this.end = end;
        this.tautFrom = tautFrom;
        this.swing = swing;
        this.ripple = ripple;
    }

    /**
     * A rope whose end hangs {@code end} above the floor. From {@code tautFrom} up, where someone holds it,
     * it is straight; below that it swings, its end {@code swing} to the right, and snakes up to {@code ripple} to either side
     * of that.
     */
    public static Rope of(float end, float tautFrom, float swing, float ripple) {
        if (!Float.isFinite(end) || !Float.isFinite(tautFrom) || !Float.isFinite(swing)
                || !Float.isFinite(ripple)) {
            throw new IllegalArgumentException("a rope hangs somewhere: " + end + ", " + tautFrom + ", " + swing + ", " + ripple);
        }
        return new Rope(true, end, tautFrom, swing, ripple);
    }

    /** Whether there is a rope to draw. */
    public boolean showing() { return showing; }
    /** How high its end is above the floor. */
    public float end() { return end; }

    /** How far to the right of the house's middle the rope is at {@code height} above the floor: the lower, the farther it swings. */
    public float swingAt(float height) {
        if (height >= tautFrom || tautFrom <= end) return 0;
        float free = Easing.clamp01((tautFrom - height) / (tautFrom - end));
        return swing * free * free + ripple * free * Easing.wave(height - end, RIPPLE_LENGTH);
    }

    @Override public String toString() {
        return showing ? "Rope(down to " + end + ", taut from " + tautFrom + ", swinging " + swing + ", rippling " + ripple + ")" : "Rope.NONE";
    }
}
