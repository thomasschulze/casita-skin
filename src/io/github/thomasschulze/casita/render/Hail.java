// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * Hail: little round balls of ice, hard and heavy, that drop fast and nearly straight. Each is a pale, glassy body,
 * cooler and darker underneath, with a bright spot on the side the light comes from that wanders a little as the stone
 * tumbles; it stretches only a little along its path, and trails nothing. Far off many small pale pellets, faint by
 * night, then stones of many sizes, and a few large, crisp ones before the house. Worked out from the clock alone. Main
 * thread only.
 */
final class Hail {
    private static final int SIZE_SALT = 61, TUMBLE_SALT = 62, PHASE_SALT = 65;
    private static final int STONES = 28, NEAR_STONES = 5;
    /** How fast they fall, in screen heights a second, and how far they lean and the gusts pull at them. */
    private static final float PELLET_PACE = 0.75f, PACE = 1.1f, NEAR_PACE = 1.5f, LEAN = 0.07f, GUST = 0.05f;
    /** The smallest and largest radius, as shares of the screen's shorter side. */
    private static final float SMALLEST = 0.0052f, LARGEST = 0.0105f, NEAR_SMALLEST = 0.0125f, NEAR_LARGEST = 0.0175f;
    /** How much longer than wide a stone shows along its path, the near ones falling fastest. */
    private static final float STRETCH = 1.06f, NEAR_STRETCH = 1.14f;
    /** Where the bright spot sits, in radii from the middle toward the light, and how large it is. */
    private static final float SPOT_OUT = 0.46f, SPOT = 0.24f;
    /** How far the spot wanders either way as a stone tumbles, in radians, and from how few to how many times a second. */
    private static final float TUMBLE = 0.45f, SLOWEST_TUMBLE = 0.8f, FASTEST_TUMBLE = 1.7f;
    /**
     * How much of the light's own color a stone's lit side takes over its own, how much it then darkens toward the clouds'
     * lit side, and how much of its own color shows in its shaded side.
     */
    private static final float LIT_BY_LIGHT = 0.5f, LIT_AS_CLOUDS = 0.25f, OWN_IN_SHADE = 0.12f;
    /** How strong the far pellets show by day. */
    private static final float PELLETS = 0.65f;
    /** How much of its day strength fine ice far off, hail's pellets and sleet's specks, shows by night, when the dark hides it. */
    private static final float NIGHT_PELLETS = 0.25f;
    /** How opaque a stone's shaded side is, the sky showing through the clear ice, and how far its bright spot goes toward white. */
    private static final float SHADE_OPACITY = 0.6f, SPOT_WHITE = 0.8f;
    /** Where the light comes from, as seen from a stone's middle. */
    private static final double LIGHT = Math.atan2(Snow.LIGHT_Y, Snow.LIGHT_X);

    /** The pellets far off, a little longer than wide, in patches; the salts from 63 on pick their patterns. */
    private final PatchField pellets = new PatchField(1.25f, 180, PatchField.oval(0.0019f, 0.0025f, 6), 0.6f, 1.3f, 63, 2);
    private final LeaningFall falls = new LeaningFall();

    /** The hail on {@code layer}'s side of the house, of its {@code own} color in the clouds' {@code light}. */
    void draw(Painter painter, float width, float height, float seconds, Layer layer, int own, CloudLight light) {
        boolean near = layer == Layer.IN_FRONT;
        float side = Math.min(width, height), pace = near ? NEAR_PACE : PACE, stretch = near ? NEAR_STRETCH : STRETCH;
        // The near stones take the clouds' light as the nearest clouds do, the others through a little air.
        int depth = near ? 2 : 1, lit = lit(own, light, depth), shade = shade(own, light, depth), spot = Colors.mix(lit, 0xFFFFFFFF, SPOT_WHITE);
        falls.enter(painter, width, height, seconds, LEAN, GUST);
        if (!near) falls.drawField(painter, pellets, PELLET_PACE, 0, Colors.fade(lit(own, light, 0), farIce(PELLETS, light.daylight())));
        for (int k = 0; k < (near ? NEAR_STONES : STONES); k++) {
            int i = near ? -1 - k : k;
            float size = Easing.noise(i, SIZE_SALT), radius = side * (near ? Easing.mix(NEAR_SMALLEST, NEAR_LARGEST, size) : Easing.mix(SMALLEST, LARGEST, size));
            falls.place(i, pace, 2 * stretch * radius);
            falls.standAtThing(painter, stretch * radius, stretch);
            painter.fillBall(0, 0, radius, Snow.LIGHT_X, Snow.LIGHT_Y, lit, shade);
            float tumbles = Easing.mix(SLOWEST_TUMBLE, FASTEST_TUMBLE, Easing.noise(i, TUMBLE_SALT));
            double at = LIGHT + TUMBLE * Easing.wave(seconds * tumbles + Easing.noise(i, PHASE_SALT), 1);
            painter.fillCircle(SPOT_OUT * radius * (float) Math.cos(at), SPOT_OUT * radius * (float) Math.sin(at), SPOT * radius, spot);
        }
        painter.restore();
    }

    /** How strong fine ice far off shows, {@code byDay} at full daylight, by {@code daylight} from 0 (night) to 1. */
    static float farIce(float byDay, float daylight) { return byDay * Easing.mix(NIGHT_PELLETS, 1, daylight); }

    /** The side toward the light of a stone at {@code depth} as {@link CloudLight} counts them, of its {@code own} color. */
    private static int lit(int own, CloudLight light, int depth) {
        return Colors.mix(Colors.mix(own, light.rim(depth, 0.5f), LIT_BY_LIGHT), light.crown(depth, 0.5f, 0), LIT_AS_CLOUDS);
    }
    /** Its side away from the light. */
    private static int shade(int own, CloudLight light, int depth) { return Colors.fade(Colors.mix(light.shade(depth, 0.5f), own, OWN_IN_SHADE), SHADE_OPACITY); }
}
