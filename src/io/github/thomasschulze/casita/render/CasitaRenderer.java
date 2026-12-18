// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

/** Draws the little house in a {@link Pose} with any {@link Painter}. Stateless. */
public final class CasitaRenderer {
    private final FaceRenderer face = new FaceRenderer();
    private final AccentRenderer accents = new AccentRenderer();
    private final SkateboardRenderer skateboard = new SkateboardRenderer();
    private final LegsRenderer legs = new LegsRenderer();

    /** Draws the house where {@code fit} places it, such as {@code FigureFit.within(0, 0, width, height, FigureFit.FULL_SCREEN_PADDING)}. */
    public void draw(Painter painter, Pose pose, CasitaStyle style, FigureFit fit) {
        draw(painter, pose, style, fit.centerX(), fit.centerY(), fit.houseWidth());
    }

    /**
     * Draws the house with its middle at {@code centerX}, {@code centerY} and {@code houseWidth} wide, leaving out
     * the room the figure's accents need. The pose's lean, squash and stretch turn around the middle of the floor,
     * so the house stays planted while it moves.
     */
    public void draw(Painter painter, Pose pose, CasitaStyle style, float centerX, float centerY, float houseWidth) {
        int body = style.bodyColorAt(pose.sleepiness());
        // The board goes under the house and keeps level while the house leans, squashes and stretches on it.
        if (pose.skateboard().showing()) skateboard.draw(painter, pose.skateboard(), centerX, centerY, houseWidth);
        // The legs go behind the house, their tops hidden under its floor.
        if (pose.legs().showing()) legs.draw(painter, pose, CasitaStyle.legColorFor(body), centerX, centerY, houseWidth);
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
