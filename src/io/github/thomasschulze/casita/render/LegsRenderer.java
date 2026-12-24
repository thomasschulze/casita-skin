// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Foot;
import io.github.thomasschulze.casita.animation.Legs;
import java.util.Map;

/**
 * Draws the little legs the house dances on: each a smooth limb from its hip under the house's floor, which leans,
 * squashes and stretches with the house, down to a {@link Shoe} on the resting floor. Black trousers, shaded across,
 * reach from the hip to a hem the sock's length above the ankle, a little wider there than at the hip, with a pale
 * stripe down the outer seam: down the leg's middle seen from the side, toward its outer edge seen toe on. Below the
 * hem a white sock, a little narrower than the hem and shaded softly across, widens down into the shoe's opening: its
 * back runs down into the heel counter and its front forward to the tongue, so it fills the opening as a foot does. Trousers and sock stand on a thin grey rim, which
 * shows on the night sky as the shoes' does. Where the leg is longer than the way down, the knee bends out the way the
 * shoes point, curving the limb, and as far as they are turned to the side: seen toe on, the knee bends toward you and
 * the leg looks straight. The hem and the sock's ends lie square across the shin however the knee bends. As the legs
 * appear they grow out from under the floor, as far as the house rises on them ({@link Legs#liftAt}). The outlines are
 * kept for steps of the knee's bend and the leg's reach, and the stripe's for steps of its place as well.
 */
final class LegsRenderer {
    /**
     * How thick the trousers are at the hip and at the hem, how thick the sock is, and how far up the shin the hem lies
     * from the ankle, in house widths.
     */
    static final float THIGH = 0.068f, HEM = 0.076f, ANKLE = 0.064f, SOCK_LENGTH = 0.08f;
    /** How far the grey rim shows round a leg on either side, in house widths. */
    static final float RIM = 0.006f;
    /** How wide the stripe is, and how far out from the leg's middle it runs seen toe on, in house widths. */
    private static final float STRIPE = 0.009f, SEAM_OUT = 0.024f;
    /** How far up into the trousers the sock reaches above the hem, in house widths. */
    private static final float SOCK_UNDER = 0.02f;
    /** How far the sock's corners are rounded, in house widths: little, so its sides run straight into the shoe. */
    private static final float SOCK_CUT = 0.002f;
    /**
     * How deep the sock's white goes toward black on its side away from the light: less than the trousers', as white
     * cotton scatters it, and without the sky's blue the other props' shade takes, which on white reads as a blue sock.
     */
    static final float SOCK_SHADE = 0.07f;
    /** Where the colors of a gilded part lie across the leg: evenly, as the light may come from either side. */
    private static final float[] GILDED_SHARES = {0, 0.25f, 0.5f, 0.75f, 1};
    /** Hip to ankle with the house standing on flat feet: a shorter reach bends the knee. */
    static final float LEG_LENGTH = Legs.liftAt(1) + Legs.HIP_UP - Shoe.ankleHeight();
    /**
     * The limbs are made this many times larger than a house width, hip to ankle as long; how finely they follow the knee
     * and the reach. Each is drawn to the leg's exact reach, so a step of the reach moves the hem by at most a
     * fiftieth of the sock's length.
     */
    private static final float DRAWN = 1000, KNEE_STEP = 0.002f, REACH_STEP = 0.008f;
    /** The sock's corner cuts in {@link #DRAWN} units. */
    private static final float[] SOCK_CUTS_DRAWN = {SOCK_CUT * DRAWN, SOCK_CUT * DRAWN, SOCK_CUT * DRAWN, SOCK_CUT * DRAWN};
    /** More steps of the reach than a leg can take, so a step of the knee and one of the reach make one key. */
    private static final int REACH_KEYS = 1000;
    /** How finely the stripe follows the shoes' turn. */
    private static final int SEAM_STEPS = 4;
    /** How many points each side of an outline has along the leg. */
    private static final int ALONG = 7;
    /** How far each end corner of a band is rounded, in house widths: enough to soften it, little enough to keep the hem square. */
    private static final float END_CUT = 0.003f;
    /** How finely the shading follows where the light falls across the leg. */
    static final int LIGHT_STEPS = 8;

