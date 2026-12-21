// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Accent;
import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Idea;
import java.util.Arrays;

/**
 * The light bulb of an idea, upper right where the thoughts were: clear glass around a coiled filament on two wires, in a
 * threaded metal cap. It appears as the thoughts gather into it, then the filament warms up, the bulb swells a tenth past
 * its size and settles, breathes and bobs, throws a few soft rays and a warm light on the roof beside it, and at the end
 * dims before it fades. It glows as the sun does, a tight halo in a wide one, without a rim. It hangs in the scene, not on
 * the house, so a hop leaves it where it is. Stateless.
 */
final class IdeaBulb {
    /** The middle of its glass in the scene and the glass's radius, in house widths. */
    static final float X = 0.43f, Y = -0.45f, RADIUS = 0.105f;
    /** The outlines are made this many times larger than the glass's radius: about their size on the screen, as Android 7 smears a path it enlarges. */
    private static final float DRAWN = 50;
    /** The bulb's run in seconds, for its own slow motions; and when it is warm, settled, dimming and dark, as shares of the run. */
    private static final float SECONDS = 2.5f, WARM_BY = Idea.GATHERED + 0.1f, SETTLED_BY = Idea.GATHERED + 0.16f, DIMS_FROM = 0.75f, DARK_BY = 0.89f;
    /** How much of the gathering is over when the glass starts to show under the clearing bubble. */
    private static final float GLASS_FROM = 0.4f;
    private static final float OVERSHOOT = 0.1f, BREATH = 0.012f, BOB = 0.012f;
    /** How far the halos reach, in the glass's radii, and how strong they are. */
    private static final float HALO = 2.05f, HALO_OPACITY = 0.62f, BLOOM = 2.8f, BLOOM_OPACITY = 0.4f;
    /** The rays: how many, the angle between two, where they start and end in the glass's radii, how wide they are for their length. */
    private static final int RAYS = 7;
    private static final float RAY_ANGLE = 38, RAY_FROM = 1.12f, RAY_TO = 2.25f, RAY_WIDTH = 0.13f;
    /** How strong the warm light on the roof is, and how far it reaches into the house, in house widths. */
    private static final float ON_THE_ROOF = 0.4f, ROOF_REACH = 0.36f;
    /** Where on the resting roof the light falls first, and the way it goes on from there. */
    private static final float ROOF_X = 0.27f, ROOF_Y = -0.25f, INTO_X = -0.74f, INTO_Y = 0.67f;

    /** Where the cap starts under the glass's middle, in its radii; it ends at {@link #CAP_TO}. */
    private static final float CAP_FROM = 0.98f, CAP_TO = 1.62f;
    private static final Outline GLASS = glass();
    /** The window's reflection on the glass, toward a light from the top right. */
    private static final Outline WINDOW = curved(0.8f, 0.55f, -62, -18);
    private static final Outline SCREW = bar(0.35f, 0.94f, 1.5f, 0.05f), THREAD = bar(0.4f, 0, 0.17f, 0.08f), CONTACT = bar(0.17f, 1.44f, CAP_TO, 0.07f);
    private static final float[] THREADS = {CAP_FROM, 1.15f, 1.32f};

    /** Where the metal shows light and dark, from its side toward the light. */
    private static final float[] METAL_SHARES = {0, 0.22f, 0.5f, 0.85f, 1};
    /** Where the light on the roof fades, close enough to a smooth curve that no line shows. */
    private static final float[] FADE_SHARES = {0, 0.15f, 0.3f, 0.45f, 0.6f, 0.75f, 0.88f, 1};
    private final int[] metal = new int[METAL_SHARES.length], fade = new int[FADE_SHARES.length];

    /** Draws the bulb into the scene around the house whose body is {@code body}. */
    void draw(Painter painter, Accent bulb, BodyFrame body, PropLight light) {
        if (!bulb.showing()) return;
        float into = bulb.cycle(), glow = glowOf(bulb);
        float seen = bulb.visibility() * Easing.smooth((into / Idea.GATHERED - GLASS_FROM) / (1 - GLASS_FROM));
        if (seen <= 0) return;
        float lit = Math.max(0, into - Idea.GATHERED), seconds = lit * SECONDS, settled = Easing.smooth(lit / (SETTLED_BY - Idea.GATHERED));
        float pop = OVERSHOOT * Easing.bump(lit / (SETTLED_BY - Idea.GATHERED)), breath = BREATH * settled * Easing.wave(seconds, 1.3f);
        // It bobs up only, as the roof comes near below it when the house hops.
        float up = BOB * settled * (0.5f - 0.5f * (float) Math.cos(2 * Math.PI * seconds / 1.7f));
        painter.save();
        body.enterScene(painter);
        painter.translate(x(bulb, body), y(bulb, body) - up);
        float size = RADIUS / DRAWN * (1 + pop + breath);
        painter.scale(size, size);
        if (glow > 0) drawHalo(painter, glow, seconds);
        drawCap(painter, light, seen, glow);
        drawGlass(painter, light, seen, glow);
        painter.restore();
    }

