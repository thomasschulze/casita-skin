// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.render;

import io.github.thomasschulze.haeuschen.animation.Pose;

/** Draws the little house in a {@link Pose} with any {@link Painter}. Stateless. */
public final class CasitaRenderer {
    private final FaceRenderer face = new FaceRenderer();
    private final AccentRenderer accents = new AccentRenderer();

    /**
     * Draws the house as large as its whole figure fits the box, inside {@code padding} as a share of the box's
     * shorter side, such as {@link FigureFit#FULL_SCREEN_PADDING}. See {@link FigureFit}.
     */
    public void drawFitted(Painter painter, Pose pose, CasitaStyle style, float left, float top, float width, float height, float padding) {
        FigureFit fit = FigureFit.within(left, top, width, height, padding);
        draw(painter, pose, style, fit.centerX(), fit.centerY(), fit.houseWidth());
    }

    /**
     * Draws the house with its middle at {@code centerX}, {@code centerY} and {@code houseWidth} wide, leaving out
     * the room the figure's accents need. The pose's lean, squash and stretch turn around the middle of the floor,
     * so the house stays planted while it moves.
     */
    public void draw(Painter painter, Pose pose, CasitaStyle style, float centerX, float centerY, float houseWidth) {
        int body = style.bodyColorAt(pose.sleepiness());
        painter.save();
        painter.translate(centerX + pose.offsetX() * houseWidth, centerY + (pose.offsetY() + CasitaGeometry.FLOOR_Y) * houseWidth);
        painter.rotate(pose.tilt());
        painter.scale(pose.scaleX() * houseWidth, pose.scaleY() * houseWidth);
        painter.translate(0, -CasitaGeometry.FLOOR_Y);
        painter.fillOutline(CasitaGeometry.HOUSE, body);
        face.draw(painter, pose, style.featureColor());
        accents.draw(painter, pose, body);
        painter.restore();
    }
}
