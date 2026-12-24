// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import java.util.Arrays;

/**
 * One billow of a cloud: puffs, circles that overlap, melted into one outline on a flat base whose ends curl in softly.
 */
final class CloudLobe {
    /** The outline is made this many times larger than its units: about its size on the screen, as Android 7 smears a path it enlarges. */
    static final float DRAWN = 150;
    /** How far round a puff the outline's points lie apart, in radians. */
    private static final double STEP = Math.toRadians(9);
    /** How far above the base, in units, the sides start to curl into it. */
    private static final float CURL = 0.1f;
    /** Where the blend to the shade starts, from the middle, 0, to the far edge toward the light, 1: up to it the side is fully lit. */
    private static final float LIT_FROM = 0.65f;
    /** The same place as a share of the way from the edge nearest the light to the farthest one. */
    private static final float LIT_UNTIL = (1 - LIT_FROM) / 2;
    /** Where the colors of a gilded blend lie, of that way: at the end of the lit part and at the gold's reach among them. */
    private static final float[] GILDED_SHARES = {0, LIT_UNTIL, 0.35f, 0.55f, Gilding.REACH, 1};
    /** How far toward the light the gleam on the crown sits, in the crown's radii. */
    private static final float GLEAM_ASIDE = 0.2f;

    /** {@link #DRAWN} times as large as its units, its middle at x 0 and its base at y 0. */
    private final Outline outline;
    /** Where its middle lies in the cloud and half its width, in units. */
    final float middle, half;
    /** Its height, in units. */
    final float height;
    /** The crown's middle, seen from the lobe's, and its radius, in units. */
    private final float crownX, crownY, crown;

    /** @param puffs x, y (up is negative, the base at 0) and radius of every puff, in units; the crown first; they overlap in one piece */
    CloudLobe(float... puffs) {
        float[] points = melted(puffs);
        float left = points[0], right = left, top = 0;
        for (int i = 0; i < points.length; i += 2) {
            left = Math.min(left, points[i]);
            right = Math.max(right, points[i]);
            top = Math.min(top, points[i + 1]);
        }
        for (int i = 0; i < puffs.length; i += 3) {
            if (puffs[i] - puffs[i + 2] < left - 0.01f || puffs[i] + puffs[i + 2] > right + 0.01f) throw new IllegalArgumentException("puffs in more than one piece");
        }
        middle = (left + right) / 2;
        half = (right - left) / 2;
        height = -top;
        for (int i = 0; i < points.length; i += 2) {
            points[i] = (points[i] - middle) * DRAWN;
            points[i + 1] *= DRAWN;
        }
        // Each corner cut as far as it goes, so the points melt into one curve.
        outline = Outline.smoothPolygon(points);
        crownX = puffs[0] - middle;
        crownY = puffs[1];
        crown = puffs[2];
    }

    /**
     * Billows along a row of mounds, in one piece: a big one on each mound, a smaller one on either side and one trailing
     * off, to the right and to the left in turn. A mound is its middle, its height and half its width, in units.
     */
    static CloudLobe mounds(float... mounds) {
        float[] puffs = new float[4 * mounds.length];
        for (int m = 0; m < mounds.length; m += 3) {
            float x = mounds[m], top = mounds[m + 1], half = mounds[m + 2], aside = m % 2 == 0 ? half : -half;
            puff(puffs, 4 * m, x, top, 0.6f * half);
            puff(puffs, 4 * m + 3, x - 0.62f * aside, 0.74f * top, 0.42f * half);
            puff(puffs, 4 * m + 6, x + 0.66f * aside, 0.6f * top, 0.36f * half);
            puff(puffs, 4 * m + 9, x + 1.02f * aside, 0.34f * top, 0.3f * half);
        }
        return new CloudLobe(puffs);
    }

    private static void puff(float[] puffs, int at, float x, float top, float radius) {
        puffs[at] = x;
        puffs[at + 1] = radius - top;
        puffs[at + 2] = radius;
    }

    /** Walks round the circles clockwise from the leftmost point and back to it, changing over wherever the way enters another one. */
    private static float[] melted(float[] puffs) {
        int first = 0;
        for (int i = 3; i < puffs.length; i += 3) if (puffs[i] - puffs[i + 2] < puffs[first] - puffs[first + 2]) first = i;
        float[] points = new float[64];
        int size = 0, on = first;
        double angle = Math.PI;
        while (true) {
            double turn = on == first && size > 0 ? ahead(angle, Math.PI) : 2 * Math.PI;
            int next = -1;
            for (int i = 0; i < puffs.length; i += 3) {
                double enters = i == on ? Double.NaN : ahead(angle, entry(puffs, on, i));
                if (enters < turn) {
                    turn = enters;
                    next = i;
                }
            }
            for (double walked = 0; walked < turn; walked += STEP) {
                if (size == points.length) points = Arrays.copyOf(points, 2 * size);
                points[size++] = (float) (puffs[on] + puffs[on + 2] * Math.cos(angle + walked));
                points[size++] = curled((float) (puffs[on + 1] + puffs[on + 2] * Math.sin(angle + walked)));
            }
            if (next < 0) return Arrays.copyOf(points, size);
            double x = puffs[on] + puffs[on + 2] * Math.cos(angle + turn), y = puffs[on + 1] + puffs[on + 2] * Math.sin(angle + turn);
            angle = Math.atan2(y - puffs[next + 1], x - puffs[next]);
            on = next;
        }
    }

