// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import static io.github.thomasschulze.casita.render.CasitaGeometry.EYE_X;
import static io.github.thomasschulze.casita.render.CasitaGeometry.EYE_Y;

import io.github.thomasschulze.casita.animation.Disguise;
import io.github.thomasschulze.casita.animation.Pose;
import java.util.Arrays;

/**
 * The novelty disguise on the house's face: big black glasses whose lenses mirror a landscape and hide the eyes, a long
 * nose hanging from their bridge with its wings behind its tip, spiky eyebrows over them and a spiky moustache under the
 * nose, which hides the mouth. The frames, the hair and the wings are painted as a cloud's lobe is ({@link
 * CloudLobe#fillPart}), the nose shaded across as the legs are, lit down its ridge, and the lenses and the nose's tip
 * gleam toward the light. It grows from the nose's upper middle and rides the body's bend. Not thread-safe: it keeps its
 * blends' colors for the next frame.
 */
final class DisguiseRenderer {
    /** The outlines are made this many times larger than house widths: about their size on the screen, as Android 7 smears a path it enlarges. */
    private static final float DRAWN = 400;
    /** The point the disguise grows from, the nose's upper middle, in body lengths. */
    private static final float GROWS_FROM_Y = 0.1f;
    /** Where the glasses, the eyebrows, the nose's root and the moustache sit on the resting body. */
    private static final float GLASSES_Y = EYE_Y, BROWS_Y = -0.072f, NOSE_Y = 0, MOUSTACHE_Y = 0.33f;
    /** How far the eyebrows rise when raised all the way, in house widths. */
    private static final float BROW_RISE = 0.055f;
    /** How far each eyebrow's outer end droops, in house widths. */
    private static final float BROW_DROOP = 0.05f;
    /** Each lens's half width, and how far it reaches above and below the eye's middle; how far its top rises toward the temple. */
    private static final float LENS_HALF = 0.108f, LENS_TOP = 0.084f, LENS_BOTTOM = 0.092f, LENS_RISE = 0.016f;
    /** How thick the rim is round each lens. */
    private static final float RIM = 0.022f;
    /** How large the gleams are on the lenses, up in their sky, and on the nose's tip, in house widths. */
    private static final float LENS_GLEAM = 0.045f, NOSE_GLEAM = 0.08f;
    /** How strong the gleams are. */
    private static final float LENS_GLEAM_OPACITY = 0.55f, NOSE_GLEAM_OPACITY = 0.5f;
    /** How deep the hair's and the frame's shade is, as {@link PropLight#shade(int, float)} takes it. */
    private static final float HAIR_SHADE = 0.5f;
    /** How deep the shade is on the nose's wings, behind its tip. */
    private static final float WINGS_SHADE = 0.45f;
    /** How far the corner of a strand's tip is rounded, in house widths. */
    private static final float TIP_CUT = 0.004f;
    /** From this size on the moustache covers the mouth, which is not drawn. */
    private static final float HIDES_THE_MOUTH_FROM = 0.6f;
    /** Where down the lens its colors change: the sky darker above, paling to the horizon, a bright band, then the ground. */
    private static final float[] LENS_SHARES = {0, 0.42f, 0.5f, 0.58f, 1};
    /** Where across the nose its shade gives way to its lit ridge, toward the light, and to the lighter shade beyond. */
    private static final float[] ACROSS_SHARES = {0, 0.62f, 1};

