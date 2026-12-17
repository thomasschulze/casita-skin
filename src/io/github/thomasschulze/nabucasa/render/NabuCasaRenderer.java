// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.nabucasa.render;

import io.github.thomasschulze.nabucasa.animation.Pose;

/** Draws the little house in a {@link Pose} with any {@link Painter}. Stateless. */
public final class NabuCasaRenderer {
    private final FaceRenderer face = new FaceRenderer();
    private final AccentRenderer accents = new AccentRenderer();
    private final SkateboardRenderer skateboard = new SkateboardRenderer();

    /** Draws the house where {@code fit} places it, such as {@code FigureFit.within(0, 0, width, height, FigureFit.FULL_SCREEN_PADDING)}. */
    public void draw(Painter painter, Pose pose, NabuCasaStyle style, FigureFit fit) {
        draw(painter, pose, style, fit.centerX(), fit.centerY(), fit.houseWidth());
    }

    /**
     * Draws the house with its middle at {@code centerX}, {@code centerY} and {@code houseWidth} wide, leaving out
     * the room the figure's accents need. The pose's lean, squash and stretch turn around the middle of the floor,
     * so the house stays planted while it moves.
     */
    public void draw(Painter painter, Pose pose, NabuCasaStyle style, float centerX, float centerY, float houseWidth) {
        int body = style.bodyColorAt(pose.sleepiness());
        // The board goes under the house and keeps level while the house leans, squashes and stretches on it.
        if (pose.skateboard().showing()) skateboard.draw(painter, pose.skateboard(), centerX, centerY, houseWidth);
        painter.save();
        painter.translate(centerX + pose.offsetX() * houseWidth, centerY + (pose.offsetY() + NabuCasaGeometry.FLOOR_Y) * houseWidth);
        painter.rotate(pose.tilt());
        painter.scale(pose.scaleX() * houseWidth, pose.scaleY() * houseWidth);
        painter.translate(0, -NabuCasaGeometry.FLOOR_Y);
        painter.fillOutline(NabuCasaGeometry.HOUSE, body);
        face.draw(painter, pose, style.featureColor());
        accents.draw(painter, pose, body);
        painter.restore();
    }
}
