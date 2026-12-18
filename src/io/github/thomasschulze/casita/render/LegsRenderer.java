// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Foot;
import io.github.thomasschulze.casita.animation.Legs;

/**
 * Draws the little legs the house dances on, seen from the side below its front: each leg runs from its hip under the
 * house's floor, which leans, squashes and stretches with the house, down to a black shoe on the resting floor, a white
 * sock at the ankle. A shoe up on its toe turns about its tip, and the knee bends forward to reach it. As the legs
 * appear they grow out from under the floor, as far as the house rises on them ({@link Legs#STANDING_HEIGHT}). Stateless.
 */
final class LegsRenderer {
    /** The shoe, in house widths: its length pointing sideways, its height, and how far it turns up onto its toe, in degrees. */
    static final float SHOE_LENGTH = 0.2f, SHOE_HEIGHT = 0.06f, TOE_ANGLE = 38;
    /** How short a shoe looks seen from the front, as a share of its length. */
    static final float SHOE_FRONT_SHARE = 0.45f;
    /** Where the ankle sits on the shoe: this share of the way from toe to heel, and this share of its height up. */
    static final float ANKLE_BACK = 0.62f, ANKLE_UP = 0.8f;
    /** The leg's thickness, how far up under the floor its hip sits, the sock's length up the leg, and the shoe's rim. */
    static final float LEG_WIDTH = 0.045f, HIP_INSET = 0.03f, SOCK_LENGTH = 0.045f, RIM = 0.008f;
    /** Hip to ankle with the house standing on flat feet: a shorter reach bends the knee. */
    static final float LEG_LENGTH = Legs.STANDING_HEIGHT + HIP_INSET - ANKLE_UP * SHOE_HEIGHT;

    /**
     * Draws {@code legs} in {@code legColor}, reaching up to their hips in {@code body}, under the house drawn with its
     * middle at {@code centerX}, {@code centerY} and {@code houseWidth} wide.
     */
    void draw(Painter painter, Legs legs, BodyFrame body, int legColor, float centerX, float centerY, float houseWidth) {
        float seen = Easing.clamp01(legs.visibility());
        float ahead = legs.facing() < 0 ? -1 : 1;
        float shoeLength = SHOE_LENGTH * Math.max(Math.abs(legs.facing()), SHOE_FRONT_SHARE) * (0.6f + 0.4f * seen);
        painter.save();
        painter.translate(centerX, centerY);
        painter.scale(houseWidth, houseWidth);
        Shoe left = new Shoe(legs.left(), ahead, shoeLength), right = new Shoe(legs.right(), ahead, shoeLength);
        int color = Colors.fade(legColor, seen);
        new Leg(body, -1, left, ahead, seen).draw(painter, color, seen);
        new Leg(body, 1, right, ahead, seen).draw(painter, color, seen);
        left.draw(painter, seen);
        right.draw(painter, seen);
        painter.restore();
    }

    /** How far the ankle of a full-length shoe rises as its heel comes all the way up onto its toe. */
    static float ankleRiseOnToes() {
        return new Shoe(Foot.of(0, 0), 1, SHOE_LENGTH).ankleY - new Shoe(Foot.of(0, 1), 1, SHOE_LENGTH).ankleY;
    }

    /**
     * The leg on {@code side} (-1 left, 1 right) from its hip, up under the floor of the house's body, to the ankle of
     * its shoe, the knee bending out ahead where the leg is longer than the way down.
     */
    private static final class Leg {
        final float hipX, hipY, kneeX, kneeY, ankleX, ankleY;

        Leg(BodyFrame body, int side, Shoe shoe, float ahead, float seen) {
            float across = Legs.hipX(side, body.scaleX()), down = -HIP_INSET * body.scaleY();
            hipX = body.x(across, down);
            hipY = body.y(across, down);
            ankleX = shoe.ankleX;
            ankleY = shoe.ankleY;
            float dx = ankleX - hipX, dy = ankleY - hipY;
            float reach = (float) Math.hypot(dx, dy);
            float midX = (hipX + ankleX) / 2, midY = (hipY + ankleY) / 2;
            // The legs grow out of the floor as they appear, just as far as the house rises on them.
            float length = LEG_LENGTH - (1 - seen) * Legs.STANDING_HEIGHT;
            if (reach < length && reach > 1e-6f) {
                // The knee bends out ahead, to the side of the leg the shoe points to.
                float bend = (float) Math.sqrt(length * length - reach * reach) / 2;
                float normalX = -dy / reach, normalY = dx / reach;
                if (normalX * ahead < 0) { normalX = -normalX; normalY = -normalY; }
                midX += bend * normalX;
                midY += bend * normalY;
            }
            kneeX = midX;
            kneeY = midY;
        }

        /** Thigh and shin in {@code color}, a white sock at the ankle. */
        void draw(Painter painter, int color, float seen) {
            painter.strokeLine(hipX, hipY, kneeX, kneeY, LEG_WIDTH, color);
            painter.strokeLine(kneeX, kneeY, ankleX, ankleY, LEG_WIDTH, color);
            float shin = (float) Math.hypot(ankleX - kneeX, ankleY - kneeY);
            if (shin > 1e-6f) {
                float sock = Math.min(SOCK_LENGTH, shin) / shin;
                painter.strokeLine(ankleX + (kneeX - ankleX) * sock, ankleY + (kneeY - ankleY) * sock,
                        ankleX, ankleY, LEG_WIDTH * 1.1f, Colors.fade(CasitaStyle.SOCK_COLOR, seen));
            }
        }
    }

    /** One shoe on the resting floor, pointing {@code ahead}, its heel up as far as its foot says, turned about its tip. */
    private static final class Shoe {
        final float toeX, angle, length, ahead, ankleX, ankleY;

        Shoe(Foot foot, float ahead, float length) {
            this.ahead = ahead;
            this.length = length;
            toeX = foot.x() + ahead * length / 2;
            // Clockwise on screen lifts the heel of a shoe pointing right.
            angle = ahead * TOE_ANGLE * Easing.clamp01(foot.heelLift());
            double turn = Math.toRadians(angle);
            float backX = -ahead * ANKLE_BACK * length, upY = -ANKLE_UP * SHOE_HEIGHT;
            ankleX = toeX + backX * (float) Math.cos(turn) - upY * (float) Math.sin(turn);
            ankleY = CasitaGeometry.FLOOR_Y + backX * (float) Math.sin(turn) + upY * (float) Math.cos(turn);
        }

        void draw(Painter painter, float seen) {
            painter.save();
            painter.translate(toeX, CasitaGeometry.FLOOR_Y);
            painter.rotate(angle);
            float heel = -ahead * length;
            float left = Math.min(0, heel), right = Math.max(0, heel);
            // The grey rim, thicker along the sole, keeps the black shoe apart from the night sky.
            painter.fillRoundRect(left, -SHOE_HEIGHT, right, 0, SHOE_HEIGHT / 2, Colors.fade(CasitaStyle.SHOE_RIM, seen));
            painter.fillRoundRect(left + RIM, -SHOE_HEIGHT + RIM, right - RIM, -2 * RIM, SHOE_HEIGHT / 2 - RIM, Colors.fade(CasitaStyle.SHOE_COLOR, seen));
            // The shine sits on the toe cap.
            float shineY = -0.68f * SHOE_HEIGHT;
            painter.strokeLine(-ahead * 0.18f * length, shineY, -ahead * 0.4f * length, shineY, 0.012f,
                    Colors.fade(CasitaStyle.SHOE_SHINE, seen));
            painter.restore();
        }
    }
}
