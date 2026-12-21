// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.MoonPhase;
import io.github.thomasschulze.casita.animation.SkyBodyMotion;

/**
 * The night's moon in its phase, a ball in a faint cream glow: its limb toward the sun a light warm cream shading softly to
 * honey, gentle grey-beige maria on it, and a cool earthshine on the dark part, which is a disc of its own, so no star
 * shines through. A full moon is cream all over. As it moves, it rocks a little one way and back and swells a little.
 * Clouds, fog or rain dim it like the stars, and twilight before it shines in full; the dark part sinks into the sky first
 * and the lit limb last, a full moon's the least, so a faint moon still shows its phase in cream rather than as a grey
 * disc. What the phase gives it is its {@link MoonShape}, kept while the phase stays within a step. Main thread only.
 */
final class Moon {
    /** How far the moon rocks at a full swing, in degrees. */
    private static final float ROCK_DEGREES = 15f;
    /** How much larger the moon swells at a full flare, as a share of its rest size. */
    static final float SWELL = 0.08f;
    private static final float MARIA_OPACITY = 0.5f;
    /** How far the halo and the glow within it reach, in disc radii, and how strong: faint, with the rose in {@link NightPalette#MOON_HALO}, so the night stays blue. */
    private static final float HALO = 5.5f, HALO_OPACITY = 0.12f, GLOW = 2.1f, GLOW_OPACITY = 0.26f;

    private MoonShape shape;

    /**
     * Draws the moon in its place.
     *
     * @param starlight how much of the moon shows through, 0 to 1
     */
    void draw(Painter painter, SkyBodyPlace place, MoonPhase phase, SkyBodyMotion motion, float starlight) {
        if (starlight <= 0) return;
        shape = MoonShape.follow(shape, phase);
        float r = MoonShape.UNITS, scale = place.radius() * (1 + SWELL * motion.flare()) / r;
        painter.save();
        painter.translate(place.centerX(), place.centerY());
        painter.rotate(shape.litDegrees() + ROCK_DEGREES * motion.swing());
        painter.scale(scale, scale);
        painter.fillGlow(0, 0, HALO * r, Colors.fade(NightPalette.MOON_HALO, HALO_OPACITY * starlight));
        painter.fillGlow(0, 0, GLOW * r, Colors.fade(NightPalette.MOON_HALO, GLOW_OPACITY * starlight));
        float dark = starlight * starlight, lit = litShown(starlight, shape.fullness());
        painter.fillBall(0, 0, r, 0.5f, 0, Colors.fade(NightPalette.EARTHSHINE, dark), Colors.fade(NightPalette.EARTHSHINE_SHADE, dark));
        for (int i = 0; i < MoonShape.LAYER_OPACITIES.length; i++) {
            float shown = MoonShape.LAYER_OPACITIES[i] * lit;
            painter.fillOutlineGradient(shape.layer(i), r, 0, Colors.fade(NightPalette.MOON, shown), shape.shadeX(), 0, Colors.fade(shape.shade(), shown));
        }
        for (float[] mare : shape.maria()) {
            if (mare[3] > 0) painter.fillGlow(mare[0], mare[1], mare[2], Colors.fade(NightPalette.MOON_MARIA, MARIA_OPACITY * mare[3] * lit));
        }
        painter.restore();
    }

    /**
     * How strongly the lit side shows, 0 to 1: the root of {@code starlight} up to a half moon, rising to 1 - (1 - root)²
     * at full moon, as a faint disc with no dark part beside it would look grey-beige. Every phase comes out gently at dusk.
     */
    private static float litShown(float starlight, float fullness) { return 1 - (float) Math.pow(1 - Math.sqrt(starlight), 1 + fullness); }
}
