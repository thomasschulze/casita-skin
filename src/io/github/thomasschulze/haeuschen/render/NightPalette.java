// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

/** The colors of the screensaver's night: a dark sky that suits screens left on for hours, stars, the moon, a shooting star and the hill. */
public final class NightPalette {
    public static final int SKY = 0xFF070B18;
    public static final int STAR = 0xFFE8ECFF;
    public static final int MOON = 0xFFF3E6BD;
    /** The hill the house stands on, a little lighter than the sky, and the faint light along its top. */
    public static final int HILL = 0xFF121B31;
    public static final int HILL_RIM = 0x30B8C6FF;
    /** The house's shadow on the hill, faded by how high it jumps. */
    public static final int SHADOW = 0x8C000000;
    public static final int SHOOTING_STAR = 0xFFFFF7DD;

    private NightPalette() {}
}
