// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;

/**
 * Fills the house's body in a {@link HouseLight}: across the whole body its color, already tinted by the light, grows
 * a little lighter toward the light and, away from it, leans toward the fill light's color ({@link LightTint#shadow})
 * and grows a little darker, so it works for any color the house is painted, the sleeping grey too. The blend runs
 * straight across the body along the light's direction in it, from the body's farthest point toward the light to its
 * farthest point away from it, so it leans and squashes with the house. How far it lightens and darkens follows the
 * light's strength: fully by the light of a clear day, less by night and under clouds, never more.
 *
 * <p>A low sun lays a golden sheen over the lit side in the same fill ({@link HouseLight#sheen()}): from the far point
 * toward the light it fades along a wide curve that starts flat (see {@link #sheenFade}), from the light's color through a
 * pale rose, so a blue under it passes through lilac rather than green. A red, orange or
 * yellow house glows in the low sun already and takes little of it ({@link #sheenShare}). Main thread only.
 */
final class Shading {
    /** How far the lit side is mixed toward white, and the far side toward a deep shadow, at the most. */
    static final float DEPTH = 0.08f;
    /** The light's strength that shades fully: that of a clear day. */
    static final float FULL_AT_STRENGTH = HourLight.DAY_STRENGTH;
    /** What the far side is mixed toward: a deep, slightly blue shadow. */
    static final int SHADOW = 0xFF14161B;
    private static final int LIGHT = 0xFFFFFFFF;
    /**
     * How far the sheen reaches across the blend at its full, as a share of the way; a fainter one keeps nearer the light.
     * Its last stretch is so faint that it shows strongly on about a fifth of the house only (see {@link #sheenFade}).
     */
    private static final float SHEEN_REACH = 0.5f;
    /** How much of a full sheen lies over a cool color at the far point toward the light. */
    private static final float SHEEN_OPACITY = 0.8f;
    /** The pale rose the sheen's color turns to where it is faint, at its reach and while it comes and goes. */
    private static final int SHEEN_EDGE = 0xFFFFB4BA;
    /** How much of the sheen a color without any blue or green takes: a red, an orange, a yellow, a grey. */
    private static final float WARM_SHEEN_SHARE = 0.15f;
    /**
     * Into how many pieces the sheen's reach at its full is cut, each a straight blend: fine enough that no corner shows,
     * a fainter, shorter sheen too. The pieces stay where they are, so a sheen that comes and goes changes only colors.
     */
    private static final int SHEEN_PIECES = 12;
    /** Where the blend's colors sit with a sheen, as shares of the way: along the sheen's full reach, then the far end. */
    private static final float[] SHEEN_SHARES = new float[SHEEN_PIECES + 2];
    static {
        for (int i = 0; i <= SHEEN_PIECES; i++) SHEEN_SHARES[i] = SHEEN_REACH * i / SHEEN_PIECES;
        SHEEN_SHARES[SHEEN_PIECES + 1] = 1;
    }
    /** For each whole degree of light direction in the body, where the blend starts and ends: from x, y, to x, y. */
    private static final float[] ENDS = ends(CasitaGeometry.HOUSE_POINTS);
    /** The ends of the blend for the frame being drawn. */
    private final float[] bentEnds = new float[4];
    /** The colors of the blend with a sheen, written anew for each frame. */
    private final int[] sheenColors = new int[SHEEN_PIECES + 2];

    /**
     * Fills the body {@code frame}, already entered (see {@link BodyFrame#enter}), showing {@code body} in the light (see
     * {@link LightTint#lit}) and lit by {@code light}. Squeezed flat, it has no direction to be lit from and is filled
     * plain.
     */
    void fill(Painter painter, BodyFrame frame, int body, HouseLight light) { fill(painter, frame, null, null, body, light); }

    /**
     * Fills the part of the body {@code frame} within {@code points} with the piece of the blend the whole body has there,
     * in {@code color}: a part in the body's own color shows what {@link #fill} shows there. So the light stays where it
     * is while a solid house turns in it. {@code cuts} are its corner cuts.
     */
    void fillPart(Painter painter, BodyFrame frame, float[] points, float[] cuts, int color, HouseLight light) {
        fill(painter, frame, points, cuts, color, light);
    }

    /** Fills the polygon {@code points}, or the whole outline, which a painter keeps, where that is null. */
    private void fill(Painter painter, BodyFrame frame, float[] points, float[] cuts, int color, HouseLight light) {
        Outline whole = frame.shape().outline();
        int degrees = degreesInBody(frame, light);
        if (degrees < 0) {
            if (points == null) painter.fillOutline(whole, color);
            else painter.fillRoundedPolygon(points, cuts, color);
            return;
        }
        float[] ends = ends(frame.shape(), degrees, bentEnds);
        if (light.sheen().strength() <= 0) {
            int near = nearColor(color, light), far = farColor(color, light);
            if (points == null) painter.fillOutlineGradient(whole, ends[0], ends[1], near, ends[2], ends[3], far);
            else painter.fillRoundedPolygonGradient(points, cuts, ends[0], ends[1], near, ends[2], ends[3], far);
            return;
        }
        mixSheen(color, light);
        if (points == null) painter.fillOutlineGradient(whole, ends[0], ends[1], ends[2], ends[3], sheenColors, SHEEN_SHARES);
        else painter.fillRoundedPolygonGradient(points, cuts, ends[0], ends[1], ends[2], ends[3], sheenColors, SHEEN_SHARES);
    }

