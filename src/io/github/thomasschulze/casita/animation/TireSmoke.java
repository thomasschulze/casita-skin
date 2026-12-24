// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The smoke the {@link SportsCar}'s rear tires throw up in its burnout: where the car stood in the scene as it began, and
 * how long ago. It hangs there as the car drives off. Immutable.
 */
public final class TireSmoke {
    /** No smoke at all. */
    public static final TireSmoke NONE = new TireSmoke(0, -1);

    private final float carX;
    private final long ms;

    private TireSmoke(float carX, long ms) {
        this.carX = carX;
        this.ms = ms;
    }

    /** The smoke {@code ms} after the tires of a car standing at {@code carX} began to smoke; none before that. */
    static TireSmoke of(float carX, long ms) { return ms < 0 ? NONE : new TireSmoke(carX, ms); }

    public boolean showing() { return ms >= 0; }
    /** Where the middle of the car was as it began, in house widths from the house's resting middle, positive right. */
    public float carX() { return carX; }
    /** How long ago it began, in milliseconds. */
    public long millis() { return ms; }

    @Override public String toString() { return showing() ? "smoking for " + ms + " ms" : "no smoke"; }
}
