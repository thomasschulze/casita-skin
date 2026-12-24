// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Accent;
import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Idea;
import java.util.Arrays;

/**
 * The light bulb of an idea, upper right where the thoughts were: soft glass round one filament, in a metal cap, each
 * painted as a cloud's lobe is ({@link CloudLobe#fillPart}), with a soft gleam toward the light. Cold, its glass is
 * white, and it comes in under the thought bubble it grows from, so the sky never shows between them as the bubble clears. Then the filament warms up, the glass fills with yellow, and the bulb swells a tenth past its size and settles,
 * breathes and bobs, shining gently in one soft halo that breathes with it, and lights the roof beside it; at the end it
 * dims before it fades. It hangs in the scene, not on the house, so a hop leaves it where it is. Stateless.
 */
final class IdeaBulb {
    /** The middle of its glass in the scene and the glass's radius, in house widths. */
    static final float X = 0.43f, Y = -0.45f, RADIUS = 0.105f;
    /** The outlines are made this many times larger than the glass's radius: about their size on the screen, as Android 7 smears a path it enlarges. */
    private static final float DRAWN = 50;
    /** The bulb's run in seconds, for its own slow motions; and when it is warm, settled, dimming and dark, as shares of the run. */
    private static final float SECONDS = Idea.BULB_MS / 1000f, WARM_BY = Idea.GATHERED + 0.1f, SETTLED_BY = Idea.GATHERED + 0.16f, DIMS_FROM = 0.75f, DARK_BY = 0.89f;
    /**
     * How much of the gathering is over when the glass starts to show under the clearing bubble, and when it is fully
     * there: before the bubble starts to clear ({@link ThoughtBubbles}), so the sky never shows between them.
     */
    static final float GLASS_FROM = 0.2f, GLASS_BY = 0.6f;
    /**
     * How large the glass is under the large bubble at first, against the bubble: small enough that neither its edge nor
     * its neck shows past the bubble as it bobs. It catches up as the two swell.
     */
    private static final float UNDER = 0.5f;
    private static final float OVERSHOOT = 0.1f, BREATH = 0.012f, BOB = 0.012f;
    /** How far the halo reaches, in the glass's radii, how strong it is, and how far it swells and shrinks as it breathes. */
    private static final float HALO = 1.8f, HALO_OPACITY = 0.65f, HALO_BREATH = 0.06f;
    /** How long a breath of the bulb and its halo takes, in seconds. */
    private static final float BREATH_SECONDS = 1.3f;
    /** How strong the gleam is on cold glass, and how much stronger lit. */
    private static final float GLEAM = 0.5f, GLEAM_LIT = 0.3f;
    /** How strong the warm light on the roof is, and how far it reaches into the house, in house widths. */
    private static final float ON_THE_ROOF = 0.4f, ROOF_REACH = 0.36f;
    /** Where on the resting roof the light falls first, and the way it goes on from there. */
    private static final float ROOF_X = 0.27f, ROOF_Y = -0.25f, INTO_X = -0.74f, INTO_Y = 0.67f;

    private static final Outline GLASS = glass();
    /** The cap, and the contact at its end. */
    private static final Outline CAP = bar(0.35f, 0.94f, 1.5f, 0.05f), CONTACT = bar(0.17f, 1.44f, 1.62f, 0.07f);

    /** Where the light on the roof fades, close enough to a smooth curve that no line shows. */
    private static final float[] FADE_SHARES = {0, 0.15f, 0.3f, 0.45f, 0.6f, 0.75f, 0.88f, 1};
    private final int[] fade = new int[FADE_SHARES.length];