    private static final Outline[] LENSES = {drawnSmooth(lens(-1, 0)), drawnSmooth(lens(1, 0))};
    private static final Outline[] RIMS = {drawnSmooth(lens(-1, RIM)), drawnSmooth(lens(1, RIM))};
    private static final Outline BRIDGE = drawn(new float[] {-0.13f, -0.068f, 0.13f, -0.068f, 0.13f, -0.038f, -0.13f, -0.038f}, 0.014f,
            new float[] {0, 0.03f, 0, -0.03f});
    private static final float TEMPLE_FROM = EYE_X + LENS_HALF + RIM - 0.02f, TEMPLE_TO = EYE_X + LENS_HALF + RIM + 0.055f;
    private static final Outline[] TEMPLES = {temple(-1), temple(1)};
    private static final Outline[] BROWS = {brow().mirrored().outline(), brow().outline()};
    /** The nose's long column, from the bridge down to its rounded tip, widening as it goes. */
    private static final float NOSE_HALF = 0.064f, NOSE_MIDDLE_Y = 0.158f;
    private static final Outline NOSE = drawnSmooth(symmetric(0.034f, -0.02f, 0.038f, 0.05f, 0.046f, 0.12f, 0.056f, 0.19f, 0.064f, 0.25f,
            0.064f, 0.295f, 0.05f, 0.322f, 0.024f, 0.336f));
    /** The nose's wings either side of its lower half, each a drop pointing up toward the bridge. */
    private static final float[] WING = {0.035f, 0.13f, 0.07f, 0.17f, 0.11f, 0.22f, 0.132f, 0.27f, 0.122f, 0.31f, 0.088f, 0.332f, 0.052f, 0.324f,
        0.03f, 0.29f, 0.024f, 0.2f};
    private static final Outline[] WINGS = {drawnSmooth(mirrored(WING)), drawnSmooth(WING)};
    private static final Outline MOUSTACHE = moustache().outline();

    private final int[] lensColors = new int[LENS_SHARES.length], noseColors = new int[ACROSS_SHARES.length];

    /** Whether {@code disguise} has grown far enough over the mouth to hide it. */
    static boolean hidesTheMouth(Disguise disguise) { return disguise.size() >= HIDES_THE_MOUTH_FROM; }

    /** Draws {@code pose}'s disguise on the body {@code frame}, which the painter has entered, in the scene's {@code light}. */
    void draw(Painter painter, Pose pose, BodyFrame frame, PropLight light) {
        Disguise disguise = pose.disguise();
        if (!disguise.showing()) return;
        PropLight on = light.onTurned(pose.tilt());
        if (pose.drawnScaleX() < 0) on = on.onMirrored();
        float size = disguise.size();
        int hair = on.lit(CasitaStyle.DISGUISE_HAIR), hairShade = on.shade(CasitaStyle.DISGUISE_HAIR, HAIR_SHADE);

        enter(painter, frame, BROWS_Y - BROW_RISE * disguise.browLift(), size);
        for (int side = -1; side <= 1; side += 2) part(painter, BROWS[(side + 1) / 2], side * EYE_X, -0.01f, 0.12f, 0.04f, on, hair, hairShade);
        leave(painter, frame);

        enter(painter, frame, MOUSTACHE_Y, size);
        part(painter, MOUSTACHE, 0, 0.03f, 0.25f, 0.07f, on, hair, hairShade);
        leave(painter, frame);

        enter(painter, frame, NOSE_Y, size);
        int wing = on.lit(CasitaStyle.DISGUISE_NOSE_WING), wingShade = on.shade(CasitaStyle.DISGUISE_NOSE_WING, WINGS_SHADE);
        for (int side = -1; side <= 1; side += 2) part(painter, WINGS[(side + 1) / 2], side * 0.08f, 0.23f, 0.055f, 0.1f, on, wing, wingShade);
        across(painter, NOSE, NOSE_HALF, on, on.lit(CasitaStyle.DISGUISE_NOSE), on.shade(CasitaStyle.DISGUISE_NOSE));
        gleam(painter, 0, 0.285f, NOSE_GLEAM, on, NOSE_GLEAM_OPACITY);
        leave(painter, frame);

        enter(painter, frame, GLASSES_Y, size);
        int black = on.lit(CasitaStyle.DISGUISE_FRAME), blackShade = on.shade(CasitaStyle.DISGUISE_FRAME_SHADE);
        float lensY = (LENS_BOTTOM - LENS_TOP) / 2, lensHalfY = (LENS_TOP + LENS_BOTTOM) / 2;
        for (int side = -1; side <= 1; side += 2) {
            int i = (side + 1) / 2;
            part(painter, TEMPLES[i], side * (TEMPLE_FROM + TEMPLE_TO) / 2, -0.05f, (TEMPLE_TO - TEMPLE_FROM) / 2, 0.016f, on, black, blackShade);
            part(painter, RIMS[i], side * EYE_X, lensY, LENS_HALF + RIM, lensHalfY + RIM, on, black, blackShade);
        }
        part(painter, BRIDGE, 0, -0.053f, 0.13f, 0.015f, on, black, blackShade);
        for (int side = -1; side <= 1; side += 2) {
            mirrorLandscape(painter, LENSES[(side + 1) / 2], side * EYE_X, -LENS_TOP - LENS_RISE, LENS_BOTTOM, on);
            gleam(painter, side * EYE_X - 0.02f, -0.042f, LENS_GLEAM, on, LENS_GLEAM_OPACITY);
        }
        leave(painter, frame);
    }

