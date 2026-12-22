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
 * nose, which hides the mouth. Its parts are smooth shapes sampled into the cells of a {@link DisguiseSprite}, which
 * shades and draws them as pixel art. It grows from the nose's upper middle and rides the body's bend. Reused from frame
 * to frame on the main thread.
 */
final class DisguiseRenderer {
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
    /** How thick the rim is round each lens: more than a cell of the sprite, so it never breaks up once grown. */
    private static final float RIM = 1.6f * DisguiseSprite.CELL;
    /** How large the glints are on the lenses, up in their sky, and on the nose's tip: about a cell, so each is a few cells. */
    private static final float LENS_GLINT = 0.9f * DisguiseSprite.CELL, NOSE_GLINT = DisguiseSprite.CELL;
    /** How far the corner of a strand's tip is rounded, in house widths. */
    private static final float TIP_CUT = 0.004f;
    /** From this size on the moustache covers the mouth, which is not drawn. */
    private static final float HIDES_THE_MOUTH_FROM = 0.6f;

    private static final Outline[] LENSES = {Outline.smoothPolygon(lens(-1, 0)), Outline.smoothPolygon(lens(1, 0))};
    private static final Outline[] RIMS = {Outline.smoothPolygon(lens(-1, RIM)), Outline.smoothPolygon(lens(1, RIM))};
    /** The bridge between the rims, its corners rounded and its long edges bowed up. */
    private static final Outline BRIDGE = Outline.roundedPolygon(new float[] {-0.13f, -0.078f, 0.13f, -0.078f, 0.13f, -0.038f, -0.13f, -0.038f},
            new float[] {0.014f, 0.014f, 0.014f, 0.014f}, new float[] {0, 0.03f, 0, -0.03f});
    private static final float TEMPLE_FROM = EYE_X + LENS_HALF + RIM - 0.02f, TEMPLE_TO = EYE_X + LENS_HALF + RIM + 0.055f;
    private static final Outline[] TEMPLES = pair(temple());
    private static final Outline[] BROWS = pair(brow());
    /** The nose's long column, from the bridge down to its rounded tip, widening as it goes. */
    private static final Outline NOSE = Corners.allSoft(0.034f, -0.02f, 0.038f, 0.05f, 0.046f, 0.12f, 0.056f, 0.19f, 0.064f, 0.25f,
            0.064f, 0.295f, 0.05f, 0.322f, 0.024f, 0.336f).symmetric().outline();
    /** The nose's wings either side of its lower half, each a drop pointing up toward the bridge. */
    private static final Outline[] WINGS = pair(Corners.allSoft(0.035f, 0.13f, 0.07f, 0.17f, 0.11f, 0.22f, 0.132f, 0.27f, 0.122f, 0.31f, 0.088f,
            0.332f, 0.052f, 0.324f, 0.03f, 0.29f, 0.024f, 0.2f));
    private static final Outline MOUSTACHE = moustache().outline();

    private final DisguiseSprite sprite = new DisguiseSprite();

    /** Whether {@code disguise} hides the eyes: its lenses do as soon as it shows, while they grow, shrink or a flinch opens the eyes wide. */
    static boolean hidesTheEyes(Disguise disguise) { return disguise.showing(); }

    /** Whether {@code disguise} has grown far enough over the mouth to hide it. */
    static boolean hidesTheMouth(Disguise disguise) { return disguise.size() >= HIDES_THE_MOUTH_FROM; }

    /** Draws {@code pose}'s disguise on the body {@code frame}, which the painter has entered, in the scene's {@code light}. */
    void draw(Painter painter, Pose pose, BodyFrame frame, PropLight light) {
        Disguise disguise = pose.disguise();
        if (!disguise.showing()) return;
        // The lean turns the light in steps, so the tones hold still while the house sways or wobbles, as on the pixel sprite.
        PropLight on = light.onTurned(PixelSprite.LIGHT_STEP * Math.round(pose.tilt() / PixelSprite.LIGHT_STEP));
        if (pose.drawnScaleX() < 0) on = on.onMirrored();
        float size = disguise.size();
        PixelGrid grid = sprite.start();

        enter(grid, frame, BROWS_Y - BROW_RISE * disguise.browLift(), size);
        part(grid, BROWS[0], DisguiseSprite.BROW_LEFT);
        part(grid, BROWS[1], DisguiseSprite.BROW_RIGHT);
        leave(grid, frame);

        enter(grid, frame, MOUSTACHE_Y, size);
        part(grid, MOUSTACHE, DisguiseSprite.MOUSTACHE);
        leave(grid, frame);

        enter(grid, frame, NOSE_Y, size);
        part(grid, WINGS[0], DisguiseSprite.WING_LEFT);
        part(grid, WINGS[1], DisguiseSprite.WING_RIGHT);
        part(grid, NOSE, DisguiseSprite.NOSE);
        glint(grid, 0.016f, 0.282f, NOSE_GLINT, DisguiseSprite.NOSE_GLINT);
        leave(grid, frame);

        enter(grid, frame, GLASSES_Y, size);
        for (Outline rim : RIMS) part(grid, rim, DisguiseSprite.FRAME);
        for (Outline temple : TEMPLES) part(grid, temple, DisguiseSprite.FRAME);
        part(grid, BRIDGE, DisguiseSprite.FRAME);
        part(grid, LENSES[0], DisguiseSprite.LENS_LEFT);
        part(grid, LENSES[1], DisguiseSprite.LENS_RIGHT);
        for (int side = -1; side <= 1; side += 2) glint(grid, side * EYE_X - 0.045f, -0.045f, LENS_GLINT, DisguiseSprite.LENS_GLINT);
        leave(grid, frame);

        sprite.paint(painter, on);
    }