    /** Draws the bulb into the scene around the house whose body is {@code body}. */
    void draw(Painter painter, Accent bulb, BodyFrame body, PropLight light) {
        if (!bulb.showing()) return;
        float into = bulb.cycle(), glow = glowOf(bulb);
        float gathered = into / Idea.GATHERED, seen = bulb.visibility() * Easing.smooth((gathered - GLASS_FROM) / (GLASS_BY - GLASS_FROM));
        if (seen <= 0) return;
        float lit = Math.max(0, into - Idea.GATHERED), seconds = lit * SECONDS, settled = Easing.smooth(lit / (SETTLED_BY - Idea.GATHERED));
        float wave = settled * Easing.wave(seconds, BREATH_SECONDS), pop = OVERSHOOT * Easing.bump(lit / (SETTLED_BY - Idea.GATHERED));
        // It bobs up only, as the roof comes near below it when the house hops.
        float up = BOB * settled * (0.5f - 0.5f * (float) Math.cos(2 * Math.PI * seconds / 1.7f));
        painter.save();
        body.enterScene(painter);
        painter.translate(x(bulb, body), y(bulb, body) - up);
        // While the thoughts gather, the glass swells behind the large bubble, so it never shows round the bubble's edge, and
        // is as large as the bubble once that starts to clear.
        float under = Easing.mix(UNDER, 1, ThoughtBubbles.settled(gathered));
        float grow = under * Easing.mix(ThoughtBubbles.LARGE_RADIUS / RADIUS, 1, free(bulb)), size = RADIUS / DRAWN * grow * (1 + pop + BREATH * wave);
        painter.scale(size, size);
        if (glow > 0) painter.fillGlow(0, 0, HALO * (1 + HALO_BREATH * wave) * DRAWN, Colors.fade(CasitaStyle.BULB_GLOW, HALO_OPACITY * glow));
        drawCap(painter, light, bulb.visibility() * Easing.smooth((gathered - ThoughtBubbles.CLEARS_FROM) / (1 - ThoughtBubbles.CLEARS_FROM)));
        drawGlass(painter, light, seen, glow);
        painter.restore();
    }

    /**
     * Where the middle of the glass is in the scene: while the thoughts gather it is where the large bubble is, which
     * leaves the bend of the house for {@link #X}, {@link #Y}; from then on it stays there.
     */
    static float x(Accent bulb, BodyFrame body) { return Easing.mix(body.hungX(X, Y), X, free(bulb)); }

    static float y(Accent bulb, BodyFrame body) { return Easing.mix(body.hungY(X, Y), Y, free(bulb)); }

    private static float free(Accent bulb) { return Easing.smooth(Idea.gathered(bulb)); }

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

    private static void drawCap(Painter painter, PropLight light, float seen) {
        float r = DRAWN;
        // The dark contact takes no gold.
        CloudLobe.fillPart(painter, CAP, 0, 1.22f * r, 0.35f * r, 0.3f * r, light, Colors.fade(light.lit(CasitaStyle.BULB_CAP), seen), Colors.fade(light.shade(CasitaStyle.BULB_CAP), seen));
        CloudLobe.fillPart(painter, CONTACT, 0, 1.53f * r, 0.17f * r, 0.1f * r, light.towardX(), light.towardY(),
                Colors.fade(light.shade(CasitaStyle.BULB_CAP, 0.5f), seen), Colors.fade(light.shade(CasitaStyle.BULB_CAP, 0.8f), seen));
    }

    /** The glass, white while cold with warm glass laid over it as it lights, one filament arc in it and a gleam on it. */
    private static void drawGlass(Painter painter, PropLight light, float seen, float glow) {
        float r = DRAWN, x = light.towardX(), y = light.towardY();
        CloudLobe.fillPart(painter, GLASS, 0, 0, r, r, x, y, Colors.fade(CasitaStyle.BULB_WHITE, seen), Colors.fade(CasitaStyle.BULB_GLASS, seen));
        // Laid over the white rather than mixed into it, so a warming bulb meets the same two blends each frame.
        if (glow > 0) CloudLobe.fillPart(painter, GLASS, 0, 0, r, r, x, y, Colors.fade(CasitaStyle.BULB_COLOR, 0.92f * glow), Colors.fade(CasitaStyle.BULB_AMBER, 0.92f * glow));
        painter.strokeArc(-0.3f * r, -0.2f * r, 0.3f * r, 0.5f * r, 200, 140, 0.06f * r, Colors.fade(Colors.mix(CasitaStyle.BULB_WIRE, CasitaStyle.BULB_HOT, glow), seen));
        CloudLobe.gleamPart(painter, 0, 0, r, x, y, Colors.fade(CasitaStyle.BULB_CORE, (GLEAM + GLEAM_LIT * glow) * seen));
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
        for (int i = 0; i < points.length; i++) points[i] *= DRAWN;
        return Outline.smoothPolygon(points);
    }

    /** A bar {@code half} wide to either side between two heights, its corners rounded from {@code cut} away. */
    private static Outline bar(float half, float top, float bottom, float cut) {
        return drawn(new float[] {-half, top, half, top, half, bottom, -half, bottom}, cut);
    }

    private static Outline drawn(float[] points, float cut) {
        float[] cuts = new float[points.length / 2];
        Arrays.fill(cuts, cut);
        return Outline.scaled(points, cuts, DRAWN);
    }
}
