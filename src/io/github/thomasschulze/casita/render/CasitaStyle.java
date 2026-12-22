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
    /** The hearts the house sends when it winks: a warm red, a little darker than a pink. */
    public static final int HEART_COLOR = 0xFFF0476C;
    /** The tear the house cries in the rain: a pale, watery blue. */
    public static final int TEAR_COLOR = 0xFFCFEFFF;
    /** The glints that burst out when the house is amazed: a warm gold that shows on the night and the day sky. */
    public static final int SPARKLE_COLOR = 0xFFFFD23F;
    /**
     * The light bulb of an idea: its cold glass, white on its lit side and grey in its shade, the gleam on it, the warm
     * yellow and amber it fills with as it glows, its halo, the filament cold and hot, and the metal of its cap.
     */
    public static final int BULB_WHITE = 0xFFF7F8FB;
    public static final int BULB_GLASS = 0xFFE0E3E9;
    public static final int BULB_CORE = 0xFFFFFDF2;
    public static final int BULB_COLOR = 0xFFFFE27A;
    public static final int BULB_AMBER = 0xFFFFB640;
    public static final int BULB_GLOW = 0xFFFFE9A0;
    public static final int BULB_WIRE = 0xFF6B5A4C;
    public static final int BULB_HOT = 0xFFFFF7D6;
    public static final int BULB_CAP = 0xFFA9B2C0;
    /** The skateboard's deck: the maple of its edge and its darker plies, the grip tape on top and the orange bottom. */
    public static final int BOARD_EDGE = 0xFFEBBF82;
    public static final int BOARD_PLY = 0xFFC78C50;
    public static final int BOARD_GRIP = 0xFF2B303C;
    public static final int BOARD_BOTTOM = 0xFFFF7A3D;
    /** Its trucks: the hangers, the darker metal of the plates and axles, the urethane bushings and the bolts on top. */
    public static final int BOARD_TRUCK = 0xFFA3ADBD;
    public static final int BOARD_PLATE = 0xFF7C8594;
    public static final int BOARD_BUSHING = 0xFFFFC23D;
    public static final int BOARD_BOLT = 0xFFC9CFD9;
    /** Its wheels. */
    public static final int BOARD_WHEEL = 0xFFF9EBCD;
    /**
     * The disguise: its black frames, whose pixel ramp runs down to near black; the landscape its lenses mirror, a blue sky paling toward
     * the horizon, a bright band and brown ground, darker below; the nose's warm pink, deeper on its wings; and the
     * eyebrows' and moustache's dark grey hair.
     */
    public static final int DISGUISE_FRAME = 0xFF434856;
    public static final int DISGUISE_LENS = 0xFF3F6FD6;
    public static final int DISGUISE_LENS_PALE = 0xFF9EC3F7;
    public static final int DISGUISE_LENS_HORIZON = 0xFFE9F0FB;
    public static final int DISGUISE_LENS_GROUND = 0xFFA88C5E;
    public static final int DISGUISE_LENS_GROUND_DEEP = 0xFF5F4B32;
    public static final int DISGUISE_NOSE = 0xFFF4BC9C;
    public static final int DISGUISE_NOSE_WING = 0xFFE19C7E;
    public static final int DISGUISE_HAIR = 0xFF41434D;
    /** The shadow the house throws on what it stands on. */
    static final int CONTACT_SHADOW = 0xFF0A0D16;
    /**
     * The legs the house dances on: black trousers, white socks and black shoes with a grey rim, which shows on the night
     * sky and the day sky alike. All neutral, black, grey and white with no blue in them, so they read as black and white
     * clothes against the blue sky.
     */
    public static final int SOCK_COLOR = 0xFFF7F7F7;
    public static final int SHOE_COLOR = 0xFF161616;
    public static final int SHOE_RIM = 0xFF808080;
    /** The shoe's leather where the light falls on it. */
    static final int SHOE_LEATHER = 0xFF424242;
    /** The steam: white, painted nearly white in any light. */
    static final int STEAM_COLOR = 0xFFF7F8FB;
    /** The music notes: black, with a thin grey rim, so they show on the night sky too. */
    public static final int NOTE_COLOR = 0xFF14161B, NOTE_RIM = 0xFF7A8396;
    /** The trousers: black cloth, and its dull sheen where the light falls on it. */
    static final int TROUSERS = 0xFF181818, TROUSERS_SHEEN = 0xFF363636;
    /** The pale grey stripe down the trousers' outer seam. */
    static final int TROUSER_STRIPE = 0xFFC9C9C9;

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

}
