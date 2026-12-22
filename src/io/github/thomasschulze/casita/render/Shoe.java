// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Foot;
import java.util.Map;

/**
 * A shoe of the legs the house dances on: a glossy black loafer, tall at its heel counter and low at its blunt, round
 * toe, its opening cut in a straight line sloping down from the heel to a small tongue, so the white sock shows in a
 * wedge, the vamp falling from the tongue to the toe, and a black sole with a block heel apart from the ball by an
 * arch, its leather painted as a cloud's lobe is ({@link CloudLobe#fillPart}), lit from the side the light comes from
 * with a bright gleam on the toe, the grey of its rim keeping it apart from the night sky. Seen from the side it points the way the house faces; as the house spins, its
 * outline blends into the shoe seen toe on, the same from either side, and out into the other side, so nothing flips. As
 * its heel comes up the shoe bends at the ball, its toes staying on the floor; on the tips of its toes it turns about its
 * tip as well. As it steps it gives about where it stands, flatter and wider by as much. Its outlines are kept for
 * steps of each, so a dance meets the same few again.
 */
final class Shoe {
    /** How long a shoe is, in house widths. */
    static final float LENGTH = 0.2f;
    /** How far it bends at the ball with its heel all the way up, and how far it turns up about its tip on the tips of its toes, in degrees. */
    static final float BALL_ANGLE = 50, TIP_ANGLE = 30;
    /** The outlines are made this many times larger than a shoe's length: about their size on the screen, as Android 7 smears a path it enlarges. */
    private static final float DRAWN = 100;
    /** How finely the outlines follow the heel, the tip and the turn; the ankle follows them exactly. */
    private static final int LIFT_STEPS = 32, TURN_STEPS = 40;
    /** Where the shoe bends, and the tip it turns about on its toes: on the sole, in shoe lengths from its middle toward the toe. */
    private static final float BALL_X = 0.18f, TIP_X = 0.44f;
    /** How far ahead of the ball the shoe bends from turning with the heel to lying on the floor, in shoe lengths. */
    private static final float BEND_ZONE = 0.15f;
    /** How far the sole is from the rim's grey to black; the rim goes as far at the floor, and is grey above. */
    private static final float SOLE_BLACK = 0.85f;
    /** How wide the grey rim is around the leather, in shoe lengths. */
    private static final float RIM = 0.035f;

    /**
     * The shoe seen from the side, pointing right, and toe on, in shoe lengths around the middle of its sole, y down: toe,
     * toe box, vamp, the tongue at the opening's front, the opening's back, the heel counter and the block heel, the arch, the
     * ball and the toe's underside.
     */
    private static final float[] SIDE = {0.5f, -0.085f, 0.36f, -0.155f, 0.17f, -0.2f, -0.02f, -0.255f, -0.4f, -0.32f, -0.5f, -0.3f,
        -0.495f, 0, -0.22f, 0, -0.1f, -0.035f, BALL_X, 0, TIP_X, 0};
    private static final float[] FRONT = {0.2f, -0.08f, 0.19f, -0.22f, 0.1f, -0.29f, 0, -0.31f, -0.1f, -0.29f, -0.19f, -0.22f,
        -0.2f, -0.08f, -0.15f, 0, -0.05f, 0, 0.05f, 0, 0.15f, 0};
    /** How far each corner is rounded, in shoe lengths; a large one runs the outline smoothly through the edges' middles. */
    private static final float[] CUTS = {0.1f, 1, 1, 0.02f, 0.06f, 0.08f, 0.03f, 0.015f, 1, 0.1f, 0.06f};
    /** How thick the sole is under each point of the outline: thickest under the heel, wrapping a little around the toe. */
    private static final float[] SOLE = {0.015f, 0, 0, 0, 0, 0, 0.09f, 0.09f, 0.03f, 0.03f, 0.03f};
    /** Where the gleam on the toe box sits, seen from the side and toe on, and its radius, in shoe lengths, small enough to stay on the low toe box; and how strong it is. */
    private static final float GLEAM_SIDE_X = 0.28f, GLEAM_SIDE_Y = -0.085f, GLEAM_FRONT_X = 0.04f, GLEAM_FRONT_Y = -0.13f, GLEAM = 0.07f, GLEAM_STRENGTH = 0.75f;
    /** How far the leather's light reaches along the shoe and up it from its middle, in shoe lengths. */
    private static final float LIGHT_ALONG = 0.4f, LIGHT_UP = 0.14f;
    /** Where the leg meets the shoe, seen from the side and toe on: in its opening, so the sock comes out of it. */
    private static final float ANKLE_SIDE_X = -0.19f, ANKLE_Y = -0.215f;
    /**
     * Where the sock meets the shoe's opening, at its back and its front, seen from the side and toe on, x and y of each:
     * a little inside the leather, so the shoe covers the sock's end. From the side the back lies at the heel counter
     * and the front at the tongue, so the sock fills the opening; toe on they lie at either side of the opening.
     */
    private static final float[] SOCK_SIDE = {-0.37f, -0.26f, -0.09f, -0.15f}, SOCK_FRONT = {-0.13f, -0.16f, 0.13f, -0.16f};
    private final float[] point = new float[2];

    private final Map<Integer, Form> forms = new KeptMap<>(96);

    /** How high the ankle of a flat shoe is above the floor, in house widths. */
    static float ankleHeight() { return -ANKLE_Y * LENGTH; }

    /**
     * Where the ankle of the shoe for {@code foot} is, in house widths in the scene: x and y into {@code into}. It points
     * {@code facing}, -1 to 1, and is {@code size} of its length.
     */
    void ankle(Foot foot, float facing, float size, float[] into) {
        inScene(ANKLE_SIDE_X, ANKLE_Y, 0, ANKLE_Y, foot, facing, size, into, 0);
    }