    private final Shoe shoe = new Shoe();
    private final Map<Integer, Leg> legs = new KeptMap<>(256);
    private final float[] ankle = new float[2], sockEnds = new float[4], sock = new float[8], sockRim = new float[8], middle = new float[4];
    /** The sock and its rim in {@link #DRAWN} units, made anew for each leg. */
    private final float[] sockDrawn = new float[8], sockRimDrawn = new float[8];

    /** Draws {@code legs} under the house's {@code body}, reaching up to their hips in it, in {@code light}. */
    void draw(Painter painter, Legs legs, BodyFrame body, PropLight light) {
        float seen = Easing.clamp01(legs.visibility()), size = 0.6f + 0.4f * seen;
        painter.save();
        body.enterScene(painter);
        drawLeg(painter, body, -1, legs.left(), legs.facing(), size, seen, light);
        drawLeg(painter, body, 1, legs.right(), legs.facing(), size, seen, light);
        shoe.draw(painter, legs.left(), legs.facing(), size, seen, light);
        shoe.draw(painter, legs.right(), legs.facing(), size, seen, light);
        painter.restore();
    }

    /**
     * How far a full-grown leg reaches, of its length, as the house stands on the tips of both full-length shoes seen
     * from the side, lifted {@link Legs#TOE_STAND_RISE}, each shoe under its hip: below 1, the knee bends.
     */
    static float toeStandReach() {
        float[] ankle = new float[2];
        new Shoe().ankle(Foot.of(0, 1, 1), 1, 1, ankle);
        float hipY = CasitaGeometry.FLOOR_Y - (Legs.liftAt(1) + Legs.HIP_UP + Legs.TOE_STAND_RISE);
        return (float) Math.hypot(ankle[0], ankle[1] - hipY) / LEG_LENGTH;
    }

