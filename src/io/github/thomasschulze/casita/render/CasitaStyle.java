// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

/** The colors of the little house, and whether a soft light tints and shades it (see {@link HouseLight}). Immutable. */
public final class CasitaStyle {
    /** The blue of the ESP32-S3-Box casita, the house's color unless the user picks another. */
    public static final int DEFAULT_BODY_COLOR = 0xFF18BCF2;
    /** Casita's grey while it sleeps. */
    public static final int SLEEPING_BODY_COLOR = 0xFF595959;
    /** Casita's off-white eyes and mouth. */
    public static final int FEATURE_COLOR = 0xFFF2F4F9;
    /** The hearts the house sends when it winks. */
    public static final int HEART_COLOR = 0xFFFF6F91;
    /** The tear the house cries in the rain: a pale, watery blue. */
    public static final int TEAR_COLOR = 0xFFCFEFFF;
    /** The glints that burst out when the house is amazed: a warm gold that shows on the night and the day sky. */
    public static final int SPARKLE_COLOR = 0xFFFFD23F;
    /** The steam that puffs from the roof while the house thinks very hard: its lit crown and its shaded underside. */
    public static final int STEAM_COLOR = 0xFFFBFCFE;
    public static final int STEAM_SHADE = 0xFFA9B6D2;
    /**
     * The light bulb of an idea: its clear glass, the white of its middle, the warm yellow and amber it fills with as it
     * glows, its halo, the filament's wire cold and hot, and the metal of its cap and the shine on it.
     */
    public static final int BULB_GLASS = 0xFFE6F0FA;
    public static final int BULB_CORE = 0xFFFFFDF2;
    public static final int BULB_COLOR = 0xFFFFE27A;
    public static final int BULB_AMBER = 0xFFFFB640;
    public static final int BULB_GLOW = 0xFFFFE9A0;
    public static final int BULB_WIRE = 0xFF6B5A4C;
    public static final int BULB_HOT = 0xFFFFF7D6;
    public static final int BULB_CAP = 0xFFA9B2C0;
    public static final int BULB_CAP_SHINE = 0xFFF1F5FA;
    /** The skateboard's deck: the maple of its edge and the dyed ply in it, the grip tape on top and the sheen on it, the bright bottom and its stripes. */
    public static final int BOARD_EDGE = 0xFFEBBF82;
    public static final int BOARD_PLY = 0xFFD9503F;
    public static final int BOARD_GRIP = 0xFF2B303C;
    public static final int BOARD_GRIP_SHEEN = 0xFF5D677C;
    public static final int BOARD_BOTTOM = 0xFFFF7A3D;
    static final int[] BOARD_STRIPES = {0xFFFFC94D, 0xFFFFF1D6, 0xFF2FB5B0};
    /** Its trucks, and the shine on them. */
    public static final int BOARD_TRUCK = 0xFFA3ADBD;
    public static final int BOARD_TRUCK_SHINE = 0xFFE9EEF5;
    /** Its wheels: the urethane, the core in it and the mark on the core. */
    public static final int BOARD_WHEEL = 0xFFF9EBCD;
    public static final int BOARD_WHEEL_CORE = 0xFF2FA8A6;
    public static final int BOARD_WHEEL_MARK = 0xFF17605F;
    /** The shadow the house throws on what it stands on. */
    static final int CONTACT_SHADOW = 0xFF0A0D16;
    /**
     * The legs the house dances on: white socks and black shoes with a grey rim, which shows on the night sky and the
     * day sky alike, and a soft shine along the top.
     */
    public static final int SOCK_COLOR = 0xFFF7F8FB;
    public static final int SHOE_COLOR = 0xFF14161B;
    public static final int SHOE_RIM = 0xFF7A8396;
    public static final int SHOE_SHINE = 0xFF8C95A8;
    /** The shoe's leather where the light falls on it. */
    static final int SHOE_LEATHER = 0xFF3B414D;
    /** The music notes: black, with a thin grey rim as the shoes have, so they show on the night sky too. */
    public static final int NOTE_COLOR = SHOE_COLOR, NOTE_RIM = SHOE_RIM;
    /** The legs themselves are the house's color, shaded this much toward a deep shadow. */
    static final int LEG_SHADOW = 0xFF14161B;
    static final float LEG_SHADE = 0.3f;

    private final int bodyColor;
    private final boolean softLight;

    private CasitaStyle(int bodyColor, boolean softLight) {
        this.bodyColor = bodyColor;
        this.softLight = softLight;
    }

    /** Casita's own colors with the house painted {@code bodyColor}, flat, without a soft light. */
    public static CasitaStyle of(int bodyColor) { return new CasitaStyle(bodyColor, false); }

    /** These colors with a soft light on the house ({@code true}) or flat, as the original look ({@code false}). */
    public CasitaStyle withSoftLight(boolean on) { return on == softLight ? this : new CasitaStyle(bodyColor, on); }

    public int bodyColor() { return bodyColor; }

    /** Whether a soft light tints the house and shades its body lighter toward the light and darker away. */
    public boolean hasSoftLight() { return softLight; }
    public int featureColor() { return FEATURE_COLOR; }

    /** The house color for a pose that is {@code sleepiness} asleep, 0 to 1. */
    public int bodyColorAt(float sleepiness) { return Colors.mix(bodyColor, SLEEPING_BODY_COLOR, sleepiness); }

    /** The color of the legs under a house that shows {@code body}: a darker shade of it. */
    static int legColorOf(int body) { return Colors.mix(body, LEG_SHADOW, LEG_SHADE); }
}