    /**
     * Moves the painter to the body's point on the upright axis at {@code y}, riding the bend there, grown {@code size}
     * from {@link #GROWS_FROM_Y}, so that it draws in house widths times {@link #DRAWN} round that point.
     */
    private static void enter(Painter painter, BodyFrame frame, float y, float size) {
        float at = GROWS_FROM_Y + (y - GROWS_FROM_Y) * size;
        frame.enterAt(painter, 0, at);
        painter.save();
        painter.translate(0, at);
        painter.scale(size / DRAWN, size / DRAWN);
    }

    private static void leave(Painter painter, BodyFrame frame) {
        painter.restore();
        frame.leaveAt(painter);
    }

    /** Fills {@code outline} round {@code x}, {@code y}, reaching {@code halfX} and {@code halfY}, in house widths, lit from the light's side. */
    private static void part(Painter painter, Outline outline, float x, float y, float halfX, float halfY, PropLight light, int lit, int shade) {
        CloudLobe.fillPart(painter, outline, x * DRAWN, y * DRAWN, halfX * DRAWN, halfY * DRAWN, light.towardX(), light.towardY(), lit, shade);
    }

    /** Fills the nose's {@code outline}, {@code half} wide to either side, shaded across, lit down its ridge toward the light. */
    private void across(Painter painter, Outline outline, float half, PropLight light, int lit, int shade) {
        float toward = light.towardX() < 0 ? -1 : 1;
        noseColors[0] = shade;
        noseColors[1] = lit;
        noseColors[2] = Colors.mix(lit, shade, 0.5f);
        painter.fillOutlineGradient(outline, -toward * half * DRAWN, NOSE_MIDDLE_Y * DRAWN, toward * half * DRAWN, NOSE_MIDDLE_Y * DRAWN, noseColors, ACROSS_SHARES);
    }

    /** Fills a lens from {@code top} to {@code bottom} round {@code x} with the landscape it mirrors: sky, horizon and ground. */
    private void mirrorLandscape(Painter painter, Outline lens, float x, float top, float bottom, PropLight light) {
        lensColors[0] = light.lit(CasitaStyle.DISGUISE_LENS);
        lensColors[1] = light.lit(CasitaStyle.DISGUISE_LENS_PALE);
        lensColors[2] = light.lit(CasitaStyle.DISGUISE_LENS_HORIZON);
        lensColors[3] = light.lit(CasitaStyle.DISGUISE_LENS_GROUND);
        lensColors[4] = light.lit(CasitaStyle.DISGUISE_LENS_GROUND_DEEP);
        painter.fillOutlineGradient(lens, x * DRAWN, top * DRAWN, x * DRAWN, bottom * DRAWN, lensColors, LENS_SHARES);
    }

    private static void gleam(Painter painter, float x, float y, float radius, PropLight light, float opacity) {
        CloudLobe.gleamPart(painter, x * DRAWN, y * DRAWN, radius * DRAWN, light.towardX(), light.towardY(), Colors.fade(CasitaStyle.BULB_CORE, opacity));
    }