    /** The leg on {@code side} (-1 left, 1 right) from its hip, carried with the body, to the ankle of its shoe on {@code foot}. */
    private void drawLeg(Painter painter, BodyFrame body, int side, Foot foot, float facing, float size, float seen, PropLight light) {
        float bodyX = Legs.hipBodyX(side), hipX = body.sceneX(bodyX, Legs.HIP_UP), hipY = body.sceneY(bodyX, Legs.HIP_UP);
        shoe.ankle(foot, facing, size, ankle);
        float dx = ankle[0] - hipX, dy = ankle[1] - hipY, reach = (float) Math.hypot(dx, dy);
        if (reach < 1e-4f) return;
        // The legs grow out of the floor as they appear, just as far as the house rises on them.
        float length = LEG_LENGTH - (Legs.liftAt(1) - Legs.liftAt(seen));
        float bend = reach < length ? (float) Math.sqrt(length * length - reach * reach) / 2 : 0;
        int knee = Math.round(Math.max(-1, Math.min(1, facing)) * bend / KNEE_STEP);
        int reachStep = Math.max(1, Math.round(reach / REACH_STEP));
        // Seen from the side the outer seam faces you; turning toe on, it moves out to the leg's outer edge,
        // which is on the other side while the house has its back to you.
        int seam = Math.round(side * body.turnCos() * (1 - Math.min(1, Math.abs(facing))) * SEAM_STEPS);
        Integer key = knee * REACH_KEYS + reachStep;
        Leg leg = legs.get(key);
        if (leg == null) {
            leg = new Leg(knee * KNEE_STEP, reachStep * REACH_STEP);
            legs.put(key, leg);
        }
        double turn = Math.atan2(-dx, dy);
        float cos = (float) Math.cos(turn), sin = (float) Math.sin(turn);
        // Lit on the side toward the light, as far as the light falls across the leg.
        float across = Math.round((light.towardX() * cos + light.towardY() * sin) * LIGHT_STEPS) / (float) LIGHT_STEPS;
        // The sock reaches from under the hem down to the shoe's opening, which moves with the shoe; so it is drawn in the
        // scene, its top on the leg and its bottom where the shoe says.
        sock(leg, reach, hipX, hipY, cos, sin, foot, facing, size);
        // The rims come in after the black and leave before it, so a leg fades in and out black rather than grey.
        int rim = Colors.fade(CasitaStyle.SHOE_RIM, seen * seen);
        enterDrawn(painter);
        painter.fillRoundedPolygon(drawn(sockRim, sockRimDrawn), SOCK_CUTS_DRAWN, rim);
        painter.restore();
        enterLeg(painter, hipX, hipY, turn, reach);
        painter.fillOutline(leg.trousersRim, rim);
        painter.restore();
        // The sock shaded across the leg, as the trousers are.
        float sockX = (sock[0] + sock[2]) / 2 * DRAWN, sockY = (sock[1] + sock[3]) / 2 * DRAWN, half = ANKLE / 2 * DRAWN;
        int sockLit = light.neutralLit(CasitaStyle.SOCK_COLOR), sockShade = light.neutralShade(CasitaStyle.SOCK_COLOR, SOCK_SHADE);
        enterDrawn(painter);
        float[] sockPoints = drawn(sock, sockDrawn);
        float fromX = sockX + half * cos, fromY = sockY + half * sin, toX = sockX - half * cos, toY = sockY - half * sin;
        if (light.gilds()) {
            painter.fillRoundedPolygonGradient(sockPoints, SOCK_CUTS_DRAWN, fromX, fromY, toX, toY, gildedAcross(light, sockShade, sockLit, across, seen), GILDED_SHARES);
        } else {
            painter.fillRoundedPolygonGradient(sockPoints, SOCK_CUTS_DRAWN,
                    fromX, fromY, litAcross(sockShade, sockLit, across, seen), toX, toY, litAcross(sockShade, sockLit, -across, seen));
        }
        painter.restore();
        enterLeg(painter, hipX, hipY, turn, reach);
        shadeAcross(painter, light, leg.trousers, HEM, light.neutralLit(CasitaStyle.TROUSERS_SHEEN), light.neutralShade(CasitaStyle.TROUSERS), across, seen);
        // The stripe takes the light where it lies across the leg.
        float stripeLit = 0.5f + 0.5f * across * aside(seam) / (HEM / 2);
        int stripe = Colors.mix(light.neutralShade(CasitaStyle.TROUSER_STRIPE), light.neutralLit(CasitaStyle.TROUSER_STRIPE), stripeLit);
        painter.fillOutline(leg.stripe(seam), Colors.fade(light.gilded(stripe, 1 - stripeLit), seen));
        painter.restore();
    }

    /** Moves {@code painter} into the leg's own frame, from its hip at {@code hipX}, {@code hipY}, turned {@code turn}, {@code reach} long. */
    private static void enterLeg(Painter painter, float hipX, float hipY, double turn, float reach) {
        painter.save();
        painter.translate(hipX, hipY);
        painter.rotate((float) Math.toDegrees(turn));
        // Across the leg it keeps its thickness; along it, it reaches from the hip to the ankle.
        painter.scale(1 / DRAWN, reach / DRAWN);
    }

    /** Moves {@code painter} into the {@link #DRAWN} units the sock is built in, as Android 7 smears a path it enlarges. */
    private static void enterDrawn(Painter painter) {
        painter.save();
        painter.scale(1 / DRAWN, 1 / DRAWN);
    }

    /** {@code corners} in the scene made {@link #DRAWN} times as large, into {@code into}. */
    private static float[] drawn(float[] corners, float[] into) {
        for (int i = 0; i < corners.length; i++) into[i] = corners[i] * DRAWN;
        return into;
    }

