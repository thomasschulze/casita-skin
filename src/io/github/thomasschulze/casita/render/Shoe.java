// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Foot;
import java.util.Map;

/**
 * A shoe of the legs the house dances on: a black loafer with a toe box, an instep, an opening for the sock and a sole with
 * a heel block, its leather lit from the side the light comes from and shining on the toe, the grey of its sole and rim
 * keeping it apart from the night sky. Seen from the side it points the way the house faces; as the house spins, its
 * outline blends into the shoe seen toe on, the same from either side, and out into the other side, so nothing flips. As
 * its heel comes up the shoe bends at the ball, its toes staying on the floor; on the tips of its toes it turns about its
 * tip as well. Its outlines are kept for steps of each, so a dance meets the same few again.
 */
final class Shoe {
    /** How long a shoe is, in house widths. */
    static final float LENGTH = 0.2f;
    /** How far it bends at the ball with its heel all the way up, and how far it turns up about its tip on the tips of its toes, in degrees. */
    static final float BALL_ANGLE = 30, TIP_ANGLE = 34;
    /** The outlines are made this many times larger than a shoe's length: about their size on the screen, as Android 7 smears a path it enlarges. */
    private static final float DRAWN = 100;
    /** How finely the outlines follow the heel, the tip and the turn; the ankle follows them exactly. */
    private static final int LIFT_STEPS = 32, TURN_STEPS = 40;
    /** Where the shoe bends, and the tip it turns about on its toes: on the sole, in shoe lengths from its middle toward the toe. */
    private static final float BALL_X = 0.18f, TIP_X = 0.44f;
    /** How wide the grey rim is around the leather, in shoe lengths. */
    private static final float RIM = 0.035f;

    /**
     * The shoe seen from the side, pointing right, and toe on, in shoe lengths around the middle of its sole, y down: toe,
     * toe box, instep, the opening's front and back, the heel and its block, the arch, the ball and the toe's underside.
     */
    private static final float[] SIDE = {0.5f, -0.075f, 0.41f, -0.235f, 0.15f, -0.325f, -0.05f, -0.37f, -0.36f, -0.355f, -0.5f, -0.31f,
        -0.5f, 0, -0.3f, 0, -0.13f, -0.04f, BALL_X, 0, TIP_X, 0};
    private static final float[] FRONT = {0.225f, -0.07f, 0.205f, -0.24f, 0.1f, -0.33f, 0, -0.36f, -0.1f, -0.33f, -0.205f, -0.24f,
        -0.225f, -0.07f, -0.17f, 0, -0.06f, 0, 0.06f, 0, 0.17f, 0};
    /** How far each corner is rounded, in shoe lengths; a large one runs the outline smoothly through the edges' middles. */
    private static final float[] CUTS = {0.06f, 1, 1, 0.05f, 0.06f, 0.07f, 0.03f, 0.015f, 1, 0.1f, 0.05f};
    /** How thick the sole is under each point of the outline: thickest under the heel, wrapping a little around the toe. */
    private static final float[] SOLE = {0.02f, 0, 0, 0, 0, 0, 0.1f, 0.1f, 0.06f, 0.055f, 0.055f};
    /**
     * The shine on the toe box, seen from the side and toe on: a crescent along its top, its two ends pointed. Toe on it is
     * the same from either side, and it is brightest at its top.
     */
    private static final float[] SHINE_SIDE = {0.4f, -0.2f, 0.3f, -0.262f, 0.12f, -0.298f, 0.16f, -0.262f, 0.32f, -0.218f};
    private static final float[] SHINE_FRONT = {0.12f, -0.215f, 0, -0.285f, -0.12f, -0.215f, -0.05f, -0.245f, 0.05f, -0.245f};
    private static final float[] SHINE_CUTS = {0.03f, 1, 0.03f, 1, 1};
    /** Where the shine is brightest and where it has faded, toe on: at its top and below it. */
    private static final float SHINE_FRONT_FROM_Y = -0.3f, SHINE_FRONT_TO_Y = -0.2f;
    /** Where the leg meets the shoe, seen from the side and toe on: in its opening, so the sock comes out of it. */
    private static final float ANKLE_SIDE_X = -0.15f, ANKLE_Y = -0.26f;

    private final Map<Integer, Form> forms = new KeptMap<>(96);
    private final float[] ankle = new float[2];

    /** How high the ankle of a flat shoe is above the floor, in house widths. */
    static float ankleHeight() { return -ANKLE_Y * LENGTH; }