    /**
     * A lens on the {@code side} given, -1 left, grown by {@code grow} all round, round the eye's middle: wider than tall,
     * boxy, its top flatter than its rounded bottom and rising toward the temple. Clockwise, in house widths.
     */
    private static float[] lens(int side, float grow) {
        int count = 40;
        float half = LENS_HALF + grow, top = LENS_TOP + grow, bottom = LENS_BOTTOM + grow;
        float[] points = new float[2 * count];
        for (int i = 0; i < count; i++) {
            double around = 2 * Math.PI * i / count;
            float cos = (float) Math.cos(around), sin = (float) Math.sin(around);
            float x = half * Math.signum(cos) * (float) Math.pow(Math.abs(cos), 0.7);
            float y;
            if (sin < 0) {
                float up = (float) Math.pow(-sin, 0.55);
                y = -(top + LENS_RISE * (side * x / half + 1) / 2) * up;
            } else {
                y = bottom * (float) Math.pow(sin, 0.9);
            }
            points[2 * i] = side * EYE_X + x;
            points[2 * i + 1] = y;
        }
        return points;
    }

    /** A temple on the {@code side} given, from the rim out toward the wall, a little lower at its end. */
    private static Outline temple(int side) {
        float near = side * TEMPLE_FROM, far = side * TEMPLE_TO, left = Math.min(near, far), right = Math.max(near, far);
        float leftDrop = left == far ? 0.008f : 0, rightDrop = right == far ? 0.008f : 0;
        return drawn(new float[] {left, -0.066f + leftDrop, right, -0.066f + rightDrop, right, -0.034f + rightDrop, left, -0.034f + leftDrop}, 0.012f,
                new float[4]);
    }

    /**
     * The right eyebrow, round its middle over the eye: a gently arched lower edge, and a row of spiky strands along the
     * top that fan out, the inner ones leaning in and the outer ones out, tallest near the inner end. Its outer end
     * droops along the roof's slope, as a brow's does. Clockwise, in house widths.
     */
    private static Corners brow() {
        int strands = 8;
        Corners brow = new Corners().soft(EYE_X - 0.125f, 0.02f);
        for (int k = 0; k < strands; k++) {
            float x = EYE_X - 0.115f + 0.029f * k, tall = (float) Math.sin(Math.PI * (k + 2) / (strands + 3));
            brow.soft(x, -0.01f - 0.004f * tall).sharp(x + 0.008f + 0.05f * (k / (strands - 1f) - 0.5f), -0.046f - 0.032f * tall);
        }
        brow.soft(EYE_X + 0.12f, 0).soft(EYE_X + 0.11f, 0.026f).soft(EYE_X + 0.04f, 0.032f).soft(EYE_X - 0.05f, 0.032f).soft(EYE_X - 0.1f, 0.03f);
        return brow.drooped();
    }

    /**
     * The moustache round the middle under the nose: an arched top tucked under the nose's tip, ends that sweep down and
     * out, and spiky strands hanging from its lower edge, leaning out. Clockwise, in house widths, from its top middle.
     */
    private static Corners moustache() {
        int strands = 7;
        Corners right = new Corners().soft(0, -0.03f).soft(0.05f, -0.042f).soft(0.11f, -0.034f).soft(0.16f, -0.012f).soft(0.205f, 0.02f)
                .sharp(0.25f, 0.088f);
        for (int k = 0; k < strands; k++) {
            float x = 0.214f - 0.031f * k;
            right.soft(x - 0.006f, 0.042f).sharp(x - 0.006f + 0.016f * (1 - k / (float) strands), 0.112f - 0.004f * k);
        }
        // It ends between two strands, just off the middle, so the two halves meet in a notch.
        return right.soft(0.008f, 0.044f).symmetric();
    }

    /** The corners of an outline in house widths, each rounded as far as its edges allow or, at a strand's tip, sharply. */
    private static final class Corners {
        private float[] points = new float[64], cuts = new float[32];
        private int count;

