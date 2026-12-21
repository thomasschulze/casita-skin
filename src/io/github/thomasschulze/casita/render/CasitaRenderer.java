// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.render;

import io.github.thomasschulze.casita.animation.Pose;

/** Draws the little house in a {@link Pose} with any {@link Painter}. Stateless. */
public final class CasitaRenderer {
    private final FaceRenderer face = new FaceRenderer();
    private final AccentRenderer accents = new AccentRenderer();
    private final SkateboardRenderer skateboard = new SkateboardRenderer();
    private final LegsRenderer legs = new LegsRenderer();
    private final SteamPlume steam = new SteamPlume();
    private final ThoughtBubbles thoughts = new ThoughtBubbles();
    private final IdeaBulb bulb = new IdeaBulb();
    private final Shading shading = new Shading();

    /** Draws the house where {@code fit} places it. If the style has a soft light, it is {@code light}. */
    void draw(Painter painter, Pose pose, CasitaStyle style, FigureFit fit, HouseLight light) {
        paint(painter, pose, style, fit.centerX(), fit.centerY(), fit.houseWidth(), light);
    }

    /**
     * Draws the house with its middle at {@code centerX}, {@code centerY} and {@code houseWidth} wide, leaving out
     * the room the figure's accents need. The pose's lean, bend, squash and stretch turn around the middle of the
     * floor, so the house stays planted while it moves. If the style has a soft light, it is that of a clear day, from the
     * top right.
     */
    public void draw(Painter painter, Pose pose, CasitaStyle style, float centerX, float centerY, float houseWidth) {
        paint(painter, pose, style, centerX, centerY, houseWidth, HouseLight.TOP_RIGHT);
    }

    private void paint(Painter painter, Pose pose, CasitaStyle style, float centerX, float centerY, float houseWidth, HouseLight light) {
        // The soft light tints the house's color, and what is drawn in it, its legs and accents, with it; the face keeps its white.
        int own = style.bodyColorAt(pose.sleepiness());
        PropLight props = PropLight.of(style, light);
        int body = props.lit(own);
        // The board goes under the house and keeps level while the house leans, squashes and stretches on it.
        if (pose.skateboard().showing()) skateboard.draw(painter, pose, props, centerX, centerY, houseWidth);
        // The legs go behind the house, their tops hidden under its floor.
        BodyFrame frame = new BodyFrame(pose, centerX, centerY, houseWidth);
        // The steam rises from behind the roof.
        steam.draw(painter, pose.steam(), frame, props);
        if (pose.legs().showing()) legs.draw(painter, pose.legs(), frame, CasitaStyle.legColorOf(own), props);
        painter.save();
        frame.enter(painter);
        if (style.hasSoftLight()) shading.fill(painter, frame, body, light);
        else painter.fillOutline(frame.shape().outline(), body);
        bulb.lightRoof(painter, pose.bulb(), frame);
        face.draw(painter, pose, style.featureColor(), frame);
        accents.draw(painter, pose, body, frame);
        painter.restore();
        // The bulb and the thoughts hang in the scene before the house.
        bulb.draw(painter, pose.bulb(), frame, props);
        thoughts.draw(painter, pose, frame, own, props);
    }
}