    /**
     * The sock's corners in the scene into {@link #sock}, clockwise or not: its two top corners on {@code leg}, under the
     * hem, {@code reach} long from its hip at {@code hipX}, {@code hipY}, turned by {@code cos}, {@code sin}; then the
     * ends the shoe on {@code foot} gives it, each below the top corner on its side.
     */
    private void sock(Leg leg, float reach, float hipX, float hipY, float cos, float sin, Foot foot, float facing, float size) {
        middleLine(leg.knee, reach, leg.sockTop, middle);
        float half = ANKLE / 2;
        for (int corner = 0; corner < 2; corner++) {
            float x = middle[0] + (corner == 0 ? half : -half) * middle[2], y = middle[1] + (corner == 0 ? half : -half) * middle[3];
            sock[2 * corner] = hipX + x * cos - y * sin;
            sock[2 * corner + 1] = hipY + x * sin + y * cos;
        }
        shoe.sockEnds(foot, facing, size, sockEnds);
        // The outline runs from the first top corner to the second, then to the end under the second and back up from the
        // end under the first: each end goes under the top corner nearer to it, so the sides do not cross.
        boolean backUnderSecond = Math.hypot(sock[2] - sockEnds[0], sock[3] - sockEnds[1]) + Math.hypot(sock[0] - sockEnds[2], sock[1] - sockEnds[3])
                <= Math.hypot(sock[0] - sockEnds[0], sock[1] - sockEnds[1]) + Math.hypot(sock[2] - sockEnds[2], sock[3] - sockEnds[3]);
        int underSecond = backUnderSecond ? 0 : 2, underFirst = 2 - underSecond;
        sock[4] = sockEnds[underSecond];
        sock[5] = sockEnds[underSecond + 1];
        sock[6] = sockEnds[underFirst];
        sock[7] = sockEnds[underFirst + 1];
        // The rim widens the sock's sides but reaches no deeper into the shoe than its ends: at the bottom it only
        // lengthens the sock's end along itself, so it stays as hidden as the ends are, however sharp their corners.
        Outline.insetInto(sock, -RIM, sockRim);
        float endX = sock[6] - sock[4], endY = sock[7] - sock[5], end = Math.max(1e-6f, (float) Math.hypot(endX, endY));
        sockRim[4] = sock[4] - endX / end * RIM;
        sockRim[5] = sock[5] - endY / end * RIM;
        sockRim[6] = sock[6] + endX / end * RIM;
        sockRim[7] = sock[7] + endY / end * RIM;
    }

    /**
     * Fills {@code part}, {@code thick} house widths across, already entered, from {@code lit} on the side toward the
     * light to {@code shade} on the other, as far as {@code light} falls {@code across} the leg, -1 to 1.
     */
    private static void shadeAcross(Painter painter, PropLight light, Outline part, float thick, int lit, int shade, float across, float seen) {
        float half = thick * DRAWN / 2;
        if (light.gilds()) painter.fillOutlineGradient(part, half, DRAWN / 2, -half, DRAWN / 2, gildedAcross(light, shade, lit, across, seen), GILDED_SHARES);
        else painter.fillOutlineGradient(part, half, DRAWN / 2, litAcross(shade, lit, across, seen), -half, DRAWN / 2, litAcross(shade, lit, -across, seen));
    }

    /** The colors at {@link #GILDED_SHARES} across a leg's part, a low sun's gold on the side toward {@code light}. */
    private static int[] gildedAcross(PropLight light, int shade, int lit, float across, float seen) {
        int[] colors = new int[GILDED_SHARES.length];
        for (int i = 0; i < colors.length; i++) {
            float toward = across * (1 - 2 * GILDED_SHARES[i]);
            colors[i] = light.gilded(litAcross(shade, lit, toward, seen), 0.5f - 0.5f * toward);
        }
        return colors;
    }

    /** The color of a side of a leg's part that lies {@code across} toward the light, -1 to 1, between {@code shade} and {@code lit}, {@code seen} visible. */
    private static int litAcross(int shade, int lit, float across, float seen) { return Colors.fade(Colors.mix(shade, lit, 0.5f + 0.5f * across), seen); }

    /** How far the stripe runs from the leg's middle, {@code seam} steps out, in house widths. */
    private static float aside(int seam) { return seam * SEAM_OUT / SEAM_STEPS; }

    /** The outlines of one leg, its knee {@code knee} house widths out and {@code reach} house widths from hip to ankle. */
    private static final class Leg {
        private final float knee, reach, hem;
        /** Where the sock's top lies, under the trousers, of the way from the hip to the ankle. */
        final float sockTop;
        final Outline trousers, trousersRim;
        /** The stripe for each step of its place, from the far left to the far right, made as the leg first needs it. */
        private final Outline[] stripes = new Outline[2 * SEAM_STEPS + 1];

