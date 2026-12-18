// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Easing;
import io.github.thomasschulze.casita.animation.Foot;
import io.github.thomasschulze.casita.animation.Legs;
import io.github.thomasschulze.casita.animation.Pose;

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
     * Draws the legs of {@code pose}, in {@code legColor}, under the house drawn with its middle at {@code centerX},
     * {@code centerY} and {@code houseWidth} wide.
     */
    void draw(Painter painter, Pose pose, int legColor, float centerX, float centerY, float houseWidth) {
        Legs legs = pose.legs();
        float seen = Easing.clamp01(legs.visibility());
        float ahead = legs.facing() < 0 ? -1 : 1;
        float shoeLength = SHOE_LENGTH * Math.max(Math.abs(legs.facing()), SHOE_FRONT_SHARE) * (0.6f + 0.4f * seen);
        painter.save();
        painter.translate(centerX, centerY);
        painter.scale(houseWidth, houseWidth);
        Shoe left = new Shoe(legs.left(), ahead, shoeLength), right = new Shoe(legs.right(), ahead, shoeLength);
        int leg = Colors.fade(legColor, seen);
        drawLeg(painter, pose, -1, left, ahead, leg, seen);
        drawLeg(painter, pose, 1, right, ahead, leg, seen);
        left.draw(painter, seen);
        right.draw(painter, seen);
        painter.restore();
    }

    /** The leg on {@code side} (-1 left, 1 right) from its hip under the house's floor to the ankle of {@code shoe}. */
    private static void drawLeg(Painter painter, Pose pose, int side, Shoe shoe, float ahead, int leg, float seen) {
        double tilt = Math.toRadians(pose.tilt());
        float cos = (float) Math.cos(tilt), sin = (float) Math.sin(tilt);
        float hipX = side * Legs.HIP_X * pose.scaleX(), hipY = -HIP_INSET * pose.scaleY();
        float fromX = pose.offsetX() + hipX * cos - hipY * sin;
        float fromY = pose.offsetY() + CasitaGeometry.FLOOR_Y + hipX * sin + hipY * cos;
        float dx = shoe.ankleX - fromX, dy = shoe.ankleY - fromY;
        float reach = (float) Math.hypot(dx, dy);
        float kneeX = (fromX + shoe.ankleX) / 2, kneeY = (fromY + shoe.ankleY) / 2;
        // The legs grow out of the floor as they appear, just as far as the house rises on them.
        float length = LEG_LENGTH - (1 - seen) * Legs.STANDING_HEIGHT;
        if (reach < length && reach > 1e-6f) {
            // The knee bends out ahead, to the side of the leg the shoe points to.
            float bend = (float) Math.sqrt(length * length - reach * reach) / 2;
            float normalX = -dy / reach, normalY = dx / reach;
            if (normalX * ahead < 0) { normalX = -normalX; normalY = -normalY; }
            kneeX += bend * normalX;
            kneeY += bend * normalY;
        }
        painter.strokeLine(fromX, fromY, kneeX, kneeY, LEG_WIDTH, leg);
        painter.strokeLine(kneeX, kneeY, shoe.ankleX, shoe.ankleY, LEG_WIDTH, leg);
        float shin = (float) Math.hypot(shoe.ankleX - kneeX, shoe.ankleY - kneeY);
        if (shin > 1e-6f) {
            float sock = Math.min(SOCK_LENGTH, shin) / shin;
            painter.strokeLine(shoe.ankleX + (kneeX - shoe.ankleX) * sock, shoe.ankleY + (kneeY - shoe.ankleY) * sock,
                    shoe.ankleX, shoe.ankleY, LEG_WIDTH * 1.1f, Colors.fade(CasitaStyle.SOCK_COLOR, seen));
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