    /** Mixes {@link #sheenColors}: the blend across {@code body} in {@code light} with its sheen over it. */
    private void mixSheen(int body, HouseLight light) {
        int near = nearColor(body, light), far = farColor(body, light);
        float full = light.sheen().strength(), opacity = SHEEN_OPACITY * sheenShare(body);
        // The sheen withdraws toward the light as it fades, so a faint one is a small one and never a grey veil.
        float reach = SHEEN_REACH * Easing.mix(0.45f, 1, full);
        for (int i = 0; i <= SHEEN_PIECES + 1; i++) {
            float share = SHEEN_SHARES[i], strength = full * sheenFade(Easing.clamp01(share / reach));
            int color = Colors.mix(SHEEN_EDGE, light.sheen().color(), strength * strength);
            sheenColors[i] = Colors.mix(Colors.mix(near, far, share), color, opacity * strength);
        }
    }

    /**
     * How strong the sheen is {@code reached} of the way across its reach, from 1 at the far point toward the light to 0
     * at its end: flat at the far point, then falling along a wide curve that comes in flatter still at its end, without
     * a bend, so the gold rises out of the house's own color with no line where it starts.
     */
    private static float sheenFade(float reached) {
        float left = 1 - reached;
        return left * left * left * (1 + 3 * reached);
    }

    /**
     * How much of the low sun's sheen a house showing {@code body} takes, from {@link #WARM_SHEEN_SHARE} to 1: the less
     * red it has against its brightest channel, the more, as the low sun's red light would otherwise only grey it.
     */
    static float sheenShare(int body) { return Easing.mix(WARM_SHEEN_SHARE, 1, LightTint.redless(body)); }

    /**
     * The light's direction in the body {@code frame}, in whole degrees from 0 to 359 (0 is right, 90 down), or -1 if
     * the body is squeezed flat (see {@link BodyFrame#angleInBody}).
     */
    static int degreesInBody(BodyFrame frame, HouseLight light) {
        double radians = frame.angleInBody(light.towardX(), light.towardY());
        if (Double.isNaN(radians)) return -1;
        return (int) Math.floorMod(Math.round(Math.toDegrees(radians)), 360L);
    }

    /** The color at the near end of the blend, on a house showing {@code body} in {@code light}: a little lighter. */
    static int nearColor(int body, HouseLight light) { return Colors.mix(body, LIGHT, depth(light)); }

    /**
     * The color at the far end of the blend, on a house showing {@code body} in {@code light}: leaning toward the fill
     * light's color, then as far toward a deep shadow as the lit side goes toward white, so every color darkens there,
     * one in the fill's own hue too.
     */
    static int farColor(int body, HouseLight light) { return Colors.mix(LightTint.shadow(body, light), SHADOW, depth(light)); }

    /** How far {@code light} shades the house, each way, 0 to {@link #DEPTH}. */
    static float depth(HouseLight light) { return DEPTH * Math.min(1, light.strength() / FULL_AT_STRENGTH); }

    /**
     * Puts into {@code ends} where the blend starts, toward a light from {@code degrees} in the body, and ends, as from
     * x, y, to x, y, across the house in {@code shape}; returns {@code ends}. The resting house's are kept for each
     * degree; a bent house's are found on its bent outline.
     */
    static float[] ends(HouseShape shape, int degrees, float[] ends) {
        if (!shape.axis().straight()) return ends(shape.points(), degrees, ends, 0);
        System.arraycopy(ENDS, 4 * degrees, ends, 0, 4);
        return ends;
    }

    /** The ends for each whole degree, for the house sampled as {@code outline}'s x, y pairs around its middle at 0, 0. */
    private static float[] ends(float[] outline) {
        float[] ends = new float[4 * 360];
        for (int degrees = 0; degrees < 360; degrees++) ends(outline, degrees, ends, 4 * degrees);
        return ends;
    }

    /**
     * Puts into {@code ends} from {@code at} on where the blend starts and ends toward a light from {@code degrees}, for
     * that outline; returns {@code ends}.
     */
    private static float[] ends(float[] outline, int degrees, float[] ends, int at) {
        double radians = Math.toRadians(degrees);
        float dx = (float) Math.cos(radians), dy = (float) Math.sin(radians);
        float nearest = Float.MAX_VALUE, farthest = -Float.MAX_VALUE;
        for (int i = 0; i < outline.length; i += 2) {
            float along = outline[i] * dx + outline[i + 1] * dy;
            nearest = Math.min(nearest, along);
            farthest = Math.max(farthest, along);
        }
        ends[at] = farthest * dx;
        ends[at + 1] = farthest * dy;
        ends[at + 2] = nearest * dx;
        ends[at + 3] = nearest * dy;
        return ends;
    }
}
