// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

/** The colors behind the house, as Voice Only uses them: the full screen backdrop and the docked card. */
public final class SkinPalette {
    public static final int DARK_BACKDROP = 0xFF121316;
    /** The light backdrop is a soft paper gradient from this at the top ... */
    public static final int LIGHT_BACKDROP_TOP = 0xFFF5F4F2;
    /** ... to this at the bottom. */
    public static final int LIGHT_BACKDROP_BOTTOM = 0xFFE7E4DF;
    public static final int DARK_CARD = 0xFF2A2B2F;
    public static final int LIGHT_CARD = 0xFFFFFFFF;
    public static final int DARK_CARD_EDGE = 0x33FFFFFF;
    public static final int LIGHT_CARD_EDGE = 0x1F000000;

    private SkinPalette() {}
}
