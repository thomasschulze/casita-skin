// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

/** Draws the little house in a {@link Pose} with any {@link Painter}. Stateless. */
public final class CasitaRenderer {
    private final FaceRenderer face = new FaceRenderer();
    private final AccentRenderer accents = new AccentRenderer();
    private final SkateboardRenderer skateboard = new SkateboardRenderer();
    private final LegsRenderer legs = new LegsRenderer();
    private final SoftLight softLight = new SoftLight();

    /**
     * Draws the house where {@code fit} places it, such as {@code FigureFit.within(0, 0, width, height,
     * FigureFit.FULL_SCREEN_PADDING)}. If the style has a soft light, it comes from the top right.
     */
    public void draw(Painter painter, Pose pose, CasitaStyle style, FigureFit fit) {
        draw(painter, pose, style, fit, HouseLight.TOP_RIGHT);
    }

    /** Draws the house where {@code fit} places it. If the style has a soft light, it is {@code light}. */
    void draw(Painter painter, Pose pose, CasitaStyle style, FigureFit fit, HouseLight light) {
        paint(painter, pose, style, fit.centerX(), fit.centerY(), fit.houseWidth(), light);
    }

    /**
     * Draws the house with its middle at {@code centerX}, {@code centerY} and {@code houseWidth} wide, leaving out
     * the room the figure's accents need. The pose's lean, bend, squash and stretch turn around the middle of the
     * floor, so the house stays planted while it moves. If the style has a soft light, it comes from the top right.
     */
    public void draw(Painter painter, Pose pose, CasitaStyle style, float centerX, float centerY, float houseWidth) {
        paint(painter, pose, style, centerX, centerY, houseWidth, HouseLight.TOP_RIGHT);
    }

    private void paint(Painter painter, Pose pose, CasitaStyle style, float centerX, float centerY, float houseWidth, HouseLight light) {
        // The soft light tints the house's color, and what is drawn in it, its legs and accents, with it; the face keeps its white.
        int body = style.bodyColorAt(pose.sleepiness());
        if (style.hasSoftLight()) body = LightTint.lit(body, light);
        // The board goes under the house and keeps level while the house leans, squashes and stretches on it.
        if (pose.skateboard().showing()) skateboard.draw(painter, pose.skateboard(), centerX, centerY, houseWidth);
        // The legs go behind the house, their tops hidden under its floor.
        BodyFrame frame = new BodyFrame(pose, centerX, centerY, houseWidth);
        if (pose.legs().showing()) legs.draw(painter, pose.legs(), frame, CasitaStyle.legColorOf(body));
        painter.save();
        frame.enter(painter);
        if (style.hasSoftLight()) softLight.fill(painter, frame, body, light);
        else painter.fillOutline(frame.shape().outline(), body);
        face.draw(painter, pose, style.featureColor(), frame);
        accents.draw(painter, pose, body, frame);
        painter.restore();
    }
}