    /**
     * Where the ankle of the shoe for {@code foot} is, in house widths in the scene: x and y into {@code into}. It points
     * {@code facing}, -1 to 1, and is {@code size} of its length.
     */
    void ankle(Foot foot, float facing, float size, float[] into) {
        float heel = Easing.clamp01(foot.heelLift()), tip = Easing.clamp01(foot.onTip()), turned = Math.abs(facing);
        place(ANKLE_SIDE_X, ANKLE_Y, 0, ANKLE_Y, heel, tip, turned, rise(heel, tip, ankle), ankle);
        float scale = LENGTH * size;
        into[0] = foot.x() + ahead(facing) * ankle[0] * scale;
        into[1] = CasitaGeometry.FLOOR_Y + ankle[1] * scale;
    }

    /** Draws the shoe for {@code foot}, pointing {@code facing}, {@code size} of its length and {@code seen} visible, 0 to 1. */
    void draw(Painter painter, Foot foot, float facing, float size, float seen, PropLight light) {
        int heel = Math.round(Easing.clamp01(foot.heelLift()) * LIFT_STEPS), tip = Math.round(Easing.clamp01(foot.onTip()) * LIFT_STEPS);
        int turned = Math.round(Math.min(1, Math.abs(facing)) * TURN_STEPS);
        Integer key = (heel * (LIFT_STEPS + 1) + tip) * (TURN_STEPS + 1) + turned;
        Form form = forms.get(key);
        if (form == null) {
            form = new Form(heel / (float) LIFT_STEPS, tip / (float) LIFT_STEPS, turned / (float) TURN_STEPS);
            forms.put(key, form);
        }
        float ahead = ahead(facing), scale = LENGTH * size / DRAWN;
        PropLight lit = ahead < 0 ? light.onMirrored() : light;
        painter.save();
        painter.translate(foot.x(), CasitaGeometry.FLOOR_Y);
        painter.scale(ahead * scale, scale);
        // The sole and rim keep their grey, so the shoe stands out on the night sky.
        painter.fillOutlineGradient(form.outer, 0, -0.4f * DRAWN, Colors.fade(CasitaStyle.SHOE_RIM, seen),
                0, 0, Colors.fade(Colors.mix(CasitaStyle.SHOE_RIM, CasitaStyle.SHOE_COLOR, 0.35f), seen));
        float reach = 0.32f * DRAWN, x = lit.towardX(), y = lit.towardY();
        painter.fillOutlineGradient(form.upper, form.middleX + x * reach, form.middleY + y * reach, Colors.fade(lit.lit(CasitaStyle.SHOE_LEATHER), seen),
                form.middleX - x * reach, form.middleY - y * reach, Colors.fade(lit.shade(CasitaStyle.SHOE_COLOR), seen));
        painter.fillOutlineGradient(form.shine, form.shineFromX, form.shineFromY, Colors.fade(lit.lit(CasitaStyle.SHOE_SHINE), 0.7f * seen),
                form.shineToX, form.shineToY, Colors.fade(lit.lit(CasitaStyle.SHOE_SHINE), 0));
        painter.restore();
    }

    private static float ahead(float facing) { return facing < 0 ? -1 : 1; }

    /**
     * How far the ankle rises with the heel {@code heel} up and the shoe {@code tip} on its toes, in shoe lengths: seen toe
     * on, the shoe rises behind its toe box by as much. Uses {@code scratch}, two long.
     */
    private static float rise(float heel, float tip, float[] scratch) {
        bend(ANKLE_SIDE_X, ANKLE_Y, heel, tip, scratch);
        return ANKLE_Y - scratch[1];
    }

    /**
     * Where the shoe's point {@code sideX}, {@code sideY} seen from the side and {@code frontX}, {@code frontY} toe on
     * lies with the heel {@code heel} up, {@code tip} on its toes and turned {@code turned} of the way to the side, 0 toe
     * on to 1: x and y into {@code into}, in shoe lengths.
     */
    private static void place(float sideX, float sideY, float frontX, float frontY, float heel, float tip, float turned, float rise, float[] into) {
        bend(sideX, sideY, heel, tip, into);
        // Toe on, the instep rises behind the toe box as far as the ankle does from the side.
        float raised = frontY * (1 + rise / -ANKLE_Y);
        into[0] = Easing.mix(frontX, into[0], turned);
        into[1] = Easing.mix(raised, into[1], turned);
    }

    /** The side's point {@code x}, {@code y} with the heel {@code heel} up, bending at the ball, and {@code tip} on its toes, turned about its tip. */
    private static void bend(float x, float y, float heel, float tip, float[] into) {
        // Behind the ball the shoe turns with the heel, ahead of it it stays on the floor, and between it bends smoothly.
        float share = Easing.smooth((BALL_X + 0.05f - x) / 0.2f);
        turn(x, y, BALL_X, 0, share * heel * BALL_ANGLE, into);
        turn(into[0], into[1], TIP_X, 0, tip * TIP_ANGLE, into);
    }