        Corners soft(float x, float y) { return add(x, y, Float.MAX_VALUE); }
        Corners sharp(float x, float y) { return add(x, y, TIP_CUT * DRAWN); }

        private Corners add(float x, float y, float cut) {
            if (count == cuts.length) {
                points = Arrays.copyOf(points, 4 * count);
                cuts = Arrays.copyOf(cuts, 2 * count);
            }
            points[2 * count] = x;
            points[2 * count + 1] = y;
            cuts[count++] = cut;
            return this;
        }

        /** The same corners mirrored left to right and walked the other way, so the outline stays clockwise. */
        Corners mirrored() {
            Corners mirror = new Corners();
            for (int i = count - 1; i >= 0; i--) mirror.add(-points[2 * i], points[2 * i + 1], cuts[i]);
            return mirror;
        }

        /**
         * These corners, the right half of a shape from its top middle on x 0 round to its bottom, made whole: the left
         * half is the right one mirrored and walked back up, so the whole runs clockwise.
         */
        Corners symmetric() {
            for (int i = count - 1; i >= 1; i--) add(-points[2 * i], points[2 * i + 1], cuts[i]);
            return this;
        }

        /** These corners with those past the middle of an eyebrow lowered toward its outer end, by up to {@link #BROW_DROOP}. */
        Corners drooped() {
            for (int i = 0; i < count; i++) {
                float along = Math.max(0, (points[2 * i] - EYE_X + 0.04f) / 0.17f);
                points[2 * i + 1] += BROW_DROOP * along * along;
            }
            return this;
        }

        /** The outline, made {@link #DRAWN} times as large. */
        Outline outline() {
            float[] scaled = new float[2 * count];
            for (int i = 0; i < scaled.length; i++) scaled[i] = points[i] * DRAWN;
            return Outline.roundedPolygon(scaled, Arrays.copyOf(cuts, count));
        }
    }

    /**
     * The right half of a shape symmetric about x 0, from its top middle round to its bottom, made whole: the left half
     * is the right one mirrored and walked back up, so the whole runs clockwise. The bottom middle point lies on x 0
     * only if the right half ends there.
     */
    private static float[] symmetric(float... right) {
        int half = right.length / 2, first = right[0] == 0 ? 1 : 0;
        float[] points = new float[2 * (2 * half - first)];
        System.arraycopy(right, 0, points, 0, right.length);
        for (int i = half - 1, at = right.length; i >= first; i--, at += 2) {
            points[at] = -right[2 * i];
            points[at + 1] = right[2 * i + 1];
        }
        return points;
    }

    /** {@code points} mirrored left to right and walked the other way, so a clockwise outline stays clockwise. */
    private static float[] mirrored(float[] points) {
        float[] mirror = new float[points.length];
        for (int i = 0, n = points.length / 2; i < n; i++) {
            mirror[2 * i] = -points[2 * (n - 1 - i)];
            mirror[2 * i + 1] = points[2 * (n - 1 - i) + 1];
        }
        return mirror;
    }

    /** One smooth curve through the middles of the polygon's edges, made {@link #DRAWN} times as large. */
    private static Outline drawnSmooth(float[] points) {
        float[] scaled = new float[points.length];
        for (int i = 0; i < points.length; i++) scaled[i] = points[i] * DRAWN;
        return Outline.smoothPolygon(scaled);
    }

    /** A polygon with its corners rounded from {@code cut} away and its edges bowed by {@code bows}, made {@link #DRAWN} times as large. */
    private static Outline drawn(float[] points, float cut, float[] bows) {
        float[] scaled = new float[points.length], cuts = new float[points.length / 2], bowed = new float[bows.length];
        for (int i = 0; i < points.length; i++) scaled[i] = points[i] * DRAWN;
        Arrays.fill(cuts, cut * DRAWN);
        for (int i = 0; i < bows.length; i++) bowed[i] = bows[i] * DRAWN;
        return Outline.roundedPolygon(scaled, cuts, bowed);
    }
}