    /** The sprite as last drawn, for the tests. */
    DisguiseSprite sprite() { return sprite; }

    /**
     * Moves the grid to the body's point on the upright axis at {@code y}, riding the bend there, grown {@code size}
     * from {@link #GROWS_FROM_Y}, so that it samples in house widths round that point.
     */
    private static void enter(Painter grid, BodyFrame frame, float y, float size) {
        float at = GROWS_FROM_Y + (y - GROWS_FROM_Y) * size;
        frame.enterAt(grid, 0, at);
        grid.save();
        grid.translate(0, at);
        grid.scale(size, size);
    }

    private static void leave(Painter grid, BodyFrame frame) {
        grid.restore();
        frame.leaveAt(grid);
    }

    /** Samples the part {@code number}, {@code outline}, into the grid. */
    private static void part(Painter grid, Outline outline, int number) { grid.fillOutline(outline, DisguiseSprite.sampled(number)); }

    /** Samples a glint {@code radius} round {@code x}, {@code y}, in house widths, into the grid as the part {@code number}. */
    private static void glint(Painter grid, float x, float y, float radius, int number) {
        grid.fillCircle(x, y, radius, DisguiseSprite.sampled(number));
    }

    /**
     * A lens on the {@code side} given, -1 left, grown by {@code grow} all round, round the eye's middle: wider than tall,
     * boxy, its top flatter than its rounded bottom and rising toward the temple. Clockwise, in house widths.
     */
    private static float[] lens(int side, float grow) {
        int count = 20;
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

    /** The right temple, from the rim out toward the wall, a little lower at its end. Clockwise, in house widths. */
    private static Corners temple() {
        float cut = 0.012f, drop = 0.008f;
        return new Corners().corner(TEMPLE_FROM, -0.066f, cut).corner(TEMPLE_TO, -0.066f + drop, cut).corner(TEMPLE_TO, -0.034f + drop, cut)
                .corner(TEMPLE_FROM, -0.034f, cut);
    }

    /** The left and the right of a pair of parts, the left one {@code right} mirrored. */
    private static Outline[] pair(Corners right) { return new Outline[] {right.mirrored().outline(), right.outline()}; }

    /**
     * The right eyebrow, round its middle over the eye: a gently arched lower edge, and a row of spiky strands along the
     * top that fan out, the inner ones leaning in and the outer ones out, tallest near the inner end. Its outer end
     * droops along the roof's slope, as a brow's does. Clockwise, in house widths.
     */
    private static Corners brow() {
        int strands = 5;
        Corners brow = new Corners().soft(EYE_X - 0.125f, 0.02f);
        for (int k = 0; k < strands; k++) {
            float x = EYE_X - 0.115f + 0.047f * k, tall = (float) Math.sin(Math.PI * (k + 1.5f) / (strands + 2));
            brow.soft(x, -0.008f).sharp(x + 0.02f + 0.06f * (k / (strands - 1f) - 0.5f), -0.05f - 0.035f * tall);
        }
        brow.soft(EYE_X + 0.12f, 0).soft(EYE_X + 0.11f, 0.026f).soft(EYE_X + 0.04f, 0.032f).soft(EYE_X - 0.05f, 0.032f).soft(EYE_X - 0.1f, 0.03f);
        return brow.drooped();
    }

    /**
     * The moustache round the middle under the nose: an arched top tucked under the nose's tip, ends that sweep down and
     * out, and spiky strands hanging from its lower edge, leaning out. Clockwise, in house widths, from its top middle.
     */
    private static Corners moustache() {
        int strands = 5;
        Corners right = new Corners().soft(0, -0.03f).soft(0.05f, -0.042f).soft(0.11f, -0.034f).soft(0.16f, -0.012f).soft(0.205f, 0.02f)
                .sharp(0.25f, 0.088f);
        for (int k = 0; k < strands; k++) {
            float x = 0.21f - 0.045f * k;
            right.soft(x - 0.004f, 0.044f).sharp(x - 0.018f + 0.02f * (1 - k / (float) strands), 0.12f - 0.006f * k);
        }
        // It ends between two strands, just off the middle, so the two halves meet in a notch.
        return right.soft(0.008f, 0.044f).symmetric();
    }

    /** The corners of an outline in house widths, each rounded as far as its edges allow or, at a strand's tip, sharply. */
    private static final class Corners {
        private float[] points = new float[64], cuts = new float[32];
        private int count;

        /** Corners at the x, y pairs {@code points}, each rounded as far as its edges allow. */
        static Corners allSoft(float... points) {
            Corners corners = new Corners();
            for (int i = 0; i < points.length; i += 2) corners.soft(points[i], points[i + 1]);
            return corners;
        }

        Corners soft(float x, float y) { return corner(x, y, Float.MAX_VALUE); }
        Corners sharp(float x, float y) { return corner(x, y, TIP_CUT); }

        Corners corner(float x, float y, float cut) {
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
            for (int i = count - 1; i >= 0; i--) mirror.corner(-points[2 * i], points[2 * i + 1], cuts[i]);
            return mirror;
        }

        /**
         * These corners, the right half of a shape from its top middle round to its bottom, made whole: the left half is
         * the right one mirrored and walked back up, so the whole runs clockwise. The top middle corner is not doubled
         * if it lies on x 0; the bottom middle one lies on x 0 only if the right half ends there.
         */
        Corners symmetric() {
            for (int i = count - 1, first = points[0] == 0 ? 1 : 0; i >= first; i--) corner(-points[2 * i], points[2 * i + 1], cuts[i]);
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

        Outline outline() { return Outline.roundedPolygon(Arrays.copyOf(points, 2 * count), Arrays.copyOf(cuts, count)); }
    }
}
