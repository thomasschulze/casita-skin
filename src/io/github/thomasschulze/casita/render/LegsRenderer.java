// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Foot;
import io.github.thomasschulze.casita.animation.Legs;
import java.util.Map;

/**
 * Draws the little legs the house dances on: each one smooth limb, thicker at the hip than at the ankle and shaded across
 * in black trousers on a thin grey rim, which shows on the night sky as the shoes' does, from its hip under the house's floor, which leans, squashes and stretches with the house, down
 * to a {@link Shoe} on the resting floor, a white sock with soft folds coming out of it. Where the leg is longer than
 * the way down, the knee bends out the way the shoes point, curving the limb, and as far as they are turned to the side:
 * seen toe on, the knee bends toward you and the leg looks straight. As the legs appear they grow out from under the
 * floor, as far as the house rises on them ({@link Legs#liftAt}). The limbs' outlines are kept for steps of the knee's
 * bend.
 */
final class LegsRenderer {
    /** How thick a leg is at the hip and at the ankle, and how far up it the sock reaches from the ankle, in house widths. */
    static final float THIGH = 0.052f, ANKLE = 0.038f, SOCK_LENGTH = 0.065f;
    /** How far the grey rim shows round a leg on either side, in house widths. */
    private static final float RIM = 0.006f;
    /** Hip to ankle with the house standing on flat feet: a shorter reach bends the knee. */
    static final float LEG_LENGTH = Legs.liftAt(1) + Legs.HIP_UP - Shoe.ankleHeight();
    /** The limbs are made this many times larger than a house width, hip to ankle as long; how finely they follow the knee. */
    private static final float DRAWN = 1000, KNEE_STEP = 0.002f;
    /** How far along a leg each of its outline's points lies on either side, hip to ankle. */
    private static final float[] ALONG = {0, 0.25f, 0.5f, 0.75f, 1};
    /** The sock from the ankle up: white, two soft folds, and a soft edge at its top. */
    private static final float[] SOCK_SHARES = {0, 0.2f, 0.4f, 0.56f, 0.73f, 0.88f, 1};
    /** How far the folds go toward the sock's shade. */
    private static final float FOLD = 0.35f;
    /** How finely the shading follows where the light falls across the leg. */
    static final int LIGHT_STEPS = 8;

    private final Shoe shoe = new Shoe();
    private final Map<Integer, Outline> limbs = new KeptMap<>(64), rims = new KeptMap<>(64);
    private final float[] ankle = new float[2];
    private final int[] sock = new int[SOCK_SHARES.length];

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

    /** How far the ankle of a full-length shoe rises as it comes all the way up onto the tips of its toes. */
    static float ankleRiseOnToes() {
        Shoe shoe = new Shoe();
        float[] flat = new float[2], up = new float[2];
        shoe.ankle(Foot.of(0, 0), 1, 1, flat);
        shoe.ankle(Foot.of(0, 1, 1), 1, 1, up);
        return flat[1] - up[1];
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
        Outline limb = limbs.get(knee), rim = rims.get(knee);
        if (limb == null) {
            limb = limb(knee * KNEE_STEP, 0);
            limbs.put(knee, limb);
        }
        if (rim == null) {
            rim = limb(knee * KNEE_STEP, RIM);
            rims.put(knee, rim);
        }
        double turn = Math.atan2(-dx, dy);
        float cos = (float) Math.cos(turn), sin = (float) Math.sin(turn);
        painter.save();
        painter.translate(hipX, hipY);
        painter.rotate((float) Math.toDegrees(turn));
        // Across the leg it keeps its thickness; along it, it reaches from the hip to the ankle.
        painter.scale(1 / DRAWN, reach / DRAWN);
        // Lit on the side toward the light, as far as the light falls across the leg.
        float across = Math.round((light.towardX() * cos + light.towardY() * sin) * LIGHT_STEPS) / (float) LIGHT_STEPS;
        // The rim comes in after the black and leaves before it, so a leg fades in and out black rather than grey.
        painter.fillOutline(rim, Colors.fade(CasitaStyle.SHOE_RIM, seen * seen));
        int lit = light.lit(CasitaStyle.TROUSERS_SHEEN), shade = light.shade(CasitaStyle.TROUSERS);
        float half = THIGH * DRAWN / 2;
        painter.fillOutlineGradient(limb, half, DRAWN / 2, Colors.fade(Colors.mix(shade, lit, 0.5f + 0.5f * across), seen),
                -half, DRAWN / 2, Colors.fade(Colors.mix(shade, lit, 0.5f - 0.5f * across), seen));
        drawSock(painter, limb, knee * KNEE_STEP, reach, seen, light);
        painter.restore();
    }

    /**
     * The sock over the bottom of the leg, already entered: a gradient up the shin from the ankle, so its folds and its top
     * lie square across the shin however the knee bends. The leg is drawn {@code reach} long, its knee {@code knee} out.
     */
    private void drawSock(Painter painter, Outline limb, float knee, float reach, float seen, PropLight light) {
        // Up the shin at the ankle, on the screen, and the way that is in the leg's own frame, squeezed along it.
        float upX = 4 * knee, upY = -reach, up = (float) Math.hypot(upX, upY);
        upX /= up;
        upY /= up;
        float gx = upX, gy = upY * reach;
        // How far the gradient reaches in the leg's frame for it to end SOCK_LENGTH up the shin on the screen.
        float onScreen = (gx * upX + gy * reach * upY) / DRAWN, stretch = SOCK_LENGTH / onScreen;
        int lit = light.lit(CasitaStyle.SOCK_COLOR), white = Colors.fade(lit, seen);
        int fold = Colors.fade(Colors.mix(lit, light.shade(CasitaStyle.SOCK_COLOR, 0), FOLD), seen);
        sock[0] = white;
        sock[1] = white;
        sock[2] = fold;
        sock[3] = white;
        sock[4] = fold;
        sock[5] = white;
        sock[6] = Colors.fade(white, 0);
        painter.fillOutlineGradient(limb, 0, DRAWN, stretch * gx, DRAWN + stretch * gy, sock, SOCK_SHARES);
    }

    /**
     * A leg from its hip at 0, 0 down to its ankle at 0, {@link #DRAWN}, its knee {@code knee} house widths out to the
     * right (left if negative): its middle line runs on one curve through hip, knee and ankle, and it thins toward the
     * ankle, wider by {@code widen} house widths on either side. Across it is in house widths times {@link #DRAWN}; along
     * it, the hip-to-ankle line is {@link #DRAWN} long.
     */
    private static Outline limb(float knee, float widen) {
        int count = ALONG.length;
        float[] points = new float[4 * count];
        float out = knee * DRAWN;
        for (int i = 0; i < count; i++) {
            float t = ALONG[i];
            float x = 4 * out * t * (1 - t);
            // Thick enough across where the leg slants, as if it were as long as when it stands.
            float slant = 4 * knee * (1 - 2 * t) / LEG_LENGTH;
            float half = (Easing.mix(THIGH, ANKLE, t) / 2 + widen) * DRAWN * (float) Math.sqrt(1 + slant * slant);
            points[2 * i] = x + half;
            points[2 * i + 1] = t * DRAWN;
            points[4 * count - 2 * i - 2] = x - half;
            points[4 * count - 2 * i - 1] = t * DRAWN;
        }
        return Outline.smoothPolygon(points);
    }
}