    /** The angle at which the way clockwise round puff {@code on} enters {@code other}, or NaN if they do not cross. */
    private static double entry(float[] puffs, int on, int other) {
        double dx = puffs[other] - puffs[on], dy = puffs[other + 1] - puffs[on + 1], apart = Math.hypot(dx, dy), r = puffs[on + 2], far = puffs[other + 2];
        return Math.atan2(dy, dx) - Math.acos((r * r + apart * apart - far * far) / (2 * r * apart));
    }

    /** How far clockwise from {@code from} the angle {@code to} lies: above 0, a full turn at most. */
    private static double ahead(double from, double to) {
        double turn = (to - from) % (2 * Math.PI);
        return turn <= 1e-6 ? turn + 2 * Math.PI : turn;
    }

    private static float curled(float y) { return y < -CURL ? y : -CURL * (float) Math.exp(-(y + CURL) / CURL); }

    /** Fills the lobe, lit from the direction {@code dx}, {@code dy}, a unit vector, blending to its shade on the far side. */
    void fill(Painter painter, float dx, float dy, int lit, int shade) {
        float tall = height / 2, reach = (half * Math.abs(dx) * 0.6f + tall * Math.abs(dy)) * DRAWN;
        fillLit(painter, outline, 0, -tall * DRAWN, reach, dx, dy, lit, shade);
    }

    /** Fills a prop's lobe, lit by {@code light}, a low sun's gold on its lit side. */
    void fill(Painter painter, PropLight light, int lit, int shade) {
        float tall = height / 2;
        fillGilded(painter, outline, 0, -tall * DRAWN, (half * Math.abs(light.towardX()) * 0.6f + tall * Math.abs(light.towardY())) * DRAWN, light, lit, shade);
    }

    /** Fills the lobe from its top, in {@code crown}, down to its base, in {@code foot}. */
    void fillDown(Painter painter, int crown, int foot) { painter.fillOutlineGradient(outline, 0, -height * DRAWN, crown, 0, 0, foot); }

    /** Light gathered on the crown toward {@code dx}, {@code dy}, a unit vector, fading out before its edge. */
    void gleam(Painter painter, float dx, float dy, int argb) {
        gleamPart(painter, crownX * DRAWN, crownY * DRAWN, crown * DRAWN, dx, dy, argb);
    }

    /**
     * Fills any {@code part}, such as a prop's, as a lobe is lit: round {@code x}, {@code y}, reaching {@code halfX} to
     * either side and {@code halfY} above and below, lit from {@code dx}, {@code dy}, a unit vector.
     */
    static void fillPart(Painter painter, Outline part, float x, float y, float halfX, float halfY, float dx, float dy, int lit, int shade) {
        fillLit(painter, part, x, y, halfX * Math.abs(dx) + halfY * Math.abs(dy), dx, dy, lit, shade);
    }

    /** Fills a prop's {@code part} as {@link #fillPart(Painter, Outline, float, float, float, float, float, float, int, int)} does, a low sun's gold on its lit side. */
    static void fillPart(Painter painter, Outline part, float x, float y, float halfX, float halfY, PropLight light, int lit, int shade) {
        fillGilded(painter, part, x, y, halfX * Math.abs(light.towardX()) + halfY * Math.abs(light.towardY()), light, lit, shade);
    }

    /** Fills {@code part} round {@code x}, {@code y}, reaching {@code reach} toward {@code light} and away from it, a low sun's gold on its lit side. */
    static void fillGilded(Painter painter, Outline part, float x, float y, float reach, PropLight light, int lit, int shade) {
        float dx = light.towardX(), dy = light.towardY();
        if (!light.gilds()) {
            fillLit(painter, part, x, y, reach, dx, dy, lit, shade);
            return;
        }
        int[] colors = new int[GILDED_SHARES.length];
        for (int i = 0; i < colors.length; i++) {
            colors[i] = light.gilded(Colors.mix(lit, shade, Easing.clamp01((GILDED_SHARES[i] - LIT_UNTIL) / (1 - LIT_UNTIL))), GILDED_SHARES[i]);
        }
        painter.fillOutlineGradient(part, x + dx * reach, y + dy * reach, x - dx * reach, y - dy * reach, colors, GILDED_SHARES);
    }

    /** Light gathered toward {@code dx}, {@code dy}, a unit vector, on a rounded part {@code radius} round {@code x}, {@code y}, fading out before its edge. */
    static void gleamPart(Painter painter, float x, float y, float radius, float dx, float dy, int argb) {
        float aside = GLEAM_ASIDE * radius;
        painter.fillGlow(x + dx * aside, y + dy * aside, (0.97f - GLEAM_ASIDE) * radius, argb);
    }

    /** Fully lit up to {@link #LIT_FROM} of the way from {@code x}, {@code y} to the edge {@code reach} away toward the light, then to the shade at the far edge. */
    private static void fillLit(Painter painter, Outline part, float x, float y, float reach, float dx, float dy, int lit, int shade) {
        painter.fillOutlineGradient(part, x + dx * LIT_FROM * reach, y + dy * LIT_FROM * reach, lit, x - dx * reach, y - dy * reach, shade);
    }
}
