// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.SkyBodyMotion;

/**
 * The night's crescent moon, a ball in a faint cream glow: its limb toward the house a light warm cream shading softly to
 * honey, three gentle grey-beige maria on it, and a cool earthshine on the dark part, which is a disc of its own, so no star
 * shines through. As it moves, it rocks a little one way and back and swells a little. Clouds, fog or rain dim it like
 * the stars, and twilight before it shines in full; the dark part sinks into the sky first and the lit limb last, so a
 * faint moon still reads as a cream crescent rather than a grey disc. Immutable.
 */
final class Moon {
    /** How far the crescent rocks at a full swing, in degrees. */
    private static final float ROCK_DEGREES = 15f;
    /** How much larger the moon swells at a full flare, as a share of its rest size. */
    static final float SWELL = 0.08f;
    /** Which way the middle of the lit limb faces, in degrees: to the lower left, toward the house. */
    private static final float LIT_DEGREES = 156f;
    /**
     * The crescent in layers from the widest, where the light fades into the dark, to the bright one at the limb: each the
     * unit disc without another disc of radius {@link #CUT} that stands this far off its middle.
     */
    private static final float[] CUT_OFFSETS = {0.58f, 0.55f, 0.52f, 0.49f};
    private static final float CUT = 0.94f;
    private static final float[] LAYER_OPACITIES = {0.22f, 0.32f, 0.48f, 1};
    /** Where the limb's light has turned to its shade, with the lit limb to the right, in disc radii from the middle. */
    private static final float SHADE_X = -0.1f;
    private static final Outline[] CRESCENTS = new Outline[CUT_OFFSETS.length];
    static {
        for (int i = 0; i < CUT_OFFSETS.length; i++) CRESCENTS[i] = crescent(CUT_OFFSETS[i], CUT);
    }
    /** The maria: x and y from the moon's middle with its lit limb to the right, and radius, in disc radii. */
    private static final float[][] MARIA = {{0.72f, -0.3f, 0.17f}, {0.7f, 0.12f, 0.24f}, {0.36f, 0.72f, 0.14f}};
    private static final float MARIA_OPACITY = 0.5f;
    /** How far the halo and the glow within it reach, in disc radii, and how strong: faint, with the rose in {@link NightPalette#MOON_HALO}, so the night stays blue. */
    private static final float HALO = 5.5f, HALO_OPACITY = 0.12f, GLOW = 2.1f, GLOW_OPACITY = 0.26f;

    /**
     * Draws the moon in its place.
     *
     * @param starlight how much of the moon shows through, 0 to 1
     */
    void draw(Painter painter, SkyBodyPlace place, SkyBodyMotion motion, float starlight) {
        if (starlight <= 0) return;
        float r = place.radius() * (1 + SWELL * motion.flare()), degrees = LIT_DEGREES + ROCK_DEGREES * motion.swing();
        painter.save();
        painter.translate(place.centerX(), place.centerY());
        painter.rotate(degrees);
        painter.scale(r, r);
        painter.fillGlow(0, 0, HALO, Colors.fade(NightPalette.MOON_HALO, HALO_OPACITY * starlight));
        painter.fillGlow(0, 0, GLOW, Colors.fade(NightPalette.MOON_HALO, GLOW_OPACITY * starlight));
        float dark = starlight * starlight, lit = (float) Math.sqrt(starlight);
        painter.fillBall(0, 0, 1, 0.5f, 0, Colors.fade(NightPalette.EARTHSHINE, dark), Colors.fade(NightPalette.EARTHSHINE_SHADE, dark));
        for (int i = 0; i < CRESCENTS.length; i++) {
            float shown = LAYER_OPACITIES[i] * lit;
            painter.fillOutlineGradient(CRESCENTS[i], 1, 0, Colors.fade(NightPalette.MOON, shown), SHADE_X, 0, Colors.fade(NightPalette.MOON_SHADE, shown));
        }
        for (float[] mare : MARIA) painter.fillGlow(mare[0], mare[1], mare[2], Colors.fade(NightPalette.MOON_MARIA, MARIA_OPACITY * lit));
        painter.restore();
    }

    /** The unit disc, its lit limb to the right, without the disc of radius {@code cut} whose middle stands {@code off} to the left. */
    private static Outline crescent(float off, float cut) {
        // Where the two circles meet: the horns.
        double hornX = (cut * cut - 1 - off * off) / (2 * off), outer = Math.acos(hornX), inner = Math.atan2(Math.sin(outer), hornX + off);
        int pieces = 24;
        float[] points = new float[4 * pieces], cuts = new float[2 * pieces];
        for (int i = 0; i < pieces; i++) {
            double out = outer * (2.0 * i / pieces - 1), in = inner * (1 - 2.0 * i / pieces);
            points[2 * i] = (float) Math.cos(out);
            points[2 * i + 1] = (float) Math.sin(out);
            points[2 * (pieces + i)] = (float) (cut * Math.cos(in) - off);
            points[2 * (pieces + i) + 1] = (float) (cut * Math.sin(in));
            // Rounded as far as the edges go, so the pieces join into one curve; the horns only a little.
            cuts[i] = cuts[pieces + i] = i == 0 ? 0.02f : 1;
        }
        return Outline.roundedPolygon(points, cuts);
    }
}
