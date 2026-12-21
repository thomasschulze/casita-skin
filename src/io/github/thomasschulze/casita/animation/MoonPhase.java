// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * The phase of the moon in the screensaver's night sky, and from which side of the equator it is seen: how far the moon
 * has gone round from the sun, its elongation in degrees, 0 at new moon, 90 at the first quarter, 180 at full moon and
 * 270 at the last quarter. How much of it is lit and whether that grows follow from it. It changes only how the moon
 * looks, not the night's light. Immutable.
 */
public final class MoonPhase {
    /** A waning moon, a third of it lit: the one a show has until it is told the real one. */
    public static final MoonPhase WANING_CRESCENT = at(290);

    /** In double, as 359.99999 as a float is 360. */
    private final double elongation;
    private final boolean fromSouth;

    private MoonPhase(double elongation, boolean fromSouth) {
        this.elongation = elongation;
        this.fromSouth = fromSouth;
    }

    /** The phase at {@code elongationDegrees}, any angle, as seen from the north; whole rounds are left out. */
    public static MoonPhase at(double elongationDegrees) {
        return new MoonPhase(inOneRound(elongationDegrees), false);
    }

    private static double inOneRound(double degrees) {
        // Twice, as an angle a hair below 0 comes to a full round at first.
        double inRound = (degrees % 360 + 360) % 360;
        if (Double.isNaN(inRound)) throw new IllegalArgumentException("elongation must be an angle in degrees, was " + degrees);
        return inRound;
    }

    /** The phase at another elongation, any angle, seen from the same side. */
    public MoonPhase atElongation(double elongationDegrees) { return new MoonPhase(inOneRound(elongationDegrees), fromSouth); }

    /** The same phase as seen from the south, where the moon stands upside down. */
    public MoonPhase fromSouth() { return new MoonPhase(elongation, true); }

    /** Whether it is seen from the south. */
    public boolean isFromSouth() { return fromSouth; }

    /** How far the moon has gone round from the sun, in degrees, 0 to just under 360. */
    public double elongation() { return elongation; }

    /** How much of the moon's disc is lit, 0 at new moon to 1 at full moon. */
    public double litFraction() { return (1 - Math.cos(Math.toRadians(elongation))) / 2; }

    /** Whether the lit part grows, from new moon until full moon. */
    public boolean isWaxing() { return elongation < 180; }

    @Override public boolean equals(Object other) {
        if (!(other instanceof MoonPhase)) return false;
        MoonPhase that = (MoonPhase) other;
        return Double.compare(elongation, that.elongation) == 0 && fromSouth == that.fromSouth;
    }

    @Override public int hashCode() { return 31 * Double.hashCode(elongation) + (fromSouth ? 1 : 0); }

    @Override public String toString() { return "MoonPhase(" + elongation + " degrees" + (fromSouth ? ", from the south" : "") + ")"; }
}