    /**
     * Where the sock meets the opening of the shoe for {@code foot}, pointing {@code facing} and {@code size} of its
     * length, in house widths in the scene: x and y of its back, then of its front, into {@code into}.
     */
    void sockEnds(Foot foot, float facing, float size, float[] into) {
        inScene(SOCK_SIDE[0], SOCK_SIDE[1], SOCK_FRONT[0], SOCK_FRONT[1], foot, facing, size, into, 0);
        inScene(SOCK_SIDE[2], SOCK_SIDE[3], SOCK_FRONT[2], SOCK_FRONT[3], foot, facing, size, into, 2);
    }

    /**
     * Where the shoe's point {@code sideX}, {@code sideY} from the side and {@code frontX}, {@code frontY} toe on lies in
     * the scene, in house widths, for {@code foot} pointing {@code facing} and {@code size} of its length: x and y into
     * {@code into} from {@code at}.
     */
    private void inScene(float sideX, float sideY, float frontX, float frontY, Foot foot, float facing, float size, float[] into, int at) {
        float heel = Easing.clamp01(foot.heelLift()), tip = Easing.clamp01(foot.onTip()), turned = Math.abs(facing);
        place(sideX, sideY, frontX, frontY, heel, tip, turned, rise(heel, tip, point), point);
        float scale = LENGTH * size, give = 1 + foot.squash();
        into[at] = foot.x() + ahead(facing) * point[0] * scale / give;
        into[at + 1] = CasitaGeometry.FLOOR_Y + point[1] * scale * give;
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
        // It gives about where it stands, so its kept outlines serve squashed too.
        float give = 1 + foot.squash();
        painter.scale(ahead * scale / give, scale * give);
        // The sole and heel are black however far the shoe bends; the rim around the leather keeps its grey up the shoe,
        // so the shoe stands out on the night sky.
        int sole = Colors.mix(CasitaStyle.SHOE_RIM, CasitaStyle.SHOE_COLOR, SOLE_BLACK);
        painter.fillOutline(form.outer, Colors.fade(sole, seen));
        painter.fillOutlineGradient(form.rim, 0, -0.4f * DRAWN, Colors.fade(CasitaStyle.SHOE_RIM, seen), 0, 0, Colors.fade(sole, seen));
        int leather = lit.neutralLit(CasitaStyle.SHOE_LEATHER);
        CloudLobe.fillPart(painter, form.upper, form.middleX, form.middleY, LIGHT_ALONG * DRAWN, LIGHT_UP * DRAWN, lit.towardX(), lit.towardY(),
                Colors.fade(leather, seen), Colors.fade(lit.neutralShade(CasitaStyle.SHOE_COLOR), seen));
        CloudLobe.gleamPart(painter, form.gleamX, form.gleamY, GLEAM * DRAWN, lit.towardX(), lit.towardY(),
                Colors.fade(Colors.mix(leather, 0xFFFFFFFF, 0.5f), GLEAM_STRENGTH * seen));
        painter.restore();
    }

    private static float ahead(float facing) { return facing < 0 ? -1 : 1; }

    /**
     * The corners of the shoe's outline seen from the side, pointing right, with the heel {@code heel} up and
     * {@code tip} on its toes, in shoe lengths around the middle of its sole, y down, in the order of {@link #SIDE}.
     */
    static float[] sideCorners(float heel, float tip) {
        return Form.placed(SIDE, FRONT, null, heel, tip, 1, rise(heel, tip, new float[2]));
    }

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
        // Up to the ball the shoe turns with the heel, the vamp above it included, so its front keeps climbing back as it
        // rises; ahead of the ball it bends smoothly over BEND_ZONE, and the toe box stays on the floor.
        float share = Easing.smooth((BALL_X + BEND_ZONE - x) / BEND_ZONE);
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
        final Outline outer, rim, upper;
        final float middleX, middleY, gleamX, gleamY;

        Form(float heel, float tip, float turned) {
            float[] point = new float[2];
            float rise = rise(heel, tip, point);
            outer = Outline.scaled(placed(SIDE, FRONT, null, heel, tip, turned, rise), CUTS, DRAWN);
            // The leather sits on the sole, which bends with it.
            float[] leather = placed(SIDE, FRONT, SOLE, heel, tip, turned, rise);
            rim = Outline.scaled(leather, CUTS, DRAWN);
            upper = Outline.scaled(Outline.inset(leather, RIM), CUTS, DRAWN);
            place(GLEAM_SIDE_X, GLEAM_SIDE_Y, GLEAM_FRONT_X, GLEAM_FRONT_Y, heel, tip, turned, rise, point);
            gleamX = point[0] * DRAWN;
            gleamY = point[1] * DRAWN;
            int count = leather.length / 2;
            float sumX = 0, sumY = 0;
            for (int i = 0; i < count; i++) {
                sumX += leather[2 * i];
                sumY += leather[2 * i + 1];
            }
            middleX = sumX / count * DRAWN;
            middleY = sumY / count * DRAWN;
        }

        /**
         * The points {@code side} from the side and {@code front} from the front, each raised by its share of
         * {@code sole} if given, as the shoe bends, rises and turns them (see {@link #place}).
         */
        private static float[] placed(float[] side, float[] front, float[] sole, float heel, float tip, float turned, float rise) {
            float[] point = new float[2], placed = new float[side.length];
            for (int i = 0; i < side.length / 2; i++) {
                float up = sole == null ? 0 : sole[i];
                place(side[2 * i], side[2 * i + 1] - up, front[2 * i], front[2 * i + 1] - up, heel, tip, turned, rise, point);
                placed[2 * i] = point[0];
                placed[2 * i + 1] = point[1];
            }
            return placed;
        }
    }
}