    /**
     * Where the middle of the glass is in the scene: while the thoughts gather it is where the large bubble is, which
     * leaves the bend of the house for {@link #X}, {@link #Y}; from then on it stays there.
     */
    static float x(Accent bulb, BodyFrame body) { return Easing.mix(body.hungX(X, Y), X, free(bulb)); }

    static float y(Accent bulb, BodyFrame body) { return Easing.mix(body.hungY(X, Y), Y, free(bulb)); }

    /** How far the thoughts have gathered, 0 to 1. */
    static float gathered(Accent bulb) { return bulb.showing() ? Easing.clamp01(bulb.cycle() / Idea.GATHERED) : 0; }

    private static float free(Accent bulb) { return Easing.smooth(gathered(bulb)); }

    /** How bright the bulb shines, 0 to 1: it warms up once the thoughts have gathered, and dims before it fades. */
    private static float glowOf(Accent bulb) {
        float into = bulb.cycle();
        return bulb.visibility() * Easing.smooth((into - Idea.GATHERED) / (WARM_BY - Idea.GATHERED)) * (1 - Easing.smooth((into - DIMS_FROM) / (DARK_BY - DIMS_FROM)));
    }

    /** The bulb's warm light on the roof beside it, laid over the house whose {@code body} the painter has entered. */
    void lightRoof(Painter painter, Accent bulb, BodyFrame body) {
        float glow = bulb.showing() ? glowOf(bulb) : 0;
        if (glow < 0.01f) return;
        for (int i = 0; i < fade.length; i++) {
            float left = 1 - FADE_SHARES[i];
            fade[i] = Colors.fade(CasitaStyle.BULB_GLOW, ON_THE_ROOF * glow * left * left);
        }
        painter.fillOutlineGradient(body.shape().outline(), ROOF_X, ROOF_Y, ROOF_X + INTO_X * ROOF_REACH, ROOF_Y + INTO_Y * ROOF_REACH, fade, FADE_SHARES);
    }

    private static void drawHalo(Painter painter, float glow, float seconds) {
        painter.fillGlow(0, 0, BLOOM * DRAWN, Colors.fade(CasitaStyle.BULB_GLOW, BLOOM_OPACITY * glow));
        // They flash as it lights up, then stay as a shimmer.
        float flash = 1 - Easing.smooth((seconds - 0.35f) / 0.7f), strength = glow * (0.28f + 0.6f * flash);
        for (int i = 0; i < RAYS; i++) {
            int from = i - RAYS / 2;
            float length = (RAY_TO - RAY_FROM) * (from % 2 == 0 ? 1 : 0.76f) * (0.82f + 0.18f * flash) * DRAWN;
            painter.save();
            painter.rotate(-90 + RAY_ANGLE * from + 3 * Easing.wave(seconds, 2.3f));
            painter.translate(RAY_FROM * DRAWN + length / 2, 0);
            painter.scale(length / 2, RAY_WIDTH * length);
            painter.fillGlow(0, 0, 1, Colors.fade(CasitaStyle.BULB_COLOR, strength));
            painter.restore();
        }
        painter.fillGlow(0, 0, HALO * DRAWN, Colors.fade(CasitaStyle.BULB_GLOW, HALO_OPACITY * glow));
    }

    private void drawCap(Painter painter, PropLight light, float seen, float glow) {
        int shine = light.lit(CasitaStyle.BULB_CAP_SHINE), base = light.lit(CasitaStyle.BULB_CAP), dark = light.shade(CasitaStyle.BULB_CAP, 0.55f);
        float half = (light.towardX() < 0 ? -0.4f : 0.4f) * DRAWN;
        painter.fillOutlineGradient(CONTACT, half, 0, Colors.fade(light.shade(CasitaStyle.BULB_CAP, 0.5f), seen), -half, 0, Colors.fade(light.shade(CasitaStyle.BULB_CAP, 0.8f), seen));
        painter.fillOutlineGradient(SCREW, half, 0, Colors.fade(dark, seen), -half, 0, Colors.fade(light.shade(CasitaStyle.BULB_CAP, 0.7f), seen));
        for (int i = 0; i < THREADS.length; i++) {
            // The thread nearest the glass takes the most of its light.
            float warm = 0.45f * glow * (1 - i / (float) THREADS.length);
            metal[0] = Colors.fade(Colors.mix(base, CasitaStyle.BULB_GLOW, warm), seen);
            metal[1] = Colors.fade(Colors.mix(shine, CasitaStyle.BULB_GLOW, warm), seen);
            metal[2] = metal[0];
            metal[3] = Colors.fade(dark, seen);
            metal[4] = Colors.fade(Colors.mix(dark, base, 0.4f), seen);
            painter.save();
            painter.translate(0, THREADS[i] * DRAWN);
            painter.rotate(-3);
            painter.fillOutlineGradient(THREAD, half, 0, -half, 0, metal, METAL_SHARES);
            painter.restore();
        }
    }

