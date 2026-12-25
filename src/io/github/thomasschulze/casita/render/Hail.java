// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Salt;

/**
 * Hail: little round balls of ice, hard and heavy, that drop fast and nearly straight. Each is a pale, glassy body,
 * cooler and darker away from the sun or the moon, with a bright spot on the side toward it that wanders a little as the stone
 * tumbles; it stretches only a little along its path, and trails nothing. Far off many small pale pellets, at half
 * strength by night, then stones of many sizes, and a few large, crisp ones before the house. Worked out from the clock alone. Main
 * thread only.
 */
final class Hail {
    /** The stones behind the house, and a few large ones before it, which fall fastest and so show the longest. */
    private static final Swarm STONES = new Swarm(28, 1.1f, 0.0052f, 0.0105f, 1.06f), NEAR_STONES = new Swarm(5, 1.5f, 0.0125f, 0.0175f, 1.14f);
    /** How fast the pellets far off fall, in screen heights a second, and how far all of it leans and the gusts pull at it. */
    private static final float PELLET_PACE = 0.75f, GUST = 0.05f;
    /** How far it leans as it falls. */
    static final float LEAN = 0.07f;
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
    /** How opaque a stone's shaded side is, the sky showing through the clear ice, and how far its bright spot goes toward white. */
    private static final float SHADE_OPACITY = 0.6f, SPOT_WHITE = 0.8f;
    /** How far from a stone's middle toward the light its lit side is brightest, in radii as {@link Painter#fillBall} takes it. */
    private static final float LIT_OUT = 0.75f;

    /** The pellets far off, a little longer than wide, in patches. */
    private final PatchField pellets = new PatchField(1.25f, 180, PatchField.oval(0.0019f, 0.0025f, 6), 0.6f, 1.3f, Salt.HAIL_PELLETS);
    private final LeaningFall falls = new LeaningFall(Salt.HAIL_FALLS);

    /** The hail on {@code layer}'s side of the house, of its {@code own} color in the clouds' {@code light}. */
    void draw(Painter painter, Screen screen, float seconds, Layer layer, int own, CloudLight light) {
        boolean near = layer == Layer.IN_FRONT;
        Swarm stones = near ? NEAR_STONES : STONES;
        // The near stones take the clouds' light as the nearest clouds do, the others through a little air.
        int depth = near ? 2 : 1, lit = lit(own, light, depth), shade = shade(own, light, depth), spot = Colors.mix(lit, 0xFFFFFFFF, SPOT_WHITE);
        falls.enter(painter, screen, seconds, LEAN, GUST);
        if (!near) falls.drawField(painter, pellets, PELLET_PACE, 0, Colors.fade(lit(own, light, 0), IceLight.farOff(PELLETS, light.daylight())));
        // From where the sun or the moon stands, as seen from the middle of the screen, on the canvas turned as the hail falls:
        // one light for all the stones, as each falls past too fast to show its own.
        double toward = Math.toRadians(light.degreesToward(screen.width / 2, screen.height / 2)) - falls.turn();
        float lightX = LIT_OUT * (float) Math.cos(toward), lightY = LIT_OUT * (float) Math.sin(toward);
        for (int k = 0; k < stones.count; k++) {
            int i = layer.numbered(k);
            float radius = stones.radius(Easing.noise(i, Salt.HAIL_SIZE), screen);
            falls.place(i, stones.pace, 2 * stones.stretch * radius);
            falls.standAtThing(painter, stones.stretch * radius, stones.stretch);
            painter.fillBall(0, 0, radius, lightX, lightY, lit, shade);
            float tumbles = Easing.mix(SLOWEST_TUMBLE, FASTEST_TUMBLE, Easing.noise(i, Salt.HAIL_TUMBLE));
            double at = toward + TUMBLE * Easing.wave(seconds * tumbles + Easing.noise(i, Salt.HAIL_PHASE), 1);
            painter.fillCircle(SPOT_OUT * radius * (float) Math.cos(at), SPOT_OUT * radius * (float) Math.sin(at), SPOT * radius, spot);
        }
        painter.restore();
    }

    /** The side toward the light of a stone at {@code depth} as {@link CloudLight} counts them, of its {@code own} color. */
    private static int lit(int own, CloudLight light, int depth) {
        return Colors.mix(Colors.mix(own, light.brightest(depth, 0.5f), LIT_BY_LIGHT), light.crown(depth, 0.5f, 0), LIT_AS_CLOUDS);
    }
    /** Its side away from the light. */
    private static int shade(int own, CloudLight light, int depth) { return Colors.fade(Colors.mix(light.shade(depth, 0.5f), own, OWN_IN_SHADE), SHADE_OPACITY); }
}