    /** Turns {@code x}, {@code y} about {@code aboutX}, {@code aboutY} by {@code degrees}, clockwise on screen: up behind for a shoe pointing right. */
    private static void turn(float x, float y, float aboutX, float aboutY, float degrees, float[] into) {
        double angle = Math.toRadians(degrees);
        float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle), dx = x - aboutX, dy = y - aboutY;
        into[0] = aboutX + dx * cos - dy * sin;
        into[1] = aboutY + dx * sin + dy * cos;
    }

    /** The outlines of a shoe with its heel up, on its toes and turned as far as one step of each says, in {@link #DRAWN} units. */
    private static final class Form {
        final Outline outer, upper, shine;
        final float middleX, middleY, shineFromX, shineFromY, shineToX, shineToY;

        Form(float heel, float tip, float turned) {
            float[] point = new float[2];
            float rise = rise(heel, tip, point);
            int count = SIDE.length / 2;
            float[] outside = new float[SIDE.length], leather = new float[SIDE.length];
            for (int i = 0; i < count; i++) {
                place(SIDE[2 * i], SIDE[2 * i + 1], FRONT[2 * i], FRONT[2 * i + 1], heel, tip, turned, rise, point);
                outside[2 * i] = point[0];
                outside[2 * i + 1] = point[1];
                // The leather sits on the sole, which bends with it.
                place(SIDE[2 * i], SIDE[2 * i + 1] - SOLE[i], FRONT[2 * i], FRONT[2 * i + 1] - SOLE[i], heel, tip, turned, rise, point);
                leather[2 * i] = point[0];
                leather[2 * i + 1] = point[1];
            }
            outer = drawn(outside, CUTS);
            upper = drawn(inset(leather, RIM), CUTS);
            float[] shining = new float[SHINE_SIDE.length];
            for (int i = 0; i < shining.length / 2; i++) {
                place(SHINE_SIDE[2 * i], SHINE_SIDE[2 * i + 1], SHINE_FRONT[2 * i], SHINE_FRONT[2 * i + 1], heel, tip, turned, rise, point);
                shining[2 * i] = point[0];
                shining[2 * i + 1] = point[1];
            }
            // From the side the shine is brightest toward the toe and fades along the instep; toe on, from its top down.
            place(SHINE_SIDE[0], SHINE_SIDE[1], 0, SHINE_FRONT_FROM_Y, heel, tip, turned, rise, point);
            shineFromX = point[0] * DRAWN;
            shineFromY = point[1] * DRAWN;
            place(SHINE_SIDE[4], SHINE_SIDE[5], 0, SHINE_FRONT_TO_Y, heel, tip, turned, rise, point);
            shineToX = point[0] * DRAWN;
            shineToY = point[1] * DRAWN;
            shine = drawn(shining, SHINE_CUTS);
            float sumX = 0, sumY = 0;
            for (int i = 0; i < count; i++) {
                sumX += leather[2 * i];
                sumY += leather[2 * i + 1];
            }
            middleX = sumX / count * DRAWN;
            middleY = sumY / count * DRAWN;
        }

        /** The outline through {@code points}, in shoe lengths, made in {@link #DRAWN} units; their array is scaled in place. */
        private static Outline drawn(float[] points, float[] cuts) {
            float[] scaled = new float[cuts.length];
            for (int i = 0; i < scaled.length; i++) scaled[i] = cuts[i] * DRAWN;
            for (int i = 0; i < points.length; i++) points[i] *= DRAWN;
            return Outline.roundedPolygon(points, scaled);
        }

        /** {@code points} moved in by {@code by} all round: each corner along the middle between its two edges' inward sides. */
        private static float[] inset(float[] points, float by) {
            int count = points.length / 2;
            float area = 0;
            for (int i = 0, j = count - 1; i < count; j = i++) area += points[2 * j] * points[2 * i + 1] - points[2 * i] * points[2 * j + 1];
            float inward = area > 0 ? 1 : -1;
            float[] moved = new float[points.length];
            for (int i = 0; i < count; i++) {
                int before = (i + count - 1) % count, after = (i + 1) % count;
                float[] in = normal(points, before, i, inward), out = normal(points, i, after, inward);
                float mx = in[0] + out[0], my = in[1] + out[1], length = (float) Math.hypot(mx, my);
                float along = length > 1e-6f ? by / Math.max(0.35f, (mx * in[0] + my * in[1]) / length) / length : 0;
                moved[2 * i] = points[2 * i] + mx * along;
                moved[2 * i + 1] = points[2 * i + 1] + my * along;
            }
            return moved;
        }

        /** The unit normal of the edge from point {@code from} to point {@code to}, toward the inside. */
        private static float[] normal(float[] points, int from, int to, float inward) {
            float dx = points[2 * to] - points[2 * from], dy = points[2 * to + 1] - points[2 * from + 1], length = (float) Math.hypot(dx, dy);
            if (length < 1e-6f) return new float[] {0, 0};
            return new float[] {-dy / length * inward, dx / length * inward};
        }
    }
}