    private static void drawGlass(Painter painter, PropLight light, float seen, float glow) {
        float r = DRAWN, x = light.towardX(), y = light.towardY();
        // Cold it is clear, a little blue where the sky shines through; warm it is filled with light.
        painter.fillOutlineGradient(GLASS, x * r, y * r, Colors.fade(light.lit(CasitaStyle.BULB_GLASS), 0.62f * seen),
                -x * r, -y * r, Colors.fade(light.shade(CasitaStyle.BULB_GLASS, 0.18f), 0.62f * seen));
        if (glow > 0) {
            painter.fillOutlineGradient(GLASS, 0, -r, Colors.fade(CasitaStyle.BULB_COLOR, 0.92f * glow), 0, 1.1f * r, Colors.fade(CasitaStyle.BULB_AMBER, 0.92f * glow));
            painter.fillGlow(0, 0, 0.98f * r, Colors.fade(CasitaStyle.BULB_CORE, 0.95f * glow));
        }
        drawFilament(painter, seen, glow);
        painter.save();
        // The window it reflects lies toward the light, always in its upper half.
        if (x < 0) painter.scale(-1, 1);
        painter.fillOutlineGradient(WINDOW, 0.62f * r, -0.5f * r, Colors.fade(CasitaStyle.BULB_CORE, 0.85f * seen), 0.28f * r, -0.22f * r, Colors.fade(CasitaStyle.BULB_CORE, 0.1f * seen));
        painter.restore();
    }

    /** Two wires up from the cap and four coils between them, dark while cold and nearly white while they glow. */
    private static void drawFilament(Painter painter, float seen, float glow) {
        float r = DRAWN;
        int wire = Colors.fade(Colors.mix(CasitaStyle.BULB_WIRE, CasitaStyle.BULB_AMBER, 0.8f * glow), 0.8f * seen);
        int coil = Colors.fade(Colors.mix(CasitaStyle.BULB_WIRE, CasitaStyle.BULB_HOT, glow), seen);
        for (int side = -1; side <= 1; side += 2) painter.strokeLine(side * 0.13f * r, 0.96f * r, side * 0.34f * r, 0.08f * r, 0.045f * r, wire);
        if (glow > 0) {
            painter.save();
            painter.scale(1.5f, 1);
            painter.fillGlow(0, 0, 0.4f * r, Colors.fade(CasitaStyle.BULB_HOT, 0.7f * glow));
            painter.restore();
        }
        for (int i = 0; i < 4; i++) {
            float x = (-0.255f + 0.17f * i) * r;
            painter.strokeArc(x - 0.105f * r, -0.13f * r, x + 0.105f * r, 0.15f * r, 150, 240, 0.055f * r, coil);
        }
    }

    /** The glass: round on top, its sides running down into a neck that ends in the cap. */
    private static Outline glass() {
        int around = 13;
        double step = Math.toRadians(20);
        float out = 1 / (float) Math.cos(step / 2);
        float[] points = new float[2 * (around + 4)];
        for (int i = 0; i < around; i++) {
            // From the lower left over the top to the lower right.
            double angle = Math.toRadians(-90) + (i - around / 2) * step;
            points[2 * i] = out * (float) Math.cos(angle);
            points[2 * i + 1] = out * (float) Math.sin(angle);
        }
        float[] neck = {0.5f, 0.86f, 0.36f, 1.06f, -0.36f, 1.06f, -0.5f, 0.86f};
        System.arraycopy(neck, 0, points, 2 * around, neck.length);
        return drawn(points, Float.MAX_VALUE);
    }

    /** A piece of a ring between two radii and two angles in degrees, its corners soft. */
    private static Outline curved(float outer, float inner, float from, float to) {
        int along = 4;
        float[] points = new float[4 * along];
        for (int i = 0; i < along; i++) {
            double there = Math.toRadians(from + (to - from) * i / (along - 1)), back = Math.toRadians(to - (to - from) * i / (along - 1));
            points[2 * i] = outer * (float) Math.cos(there);
            points[2 * i + 1] = outer * (float) Math.sin(there);
            points[2 * (along + i)] = inner * (float) Math.cos(back);
            points[2 * (along + i) + 1] = inner * (float) Math.sin(back);
        }
        return drawn(points, 0.07f);
    }

    /** A bar {@code half} wide to either side between two heights, its corners rounded from {@code cut} away. */
    private static Outline bar(float half, float top, float bottom, float cut) {
        return drawn(new float[] {-half, top, half, top, half, bottom, -half, bottom}, cut);
    }

    private static Outline drawn(float[] points, float cut) {
        float[] cuts = new float[points.length / 2];
        Arrays.fill(cuts, cut == Float.MAX_VALUE ? cut : cut * DRAWN);
        for (int i = 0; i < points.length; i++) points[i] *= DRAWN;
        return Outline.roundedPolygon(points, cuts);
    }
}