        Leg(float knee, float reach) {
            this.knee = knee;
            this.reach = reach;
            hem = alongFromAnkle(knee, reach, SOCK_LENGTH);
            sockTop = alongFromAnkle(knee, reach, SOCK_LENGTH + SOCK_UNDER);
            float rimBelow = alongFromAnkle(knee, reach, SOCK_LENGTH - RIM);
            trousers = band(knee, reach, 0, hem, THIGH / 2, HEM / 2, 0);
            trousersRim = band(knee, reach, 0, rimBelow, THIGH / 2 + RIM, HEM / 2 + RIM, 0);
        }

        /** The stripe from the hip to the hem, {@code seam} steps out from the leg's middle. */
        Outline stripe(int seam) {
            Outline stripe = stripes[seam + SEAM_STEPS];
            if (stripe == null) {
                stripe = band(knee, reach, 0, hem, STRIPE / 2, STRIPE / 2, aside(seam));
                stripes[seam + SEAM_STEPS] = stripe;
            }
            return stripe;
        }
    }

    /**
     * Of the way from the hip to the ankle, where the point lies {@code up} house widths up the shin from the ankle, for
     * a leg {@code reach} long with its knee {@code knee} out: the middle line's length from there to the ankle.
     */
    private static float alongFromAnkle(float knee, float reach, float up) {
        float t = 1;
        // Twice along the shin's slope between the point and the ankle is close enough on so gentle a curve.
        for (int i = 0; i < 2; i++) {
            float middle = (1 + t) / 2;
            t = 1 - up / (float) Math.hypot(4 * knee * (1 - 2 * middle), reach);
        }
        return Math.max(0, t);
    }

    /**
     * The middle line of a leg {@code reach} house widths long with its knee {@code knee} out, at {@code t} of the way
     * from the hip to the ankle, on the screen in house widths from the hip, into {@code into}: x and y of the point,
     * then of the unit vector across the leg, to the right of the way down. The hem, the stripe and the sock's top all
     * lie on it.
     */
    private static void middleLine(float knee, float reach, float t, float[] into) {
        float alongX = 4 * knee * (1 - 2 * t), length = (float) Math.hypot(alongX, reach);
        into[0] = 4 * knee * t * (1 - t);
        into[1] = t * reach;
        into[2] = reach / length;
        into[3] = -alongX / length;
    }

    /**
     * A band along a leg from its hip at 0, 0 down to its ankle at 0, {@link #DRAWN}, the leg {@code reach} house widths
     * long and its knee {@code knee} house widths out to the right (left if negative), its middle line on one curve
     * through hip, knee and ankle. The band runs from {@code from} to {@code to} of the way along it, {@code halfFrom}
     * to {@code halfTo} house widths to either side of a line {@code aside} house widths out to the right of the middle
     * line, its ends square across the leg. Across it is in house widths times {@link #DRAWN}; along it, the
     * hip-to-ankle line is {@link #DRAWN} long.
     */
    private static Outline band(float knee, float reach, float from, float to, float halfFrom, float halfTo, float aside) {
        float[] points = new float[4 * ALONG], cuts = new float[2 * ALONG], middle = new float[4];
        for (int i = 0; i < ALONG; i++) {
            float share = i / (float) (ALONG - 1), t = Easing.mix(from, to, share);
            middleLine(knee, reach, t, middle);
            float half = Easing.mix(halfFrom, halfTo, share);
            float outX = middle[0] + (aside + half) * middle[2], outY = middle[1] + (aside + half) * middle[3];
            float inX = middle[0] + (aside - half) * middle[2], inY = middle[1] + (aside - half) * middle[3];
            points[2 * i] = outX * DRAWN;
            points[2 * i + 1] = outY / reach * DRAWN;
            points[4 * ALONG - 2 * i - 2] = inX * DRAWN;
            points[4 * ALONG - 2 * i - 1] = inY / reach * DRAWN;
            boolean end = i == 0 || i == ALONG - 1;
            cuts[i] = end ? END_CUT * DRAWN : Float.MAX_VALUE;
            cuts[2 * ALONG - 1 - i] = cuts[i];
        }
        return Outline.roundedPolygon(points, cuts);
    }
}
